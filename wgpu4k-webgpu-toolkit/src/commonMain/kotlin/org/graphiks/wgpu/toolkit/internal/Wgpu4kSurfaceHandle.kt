package org.graphiks.wgpu.toolkit.internal

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import org.graphiks.wgpu.toolkit.WgpuSessionOptions
import org.graphiks.wgpu.toolkit.surface.WgpuAlphaMode
import org.graphiks.wgpu.toolkit.surface.WgpuFrame
import org.graphiks.wgpu.toolkit.surface.WgpuPresentMode
import org.graphiks.wgpu.toolkit.surface.WgpuPresentedSession
import org.graphiks.wgpu.toolkit.surface.WgpuPresentationOptions
import org.graphiks.wgpu.toolkit.surface.WgpuSurfaceTarget
import org.graphiks.wgpu.toolkit.surface.openWgpuSurface
import org.graphiks.wgpu.toolkit.target.PlatformSurfaceType
import org.graphiks.wgpu.toolkit.target.Wgpu4kSurfaceTarget
import org.graphiks.webgpu.GPUDeviceDescriptor
import org.graphiks.webgpu.GPUTextureFormat
import org.graphiks.webgpu.toolkit.AcquiredFrame
import org.graphiks.webgpu.toolkit.AlphaMode
import org.graphiks.webgpu.toolkit.Extent2D
import org.graphiks.webgpu.toolkit.PresentationConfiguration
import org.graphiks.webgpu.toolkit.PresentMode
import org.graphiks.webgpu.toolkit.SurfaceCapabilities
import org.graphiks.webgpu.toolkit.ToolkitSurfaceHandle

/**
 * Wgpu4k implementation of [ToolkitSurfaceHandle] over a real wgpu4k presentation.
 *
 * The handle owns a [WgpuPresentedSession]: its own Wgpu context, adapter, device and
 * [WgpuPresentation] negotiated against the native surface target of the lease. Frames come
 * from [WgpuPresentation.withFrame], so [acquireFrame] returns the swap-chain texture view and
 * [present] hands the frame to the compositor. The session is opened on the device the toolkit
 * configured, because a wgpu4k surface reference belongs to the context that created it.
 *
 * @param surfaceTarget The native surface target of the lease this handle presents to
 * @param deviceDescriptor The descriptor the session asked its device with; the presentation
 *   opens its own device, so it asks for the same features and limits
 * @param startupTimeout How long opening the presentation may take
 * @param shutdownTimeout How long closing it may take
 */
class Wgpu4kSurfaceHandle(
    private val surfaceTarget: Wgpu4kSurfaceTarget,
    internal val deviceDescriptor: GPUDeviceDescriptor? = null,
    internal val startupTimeout: Duration = 10.seconds,
    internal val shutdownTimeout: Duration = 10.seconds,
) : ToolkitSurfaceHandle {

    private val mutex = Mutex()
    private var configuration: PresentationConfiguration? = null
    private var presented: WgpuPresentedSession? = null
    private var isClosed = false

    /** Runs the presentation teardown that [close] cannot await. */
    private val teardownScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** The frame currently handed out, with the wgpu4k frame that backs its view. */
    private var currentFrame: AcquiredFrame? = null
    private var currentNativeFrame: WgpuFrame? = null
    private var framePresented = false

    override val capabilities: SurfaceCapabilities = SurfaceCapabilities(
        preferredFormat = GPUTextureFormat.BGRA8Unorm,
        formats = listOf(
            GPUTextureFormat.BGRA8Unorm,
            GPUTextureFormat.RGBA8Unorm,
            GPUTextureFormat.RGBA16Float,
        ),
        // wgpu-hal offers a Metal layer `Opaque` and `PreMultiplied` (wgpu 31; 30 offered
        // `PostMultiplied` instead). The toolkit negotiates against this list before any
        // surface exists, and a configured mode the engine does not offer would only fail
        // once the first frame is acquired: a Metal target never advertises it.
        alphaModes = when (surfaceTarget.platformType) {
            PlatformSurfaceType.MetalLayer -> listOf(AlphaMode.Opaque, AlphaMode.Premultiplied)
            else -> listOf(AlphaMode.Opaque, AlphaMode.Premultiplied, AlphaMode.PostMultiplied)
        },
        // Every present mode wgpu4k's swap chain can be configured with, led by the one that
        // never tears; the target's own capabilities narrow this at negotiation time.
        presentModes = listOf(
            PresentMode.Fifo,
            PresentMode.FifoRelaxed,
            PresentMode.Mailbox,
            PresentMode.Immediate,
        ),
    )

    override fun configure(configuration: PresentationConfiguration) {
        check(!isClosed) { "Cannot configure a closed surface handle" }
        check(this.configuration == null) { "Surface is already configured" }
        require(configuration.format in capabilities.formats) {
            "Format ${configuration.format} is not supported by this surface"
        }
        require(configuration.alphaMode in capabilities.alphaModes) {
            "Alpha mode ${configuration.alphaMode} is not supported by this surface"
        }
        require(configuration.presentMode in capabilities.presentModes) {
            "Present mode ${configuration.presentMode} is not supported by this surface"
        }
        this.configuration = configuration
    }

    override suspend fun acquireFrame(): AcquiredFrame = mutex.withLock {
        check(!isClosed) { "Cannot acquire frame from a closed surface handle" }
        val configured = checkNotNull(configuration) {
            "Surface must be configured before acquiring frames"
        }
        check(currentFrame == null) { "Previous frame must be released before acquiring a new one" }

        val presentation = presented ?: openPresentation(configured).also { presented = it }
        val frame = checkNotNull(presentation.acquireFrame()) {
            "The presentation target is unavailable, no frame was acquired"
        }
        currentNativeFrame = frame
        return AcquiredFrame(view = frame.view, extent = frame.extent.toExtent2D()).also {
            currentFrame = it
            framePresented = false
        }
    }

    override fun present(frame: AcquiredFrame) {
        check(!isClosed) { "Cannot present on a closed surface handle" }
        check(configuration != null) { "Surface must be configured before presenting" }
        check(frame === currentFrame) { "Can only present the currently acquired frame" }
        check(!framePresented) { "Frame has already been presented" }

        currentNativeFrame?.present()
        framePresented = true
    }

    override fun releaseFrame(frame: AcquiredFrame) {
        // Idempotent: no-op if frame is not the current one or already released.
        if (frame !== currentFrame) {
            return
        }
        // Closing the wgpu4k frame releases its view and texture reference; presenting first
        // keeps the frame visible when the caller rendered without an explicit present.
        currentNativeFrame?.close()
        currentNativeFrame = null
        currentFrame = null
        framePresented = false
    }

    override fun close() {
        if (isClosed) return
        isClosed = true
        currentNativeFrame?.close()
        currentNativeFrame = null
        currentFrame = null
        // The presentation owns a wgpu4k session and a retained surface; closing the handle
        // without it leaks both. `close()` cannot suspend, so the teardown runs on its own.
        val opened = presented ?: return
        presented = null
        teardownScope.launch { opened.shutdown() }
    }

    /**
     * Opens the wgpu4k presentation for the configured device. The surface reference is created
     * by the lease against that same context, which keeps the reference and its requests valid.
     *
     * The policy the toolkit negotiated is applied to the presentation, so the format, alpha
     * mode and present mode the caller sees in [PresentationConfiguration] are the ones the swap
     * chain is configured with. wgpu4k's own choice is checked against it: a target that cannot
     * honour the published configuration fails here instead of presenting with another one.
     */
    private suspend fun openPresentation(configuration: PresentationConfiguration): WgpuPresentedSession {
        val target: WgpuSurfaceTarget = checkNotNull(surfaceTarget.nativeTarget) {
            "This surface target has no native wgpu4k target to present to"
        }
        val opened = openWgpuSurface(
            target = target,
            sessionOptions = WgpuSessionOptions(
                deviceDescriptor = deviceDescriptor,
                startupTimeout = startupTimeout,
                shutdownTimeout = shutdownTimeout,
            ),
            presentationOptions = surfaceTarget.presentationOptions.pinnedTo(configuration),
        )
        val negotiated = opened.presentation.configuration.value
        check(negotiated == null || negotiated.format == configuration.format) {
            "wgpu4k configured the surface with ${negotiated?.format} instead of ${configuration.format}"
        }
        return opened
    }
}

/**
 * Narrows this policy to exactly [configuration], so wgpu4k negotiates the values the toolkit
 * already published instead of a second, possibly different choice.
 */
private fun WgpuPresentationOptions.pinnedTo(
    configuration: PresentationConfiguration,
): WgpuPresentationOptions = copy(
    requiredFormat = configuration.format,
    requiredAlphaMode = configuration.alphaMode.toWgpuAlphaMode(),
    requiredPresentMode = configuration.presentMode.toWgpuPresentMode(),
)

/**
 * Translates a toolkit present mode to its wgpu4k equivalent; both name when a presented frame
 * becomes visible relative to the display refresh.
 */
internal fun PresentMode.toWgpuPresentMode(): WgpuPresentMode = when (this) {
    PresentMode.Fifo -> WgpuPresentMode.Fifo
    PresentMode.FifoRelaxed -> WgpuPresentMode.FifoRelaxed
    PresentMode.Immediate -> WgpuPresentMode.Immediate
    PresentMode.Mailbox -> WgpuPresentMode.Mailbox
}

/**
 * Translates a toolkit alpha mode to its wgpu4k equivalent; both describe how the compositor
 * blends presented frames with the content behind the target.
 */
internal fun AlphaMode.toWgpuAlphaMode(): WgpuAlphaMode = when (this) {
    AlphaMode.Opaque -> WgpuAlphaMode.Opaque
    AlphaMode.Premultiplied -> WgpuAlphaMode.Premultiplied
    AlphaMode.PostMultiplied -> WgpuAlphaMode.Unpremultiplied
}

private fun org.graphiks.wgpu.toolkit.surface.PixelExtent.toExtent2D(): Extent2D =
    Extent2D(width.toUInt(), height.toUInt())

package org.graphiks.wgpu.toolkit.window

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.graphiks.wgpu.WgpuContext
import org.graphiks.wgpu.toolkit.Wgpu4kWebGpuToolkitExtension
import org.graphiks.wgpu.toolkit.glfw.WgpuMainThreadLoop
import org.graphiks.wgpu.toolkit.glfw.WgpuWindow
import org.graphiks.wgpu.toolkit.glfw.WgpuWindowEvent
import org.graphiks.wgpu.toolkit.surface.internal.SurfaceFactory
import org.graphiks.wgpu.toolkit.surface.openWgpuSurface
import org.graphiks.wgpu.toolkit.surface.WgpuSurfaceTarget
import org.graphiks.wgpu.toolkit.surface.PixelExtent
import org.graphiks.wgpu.toolkit.target.Wgpu4kSurfaceTarget
import org.graphiks.wgpu.toolkit.target.PlatformSurfaceType
import org.graphiks.webgpu.toolkit.Extent2D
import org.graphiks.webgpu.toolkit.SurfaceTarget
import org.graphiks.webgpu.toolkit.TargetLease
import org.graphiks.webgpu.toolkit.TargetState
import org.graphiks.webgpu.toolkit.surface.Window
import org.graphiks.webgpu.toolkit.surface.WindowConfig
import org.graphiks.webgpu.toolkit.surface.WindowEvent
import org.graphiks.webgpu.toolkit.surface.KeyState
import org.graphiks.webgpu.toolkit.surface.Point2D
import org.graphiks.webgpu.toolkit.surface.PointerButton
import org.graphiks.webgpu.toolkit.surface.PointerState
import org.graphiks.webgpu.toolkit.surface.WindowRuntime

/**
 * GLFW-based implementation of [Window] that wraps a [WgpuWindow].
 * 
 * This implementation adapts the WgpuWindow to the toolkit surface contract:
 * 
 * **Event Flow:**
 * - Creates a hot flow with `replay=1, extraBufferCapacity=64, onBufferOverflow=DROP_OLDEST`
 * - Translates [WgpuWindowEvent.CloseRequested] to [WindowEvent.CloseRequested]
 * - Translates [WgpuWindowEvent.Resized] to [WindowEvent.Resized] with LOGICAL extent
 * - Updates surface target state with PHYSICAL extent and generation bump when physical size changes
 * 
 * **Lifecycle:**
 * - Owned: `close()` dispatches `wgpuWindow.shutdown()` through the wgpu4k main-thread owner
 *   (`main.owner.onOwner`, like the backend's own `requestClose`), stores the Job and joins it
 * - Borrowed: `close()` is a no-op
 * 
 * **Extent Handling (HiDPI):**
 * - PHYSICAL extent comes from the native framebuffer (WgpuWindow.extent / Resized events) into [state]
 * - LOGICAL extent is tracked from [WindowConfig] and logical [resize] requests
 * - [WindowEvent.Resized] carries the LOGICAL extent; logical is never derived from physical
 * - [scale] exposes physical/logical when both are known
 * 
 * **SurfaceTarget Delegation:**
 * - This class implements [SurfaceTarget] by delegating to an internal [Wgpu4kSurfaceTarget]
 * - The surface target state is updated when the window is resized
 * 
 * @param config Window configuration (title, logical dimensions)
 * @param runtime Whether this window is owned or borrowed
 * @param surfaceTarget The underlying surface target for this window
 * @param wgpuWindow The underlying [WgpuWindow]
 * @param main The WgpuMainThreadLoop that owns this window
 */
internal class GlfwWindow(
    private val config: WindowConfig,
    override val runtime: WindowRuntime,
    private val surfaceTarget: Wgpu4kSurfaceTarget,
    internal val wgpuWindow: WgpuWindow,
    private val main: WgpuMainThreadLoop,
) : Window {
    
    // Event flow: hot flow with replay=1, extraBufferCapacity=64, DROP_OLDEST
    // Never suspends (no SUSPEND strategy)
    private val _events = MutableSharedFlow<WindowEvent>(
        replay = 1,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    override val events: Flow<WindowEvent> = _events.asSharedFlow()
    
    // Track if close has been requested.
    // @Volatile: written by the event collector (GLFW callback thread) and read from
    // close() on other threads.
    @Volatile
    private var closeRequested = false

    // HiDPI: track the PHYSICAL extent (framebuffer pixels) separately from the LOGICAL one.
    // Physical comes from the native framebuffer (WgpuWindow.extent / Resized events), never from config.
    // @Volatile: written by the event collector and read from close()/scale on other threads.
    @Volatile
    private var currentPhysicalExtent: Extent2D = run {
        val pixelExtent = wgpuWindow.extent.value
        Extent2D(pixelExtent.width.toUInt(), pixelExtent.height.toUInt())
    }

    // HiDPI: track the LOGICAL extent (window coordinates) from WindowConfig and logical
    // resize requests. Never derived from the physical extent.
    /** Last pointer position in logical pixels; button events carry it, as the contract requires. */
    @Volatile
    private var lastPointerPosition: Point2D = Point2D(0.0, 0.0)

    // @Volatile: written by the event collector and resize() and read from close()/scale on other threads.
    @Volatile
    private var currentLogicalExtent: Extent2D = Extent2D(
        config.logicalWidth.toUInt(),
        config.logicalHeight.toUInt()
    )

    /**
     * HiDPI scale: physical pixels per logical point (physical / logical).
     * Both extents are known from construction, so the scale is always available;
     * it is 1f when the logical extent is degenerate.
     */
    val scale: Float
        get() = if (currentLogicalExtent.width == 0u || currentLogicalExtent.height == 0u) {
            1f
        } else {
            currentPhysicalExtent.width.toFloat() / currentLogicalExtent.width.toFloat()
        }
    
    // Job for managing owned window shutdown
    private var shutdownJob: kotlinx.coroutines.Job? = null
    
    // ========== Initialization ==========
    
    /**
     * Sets up event forwarding from the WgpuWindow to our WindowEvent flow.
     * FIX 4: Uses Unconfined dispatcher to collect on the caller's thread (main thread).
     * The WindowSurfaceState uses tryEmit, which is thread-safe.
     */
    internal fun setupEventForwarding(wgpuWindow: WgpuWindow, main: WgpuMainThreadLoop) {
        // The WgpuWindow's events flow uses WindowSurfaceState which uses tryEmit
        // This means events can be emitted from any thread (GLFW callbacks) without suspending
        // We use Unconfined to collect on the caller's thread, which is the main thread
        // when setupEventForwarding is called from createGlfwWindow (which runs in WgpuMainThreadLoop.run)
        CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined).launch {
            wgpuWindow.events.collect { event ->
                forwardEvent(event)
            }
        }
    }
    
    // ========== Window Contract Implementation ==========

    /**
     * Closes this window when [runtime] is [WindowRuntime.Owned]: dispatches the native
     * shutdown through the wgpu4k main-thread owner, joins it, and releases the surface
     * target. A [WindowRuntime.Borrowed] window ignores [close] — its lifetime belongs
     * to the embedder.
     *
     * **Warning:** must NOT be called on the GLFW main thread itself — the owned path
     * dispatches `wgpuWindow.shutdown()` through `main.owner.onOwner` and then joins the
     * resulting Job, so calling [close] from the GLFW main thread would deadlock.
     */
    override fun close() {
        when (runtime) {
            WindowRuntime.Owned -> {
                // FIX 3: For owned windows, trigger shutdown on main thread, JOIN, and complete event flow

                // Emit CloseRequested if not already done
                if (!closeRequested) {
                    closeRequested = true
                    try {
                        _events.tryEmit(WindowEvent.CloseRequested)
                    } catch (_: Exception) {
                        // Ignore if flow is closed
                    }
                }

                // Trigger the native window shutdown through the wgpu4k main-thread owner,
                // exactly like the GLFW backend does (WgpuWindow.requestClose uses
                // main.owner.onOwner): native GLFW calls must run on the GLFW main thread,
                // never on Unconfined/Default. The Job is launched on Default only to park the
                // coroutine; onOwner immediately moves execution to the main thread.
                shutdownJob = CoroutineScope(kotlinx.coroutines.Dispatchers.Default).launch {
                    main.owner.onOwner { wgpuWindow.shutdown() }
                }

                // Join the shutdown to ensure the window is properly destroyed
                // Use runBlocking to join immediately since close() is a synchronous operation
                shutdownJob?.let {
                    runBlocking { it.join() }
                }

                // Release the surface target (closes the adopted surface reference, if any)
                runCatching { surfaceTarget.close() }
            }
            WindowRuntime.Borrowed -> {
                // Borrowed: no-op
                // The lifetime belongs to the embedder
            }
        }
    }
    
    // ========== SurfaceTarget Contract Implementation ==========
    
    override val state: StateFlow<TargetState> = surfaceTarget.state
    
    override suspend fun retain(): TargetLease = surfaceTarget.retain()
    
    override suspend fun retire(lease: TargetLease) = surfaceTarget.retire(lease)
    
    // ========== Event Forwarding ==========
    
    /**
     * Requests a new content size in LOGICAL (window) coordinates and records it as the
     * current logical extent. The resulting framebuffer size is PHYSICAL and arrives through
     * [WgpuWindowEvent.Resized] / [WgpuWindow.extent] — never derive logical from physical.
     */
    suspend fun resize(width: Int, height: Int) {
        require(width > 0 && height > 0) { "window dimensions must be positive" }
        currentLogicalExtent = Extent2D(width.toUInt(), height.toUInt())
        wgpuWindow.resize(width, height)
    }

    /**
     * Requests the native window to close: sets the GLFW should-close flag through the
     * wgpu4k main-thread owner and emits [WgpuWindowEvent.CloseRequested] — the same
     * path the window's close button takes (see [WgpuWindow.requestClose]).
     */
    suspend fun requestClose() {
        wgpuWindow.requestClose()
    }

    /**
     * Forwards a WgpuWindowEvent to our WindowEvent flow.
     * This handles the translation between the two event systems.
     *
     * **Important:**
     * - [WgpuWindowEvent.Resized.extent] is the PHYSICAL extent (framebuffer size) only
     * - We update surface target state with the PHYSICAL extent (generation bump on change)
     * - We emit [WindowEvent.Resized] with the LOGICAL extent tracked from [WindowConfig]
     *   and logical [resize] requests — never derived from the physical extent
     */
    private suspend fun forwardEvent(event: WgpuWindowEvent) {
        if (closeRequested) return
        if (event is WgpuWindowEvent.PointerMoved) lastPointerPosition = Point2D(event.x, event.y)

        when (event) {
            WgpuWindowEvent.CloseRequested -> {
                closeRequested = true
                _events.emit(WindowEvent.CloseRequested)
            }
            is WgpuWindowEvent.Resized -> {
                // event.extent is PHYSICAL (framebuffer pixels) — from the native framebuffer
                val physicalExtent = Extent2D(
                    event.extent.width.toUInt(),
                    event.extent.height.toUInt()
                )

                // Bump generation ONLY if physical extent changed
                if (physicalExtent != currentPhysicalExtent) {
                    currentPhysicalExtent = physicalExtent

                    // Update surface target state with new physical extent
                    // The generation bump is handled by Wgpu4kSurfaceTarget.updateExtent
                    surfaceTarget.updateExtent(physicalExtent)
                }

                // Emit Resized with the LOGICAL extent (tracked from WindowConfig / logical
                // resize requests). The physical event carries no logical information.
                _events.emit(WindowEvent.Resized(currentLogicalExtent))
            }
            is WgpuWindowEvent.Key -> {
                // Character input arrives as a separate event with text and no key code; the
                // contract carries it on the key event, so it is emitted as its own press.
                val name = if (event.text != null) "" else event.key.toKeyName()
                _events.emit(
                    WindowEvent.Key(
                        key = name,
                        state = event.action.toKeyState(),
                        text = event.text,
                    )
                )
            }
            is WgpuWindowEvent.PointerMoved ->
                _events.emit(WindowEvent.Pointer(Point2D(event.x, event.y), PointerState.Moved))
            WgpuWindowEvent.PointerExited -> _events.emit(WindowEvent.PointerExited)
            is WgpuWindowEvent.PointerButton ->
                _events.emit(
                    WindowEvent.Pointer(
                        position = lastPointerPosition,
                        state = if (event.action == GLFW_PRESS) PointerState.Pressed else PointerState.Released,
                        button = event.button.toPointerButton(),
                    )
                )
            is WgpuWindowEvent.Scroll ->
                _events.emit(WindowEvent.Scroll(Point2D(event.x, event.y)))
            is WgpuWindowEvent.FocusChanged -> _events.emit(WindowEvent.FocusChanged(event.focused))
        }
    }
    
    /**
     * GLFW key codes to the layout-independent names the window contract uses. The codes are
     * the stable GLFW constants; this module does not depend on LWJGL, so they are spelled out.
     */
    private fun Int.toKeyName(): String = when (this) {
        GLFW_KEY_SPACE -> "Space"
        GLFW_KEY_ESCAPE -> "Escape"
        GLFW_KEY_ENTER -> "Enter"
        GLFW_KEY_TAB -> "Tab"
        GLFW_KEY_BACKSPACE -> "Backspace"
        GLFW_KEY_DELETE -> "Delete"
        GLFW_KEY_LEFT -> "ArrowLeft"
        GLFW_KEY_RIGHT -> "ArrowRight"
        GLFW_KEY_UP -> "ArrowUp"
        GLFW_KEY_DOWN -> "ArrowDown"
        GLFW_KEY_HOME -> "Home"
        GLFW_KEY_END -> "End"
        GLFW_KEY_PAGE_UP -> "PageUp"
        GLFW_KEY_PAGE_DOWN -> "PageDown"
        GLFW_KEY_LEFT_SHIFT, GLFW_KEY_RIGHT_SHIFT -> "Shift"
        GLFW_KEY_LEFT_CONTROL, GLFW_KEY_RIGHT_CONTROL -> "Control"
        GLFW_KEY_LEFT_ALT, GLFW_KEY_RIGHT_ALT -> "Alt"
        GLFW_KEY_LEFT_SUPER, GLFW_KEY_RIGHT_SUPER -> "Meta"
        in GLFW_KEY_A..GLFW_KEY_Z -> "Key" + ('A' + (this - GLFW_KEY_A))
        in GLFW_KEY_0..GLFW_KEY_9 -> "Digit" + ('0' + (this - GLFW_KEY_0))
        in GLFW_KEY_F1..GLFW_KEY_F25 -> "F" + (1 + (this - GLFW_KEY_F1))
        else -> "Unknown"
    }

    private fun Int.toKeyState(): KeyState =
        if (this == GLFW_RELEASE) KeyState.Released else KeyState.Pressed

    private fun Int.toPointerButton(): PointerButton = when (this) {
        GLFW_MOUSE_BUTTON_LEFT -> PointerButton.Primary
        GLFW_MOUSE_BUTTON_RIGHT -> PointerButton.Secondary
        GLFW_MOUSE_BUTTON_MIDDLE -> PointerButton.Middle
        3 -> PointerButton.Back
        4 -> PointerButton.Forward
        else -> PointerButton.Primary
    }

    // ========== Test Hooks ==========
    
    /**
     * Test hook: triggers a close request event.
     * Internal use only for testing.
     */
    internal suspend fun testRequestClose() {
        if (!closeRequested) {
            closeRequested = true
            _events.emit(WindowEvent.CloseRequested)
        }
    }
    
    /**
     * Test hook: triggers a resize event with the given logical dimensions.
     * FIX 1: For test-only, uses simple 1:1 mapping (logical == physical).
     * Production path does NOT assume equality.
     * Internal use only for testing.
     */
    internal suspend fun testResize(logicalWidth: Int, logicalHeight: Int) {
        // For testing, we simulate a resize with the given logical dimensions
        // FIX 1: Test hook uses 1:1 mapping (logical == physical) for simplicity
        // Production path tracks them separately
        val physicalExtent = Extent2D(logicalWidth.toUInt(), logicalHeight.toUInt())
        val logicalExtent = Extent2D(logicalWidth.toUInt(), logicalHeight.toUInt())
        
        if (physicalExtent != currentPhysicalExtent) {
            currentPhysicalExtent = physicalExtent
            currentLogicalExtent = logicalExtent
            surfaceTarget.updateExtent(physicalExtent)
        }
        
        _events.emit(WindowEvent.Resized(logicalExtent))
    }
    
    /**
     * Returns the underlying surface target for testing purposes.
     */
    internal fun getSurfaceTargetInternal() = surfaceTarget
}

/**
 * Factory function to create a GLFW window with proper initialization.
 */
internal suspend fun createGlfwWindow(
    config: WindowConfig,
    runtime: WindowRuntime,
    main: WgpuMainThreadLoop,
    surfaceFactory: SurfaceFactory = SurfaceFactory.Native,
    extension: Wgpu4kWebGpuToolkitExtension = Wgpu4kWebGpuToolkitExtension(),
): GlfwWindow {
    val wgpuWindowOptions = org.graphiks.wgpu.toolkit.glfw.WgpuWindowOptions(
        title = config.title,
        width = config.logicalWidth,
        height = config.logicalHeight,
        visible = true,
        resizable = true,
        runtimeOwnership = when (runtime) {
            WindowRuntime.Owned -> org.graphiks.wgpu.toolkit.glfw.WgpuGlfwRuntimeOwnership.Owned
            WindowRuntime.Borrowed -> org.graphiks.wgpu.toolkit.glfw.WgpuGlfwRuntimeOwnership.Borrowed
        }
    )
    
    // Use the default openWgpuWindow which uses openWgpuSurface
    val wgpuWindow = org.graphiks.wgpu.toolkit.glfw.openWgpuWindow(
        windowOptions = wgpuWindowOptions,
        sessionOptions = org.graphiks.wgpu.toolkit.WgpuSessionOptions(),
        presentationOptions = org.graphiks.wgpu.toolkit.surface.WgpuPresentationOptions(),
        mainThread = main,
        openSurface = { target, sessionOptions, presentationOptions ->
            org.graphiks.wgpu.toolkit.surface.openWgpuSurface(target, sessionOptions, presentationOptions, surfaceFactory, extension)
        },
    )
    
    // FIX 1: Get the initial physical extent from WgpuWindow.extent (PHYSICAL framebuffer size)
    val initialPixelExtent = wgpuWindow.extent.value
    val initialPhysicalExtent = Extent2D(
        initialPixelExtent.width.toUInt(),
        initialPixelExtent.height.toUInt()
    )
    
    // Determine platform type
    val platformType = detectPlatformType()
    
    // The window's own wgpu4k target is the surface this contract target fronts: presentation
    // goes through it, so frames come from the swap chain the window already owns.
    val wgpuTarget: WgpuSurfaceTarget = wgpuWindow.surfaceTarget

    val surfaceTarget = Wgpu4kSurfaceTarget(
        wgpuTarget = wgpuTarget,
        platformType = platformType,
        initialExtent = initialPhysicalExtent
    )
    
    // Create the GlfwWindow
    val window = GlfwWindow(config, runtime, surfaceTarget, wgpuWindow, main)
    
    // Set up event forwarding on the main thread
    window.setupEventForwarding(wgpuWindow, main)
    
    return window
}
/**
 * Detects the platform type based on the current OS.
 */
private fun detectPlatformType(): PlatformSurfaceType {
    val osName = System.getProperty("os.name").orEmpty().lowercase()
    return when {
        osName.contains("mac") -> PlatformSurfaceType.MetalLayer
        osName.contains("win") -> PlatformSurfaceType.Win32
        osName.contains("linux") -> PlatformSurfaceType.X11
        else -> PlatformSurfaceType.MetalLayer
    }
}

// GLFW key, button and action codes (glfw3.h). Stable across platforms and versions.
private const val GLFW_RELEASE = 0
private const val GLFW_PRESS = 1
private const val GLFW_KEY_SPACE = 32
private const val GLFW_KEY_0 = 48
private const val GLFW_KEY_9 = 57
private const val GLFW_KEY_A = 65
private const val GLFW_KEY_Z = 90
private const val GLFW_KEY_ESCAPE = 256
private const val GLFW_KEY_ENTER = 257
private const val GLFW_KEY_TAB = 258
private const val GLFW_KEY_BACKSPACE = 259
private const val GLFW_KEY_DELETE = 261
private const val GLFW_KEY_RIGHT = 262
private const val GLFW_KEY_LEFT = 263
private const val GLFW_KEY_DOWN = 264
private const val GLFW_KEY_UP = 265
private const val GLFW_KEY_PAGE_UP = 266
private const val GLFW_KEY_PAGE_DOWN = 267
private const val GLFW_KEY_HOME = 268
private const val GLFW_KEY_END = 269
private const val GLFW_KEY_LEFT_SHIFT = 340
private const val GLFW_KEY_LEFT_CONTROL = 341
private const val GLFW_KEY_LEFT_ALT = 342
private const val GLFW_KEY_LEFT_SUPER = 343
private const val GLFW_KEY_RIGHT_SHIFT = 344
private const val GLFW_KEY_RIGHT_CONTROL = 345
private const val GLFW_KEY_RIGHT_ALT = 346
private const val GLFW_KEY_RIGHT_SUPER = 347
private const val GLFW_KEY_F1 = 290
private const val GLFW_KEY_F25 = 314
private const val GLFW_MOUSE_BUTTON_LEFT = 0
private const val GLFW_MOUSE_BUTTON_RIGHT = 1
private const val GLFW_MOUSE_BUTTON_MIDDLE = 2

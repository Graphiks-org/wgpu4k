package org.graphiks.wgpu.toolkit.glfw

import kotlinx.coroutines.*
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.atomicfu.atomic
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.graphiks.wgpu.toolkit.*
import org.graphiks.wgpu.toolkit.surface.*
import org.graphiks.wgpu.toolkit.glfw.internal.*
import org.graphiks.webgpu.toolkit.Session

internal interface WindowSession {
    val session: Session
    val presentation: WgpuPresentation
    val surfaceTarget: WgpuSurfaceTarget
    suspend fun shutdown()
}

private class PresentedWindowSession(private val presented: WgpuPresentedSession) : WindowSession {
    override val session get() = presented.session
    override val presentation get() = presented.presentation
    override val surfaceTarget get() = presented.surfaceTarget
    override suspend fun shutdown() = presented.shutdown()
}

class WgpuWindow internal constructor(
    private val main: WgpuMainThreadLoop,
    private val native: NativeWindowLease,
    private val presented: WindowSession,
) {
    private val closed = atomic(false)
    private val closing = Mutex()
    /** The canonical session this window presents through; GPU work runs under `session.run`. */
    val session: Session get() = presented.session
    val presentation: WgpuPresentation get() = presented.presentation
    val extent = native.state.extent
    val events = native.state.events
    /** The surface this window presents to; retain it to draw through another toolkit. */
    val surfaceTarget: WgpuSurfaceTarget get() { check(!closed.value); native.requireLive(); return presented.surfaceTarget }
    /** The platform window handle (GLFWwindow*), valid until the window closes. */
    val nativeHandle: Long get() { check(!closed.value); native.requireLive(); return native.handle }

    /** Requests a content size in window coordinates; [extent] reports the resulting framebuffer pixels. */
    suspend fun resize(width: Int, height: Int) {
        require(width > 0 && height > 0) { "window dimensions must be positive" }
        main.owner.onOwner {
            check(!closed.value) { "window is closed" }
            native.requireLive()
            main.backend.resizeWindow(native.handle, width, height)
        }
    }

    suspend fun requestClose() = main.owner.onOwner {
        check(!closed.value) { "window is closed" }
        native.requireLive()
        main.backend.requestClose(native.handle)
        // Sole emitter of the terminal event: the backend only invalidates + sets the
        // should-close flag (see GlfwBackend.requestClose); the close button reaches this
        // same state guard through the backend's window-close callback.
        native.state.event(WgpuWindowEvent.CloseRequested)
    }

    suspend fun shutdown() {
        if (closed.value) return
        // Keep the caller's admission marker: the core rejects shutdown from its own GPU block.
        presented.shutdown()
        withContext(NonCancellable) {
            closing.withLock {
                if (!closed.value) main.owner.onOwner {
                    native.retire()
                    closed.value = true
                    main.unregister(this@WgpuWindow)
                }
            }
        }
    }
}

internal class WindowSurfaceState(backend: GlfwBackend, handle: Long) {
    private val size = MutableStateFlow(backend.pixelExtent(handle))
    val extent = size.asStateFlow()
    // Native callbacks cannot suspend. Drop old input so the terminal event always enters
    // the buffer; no later event can evict it, and new collectors receive its replay.
    private val notifications = MutableSharedFlow<WgpuWindowEvent>(
        replay = 1, extraBufferCapacity = 64, onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val events = notifications.asSharedFlow()
    private var closeRequested = false

    fun event(event: WgpuWindowEvent) {
        if (closeRequested) return
        if (event is WgpuWindowEvent.Resized) size.value = event.extent
        if (event == WgpuWindowEvent.CloseRequested) closeRequested = true
        notifications.tryEmit(event)
    }
}

internal class NativeWindowLease(
    private val backend: GlfwBackend,
    val handle: Long,
    private val runtime: GlfwRuntime.Lease,
) {
    val state = WindowSurfaceState(backend, handle)
    private val destroyed = atomic(false)
    private var retired = false
    private val mutex = Mutex()

    fun requireLive() { check(!destroyed.value) { "window has been destroyed" } }

    // Inline mutex guard rather than SharedRetirement: this body must keep running inside the
    // caller's platform-owner admission (GlfwBackend entry points stay on the process main
    // thread), and a failed attempt resumes from [destroyed] instead of restarting the body.
    suspend fun retire() = mutex.withLock {
        if (!retired) {
            if (!destroyed.value) {
                backend.awaitTargetRetirement(handle)
                backend.destroyWindow(handle)
                destroyed.value = true
            }
            runtime.retire()
            retired = true
        }
    }
}

suspend fun openWgpuWindow(
    windowOptions: WgpuWindowOptions = WgpuWindowOptions(),
    sessionOptions: WgpuSessionOptions = WgpuSessionOptions(),
    presentationOptions: WgpuPresentationOptions = WgpuPresentationOptions(),
    mainThread: WgpuMainThreadLoop,
    extension: Wgpu4kWebGpuToolkitExtension = Wgpu4kWebGpuToolkitExtension(),
): WgpuWindow = openWgpuWindow(windowOptions, sessionOptions, presentationOptions, mainThread) { target, sessionOptions, presentationOptions ->
    openWgpuSurface(target, sessionOptions, presentationOptions, extension)
}

internal suspend fun openWgpuWindow(
    windowOptions: WgpuWindowOptions,
    sessionOptions: WgpuSessionOptions,
    presentationOptions: WgpuPresentationOptions,
    mainThread: WgpuMainThreadLoop,
    openSurface: suspend (WgpuSurfaceTarget, WgpuSessionOptions, WgpuPresentationOptions) -> WgpuPresentedSession,
): WgpuWindow {
    var lease: NativeWindowLease? = null
    var runtime: GlfwRuntime.Lease? = null
    var presented: WgpuPresentedSession? = null
    var allocatedHandle = 0L
    var unleasedWindowDestroyed = false
    try {
        mainThread.owner.onOwner {
            runtime = mainThread.runtime.acquire(windowOptions.runtimeOwnership)
            val handle = mainThread.backend.createWindow(windowOptions)
            allocatedHandle = handle
            check(handle != 0L) { "GLFW returned no window" }
            lease = NativeWindowLease(mainThread.backend, handle, checkNotNull(runtime))
        }
        val native = checkNotNull(lease)
        val target = mainThread.owner.onOwner { mainThread.backend.surfaceTarget(native.handle) }
        presented = openSurface(target, sessionOptions, presentationOptions)
        val window = WgpuWindow(mainThread, native, PresentedWindowSession(presented))
        mainThread.owner.onOwner {
            mainThread.backend.setEventSink(native.handle, native.state::event)
            mainThread.register(window)
        }
        return window
    } catch (failure: Throwable) {
        withContext(NonCancellable) {
            mainThread.retireFailedStartup {
                presented?.session?.manualProgress?.stop()
                presented?.shutdown()
                val acquired = lease
                if (acquired != null) acquired.retire() else {
                    if (allocatedHandle != 0L && !unleasedWindowDestroyed) {
                        mainThread.backend.awaitTargetRetirement(allocatedHandle)
                        mainThread.backend.destroyWindow(allocatedHandle)
                        unleasedWindowDestroyed = true
                    }
                    runtime?.retire()
                }
            }
        }
        throw failure
    }
}

suspend fun <T> withWgpuWindow(
    windowOptions: WgpuWindowOptions = WgpuWindowOptions(),
    sessionOptions: WgpuSessionOptions = WgpuSessionOptions(),
    presentationOptions: WgpuPresentationOptions = WgpuPresentationOptions(),
    extension: Wgpu4kWebGpuToolkitExtension = Wgpu4kWebGpuToolkitExtension(),
    block: suspend CoroutineScope.(Session, WgpuWindow, WgpuPresentation) -> T,
): T = WgpuMainThreadLoop.run { main ->
    val window = openWgpuWindow(windowOptions, sessionOptions, presentationOptions, main, extension)
    withToolkitShutdown(
        stopProgress = { window.session.manualProgress?.stop() },
        shutdown = { window.shutdown() },
    ) {
        window.session.run {
            withContext(checkNotNull(window.session.executionOwner) { "the session pins no execution owner" }) {
                coroutineScope { block(window.session, window, window.presentation) }
            }
        }
    }
}

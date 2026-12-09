package org.graphiks.wgpu.toolkit.examples

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.graphiks.wgpu.toolkit.WgpuSessionOptions
import org.graphiks.wgpu.toolkit.glfw.*
import kotlin.time.Duration.Companion.seconds

/** Invoke on process main; the GLFW loop remains there while encoding uses the GPU owner. */
fun launchTriangleExample(frameLimit: Int = 0) = runBlocking { withWgpuWindow(
    windowOptions = WgpuWindowOptions(title = "Wgpu4k toolkit triangle"),
    sessionOptions = WgpuSessionOptions(startupTimeout = 60.seconds),
) { gpu, window, presentation ->
    var closeRequested = false
    val closeWatcher = launch { window.events.first { it == WgpuWindowEvent.CloseRequested }; closeRequested = true }
    try { renderTriangleFrames(gpu, presentation, frameLimit, { !closeRequested }) }
    finally { closeWatcher.cancelAndJoin() }
}
}

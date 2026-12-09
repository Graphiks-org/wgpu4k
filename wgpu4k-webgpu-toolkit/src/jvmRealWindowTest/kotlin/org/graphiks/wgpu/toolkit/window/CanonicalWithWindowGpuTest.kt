package org.graphiks.wgpu.toolkit.window

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.graphiks.wgpu.WgpuBackend
import org.graphiks.wgpu.WgpuConfig
import org.graphiks.wgpu.toolkit.Wgpu4kWebGpuToolkitExtension
import org.junit.Assume.assumeTrue
import org.graphiks.webgpu.toolkit.surface.withWindow
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * The canonical desktop path, end to end: `withWindow` on a served [GlfwWindowHost] opens a
 * live window, presents to it, and closes it on exit. This is the regression test for the
 * upstream break of 2026-11-21, where a window opened through the host was shut down by the
 * loop before the caller ever saw it ("GLFW main loop is stopped").
 *
 * Gates on [WGPU_REAL_WINDOW_TESTS] rather than [WGPU_DESKTOP_TESTS]: a JVM must hold at most
 * one real-window GPU session, and CI's gated suites give that slot to
 * `WgpuWindowTest.liveWindowRendersAndCloses`. Run locally with
 * `WGPU_DESKTOP_TESTS=1 WGPU_REAL_WINDOW_TESTS=1` in a dedicated Gradle invocation.
 */
class CanonicalWithWindowGpuTest {
    @Test fun canonicalWithWindowPresentsOnAServedHost() {
        assumeTrue(System.getenv("WGPU_REAL_WINDOW_TESTS") == "1")
        val backend = WgpuBackend.valueOf(System.getenv("WGPU_TEST_BACKEND") ?: "Metal")
        val extension = Wgpu4kWebGpuToolkitExtension(WgpuConfig(backend))
        val host = GlfwWindowHost()
        runBlocking {
            val driver = launch(Dispatchers.Default) {
                try {
                    // Serving must be live before open: a loop without a serve shuts the window down.
                    withTimeout(5_000) { while (!host.isServing) delay(10) }
                    withWindow(extension, host, org.graphiks.webgpu.toolkit.surface.WindowConfig(logicalWidth = 64, logicalHeight = 64)) { session, window, surface ->
                        // The window reports zero until the platform lays it out; wait for the first layout.
                        withTimeout(5_000) {
                            window.state.first { it.extent.width > 0u && it.extent.height > 0u }
                        }
                        assertTrue(window.state.value.extent.width > 0u, "the laid-out window must report a live extent")
                        val frame = surface.acquireFrame()
                        frame.present()
                        surface.releaseFrame(frame)
                    }
                } finally {
                    host.close()
                }
            }
            withTimeout(60_000) { host.serve() }
            driver.join()
        }
    }
}

package org.graphiks.wgpu.toolkit.window

import kotlinx.coroutines.runBlocking
import org.graphiks.wgpu.WgpuBackend
import org.graphiks.wgpu.WgpuConfig
import org.graphiks.wgpu.toolkit.Wgpu4kWebGpuToolkitExtension
import org.graphiks.wgpu.toolkit.glfw.withWgpuWindow
import org.junit.Assume.assumeTrue
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * The scoped entries hand their block to the caller already admitted on the session's GPU
 * owner: native calls made directly inside the block must not leave the wgpu4k context
 * thread. Lives in its own class and gates on [WGPU_REAL_WINDOW_TESTS] rather than
 * [WGPU_DESKTOP_TESTS]: a JVM must hold at most one real-window GPU session, and CI's
 * gated suites already give that slot to `WgpuWindowTest.liveWindowRendersAndCloses`.
 * Run locally with `WGPU_DESKTOP_TESTS=1 WGPU_REAL_WINDOW_TESTS=1` in a dedicated
 * Gradle invocation.
 */
class ScopedBlockOwnerGpuTest {
    @Test fun scopedBlockRunsAdmittedOnTheOwner() {
        assumeTrue(System.getenv("WGPU_REAL_WINDOW_TESTS") == "1")
        val extension = Wgpu4kWebGpuToolkitExtension(WgpuConfig(WgpuBackend.Metal))
        runBlocking {
            withWgpuWindow(
                org.graphiks.wgpu.toolkit.glfw.WgpuWindowOptions(width = 64, height = 64),
                extension = extension,
            ) { session, _, _ ->
                assertTrue(
                    Thread.currentThread().name.startsWith("wgpu4k-toolkit"),
                    "the scoped block must run on the session's GPU owner, not ${Thread.currentThread().name}",
                )
            }
        }
    }
}

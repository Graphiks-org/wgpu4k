package org.graphiks.wgpu.demo

import kotlin.time.Duration.Companion.seconds

import kotlin.test.*
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import org.graphiks.wgpu.WgpuConfig
import org.graphiks.wgpu.WgpuBackend
import org.graphiks.wgpu.toolkit.*
import org.graphiks.wgpu.toolkit.surface.*

class WaylandSurfaceTest {
    @Test fun rejectsNullDisplayOrSurfaceBeforeCallingNativeCode() {
        val owner = WgpuPlatformOwners.awt()
        val states = MutableStateFlow(WgpuTargetState(1, org.graphiks.wgpu.toolkit.surface.PixelExtent(16, 16), true))
        assertFailsWith<IllegalArgumentException> { WgpuSurfaceTargets.wayland(0L, 1L, owner, states, CountingTargetRetention()) }
        assertFailsWith<IllegalArgumentException> { WgpuSurfaceTargets.wayland(1L, 0L, owner, states, CountingTargetRetention()) }
    }

    @Test fun negotiatesPresentsAndResizesARealNativeSurface(): Unit = runBlocking {
        if (!waylandTestsEnabled()) return@runBlocking
        assertTrue(System.getenv("DISPLAY").isNullOrBlank(), "Wayland validation must not use DISPLAY")
        WaylandSurfaceHost.open(ParticleControls()) {}.use { host ->
            val initial = awaitWaylandSize(host)
            val lease = DesktopSurfaceLease(1, host)
            lease.pixelExtent()
            try {
                withWgpuSurface(lease.target, WgpuSessionOptions(config = WgpuConfig(WgpuBackend.Vulkan), startupTimeout = 60.seconds)) { gpu, presentation ->
                    repeat(3) { assertTrue(presentDemoTestFrame(gpu, presentation)) }
                    val device = gpu.device
                    val resize = ProcessBuilder("swaymsg", "[app_id=\"org.graphiks.wgpu.demo\" pid=${ProcessHandle.current().pid()}] resize set width 900 px height 600 px").start()
                    assertTrue(resize.waitFor(5, TimeUnit.SECONDS))
                    assertEquals(0, resize.exitValue())
                    val changed = awaitWaylandSize(host) { it.first > 0 && it.second > 0 && it != initial }
                    lease.pixelExtent()
                    assertTrue(presentDemoTestFrame(gpu, presentation))
                    assertEquals(changed.first, presentation.configuration.value?.extent?.width)
                    assertEquals(changed.second, presentation.configuration.value?.extent?.height)
                    assertSame(device, gpu.device)
                }
            } finally { withContext(NonCancellable) { lease.awaitRetirement() } }
        }
    }
}

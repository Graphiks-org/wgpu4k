package org.graphiks.wgpu.demo

import androidx.compose.ui.awt.ComposeWindow
import javax.swing.SwingUtilities
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

/** Regression test for the mobile wedge: a same-generation re-attach (the view bridge
 *  restarted by a recomposition) must swap the lease object without retiring the open
 *  presentation, so the render loop keeps presenting instead of spinning on a null
 *  configuration forever. */
class SameGenerationReattachTest {
    @Test fun sameGenerationReattachKeepsTheOpenPresentation() = runBlocking {
        if (!System.getProperty("os.name").lowercase().contains("mac")) return@runBlocking
        lateinit var window: ComposeWindow
        val controller = DemoSessionController(this)
        try {
            SwingUtilities.invokeAndWait {
                window = ComposeWindow()
                window.setSize(420, 320)
                window.setContent { }
                window.isVisible = true
            }
            val host = awaitMetalLayerHost(window)
            val first = DesktopSurfaceLease(1, host)
            controller.attach(first)
            await { controller.evidence.snapshot().frameCount > 0 }
            val before = controller.evidence.snapshot()
            // A fresh lease object over the same live native target and generation, the way
            // ToolkitViewLease re-attaches when its collector is restarted on mobile.
            val replacement = object : DemoSurfaceLease by first {}
            controller.attach(replacement)
            await { controller.surface.value === replacement }
            await { controller.evidence.snapshot().frameCount > before.frameCount + 5 }
            val after = controller.evidence.snapshot()
            assertEquals(1L, after.deviceCreations, "the device must survive the lease swap")
            assertEquals(1L, after.surfaceCreations, "the presentation must survive the lease swap")
            assertNull(after.firstError)
            assertSame(replacement, controller.surface.value)
        } finally {
            controller.close()
            SwingUtilities.invokeAndWait { window.dispose() }
        }
    }

    private suspend fun await(predicate: () -> Boolean) = withTimeout(10_000) {
        while (!predicate()) delay(10)
    }
}

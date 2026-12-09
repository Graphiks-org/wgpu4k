package org.graphiks.wgpu.toolkit.glfw

import org.graphiks.webgpu.toolkit.Session
import org.graphiks.wgpu.toolkit.surface.WgpuPresentation
import org.graphiks.wgpu.toolkit.surface.WgpuSurfaceTarget
import kotlin.test.*

class WindowControlTest {
    private fun exercise(partial: Boolean, operation: suspend (WgpuWindow) -> Unit) {
        val backend = RecordingBackend()
        WgpuMainThreadLoop.run(backend) { main ->
            val window = main.owner.onOwner {
                val runtime = main.runtime.acquire(WgpuGlfwRuntimeOwnership.Owned)
                val native = NativeWindowLease(backend, backend.createWindow(WgpuWindowOptions()), runtime)
                WgpuWindow(main, native, object : WindowSession {
                    override val session: Session get() = error("control tests do not access a GPU")
                    override val presentation: WgpuPresentation get() = error("control tests do not access a surface")
                    override val surfaceTarget: WgpuSurfaceTarget get() = error("control tests do not access a surface")
                    override suspend fun shutdown() {}
                }).also(main::register)
            }
            try {
                if (partial) {
                    backend.beforeTermination = { throw IllegalStateException("runtime still retiring") }
                    assertFailsWith<IllegalStateException> { window.shutdown() }
                } else window.shutdown()
                assertEquals(1, backend.destroys)
                assertFailsWith<IllegalStateException> { operation(window) }
                assertEquals(0, backend.closeRequests)
                assertEquals(0, backend.resizeRequests)
            } finally {
                backend.beforeTermination = {}
                window.shutdown()
            }
        }
        assertEquals(1, backend.destroys)
    }

    @Test fun closeRequestRejectsFullyRetiredWindow() = exercise(false) { it.requestClose() }
    @Test fun closeRequestRejectsDestroyedWindowBeforeRuntimeRetires() = exercise(true) { it.requestClose() }
    @Test fun resizeRejectsDestroyedWindowBeforeRuntimeRetires() = exercise(true) { it.resize(40, 40) }
}

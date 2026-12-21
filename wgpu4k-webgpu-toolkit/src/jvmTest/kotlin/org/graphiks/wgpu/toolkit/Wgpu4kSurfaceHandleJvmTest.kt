package org.graphiks.wgpu.toolkit

import kotlinx.coroutines.test.runTest
import org.graphiks.wgpu.toolkit.internal.Wgpu4kSurfaceHandle
import org.graphiks.wgpu.toolkit.target.Wgpu4kSurfaceTarget
import org.graphiks.wgpu.toolkit.target.PlatformSurfaceType
import org.graphiks.webgpu.GPUDevice
import org.graphiks.webgpu.GPUTextureFormat
import org.graphiks.webgpu.toolkit.AlphaMode
import org.graphiks.webgpu.toolkit.Extent2D
import org.graphiks.webgpu.toolkit.PresentationConfiguration
import org.graphiks.webgpu.toolkit.PresentMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * JVM-side tests for the surface handle's configuration, which need a device stand-in and so
 * cannot live in commonTest.
 */
class Wgpu4kSurfaceHandleJvmTest {

    private fun createSurfaceTarget(): Wgpu4kSurfaceTarget = Wgpu4kSurfaceTarget(
        wgpuTarget = null,
        platformType = PlatformSurfaceType.MetalLayer,
        initialExtent = Extent2D(width = 800u, height = 600u),
    )

    @Test
    fun `configure accepts a negotiated present mode`() = runTest {
        val target = createSurfaceTarget()
        val handle = Wgpu4kSurfaceHandle(target)

        handle.configure(
            PresentationConfiguration(
                device = createMockDevice(),
                format = GPUTextureFormat.BGRA8Unorm,
                alphaMode = AlphaMode.Opaque,
                presentMode = PresentMode.Mailbox,
            ),
        )

        handle.close()
        target.close()
    }

    @Test
    fun `configure rejects a format the surface cannot present`() = runTest {
        val target = createSurfaceTarget()
        val handle = Wgpu4kSurfaceHandle(target)

        try {
            handle.configure(
                PresentationConfiguration(
                    device = createMockDevice(),
                    format = GPUTextureFormat.Depth32Float,
                ),
            )
            assertTrue(false, "Expected IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("Depth32Float"), e.message!!)
        }

        handle.close()
        target.close()
    }

    @Test
    fun `configure refuses a post-multiplied Metal surface the engine would refuse`() = runTest {
        val target = createSurfaceTarget()
        val handle = Wgpu4kSurfaceHandle(target)

        // wgpu-hal offers a Metal layer `Opaque` and `PreMultiplied` only (wgpu 31): the
        // handle refuses post-multiplied up front, rather than letting the first frame
        // acquisition fail once the engine's own negotiation rejects it.
        val failure = assertFailsWith<IllegalArgumentException> {
            handle.configure(
                PresentationConfiguration(
                    device = createMockDevice(),
                    format = GPUTextureFormat.BGRA8Unorm,
                    alphaMode = AlphaMode.PostMultiplied,
                    presentMode = PresentMode.Immediate,
                ),
            )
        }
        assertTrue(failure.message!!.contains("PostMultiplied"), failure.message!!)

        handle.close()
        target.close()
    }

    @Test
    fun `the advertised present modes cover every wgpu4k present mode`() {
        val handle = Wgpu4kSurfaceHandle(createSurfaceTarget())

        val advertised = handle.capabilities.presentModes
        assertEquals(
            listOf(PresentMode.Fifo, PresentMode.FifoRelaxed, PresentMode.Mailbox, PresentMode.Immediate),
            advertised,
        )

        handle.close()
    }

    private fun createMockDevice(): GPUDevice =
        java.lang.reflect.Proxy.newProxyInstance(
            GPUDevice::class.java.classLoader,
            arrayOf(GPUDevice::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "getLabel" -> ""
                "hashCode" -> System.identityHashCode(method)
                "equals" -> false
                "toString" -> "mock-device"
                else -> null
            }
        } as GPUDevice
}

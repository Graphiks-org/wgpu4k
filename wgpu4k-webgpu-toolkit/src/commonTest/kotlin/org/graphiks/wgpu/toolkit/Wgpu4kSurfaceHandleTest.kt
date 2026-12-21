package org.graphiks.wgpu.toolkit

import kotlinx.coroutines.test.runTest
import org.graphiks.wgpu.WgpuSurfaceReference
import org.graphiks.wgpu.toolkit.internal.Wgpu4kSurfaceHandle
import org.graphiks.wgpu.toolkit.target.Wgpu4kSurfaceTarget
import org.graphiks.wgpu.toolkit.target.PlatformSurfaceType
import org.graphiks.webgpu.GPUTextureFormat
import org.graphiks.webgpu.toolkit.AcquiredFrame
import org.graphiks.webgpu.toolkit.AlphaMode
import org.graphiks.webgpu.toolkit.Extent2D
import org.graphiks.webgpu.toolkit.PresentationConfiguration
import org.graphiks.webgpu.toolkit.PresentMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class Wgpu4kSurfaceHandleTest {

    private fun createSurfaceTarget(): Wgpu4kSurfaceTarget {
        val extent = Extent2D(width = 800u, height = 600u)
        
        return Wgpu4kSurfaceTarget(
            wgpuTarget = null,
            platformType = PlatformSurfaceType.MetalLayer,
            initialExtent = extent
        )
    }

    @Test
    fun capabilitiesReturnsSupportedFormatsAndAlphaModes() = runTest {
        val target = createSurfaceTarget()
        val handle = Wgpu4kSurfaceHandle(target)
        
        val capabilities = handle.capabilities
        assertNotNull(capabilities)
        
        // Check preferred format
        assertEquals(GPUTextureFormat.BGRA8Unorm, capabilities.preferredFormat)
        
        // Check formats list
        assertTrue(GPUTextureFormat.BGRA8Unorm in capabilities.formats)
        assertTrue(GPUTextureFormat.RGBA8Unorm in capabilities.formats)
        assertTrue(GPUTextureFormat.RGBA16Float in capabilities.formats)
        
        // Check alpha modes
        assertTrue(AlphaMode.Opaque in capabilities.alphaModes)
        assertTrue(AlphaMode.Premultiplied in capabilities.alphaModes)
        
        handle.close()
        target.close()
    }

    @Test
    fun acquireFrameWithoutConfigureThrows() = runTest {
        val target = createSurfaceTarget()
        val handle = Wgpu4kSurfaceHandle(target)
        
        try {
            handle.acquireFrame()
            assertTrue(false, "Expected IllegalStateException")
        } catch (e: IllegalStateException) {
            assertEquals("Surface must be configured before acquiring frames", e.message)
        }
        
        handle.close()
        target.close()
    }

    @Test
    fun presentWithoutAcquiredFrameThrows() = runTest {
        val target = createSurfaceTarget()
        val handle = Wgpu4kSurfaceHandle(target)
        
        val fakeFrame = AcquiredFrame(
            view = createMockTextureView(),
            extent = Extent2D(width = 100u, height = 100u)
        )
        
        try {
            handle.present(fakeFrame)
            assertTrue(false, "Expected IllegalStateException")
        } catch (e: IllegalStateException) {
            // Since the surface is not configured, it will throw "Surface must be configured before presenting"
            assertEquals("Surface must be configured before presenting", e.message)
        }
        
        handle.close()
        target.close()
    }

    @Test
    fun closeIsIdempotent() = runTest {
        val target = createSurfaceTarget()
        val handle = Wgpu4kSurfaceHandle(target)
        
        handle.close()
        handle.close() // Should not throw
        
        target.close()
    }

    private fun createMockTextureView(): org.graphiks.webgpu.GPUTextureView {
        return object : org.graphiks.webgpu.GPUTextureView {
            override var label: String = "mock-texture-view"
            override fun close() {
            }
        }
    }

    @Test
    fun capabilitiesAdvertiseEveryPresentModeWgpu4kCanConfigure() = runTest {
        val target = createSurfaceTarget()
        val handle = Wgpu4kSurfaceHandle(target)

        assertEquals(
            listOf(PresentMode.Fifo, PresentMode.FifoRelaxed, PresentMode.Mailbox, PresentMode.Immediate),
            handle.capabilities.presentModes,
        )
        handle.close()
        target.close()
    }

    @Test
    fun aMetalTargetNeverAdvertisesTheAlphaModeTheEngineRefuses() = runTest {
        // wgpu-hal offers a Metal layer `Opaque` and `PreMultiplied` (wgpu 31; 30 offered
        // `PostMultiplied` instead). The toolkit negotiates against this list before any
        // surface exists, so a mode the engine refuses must not be in it.
        val metal = Wgpu4kSurfaceHandle(createSurfaceTarget())
        assertEquals(listOf(AlphaMode.Opaque, AlphaMode.Premultiplied), metal.capabilities.alphaModes)
        metal.close()

        val other = Wgpu4kSurfaceTarget(null, PlatformSurfaceType.X11, Extent2D(800u, 600u))
        assertEquals(
            listOf(AlphaMode.Opaque, AlphaMode.Premultiplied, AlphaMode.PostMultiplied),
            Wgpu4kSurfaceHandle(other).use { it.capabilities.alphaModes },
        )
        other.close()
    }
}

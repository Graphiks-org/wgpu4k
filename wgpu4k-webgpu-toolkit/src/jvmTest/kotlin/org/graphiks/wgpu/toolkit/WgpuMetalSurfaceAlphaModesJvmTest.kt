package org.graphiks.wgpu.toolkit

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.graphiks.kffi.objc.ObjCRuntime
import org.graphiks.wgpu.WgpuAdapter
import org.graphiks.wgpu.WgpuConfig
import org.graphiks.wgpu.WgpuContext
import org.graphiks.wgpu.WgpuDevice
import org.graphiks.wgpu.toolkit.internal.Wgpu4kSurfaceHandle
import org.graphiks.wgpu.toolkit.internal.toWgpuAlphaMode
import org.graphiks.wgpu.toolkit.surface.internal.NativeSurfaceSource
import org.graphiks.wgpu.toolkit.surface.internal.WgpuNativeSurface
import org.graphiks.wgpu.toolkit.target.PlatformSurfaceType
import org.graphiks.wgpu.toolkit.target.Wgpu4kSurfaceTarget
import org.graphiks.webgpu.toolkit.Extent2D
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Ties the alpha modes a Metal surface handle advertises to the ones the engine offers a real
 * Metal layer. wgpu-hal offers Metal layers `Opaque` and `PreMultiplied` since wgpu 31 (30
 * offered `Opaque` and `PostMultiplied`), and the handle's list is what the toolkit negotiates
 * against: a mode the engine does not offer would only fail once the first frame is acquired.
 * macOS only at runtime.
 */
class WgpuMetalSurfaceAlphaModesJvmTest {

    @Test
    fun `a metal target advertises exactly the alpha modes the engine offers`() = runTest {
        if (!System.getProperty("os.name").lowercase().contains("mac")) return@runTest
        val layer = metalLayer()
        try {
            WgpuContext.create(WgpuConfig()).use { context ->
                val adapter = context.settled { context.requestAdapter() }.getOrThrow() as WgpuAdapter
                val device = context.settled { adapter.requestDevice() }.getOrThrow() as WgpuDevice
                val reference = NativeSurfaceSource.Metal(layer.address()).createSurface(context)
                try {
                    val offered = WgpuNativeSurface(reference, adapter, device).use { it.capabilities().alphaModes }
                    val advertised = Wgpu4kSurfaceHandle(
                        Wgpu4kSurfaceTarget(null, PlatformSurfaceType.MetalLayer, Extent2D(800u, 600u)),
                    ).use { it.capabilities.alphaModes.map { it.toWgpuAlphaMode() } }

                    assertEquals(advertised, offered)
                } finally {
                    reference.close()
                    device.close()
                    adapter.close()
                    context.drain()
                }
            }
        } finally {
            ObjCRuntime.msgSend(null, layer, ObjCRuntime.sel("release"))
        }
    }

    /** A retained `CAMetalLayer`, detached from any window: capabilities do not need a view. */
    private fun metalLayer(): MemorySegment {
        val allocated = ObjCRuntime.msgSend(
            ValueLayout.ADDRESS, ObjCRuntime.getClass("CAMetalLayer"), ObjCRuntime.sel("alloc"),
        ) as MemorySegment
        check(allocated != MemorySegment.NULL) { "CAMetalLayer alloc failed" }
        val layer = ObjCRuntime.msgSend(ValueLayout.ADDRESS, allocated, ObjCRuntime.sel("init")) as MemorySegment
        check(layer != MemorySegment.NULL) { "CAMetalLayer init failed" }
        return layer
    }

    /** Delivers the engine's callbacks until [request] settles, the way the toolkit's progression does. */
    private suspend fun <T> WgpuContext.settled(request: suspend () -> Result<T>): Result<T> = coroutineScope {
        val pending = async { request() }
        while (!pending.isCompleted) {
            processEvents()
            delay(1)
        }
        pending.await()
    }

    /** Settles what the closed children left behind, so the context accepts its own close. */
    private suspend fun WgpuContext.drain() {
        var iterations = 0
        while (hasPendingOperations() && iterations++ < 1_000) {
            processEvents()
            delay(1)
        }
    }
}

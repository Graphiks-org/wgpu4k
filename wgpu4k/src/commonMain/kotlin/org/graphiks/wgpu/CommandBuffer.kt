package org.graphiks.wgpu

import org.graphiks.wgpu.internal.DeviceSession
import org.graphiks.wgpu.internal.OwnedReference
import org.graphiks.wgpu.native.WGPUCommandBuffer
import org.graphiks.wgpu.native.wgpuCommandBufferRelease
import org.graphiks.webgpu.GPUCommandBuffer

/**
 * A raw [GPUCommandBuffer] produced by [WgpuCommandEncoder.finish]. Refcount-only:
 * [close] releases the reference immediately.
 */
class WgpuCommandBuffer internal constructor(
    internal val session: DeviceSession,
    handle: WGPUCommandBuffer,
    label: String,
) : GPUCommandBuffer {

    override var label: String = label

    private val reference = OwnedReference(handle, release = { wgpuCommandBufferRelease(it) })
    internal val handle: WGPUCommandBuffer
        get() { session.requireOpen(); return reference.handle }

    override fun close() {
        reference.close()
    }
}

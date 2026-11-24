package org.graphiks.wgpu

import org.graphiks.wgpu.internal.DeviceSession
import org.graphiks.wgpu.internal.OwnedReference
import org.graphiks.wgpu.internal.transferOwnership
import org.graphiks.wgpu.mapper.allocatePipelineLayoutDescriptor
import org.graphiks.wgpu.native.WGPUPipelineLayout
import org.graphiks.wgpu.native.wgpuDeviceCreatePipelineLayout
import org.graphiks.wgpu.native.wgpuPipelineLayoutRelease
import org.graphiks.kffi.memoryScope
import org.graphiks.webgpu.GPUPipelineLayout
import org.graphiks.webgpu.GPUPipelineLayoutDescriptor

/**
 * A raw [GPUPipelineLayout] backed by a Wgpu `WGPUPipelineLayout`. Refcount-only:
 * [close] releases the reference immediately.
 */
class WgpuPipelineLayout internal constructor(
    internal val session: DeviceSession,
    handle: WGPUPipelineLayout,
    label: String,
) : GPUPipelineLayout {

    override var label: String = label

    private val reference = OwnedReference(handle, release = { wgpuPipelineLayoutRelease(it) })
    internal val handle: WGPUPipelineLayout
        get() { session.requireOpen(); return reference.handle }

    override fun close() {
        reference.close()
    }
}

/** Creates a caller-owned [WgpuPipelineLayout] on [this] session. */
internal fun DeviceSession.createPipelineLayout(descriptor: GPUPipelineLayoutDescriptor): WgpuPipelineLayout =
    run {
        memoryScope { allocator ->
            val native = allocator.allocatePipelineLayoutDescriptor(descriptor)
            val handle = wgpuDeviceCreatePipelineLayout(this.handle, native)
                ?: throw IllegalStateException("wgpuDeviceCreatePipelineLayout returned no layout")
            transferOwnership(handle, release = { wgpuPipelineLayoutRelease(it) }) { WgpuPipelineLayout(this, it, descriptor.label) }
        }
    }

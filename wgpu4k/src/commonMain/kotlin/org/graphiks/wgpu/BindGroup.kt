package org.graphiks.wgpu

import org.graphiks.wgpu.internal.DeviceSession
import org.graphiks.wgpu.internal.OwnedReference
import org.graphiks.wgpu.internal.transferOwnership
import org.graphiks.wgpu.mapper.allocateBindGroupDescriptor
import org.graphiks.wgpu.native.WGPUBindGroup
import org.graphiks.wgpu.native.wgpuBindGroupRelease
import org.graphiks.wgpu.native.wgpuDeviceCreateBindGroup
import org.graphiks.kffi.memoryScope
import org.graphiks.webgpu.GPUBindGroup
import org.graphiks.webgpu.GPUBindGroupDescriptor

/**
 * A raw [GPUBindGroup] backed by a Wgpu `WGPUBindGroup`. Refcount-only: [close]
 * releases the reference immediately.
 */
class WgpuBindGroup internal constructor(
    internal val session: DeviceSession,
    handle: WGPUBindGroup,
    label: String,
) : GPUBindGroup {

    override var label: String = label

    private val reference = OwnedReference(handle, release = { wgpuBindGroupRelease(it) })
    internal val handle: WGPUBindGroup
        get() { session.requireOpen(); return reference.handle }

    override fun close() {
        reference.close()
    }
}

/**
 * Creates a [WgpuBindGroup] on [this] session. Wgpu validates that binding
 * resources belong to the same device.
 */
internal fun DeviceSession.createBindGroup(descriptor: GPUBindGroupDescriptor): WgpuBindGroup =
    run {
        memoryScope { allocator ->
            val native = allocator.allocateBindGroupDescriptor(descriptor)
            val handle = wgpuDeviceCreateBindGroup(this.handle, native)
                ?: throw IllegalStateException("wgpuDeviceCreateBindGroup returned no bind group")
            transferOwnership(handle, release = { wgpuBindGroupRelease(it) }) { WgpuBindGroup(this, it, descriptor.label) }
        }
    }

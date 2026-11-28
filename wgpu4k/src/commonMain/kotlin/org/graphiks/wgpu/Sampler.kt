package org.graphiks.wgpu

import org.graphiks.wgpu.internal.DeviceSession
import org.graphiks.wgpu.internal.OwnedReference
import org.graphiks.wgpu.internal.transferOwnership
import org.graphiks.wgpu.mapper.allocateSamplerDescriptor
import org.graphiks.wgpu.native.WGPUSampler
import org.graphiks.wgpu.native.wgpuDeviceCreateSampler
import org.graphiks.wgpu.native.wgpuSamplerRelease
import org.graphiks.kffi.memoryScope
import org.graphiks.webgpu.GPUSampler
import org.graphiks.webgpu.GPUSamplerDescriptor

/**
 * A raw [GPUSampler] backed by a Wgpu `WGPUSampler`. Refcount-only: [close]
 * releases the reference immediately.
 */
class WgpuSampler internal constructor(
    internal val session: DeviceSession,
    handle: WGPUSampler,
    label: String,
) : GPUSampler {

    override var label: String = label

    private val reference = OwnedReference(handle, release = { wgpuSamplerRelease(it) })
    internal val handle: WGPUSampler
        get() { session.requireOpen(); return reference.handle }

    override fun close() {
        reference.close()
    }
}

/** Creates a caller-owned [WgpuSampler] on [this] session. */
internal fun DeviceSession.createSampler(descriptor: GPUSamplerDescriptor): WgpuSampler =
    run {
        memoryScope { allocator ->
            val native = allocator.allocateSamplerDescriptor(descriptor)
            val handle = wgpuDeviceCreateSampler(this.handle, native)
                ?: throw IllegalStateException("wgpuDeviceCreateSampler returned no sampler")
            transferOwnership(handle, release = { wgpuSamplerRelease(it) }) { WgpuSampler(this, it, descriptor.label) }
        }
    }

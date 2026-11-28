package org.graphiks.wgpu

import org.graphiks.wgpu.internal.DeviceSession
import org.graphiks.wgpu.internal.OwnedReference
import org.graphiks.wgpu.internal.transferOwnership
import org.graphiks.wgpu.mapper.allocateBindGroupLayoutDescriptor
import org.graphiks.wgpu.native.WGPUBindGroupLayout
import org.graphiks.wgpu.native.wgpuBindGroupLayoutRelease
import org.graphiks.wgpu.native.wgpuDeviceCreateBindGroupLayout
import org.graphiks.kffi.memoryScope
import org.graphiks.webgpu.GPUBindGroupLayout
import org.graphiks.webgpu.GPUBindGroupLayoutDescriptor

/**
 * A raw [GPUBindGroupLayout] backed by a Wgpu `WGPUBindGroupLayout`. Refcount-only:
 * Wgpu has no separate destroy for bind group layouts, so [close] releases the
 * reference immediately.
 */
class WgpuBindGroupLayout internal constructor(
    internal val session: DeviceSession,
    handle: WGPUBindGroupLayout,
    label: String,
) : GPUBindGroupLayout {

    override var label: String = label

    private val reference = OwnedReference(handle, release = { wgpuBindGroupLayoutRelease(it) })
    internal val handle: WGPUBindGroupLayout
        get() { session.requireOpen(); return reference.handle }

    override fun close() {
        reference.close()
    }
}

/** Creates a caller-owned [WgpuBindGroupLayout] on [this] session. */
internal fun DeviceSession.createBindGroupLayout(descriptor: GPUBindGroupLayoutDescriptor): WgpuBindGroupLayout =
    run {
        memoryScope { allocator ->
            val native = allocator.allocateBindGroupLayoutDescriptor(descriptor)
            val handle = wgpuDeviceCreateBindGroupLayout(this.handle, native)
                ?: throw IllegalStateException("wgpuDeviceCreateBindGroupLayout returned no layout")
            transferOwnership(handle, release = { wgpuBindGroupLayoutRelease(it) }) { WgpuBindGroupLayout(this, it, descriptor.label) }
        }
    }

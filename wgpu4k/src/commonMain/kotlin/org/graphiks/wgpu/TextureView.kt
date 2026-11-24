package org.graphiks.wgpu

import org.graphiks.wgpu.internal.DeviceSession
import org.graphiks.wgpu.internal.OwnedReference
import org.graphiks.wgpu.native.WGPUTextureView
import org.graphiks.wgpu.native.wgpuTextureViewRelease
import org.graphiks.webgpu.GPUTextureView

/**
 * A raw [GPUTextureView] backed by a Wgpu `WGPUTextureView`. Refcount-only:
 * [close] releases the reference immediately.
 */
class WgpuTextureView internal constructor(
    internal val session: DeviceSession,
    handle: WGPUTextureView,
    label: String,
) : GPUTextureView {

    override var label: String = label

    private val reference = OwnedReference(handle, release = { wgpuTextureViewRelease(it) })
    internal val handle: WGPUTextureView
        get() { session.requireOpen(); return reference.handle }

    override fun close() {
        reference.close()
    }
}

package org.graphiks.wgpu

import org.graphiks.wgpu.internal.DeviceSession
import org.graphiks.wgpu.internal.OwnedReference
import org.graphiks.wgpu.native.WGPURenderBundle
import org.graphiks.wgpu.native.wgpuRenderBundleRelease
import org.graphiks.webgpu.GPURenderBundle

/**
 * A raw [GPURenderBundle] produced by [WgpuRenderBundleEncoder.finish]. There is
 * no close in the WebGPU interface; callers close this concrete wrapper to
 * release its reference. Device teardown is not a resource cleanup mechanism.
 */
class WgpuRenderBundle internal constructor(
    internal val session: DeviceSession,
    handle: WGPURenderBundle,
    label: String,
) : GPURenderBundle, AutoCloseable {

    override var label: String = label

    private val reference = OwnedReference(handle, release = { wgpuRenderBundleRelease(it) })
    internal val handle: WGPURenderBundle
        get() { session.requireOpen(); return reference.handle }

    override fun close() = reference.close()
}

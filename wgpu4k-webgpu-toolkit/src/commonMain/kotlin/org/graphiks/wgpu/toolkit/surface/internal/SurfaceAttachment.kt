package org.graphiks.wgpu.toolkit.surface.internal

import org.graphiks.wgpu.*
import org.graphiks.wgpu.toolkit.Wgpu4kWebGpuToolkitExtension
import org.graphiks.wgpu.toolkit.surface.*
import org.graphiks.webgpu.toolkit.Session

internal fun interface SurfaceFactory {
    fun create(lease: WgpuTargetLease, context: WgpuContext): SurfaceAttachment

    companion object {
        val Native = SurfaceFactory { lease, context ->
            val reference = lease.createSurface(context)
            SurfaceAttachment(
                lease,
                reference,
                { extension, session -> WgpuNativeSurface(reference, extension.wgpuAdapter(session), extension.wgpuDevice(session)) },
                reference::close,
            )
        }
    }
}

/** The binding owns the surface before a device exists; the driver assumes it after bind. */
internal class SurfaceAttachment(
    val lease: WgpuTargetLease,
    val compatibleSurface: WgpuSurfaceReference?,
    private val bindNative: (Wgpu4kWebGpuToolkitExtension, Session) -> NativeSurface,
    private val releaseBinding: () -> Unit,
    native: NativeSurface? = null,
) {
    val generation: Long = lease.state.value.generation
    private var bound: NativeSurface? = native
    private var surfaceRetired = false
    private var leaseRetired = false

    val surface: NativeSurface get() = checkNotNull(bound) { "surface is not bound to a device" }
    fun bind(extension: Wgpu4kWebGpuToolkitExtension, session: Session) { if (bound == null) bound = bindNative(extension, session) }
    fun replaceNative(replacement: NativeSurface) {
        check(!surfaceRetired)
        surface.close()
        bound = replacement
    }
    suspend fun retire() {
        if (!surfaceRetired) {
            if (bound == null) releaseBinding() else surface.close()
            surfaceRetired = true
        }
        if (!leaseRetired) { lease.retire(); leaseRetired = true }
    }
}

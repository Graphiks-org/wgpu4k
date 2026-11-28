package org.graphiks.wgpu.demo

import org.graphiks.wgpu.WgpuBackend
import kotlinx.coroutines.flow.StateFlow
import org.graphiks.wgpu.toolkit.surface.WgpuTargetRetention
import org.graphiks.wgpu.toolkit.surface.WgpuTargetState
import org.graphiks.wgpu.toolkit.surface.WgpuSurfaceTarget

/** Owns an external UI target; toolkit presentation leases retire before this host closes. */
internal interface SurfaceHost : AutoCloseable {
    val backend: WgpuBackend
    fun pixelSize(): Pair<Int, Int>
    fun createTarget(states: StateFlow<WgpuTargetState>, retention: WgpuTargetRetention): WgpuSurfaceTarget
}

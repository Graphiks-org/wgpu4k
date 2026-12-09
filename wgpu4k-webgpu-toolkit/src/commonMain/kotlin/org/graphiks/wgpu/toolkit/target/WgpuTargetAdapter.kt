package org.graphiks.wgpu.toolkit.target

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.graphiks.wgpu.toolkit.surface.WgpuPresentationOptions
import org.graphiks.wgpu.toolkit.surface.WgpuSurfaceTarget
import org.graphiks.webgpu.toolkit.Extent2D
import org.graphiks.webgpu.toolkit.SurfaceTarget
import org.graphiks.webgpu.toolkit.TargetLease
import org.graphiks.webgpu.toolkit.TargetState

/**
 * Presents a wgpu4k [WgpuSurfaceTarget] through the toolkit's [SurfaceTarget] contract.
 *
 * Both contracts describe the same native surface — a generation, a physical extent and an
 * availability flag — so this adapter forwards the wgpu4k state and hands out
 * [Wgpu4kSurfaceTarget]s that retain the wgpu4k surface themselves. It is what lets
 * `ToolkitSurface.replaceTarget` accept a target someone already holds in wgpu4k terms.
 */
class WgpuTargetAdapter(
    val wgpuTarget: WgpuSurfaceTarget,
    private val platformType: PlatformSurfaceType = PlatformSurfaceType.MetalLayer,
    /** The wgpu4k policy the presentation opened over this target applies. */
    private val presentationOptions: WgpuPresentationOptions = WgpuPresentationOptions(),
) : SurfaceTarget {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _state = MutableStateFlow(wgpuTarget.state.value.toTargetState())

    override val state: StateFlow<TargetState> = _state.asStateFlow()

    init {
        scope.launch { wgpuTarget.state.collect { _state.value = it.toTargetState() } }
    }

    override suspend fun retain(): TargetLease {
        val snapshot = wgpuTarget.state.value
        return Wgpu4kSurfaceTarget(
            wgpuTarget = wgpuTarget,
            platformType = platformType,
            initialExtent = snapshot.extent.toExtent2D(),
            presentationOptions = presentationOptions,
        ).retain()
    }

    override suspend fun retire(lease: TargetLease) {
        // The lease fronts a wgpu4k surface and retires it; a stale lease is a no-op there.
        if (lease is Wgpu4kTargetLease) runCatching { lease.surfaceTarget.retire(lease) }
    }

    /** Stops forwarding the wgpu4k state; the target itself belongs to the caller. */
    fun close() = scope.cancel()
}

private fun org.graphiks.wgpu.toolkit.surface.WgpuTargetState.toTargetState(): TargetState =
    TargetState(generation, extent.toExtent2D(), available)

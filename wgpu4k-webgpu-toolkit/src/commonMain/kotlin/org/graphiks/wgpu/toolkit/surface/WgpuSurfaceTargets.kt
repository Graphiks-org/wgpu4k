package org.graphiks.wgpu.toolkit.surface

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import org.graphiks.wgpu.WgpuContext
import org.graphiks.wgpu.WgpuSurfaceReference
import org.graphiks.wgpu.toolkit.SharedRetirement
import org.graphiks.wgpu.toolkit.surface.internal.NativeSurfaceSource

internal enum class SurfacePlatform { Apple, Windows, Linux, Android }
internal expect val surfacePlatform: SurfacePlatform

/** Advanced native integration. All identifiers must remain valid until their retained leases retire. */
object WgpuSurfaceTargets {
    fun metalLayer(layerAddress: Long, owner: WgpuPlatformOwner, states: StateFlow<WgpuTargetState>, retention: WgpuTargetRetention): WgpuSurfaceTarget {
        require(layerAddress != 0L) { "Metal layer is null" }
        requirePlatform(SurfacePlatform.Apple)
        return retained(NativeSurfaceSource.Metal(layerAddress), owner, states, retention)
    }
    fun win32(hwnd: Long, hinstance: Long, owner: WgpuPlatformOwner, states: StateFlow<WgpuTargetState>, retention: WgpuTargetRetention): WgpuSurfaceTarget {
        require(hwnd != 0L && hinstance != 0L) { "Win32 window and instance must be nonzero" }
        requirePlatform(SurfacePlatform.Windows)
        return retained(NativeSurfaceSource.Win32(hwnd, hinstance), owner, states, retention)
    }
    fun x11(display: Long, window: ULong, owner: WgpuPlatformOwner, states: StateFlow<WgpuTargetState>, retention: WgpuTargetRetention): WgpuSurfaceTarget {
        require(display != 0L && window != 0uL) { "X11 display and window must be nonzero" }
        requirePlatform(SurfacePlatform.Linux)
        return retained(NativeSurfaceSource.X11(display, window), owner, states, retention)
    }
    fun wayland(display: Long, surface: Long, owner: WgpuPlatformOwner, states: StateFlow<WgpuTargetState>, retention: WgpuTargetRetention): WgpuSurfaceTarget {
        require(display != 0L && surface != 0L) { "Wayland display and surface must be nonzero" }
        requirePlatform(SurfacePlatform.Linux)
        return retained(NativeSurfaceSource.Wayland(display, surface), owner, states, retention)
    }
    private fun requirePlatform(required: SurfacePlatform) {
        if (surfacePlatform != required) throw UnsupportedOperationException("$required target is unavailable on $surfacePlatform")
    }

    internal fun retained(
        source: NativeSurfaceSource, owner: WgpuPlatformOwner, states: StateFlow<WgpuTargetState>, retention: WgpuTargetRetention,
    ): WgpuSurfaceTarget = object : WgpuSurfaceTarget {
        override val state = states

        override suspend fun retain(): WgpuTargetLease {
            var acquired = false
            var generation = 0L
            try {
                owner.onOwner {
                    val snapshot = states.value
                    check(snapshot.available) { "presentation target is unavailable" }
                    generation = snapshot.generation
                    retention.retain()
                    acquired = true
                    check(states.value.available && states.value.generation == generation) { "target changed during retention" }
                }
                return PlatformTargetLease(source, owner, states, retention, generation)
            } catch (failure: Throwable) {
                withContext(NonCancellable) {
                    if (acquired) try { owner.onOwner { retention.retire() } }
                    catch (cleanup: Throwable) { failure.addSuppressed(cleanup) }
                }
                throw failure
            }
        }
    }
}

private class PlatformTargetLease(
    private val source: NativeSurfaceSource,
    private val owner: WgpuPlatformOwner,
    override val state: StateFlow<WgpuTargetState>,
    private val retention: WgpuTargetRetention,
    private val generation: Long,
) : WgpuTargetLease {
    private val retired = kotlinx.atomicfu.atomic(false)
    private val retirement = SharedRetirement {
        owner.onOwner { retention.retire() }
        retired.value = true
    }
    override fun createSurface(context: WgpuContext): WgpuSurfaceReference {
        val current = state.value
        check(!retired.value && current.available && current.generation == generation) { "retained presentation target is unavailable" }
        return source.createSurface(context)
    }
    override suspend fun retire() = retirement.retireOnce()
}

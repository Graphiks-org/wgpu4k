package org.graphiks.wgpu.toolkit.surface.internal

import kotlinx.atomicfu.atomic
import kotlinx.atomicfu.AtomicLong
import kotlinx.coroutines.flow.StateFlow
import org.graphiks.wgpu.toolkit.surface.WgpuPlatformOwner
import org.graphiks.wgpu.toolkit.surface.WgpuSurfaceTarget
import org.graphiks.wgpu.toolkit.surface.WgpuSurfaceTargets
import org.graphiks.wgpu.toolkit.surface.WgpuTargetLease
import org.graphiks.wgpu.toolkit.surface.WgpuTargetRetention
import org.graphiks.wgpu.toolkit.surface.WgpuTargetState
import org.graphiks.wgpu.toolkit.surface.EmptyTargetRetention

/**
 * The retained native-handle target shared by the platform factories: each lease acquires
 * the handle on the platform owner, keeps it in a per-lease [AtomicLong] that the native
 * surface source reads lazily, and releases it on acknowledged retirement. A failure after
 * [TargetRetirement] registration rolls the acquisition back.
 */
internal fun retainedHandleTarget(
    source: (handle: () -> Long) -> NativeSurfaceSource,
    acquire: () -> Long,
    release: (handle: Long) -> Unit,
    owner: WgpuPlatformOwner,
    states: StateFlow<WgpuTargetState>,
    retention: WgpuTargetRetention = EmptyTargetRetention,
    retirement: TargetRetirement? = null,
): WgpuSurfaceTarget = object : WgpuSurfaceTarget {
    override val state = states
    override suspend fun retain(): WgpuTargetLease {
        val address = atomic(0L)
        var generation = 0L
        val handles = object : WgpuTargetRetention {
            override suspend fun retain() {
                generation = states.value.generation
                val handle = acquire()
                try {
                    retirement?.acquired(generation)
                    address.value = handle
                } catch (failure: Throwable) {
                    release(handle)
                    throw failure
                }
            }
            override suspend fun retire() {
                val handle = address.value
                if (handle != 0L) {
                    release(handle)
                    address.value = 0L
                    retirement?.retired(generation)
                }
            }
        }
        val target = WgpuSurfaceTargets.retained(source { address.value }, owner, states, ComposedTargetRetention(retention, handles))
        return HandleLease(target.retain(), address)
    }
}

/** The integrator's retention starts before the native handle; both roll back together. */
private class ComposedTargetRetention(
    private val external: WgpuTargetRetention,
    private val handles: WgpuTargetRetention,
) : WgpuTargetRetention {
    override suspend fun retain() {
        external.retain()
        try {
            handles.retain()
        } catch (failure: Throwable) {
            try { external.retire() } catch (cleanup: Throwable) { failure.addSuppressed(cleanup) }
            throw failure
        }
    }
    override suspend fun retire() {
        handles.retire()
        external.retire()
    }
}

/** A [WgpuTargetLease] plus test and integration access to the retained native handle. */
internal class HandleLease(
    private val delegate: WgpuTargetLease,
    private val address: AtomicLong,
) : WgpuTargetLease by delegate {
    /** The retained handle; zero once its lease has retired. */
    val retainedHandle: Long get() = address.value
}

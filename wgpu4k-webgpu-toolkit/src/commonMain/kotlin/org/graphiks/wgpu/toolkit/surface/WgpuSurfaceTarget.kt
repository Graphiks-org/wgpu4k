package org.graphiks.wgpu.toolkit.surface

import kotlinx.coroutines.flow.StateFlow
import org.graphiks.wgpu.WgpuContext
import org.graphiks.wgpu.WgpuSurfaceReference

data class PixelExtent(val width: Int, val height: Int) {
    init { require(width >= 0 && height >= 0) { "pixel dimensions must be nonnegative" } }
    val isPositive: Boolean get() = width > 0 && height > 0
    companion object {
        fun fromLogical(width: Double, height: Double, scale: Double): PixelExtent {
            require(width.isFinite() && height.isFinite() && width >= 0 && height >= 0)
            require(scale.isFinite() && scale > 0) { "display scale must be positive and finite" }
            val pixelsWide = width * scale
            val pixelsHigh = height * scale
            require(pixelsWide.isFinite() && pixelsHigh.isFinite() && pixelsWide <= Int.MAX_VALUE && pixelsHigh <= Int.MAX_VALUE)
            return PixelExtent(kotlin.math.round(pixelsWide).toInt(), kotlin.math.round(pixelsHigh).toInt())
        }
    }
}

/** Use a fresh generation whenever the native target identity changes. */
data class WgpuTargetState(val generation: Long, val extent: PixelExtent, val available: Boolean) {
    companion object {
        fun fresh(extent: PixelExtent, available: Boolean): WgpuTargetState =
            WgpuTargetState(org.graphiks.wgpu.toolkit.surface.internal.nextTargetGeneration(), extent, available)
    }
}

interface WgpuSurfaceTarget {
    val state: StateFlow<WgpuTargetState>
    /** Retention must survive cancellation at a platform dispatcher return boundary. */
    suspend fun retain(): WgpuTargetLease
}

interface WgpuTargetLease {
    val state: StateFlow<WgpuTargetState>
    fun createSurface(context: WgpuContext): WgpuSurfaceReference
    /** Acknowledged on the platform owner, after every associated surface reference has retired. */
    suspend fun retire()
}

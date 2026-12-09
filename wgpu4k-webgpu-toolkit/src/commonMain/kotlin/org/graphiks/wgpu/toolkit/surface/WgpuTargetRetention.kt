package org.graphiks.wgpu.toolkit.surface

/** Runs on the supplied platform owner. Each successful retain has one acknowledged retire. */
interface WgpuTargetRetention {
    suspend fun retain()
    suspend fun retire()
}

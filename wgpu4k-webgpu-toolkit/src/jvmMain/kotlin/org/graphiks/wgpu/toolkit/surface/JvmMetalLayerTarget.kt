package org.graphiks.wgpu.toolkit.surface

import java.lang.foreign.MemorySegment
import kotlinx.coroutines.flow.StateFlow
import org.graphiks.kffi.objc.ObjCRuntime

/** Retains a CAMetalLayer with Objective-C retain/release on its platform owner. */
fun WgpuSurfaceTargets.metalLayer(
    layer: MemorySegment, owner: WgpuPlatformOwner, states: StateFlow<WgpuTargetState>,
): WgpuSurfaceTarget = metalLayer(layer.address(), owner, states, object : WgpuTargetRetention {
    override suspend fun retain() { ObjCRuntime.msgSend(null, layer, ObjCRuntime.sel("retain")) }
    override suspend fun retire() { ObjCRuntime.msgSend(null, layer, ObjCRuntime.sel("release")) }
})

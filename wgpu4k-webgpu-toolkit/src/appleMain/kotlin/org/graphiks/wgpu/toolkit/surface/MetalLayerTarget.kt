@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)
package org.graphiks.wgpu.toolkit.surface

import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.interpretCPointer
import kotlinx.cinterop.objcPtr
import kotlinx.coroutines.flow.StateFlow
import org.graphiks.wgpu.toolkit.surface.internal.NativeSurfaceSource
import org.graphiks.wgpu.toolkit.surface.internal.TargetRetirement
import org.graphiks.wgpu.toolkit.surface.internal.retainedHandleTarget
import platform.CoreFoundation.CFRetain
import platform.CoreFoundation.CFRelease
import platform.QuartzCore.CAMetalLayer

/** Retains the caller's layer for each GPU surface attachment, on the supplied [owner] (Apple main thread by default). */
fun metalLayerTarget(
    layer: CAMetalLayer, states: StateFlow<WgpuTargetState>, owner: WgpuPlatformOwner = WgpuPlatformOwners.appleMain(),
    retention: WgpuTargetRetention = EmptyTargetRetention,
): WgpuSurfaceTarget = metalLayerTarget(layer, states, retention, null, owner)

internal fun metalLayerTarget(
    layer: CAMetalLayer, states: StateFlow<WgpuTargetState>,
    retention: WgpuTargetRetention = EmptyTargetRetention, retirement: TargetRetirement?, owner: WgpuPlatformOwner = WgpuPlatformOwners.appleMain(),
): WgpuSurfaceTarget = retainedHandleTarget(
    source = { NativeSurfaceSource.Metal(it) },
    acquire = {
        val pointer = checkNotNull(interpretCPointer<ByteVar>(layer.objcPtr()))
        checkNotNull(CFRetain(pointer))
        layer.objcPtr().toLong()
    },
    release = { handle ->
        check(handle == layer.objcPtr().toLong()) { "released handle does not match the retained layer" }
        CFRelease(checkNotNull(interpretCPointer<ByteVar>(layer.objcPtr())))
    },
    owner = owner,
    states = states,
    retention = retention,
    retirement = retirement,
)

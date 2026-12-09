package org.graphiks.wgpu.toolkit.surface

import java.lang.foreign.MemorySegment
import kotlinx.coroutines.flow.StateFlow

/** Surface extent comes from the caller's configure events and buffer scale. */
fun WgpuSurfaceTargets.wayland(
    display: MemorySegment, surface: MemorySegment, owner: WgpuPlatformOwner,
    states: StateFlow<WgpuTargetState>, retention: WgpuTargetRetention,
): WgpuSurfaceTarget = wayland(display.address(), surface.address(), owner, states, retention)

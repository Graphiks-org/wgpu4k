package org.graphiks.wgpu.toolkit.surface

internal actual val surfacePlatform: SurfacePlatform get() = SurfacePlatform.Apple

object WgpuPlatformOwners {
    fun appleMain(): WgpuPlatformOwner = appleMainOwner()
}

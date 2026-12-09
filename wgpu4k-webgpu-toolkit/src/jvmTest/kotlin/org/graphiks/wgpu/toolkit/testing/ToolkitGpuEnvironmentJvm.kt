package org.graphiks.wgpu.toolkit.testing

import org.graphiks.wgpu.WgpuBackend

internal actual fun toolkitGpuEnv(name: String): String? = System.getenv(name)
internal actual val toolkitGpuTarget: String get() = "jvm-${System.getProperty("os.name")}-${System.getProperty("os.arch")}"
internal actual val toolkitGpuBackend: WgpuBackend get() = when {
    "mac" in System.getProperty("os.name").lowercase() -> WgpuBackend.Metal
    "windows" in System.getProperty("os.name").lowercase() -> WgpuBackend.D3D12
    else -> WgpuBackend.Vulkan
}

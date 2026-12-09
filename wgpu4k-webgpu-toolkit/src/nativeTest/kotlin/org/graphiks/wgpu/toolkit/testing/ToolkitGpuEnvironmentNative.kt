@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlin.experimental.ExperimentalNativeApi::class)
package org.graphiks.wgpu.toolkit.testing

import kotlinx.cinterop.toKString
import kotlin.native.Platform
import kotlin.native.OsFamily
import org.graphiks.wgpu.WgpuBackend
import platform.posix.getenv

internal actual fun toolkitGpuEnv(name: String): String? = getenv(name)?.toKString()
internal actual val toolkitGpuTarget: String get() = "native-${Platform.osFamily}-${Platform.cpuArchitecture}"
internal actual val toolkitGpuBackend: WgpuBackend get() = when (Platform.osFamily) {
    OsFamily.LINUX -> WgpuBackend.Vulkan
    else -> WgpuBackend.Metal
}

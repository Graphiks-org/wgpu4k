@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)
package org.graphiks.wgpu.toolkit.glfw.internal

import cnames.structs.GLFWwindow
import kotlinx.cinterop.*
import kotlinx.coroutines.flow.MutableStateFlow
import org.graphiks.wgpu.toolkit.glfw.WgpuMainThreadLoop
import org.graphiks.wgpu.toolkit.glfw.c.*
import org.graphiks.wgpu.toolkit.surface.*
import platform.posix.getpid
import platform.posix.syscall

internal actual fun requireGlfwMainThread() {
    // Linux x64 SYS_gettid. Calling syscall also works on the compiler's older glibc sysroot.
    check(syscall(186) == getpid().toLong()) { "GLFW requires the process main thread" }
}

internal actual fun nativeSurfaceTarget(
    window: CPointer<GLFWwindow>, platform: GlfwPlatform, main: WgpuMainThreadLoop,
    states: MutableStateFlow<WgpuTargetState>, retention: WgpuTargetRetention,
): WgpuSurfaceTarget = when (platform) {
    GlfwPlatform.Wayland -> WgpuSurfaceTargets.wayland(
        checkNotNull(wgpu4k_glfw_wayland_display()).rawValue.toLong(),
        checkNotNull(wgpu4k_glfw_wayland_window(window)).rawValue.toLong(), main.owner, states, retention,
    )
    GlfwPlatform.X11 -> WgpuSurfaceTargets.x11(
        checkNotNull(wgpu4k_glfw_x11_display()).rawValue.toLong(),
        wgpu4k_glfw_x11_window(window), main.owner, states, retention,
    )
    else -> throw UnsupportedOperationException("Linux requires an active GLFW X11 or Wayland platform")
}

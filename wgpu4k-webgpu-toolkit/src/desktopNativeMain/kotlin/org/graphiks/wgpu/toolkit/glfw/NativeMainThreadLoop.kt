@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)
package org.graphiks.wgpu.toolkit.glfw.internal

import platform.posix.usleep

internal actual fun pauseGlfwMainThread() { usleep(1_000u) }

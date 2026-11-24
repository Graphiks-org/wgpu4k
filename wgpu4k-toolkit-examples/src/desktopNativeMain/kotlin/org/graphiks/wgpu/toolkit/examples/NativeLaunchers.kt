@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)
package org.graphiks.wgpu.toolkit.examples

import kotlinx.cinterop.toKString
import platform.posix.getenv

fun triangleMain() { launchTriangleExample(getenv("WGPU_EXAMPLE_FRAMES")?.toKString()?.toInt() ?: 0) }

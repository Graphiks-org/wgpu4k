@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package org.graphiks.wgpu.native

import kotlinx.cinterop.toKString

public actual fun prepareWgpuRuntime() {
    webgpu.native.wgpu4kWgpuLoadError()?.toKString()?.let { error(it) }
}

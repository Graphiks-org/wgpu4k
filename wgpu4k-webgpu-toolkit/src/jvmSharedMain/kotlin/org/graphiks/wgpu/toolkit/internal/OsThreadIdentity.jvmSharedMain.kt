package org.graphiks.wgpu.toolkit.internal

@Suppress("DEPRECATION")
internal actual fun currentOsThreadId(): ULong = Thread.currentThread().id.toULong()

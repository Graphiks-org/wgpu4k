package org.graphiks.wgpu.toolkit.surface

import kotlinx.coroutines.Dispatchers
import platform.Foundation.NSThread

internal fun requireAppleMainThread() {
    check(NSThread.isMainThread) { "Apple view operations require the platform main thread" }
}

internal fun appleMainOwner(): WgpuPlatformOwner {
    val delegate = WgpuPlatformOwner.fromDispatcher(Dispatchers.Main.immediate)
    return object : WgpuPlatformOwner {
        override suspend fun <T> onOwner(block: suspend () -> T): T = delegate.onOwner {
            requireAppleMainThread()
            block()
        }
    }
}

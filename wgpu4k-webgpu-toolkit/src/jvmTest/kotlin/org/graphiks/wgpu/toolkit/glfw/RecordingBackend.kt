package org.graphiks.wgpu.toolkit.glfw

import kotlinx.coroutines.flow.MutableStateFlow
import org.graphiks.wgpu.WgpuContext
import org.graphiks.wgpu.WgpuSurfaceReference
import org.graphiks.wgpu.toolkit.glfw.internal.*
import org.graphiks.wgpu.toolkit.surface.*

internal open class RecordingBackend : GlfwBackend {
    var initialized = false
    var initializations = 0
    var terminations = 0
    var creates = 0
    var destroys = 0
    var closeRequests = 0
    var resizeRequests = 0
    var extentFailure: Throwable? = null
    var beforeRetirement: suspend () -> Unit = {}
    var beforeTermination: () -> Unit = {}
    override fun initialize() { initialized = true; initializations++ }
    override fun requireInitialized() { check(initialized) }
    override fun terminate() { beforeTermination(); initialized = false; terminations++ }
    override fun createWindow(options: WgpuWindowOptions): Long { creates++; return creates.toLong() }
    override fun destroyWindow(handle: Long) { destroys++ }
    // Real backends invalidate + set the should-close flag without emitting; WgpuWindow.requestClose is the sole emitter.
    override fun requestClose(handle: Long) { closeRequests++ }
    override fun resizeWindow(handle: Long, width: Int, height: Int) { resizeRequests++ }
    override fun pollEvents() {}
    override suspend fun awaitTargetRetirement(handle: Long) { beforeRetirement() }
    override fun pixelExtent(handle: Long): PixelExtent {
        extentFailure?.let { throw it }
        return PixelExtent(300, 150)
    }
    override fun surfaceTarget(handle: Long): WgpuSurfaceTarget = object : WgpuSurfaceTarget {
        override val state = MutableStateFlow(WgpuTargetState(handle, pixelExtent(handle), true))
        override suspend fun retain(): WgpuTargetLease = error("fake window fixture has no native surface")
    }
}

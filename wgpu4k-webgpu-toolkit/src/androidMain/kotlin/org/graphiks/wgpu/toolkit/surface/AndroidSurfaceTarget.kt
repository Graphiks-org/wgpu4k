package org.graphiks.wgpu.toolkit.surface

import android.os.Handler
import android.os.Looper
import android.view.Surface
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.StateFlow
import org.graphiks.wgpu.toolkit.surface.internal.NativeSurfaceSource
import org.graphiks.wgpu.toolkit.surface.internal.TargetRetirement
import org.graphiks.wgpu.toolkit.surface.internal.retainedHandleTarget
import kotlin.coroutines.CoroutineContext

fun androidSurfaceTarget(
    surface: Surface, owner: WgpuPlatformOwner, states: StateFlow<WgpuTargetState>,
    retention: WgpuTargetRetention = EmptyTargetRetention,
): WgpuSurfaceTarget = androidSurfaceTarget(surface, owner, states, retention, null)

internal fun androidSurfaceTarget(
    surface: Surface, owner: WgpuPlatformOwner, states: StateFlow<WgpuTargetState>,
    retention: WgpuTargetRetention = EmptyTargetRetention, retirement: TargetRetirement?,
): WgpuSurfaceTarget = retainedHandleTarget(
    source = { NativeSurfaceSource.AndroidWindow(it) },
    acquire = {
        require(surface.isValid) { "Android Surface is released" }
        val window = AndroidNativeWindow.acquire(surface)
        check(window != 0L) { "ANativeWindow_fromSurface failed" }
        window
    },
    release = { AndroidNativeWindow.release(it) },
    owner = owner,
    states = states,
    retention = retention,
    retirement = retirement,
)

object WgpuPlatformOwners {
    fun androidMain(): WgpuPlatformOwner {
        val main = Looper.getMainLooper()
        val handler = Handler(main)
        return WgpuPlatformOwner.fromDispatcher(object : CoroutineDispatcher() {
            override fun isDispatchNeeded(context: CoroutineContext) = Looper.myLooper() !== main
            override fun dispatch(context: CoroutineContext, block: Runnable) {
                check(handler.post(block)) { "Android main looper is stopped" }
            }
        })
    }
}

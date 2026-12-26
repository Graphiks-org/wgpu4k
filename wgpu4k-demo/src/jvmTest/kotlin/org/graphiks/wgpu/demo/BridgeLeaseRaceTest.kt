package org.graphiks.wgpu.demo

import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.graphiks.wgpu.WgpuBackend
import org.graphiks.wgpu.toolkit.surface.PixelExtent
import org.graphiks.wgpu.toolkit.surface.WgpuSurfaceTarget
import org.graphiks.wgpu.toolkit.surface.WgpuTargetLease
import org.graphiks.wgpu.toolkit.surface.WgpuTargetState
import kotlin.test.Test
import kotlin.test.assertEquals

/** Regression tests for the view-bridge lease race that wedged the mobile demo: a collector
 *  cancelled by a recomposition retired its lease and detached a generation that a replacement
 *  collector had already re-attached, retiring the open presentation under a live target. */
class BridgeLeaseRaceTest {
    private class FakeTarget(generation: Long) : WgpuSurfaceTarget {
        val mutable = MutableStateFlow(WgpuTargetState(generation, PixelExtent(100, 100), true))
        override val state: StateFlow<WgpuTargetState> = mutable
        override suspend fun retain(): WgpuTargetLease = error("the bridge never retains")
    }

    @Test fun cancelledCollectorOverLiveTargetDoesNotDetach() = runBlocking {
        val target = FakeTarget(7)
        val attached = mutableListOf<Long>()
        val detached = mutableListOf<Long>()
        val first = launch {
            bridgeTargetInto({ attached += it.generation }, { detached += it }, WgpuBackend.Metal, target) {}
        }
        await { attached.size == 1 }
        first.cancelAndJoin()
        delay(200)
        assertEquals(emptyList(), detached,
            "a collector cancelled over a still-live target must not retire its lease")
        val restarted = launch {
            bridgeTargetInto({ attached += it.generation }, { detached += it }, WgpuBackend.Metal, target) {}
        }
        await { attached.size == 2 }
        assertEquals(listOf(7L, 7L), attached,
            "the replacement collector re-attaches over the same generation")
        restarted.cancelAndJoin()
        delay(200)
        assertEquals(emptyList(), detached)
    }

    @Test fun invalidatedTargetStillDetaches() = runBlocking {
        val target = FakeTarget(3)
        val attached = mutableListOf<Long>()
        val detached = mutableListOf<Long>()
        val job = launch {
            bridgeTargetInto({ attached += it.generation }, { detached += it }, WgpuBackend.Metal, target) {}
        }
        await { attached.size == 1 }
        target.mutable.value = WgpuTargetState(3, PixelExtent(100, 100), false)
        await { detached == listOf(3L) }
        job.cancelAndJoin()
        assertEquals(listOf(3L), detached, "a real invalidation must still detach its generation")
    }

    private suspend fun await(predicate: () -> Boolean) = withTimeout(5_000) {
        while (!predicate()) delay(10)
    }
}

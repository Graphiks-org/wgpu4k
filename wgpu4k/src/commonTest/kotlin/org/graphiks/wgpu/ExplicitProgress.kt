package org.graphiks.wgpu

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.graphiks.wgpu.internal.WgpuRuntime
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

/** Consumer-owned test job on the test's dispatcher, never in the backend. */
internal fun WgpuContext.startTestProgress(scope: CoroutineScope): Job = scope.launch {
    while (isActive) { processEvents(); delay(1) }
}

internal fun WgpuRuntime.startTestProgress(scope: CoroutineScope): Job = scope.launch {
    while (isActive) { processEvents(); delay(1) }
}

internal fun WgpuRuntime.settleTestEvents() {
    val deadline = TimeSource.Monotonic.markNow()
    while (hasPendingOperations()) {
        check(deadline.elapsedNow() < 10.seconds) { "native operations did not settle within 10 seconds" }
        processEvents()
    }
}

internal fun WgpuContext.settleTestEvents() {
    val deadline = TimeSource.Monotonic.markNow()
    while (hasPendingOperations()) {
        check(deadline.elapsedNow() < 10.seconds) { "native operations did not settle within 10 seconds" }
        processEvents()
    }
}

internal suspend fun <T> WgpuContext.useWithProgress(block: suspend (WgpuContext) -> T): T = coroutineScope {
    val events = startTestProgress(this)
    try { block(this@useWithProgress) } finally {
        withContext(NonCancellable) { events.cancelAndJoin() }
        settleTestEvents()
        close()
    }
}

package org.graphiks.wgpu.acid

/** A failed guarded close means this context cannot be treated as isolated/recovered. */
internal class UnclosedWgpuContextException(cause: Throwable) :
    IllegalStateException("Wgpu context could not close; stopping the acid run", cause)

internal suspend fun cleanupWgpuContext(
    original: Throwable?,
    stopEvents: suspend () -> Unit,
    drain: () -> Unit,
    close: () -> Unit,
): Throwable? {
    var failure = original
    fun record(next: Throwable) {
        val previous = failure
        if (previous == null) failure = next else preserveFailure(previous, next)
    }
    val stopped = try { stopEvents(); true } catch (join: Throwable) { record(join); false }
    // A failed join must not run progression concurrently with an active pump.
    if (stopped) try { drain() } catch (settlement: Throwable) { record(settlement) }
    // WgpuContext.close is guarded: pending operations/open children cause a
    // refusal rather than an unsafe release. Always attempt this guarded close.
    try { close() } catch (closure: Throwable) { record(UnclosedWgpuContextException(closure)) }
    return failure
}

internal fun Throwable.hasUnclosedWgpuContext(): Boolean {
    val pending = ArrayDeque<Throwable>()
    val visited = mutableSetOf<Throwable>()
    pending.add(this)
    while (pending.isNotEmpty()) {
        val failure = pending.removeFirst()
        if (!visited.add(failure)) continue
        if (failure is UnclosedWgpuContextException) return true
        failure.cause?.let { pending.add(it) }
        pending.addAll(failure.suppressedExceptions)
    }
    return false
}

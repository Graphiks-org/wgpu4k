package org.graphiks.wgpu.acid

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.newSingleThreadContext
import kotlinx.coroutines.withContext
import org.graphiks.wgpu.WgpuConfig
import org.graphiks.wgpu.WgpuContext
import org.graphiks.webgpu.GPUUncapturedErrorCallback
import org.graphiks.webgpu.descriptors.DeviceDescriptor
import org.graphiks.webgpu.suite.AcidCase
import org.graphiks.webgpu.suite.AcidContext
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

/** This consumer, not the binding, owns progression, isolation and deadlines. */
internal suspend fun runWgpuCase(case: AcidCase, settings: AcidSettings): CaseResult =
    executeCase(case.id.id, 30.seconds) {
        val errors = mutableListOf<String>()
        val result = withWgpuContext(settings) { context ->
            context.requestAdapter().getOrThrow().use { adapter ->
                val missing = (case.requiredFeatures - adapter.features).map { it.name }.sorted()
                if (missing.isNotEmpty()) {
                    CaseResult(case.id.id, "unsupported", "Missing optional features: ${missing.joinToString()}",
                        missingFeatures = missing, adapterDescription = adapter.info.description)
                } else {
                    adapter.requestDevice(DeviceDescriptor(
                        requiredFeatures = case.requiredFeatures.toList(),
                        onUncapturedError = GPUUncapturedErrorCallback { errors.add(it.message) },
                    )).getOrThrow().use { device ->
                        checkDeviceFeatures(case.requiredFeatures, device.features)
                        case.run(AcidContext(device, requestAdapter = { options -> context.requestAdapter(options) }))
                        device.queue.onSubmittedWorkDone().getOrThrow()
                        context.processEvents()
                        CaseResult(case.id.id, "passed", adapterDescription = adapter.info.description)
                    }
                }
            }
        }
        check(errors.isEmpty()) { "Unexpected uncaptured GPU errors:\n${errors.joinToString("\n")}" }
        result
    }

@OptIn(DelicateCoroutinesApi::class, ExperimentalCoroutinesApi::class)
private suspend fun <T> withWgpuContext(settings: AcidSettings, body: suspend (WgpuContext) -> T): T {
    // Wgpu's error-scope stacks are thread-local. Sequential execution on a
    // thread pool is not enough: suspension must resume on this same thread.
    val outcome = newSingleThreadContext("wgpu-acid-case").use { dispatcher ->
        var observedFailure: Throwable? = null
        try {
            withContext(dispatcher) {
                coroutineScope {
                    val context = WgpuContext.create(WgpuConfig(settings.backend, implicitDeviceSynchronization = true))
                    val events = launch { while (isActive) { context.processEvents(); delay(1) } }
                    val result = runCatching { body(context) }
                    val failure = cleanupWgpuContext(result.exceptionOrNull(),
                        stopEvents = { withContext(NonCancellable) { events.cancelAndJoin() } },
                        drain = {
                            val started = TimeSource.Monotonic.markNow()
                            context.processEvents()
                            while (context.hasPendingOperations()) {
                                check(started.elapsedNow() < 10.seconds) { "Wgpu teardown did not settle within 10 seconds" }
                                context.processEvents()
                            }
                        },
                        close = { context.close() },
                    )
                    observedFailure = failure
                    if (failure == null) result else Result.failure(failure)
                }
            }
        } catch (failure: Throwable) {
            // Cancellation may prevent withContext from returning the Result
            // value. Retain the teardown outcome even on that prompt-cancel path.
            observedFailure?.takeIf { it !== failure }?.let { failure.addSuppressed(it) }
            throw failure
        }
    }
    return outcome.getOrThrow()
}

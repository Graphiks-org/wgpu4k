package org.graphiks.dawn4k

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeout
import org.graphiks.dawn4k.testing.UncapturedErrorCollector
import org.graphiks.dawn4k.testing.gpuTestConfig
import org.graphiks.webgpu.GPUBufferUsage
import org.graphiks.webgpu.GPUErrorFilter
import org.graphiks.webgpu.GPUMapMode
import org.graphiks.webgpu.GPUValidationError
import org.graphiks.webgpu.descriptors.BufferDescriptor
import org.graphiks.webgpu.descriptors.DeviceDescriptor
import kotlin.test.assertContentEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Same-device oracle shared by JVM and Native, with exclusively owned encoders. */
internal suspend fun checkParallelEncoding(workers: List<CoroutineDispatcher>) {
    DawnContext.create(gpuTestConfig()).useWithProgress { context ->
        context.requestAdapter().getOrThrow().use { adapter ->
            adapter.requestDevice().getOrThrow().use { device ->
                val shared = device.createBuffer(BufferDescriptor(16uL, GPUBufferUsage.CopySrc, mappedAtCreation = true))
                val sources = List(2) { device.createBuffer(BufferDescriptor(16uL, GPUBufferUsage.CopySrc or GPUBufferUsage.CopyDst)) }
                val readbacks = List(2) { device.createBuffer(BufferDescriptor(16uL, GPUBufferUsage.MapRead or GPUBufferUsage.CopyDst)) }
                try {
                    val expected = uintArrayOf(5u, 7u, 11u, 13u)
                    shared.getMappedRange().setUInts(0uL, expected)
                    shared.unmap()
                    for (copyShared in listOf(false, true)) {
                        val ready = List(2) { CompletableDeferred<Unit>() }
                        val encoded = withTimeout(10_000) {
                            coroutineScope {
                                workers.mapIndexed { index, worker -> async(worker) {
                                    device.createCommandEncoder().use { encoder ->
                                        ready[index].complete(Unit)
                                        ready[1 - index].await()
                                        if (copyShared) encoder.copyBufferToBuffer(shared, 0uL, sources[index], 0uL, 16uL)
                                        else encoder.clearBuffer(sources[index], 0uL, 16uL)
                                        encoder.copyBufferToBuffer(sources[index], 0uL, readbacks[index], 0uL, 16uL)
                                        encoder.finish()
                                    }
                                } }.awaitAll()
                            }
                        }
                        try {
                            device.queue.submit(encoded)
                            for (buffer in readbacks) {
                                buffer.mapAsync(GPUMapMode.Read).getOrThrow()
                                try { assertContentEquals(if (copyShared) expected else UIntArray(4), buffer.getMappedRange().toUIntArray()) }
                                finally { buffer.unmap() }
                            }
                        } finally { encoded.forEach { it.close() } }
                    }
                } finally {
                    readbacks.forEach { it.close() }
                    sources.forEach { it.close() }
                    shared.close()
                }
            }
        }
    }
}

internal suspend fun checkErrorScopesAreDeviceGlobalAcrossIssuingThreads(workers: List<CoroutineDispatcher>) {
    DawnContext.create(gpuTestConfig()).useWithProgress { context ->
        context.requestAdapter().getOrThrow().use { adapter ->
            // The wgpu engine keeps error scopes on a per-device stack, not per
            // issuing OS thread: with thread 1's scope pushed on top of thread
            // 0's, thread 0's invalid creation is captured by thread 1's scope,
            // and the serialized pops (thread 1 first, BEFORE thread 0 pops)
            // deterministically yield [null, error]. Dawn's per-thread
            // attribution returns with the engine's fix — then the error follows
            // its issuing thread into popped[0] and the assertNull below fails.
            val collector = UncapturedErrorCollector()
            adapter.requestDevice(DeviceDescriptor(onUncapturedError = collector)).getOrThrow().use { device ->
                val pushed = List(2) { CompletableDeferred<Unit>() }
                val created = CompletableDeferred<Unit>()
                val poppedByOne = CompletableDeferred<Unit>()
                val popped = withTimeout(10_000) {
                    coroutineScope {
                        workers.mapIndexed { index, worker -> async(worker) {
                            if (index == 0) {
                                device.pushErrorScope(GPUErrorFilter.Validation)
                                pushed[0].complete(Unit)
                                pushed[1].await()
                                device.createBuffer(BufferDescriptor(4uL, GPUBufferUsage.None)).close()
                                created.complete(Unit)
                                poppedByOne.await()
                                device.popErrorScope().getOrThrow()
                            } else {
                                pushed[0].await()
                                device.pushErrorScope(GPUErrorFilter.Validation)
                                pushed[1].complete(Unit)
                                created.await()
                                val error = device.popErrorScope().getOrThrow()
                                poppedByOne.complete(Unit)
                                error
                            }
                        } }.awaitAll()
                    }
                }
                // Not lost, not duplicated: exactly one error, in the scope that
                // sat on top of the device-global stack when it fired — never in
                // its issuing thread's scope, not in both, not uncaptured.
                assertNull(
                    popped[0],
                    "the error must follow the device-global stack top, not the issuing thread (observed $popped)",
                )
                assertIs<GPUValidationError>(popped[1], "observed: $popped")
                assertTrue(
                    collector.errors.isEmpty(),
                    "the error must be captured by a scope, not delivered uncaptured",
                )
            }
        }
    }
}

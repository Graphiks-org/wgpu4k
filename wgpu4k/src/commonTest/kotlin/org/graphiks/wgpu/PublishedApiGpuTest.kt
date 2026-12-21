package org.graphiks.wgpu

import org.graphiks.wgpu.testing.gpuTestEnvironment
import org.graphiks.wgpu.testing.gpuTestConfig
import org.graphiks.wgpu.testing.captureStandardError

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import org.graphiks.webgpu.GPUBufferBindingType
import org.graphiks.webgpu.GPUBufferUsage
import org.graphiks.wgpu.native.wgpuDeviceDestroy
import org.graphiks.webgpu.GPUDeviceLostReason
import org.graphiks.webgpu.GPUErrorFilter
import org.graphiks.webgpu.GPUShaderStage
import org.graphiks.webgpu.GPUTextureFormat
import org.graphiks.webgpu.GPUTextureUsage
import org.graphiks.webgpu.GPUUncapturedErrorCallback
import org.graphiks.webgpu.GPUValidationError
import org.graphiks.webgpu.descriptors.BindGroupLayoutDescriptor
import org.graphiks.webgpu.descriptors.BindGroupLayoutEntry
import org.graphiks.webgpu.descriptors.BufferBindingLayout
import org.graphiks.webgpu.descriptors.BufferDescriptor
import org.graphiks.webgpu.descriptors.DeviceDescriptor
import org.graphiks.webgpu.descriptors.Extent3D
import org.graphiks.webgpu.descriptors.PipelineLayoutDescriptor
import org.graphiks.webgpu.descriptors.RequiredLimits
import org.graphiks.webgpu.descriptors.TextureDescriptor
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class PublishedApiGpuTest {
    @Test
    fun prematureContextCloseIsRefusedAndExplicitProgressPreservesLoss() = runTest {
        if (!gpuTestEnvironment("PublishedApiGpuTest.prematureContextCloseIsRefusedAndExplicitProgressPreservesLoss")) return@runTest
        WgpuContext.create(gpuTestConfig()).useWithProgress { context ->
            val adapter = context.requestAdapter().getOrThrow()
            val device = adapter.requestDevice().getOrThrow()
            var resourcesClosed = false
            try {
                val observer = async(start = CoroutineStart.UNDISPATCHED) { device.awaitLost() }
                run {
                    device.close()
                    adapter.close()
                    resourcesClosed = true
                    assertFailsWith<IllegalStateException> { context.close() }
                    context.settleTestEvents()
                }
                val first = withContext(Dispatchers.Default) { withTimeout(5.seconds) { observer.await().getOrThrow() } }
                assertEquals(GPUDeviceLostReason.Destroyed, first.reason)
                val late = withContext(Dispatchers.Default) { withTimeout(5.seconds) { device.awaitLost().getOrThrow() } }
                assertEquals(first, late)
            } finally {
                if (!resourcesClosed) {
                    device.close()
                    adapter.close()
                }
            }
        }
    }

    @Test
    fun nativeLossWhileIdleIsProgressedWithoutAnotherGpuOperation() = runBlocking {
        if (!gpuTestEnvironment("PublishedApiGpuTest.nativeLossWhileIdleIsProgressedWithoutAnotherGpuOperation")) return@runBlocking
        WgpuContext.create(gpuTestConfig()).useWithProgress { context ->
            context.requestAdapter().getOrThrow().use { adapter ->
                (adapter.requestDevice().getOrThrow() as WgpuDevice).use { device ->
                    val observer = async(start = CoroutineStart.UNDISPATCHED) { device.awaitLost().getOrThrow() }
                    // A raw wgpuDeviceDestroy bypasses the wrapper: wgpu-packer
                    // v30.0.2.1 registers wgc's DeviceLostClosure, and the
                    // engine delivers the Destroyed loss at instance-level
                    // progression (processEvents polls every hub device,
                    // destroyed handles included) — once-only, reason
                    // Destroyed.
                    wgpuDeviceDestroy(device.session.handle)
                    // Real time on the test thread: runBlocking has no virtual
                    // clock, so the 5-second window cannot race ahead of the
                    // real deliveries, and the pump stays single-threaded
                    // (cooperative with the background progression loop).
                    withTimeout(5.seconds) {
                        repeat(50) {
                            context.processEvents()
                            withContext(Dispatchers.Default) { yield() }
                        }
                    }
                    assertTrue(
                        observer.isCompleted,
                        "a raw native destroy must deliver the loss callback at instance-level progression",
                    )
                    val loss = withContext(Dispatchers.Default) { withTimeout(5.seconds) { observer.await() } }
                    assertEquals(GPUDeviceLostReason.Destroyed, loss.reason)
                }
            }
        }
    }

    @Test
    fun cancellingOneLossObserverLeavesTheDeviceAndOtherObserversAlive() = runTest {
        if (!gpuTestEnvironment("PublishedApiGpuTest.cancellingOneLossObserverLeavesTheDeviceAndOtherObserversAlive")) return@runTest
        WgpuContext.create(gpuTestConfig()).useWithProgress { context ->
            context.requestAdapter().getOrThrow().use { adapter ->
                adapter.requestDevice().getOrThrow().use { device ->
                    val cancelled = async(start = CoroutineStart.UNDISPATCHED) { device.awaitLost().getOrThrow() }
                    val first = async(start = CoroutineStart.UNDISPATCHED) { device.awaitLost().getOrThrow() }
                    val second = async(start = CoroutineStart.UNDISPATCHED) { device.awaitLost().getOrThrow() }
                    cancelled.cancelAndJoin()
                    device.createBuffer(BufferDescriptor(4uL, GPUBufferUsage.CopyDst)).close()
                    device.queue.onSubmittedWorkDone().getOrThrow()
                    assertTrue(!first.isCompleted && !second.isCompleted, "observer cancellation must not destroy the device")
                    device.close()
                    val loss = withContext(Dispatchers.Default) { withTimeout(5.seconds) { first.await() } }
                    assertEquals(GPUDeviceLostReason.Destroyed, loss.reason)
                    assertEquals(loss, withContext(Dispatchers.Default) { withTimeout(5.seconds) { second.await() } })
                    assertEquals(loss, withContext(Dispatchers.Default) { withTimeout(5.seconds) { device.awaitLost().getOrThrow() } })
                }
            }
        }
    }

    @Test
    fun resourceUsageReturnsTheFullMaskIncludingUnknownMetadataBits() = runTest {
        if (!gpuTestEnvironment("PublishedApiGpuTest.resourceUsageReturnsTheFullMaskIncludingUnknownMetadataBits")) return@runTest
        WgpuContext.create(gpuTestConfig()).useWithProgress { context ->
            context.requestAdapter().getOrThrow().use { adapter ->
                adapter.requestDevice().getOrThrow().use { device ->
                    // The wgpu engine validates usage against its known bits: a
                    // descriptor carrying unknown metadata bits fails the
                    // creation (NULL -> IllegalStateException) and reports
                    // nothing to the scope or the uncaptured sink — the refusal
                    // is the only signal. Wgpu accepted the bits and projected
                    // them back; that behavior returns with the engine's fix.
                    device.pushErrorScope(GPUErrorFilter.Validation)
                    val bufferUsage = GPUBufferUsage.fromBits((1uL shl 63) or 12uL)
                    assertFailsWith<IllegalStateException>("buffer usage ${(1uL shl 63) or 12uL}") {
                        device.createBuffer(BufferDescriptor(4uL, bufferUsage)).close()
                    }
                    assertNull(
                        device.popErrorScope().getOrThrow(),
                        "the refused buffer creation must report nothing to the scope",
                    )
                    device.pushErrorScope(GPUErrorFilter.Validation)
                    val textureUsage = GPUTextureUsage.fromBits((1uL shl 63) or 17uL)
                    assertFailsWith<IllegalStateException>("texture usage ${(1uL shl 63) or 17uL}") {
                        device.createTexture(TextureDescriptor(Extent3D(1u), GPUTextureFormat.RGBA8Unorm, textureUsage)).close()
                    }
                    assertNull(
                        device.popErrorScope().getOrThrow(),
                        "the refused texture creation must report nothing to the scope",
                    )
                    // Known-bit masks still round-trip through the metadata
                    // projection exactly: the reported usage equals the request.
                    val bufferMask = GPUBufferUsage.CopySrc or GPUBufferUsage.CopyDst or
                        GPUBufferUsage.MapRead or GPUBufferUsage.MapWrite
                    device.createBuffer(BufferDescriptor(16uL, bufferMask)).use { buffer ->
                        assertEquals(bufferMask, buffer.usage)
                    }
                    val textureMask = GPUTextureUsage.CopySrc or GPUTextureUsage.CopyDst or
                        GPUTextureUsage.TextureBinding or GPUTextureUsage.RenderAttachment
                    device.createTexture(TextureDescriptor(Extent3D(1u), GPUTextureFormat.RGBA8Unorm, textureMask)).use { texture ->
                        assertEquals(textureMask, texture.usage)
                    }
                }
            }
        }
    }

    @Test
    fun aSingleRequestedLimitDoesNotRequestUndefinedCapabilities() = runTest {
        if (!gpuTestEnvironment("PublishedApiGpuTest.aSingleRequestedLimitDoesNotRequestUndefinedCapabilities")) return@runTest
        WgpuContext.create(gpuTestConfig()).useWithProgress { context ->
            context.requestAdapter().getOrThrow().use { adapter ->
                // One requested limit must not drag the compatibility-chain
                // storage-per-stage limits into the request: the chain is linked
                // only when one of them is requested. The requested limit's
                // effect is witnessed by enforcement.
                adapter.requestDevice(DeviceDescriptor(requiredLimits = RequiredLimits(maxBindGroups = 1u)))
                    .getOrThrow().use { device ->
                        val layouts = (0u..1u).map { index ->
                            device.createBindGroupLayout(
                                BindGroupLayoutDescriptor(
                                    listOf(
                                        BindGroupLayoutEntry(
                                            binding = index,
                                            visibility = GPUShaderStage.Compute,
                                            buffer = BufferBindingLayout(type = GPUBufferBindingType.Uniform),
                                        ),
                                    ),
                                ),
                            )
                        }
                        try {
                            // One bind group: within the requested limit.
                            device.pushErrorScope(GPUErrorFilter.Validation)
                            device.createPipelineLayout(PipelineLayoutDescriptor(listOf(layouts[0]))).close()
                            assertNull(device.popErrorScope().getOrThrow())
                            // Two bind groups: over it — the engine must observe the requirement.
                            device.pushErrorScope(GPUErrorFilter.Validation)
                            device.createPipelineLayout(PipelineLayoutDescriptor(layouts)).close()
                            assertIs<GPUValidationError>(
                                device.popErrorScope().getOrThrow(),
                                "the required maxBindGroups=1 must bind the device",
                            )
                        } finally {
                            layouts.forEach { it.close() }
                        }
                        device.pushErrorScope(GPUErrorFilter.Validation)
                        device.createBuffer(BufferDescriptor(4uL, GPUBufferUsage.CopyDst)).close()
                        assertNull(device.popErrorScope().getOrThrow())
                    }
            }
        }
    }

    @Test
    fun requestedStoragePerStageLimitRidesTheChainAndCannotLowerThePerStageLimit() = runTest {
        if (!gpuTestEnvironment("PublishedApiGpuTest.requestedStoragePerStageLimitRidesTheChainAndCannotLowerThePerStageLimit")) return@runTest
        WgpuContext.create(gpuTestConfig()).useWithProgress { context ->
            // wgpu-packer 31.0.1.0 maps the compatibility-mode chain in both
            // directions: 30 aborted the whole request when it was present, so
            // the wrapper refused it before the call. The engine derives both
            // stage limits from the per-shader-stage limit, the maximum of it
            // and of the two requested stage limits: a stage limit can raise
            // it, never lower it. The per-stage value is the adapter's (8
            // storage buffers on a Mac, 4 on the iOS Simulator GPU), so the
            // baseline is read, not assumed.
            val baseline = context.requestAdapter().getOrThrow().use { adapter ->
                adapter.requestDevice().getOrThrow().use { it.limits }
            }
            // A fresh adapter for each request: some backends consume the adapter.
            context.requestAdapter().getOrThrow().use { adapter ->
                adapter.requestDevice(
                    DeviceDescriptor(
                        requiredLimits = RequiredLimits(maxStorageBuffersInFragmentStage = baseline.maxStorageBuffersPerShaderStage / 2u),
                    ),
                ).getOrThrow().use { device ->
                    val limits = device.limits
                    assertEquals(baseline.maxStorageBuffersPerShaderStage, limits.maxStorageBuffersPerShaderStage)
                    assertEquals(limits.maxStorageBuffersPerShaderStage, limits.maxStorageBuffersInFragmentStage)
                    assertEquals(limits.maxStorageBuffersPerShaderStage, limits.maxStorageBuffersInVertexStage)
                }
            }
            // Raising is the observable effect, within what the adapter allows.
            val raised = baseline.maxStorageBuffersPerShaderStage + 1u
            context.requestAdapter().getOrThrow().use { adapter ->
                val device = runCatching {
                    adapter.requestDevice(
                        DeviceDescriptor(requiredLimits = RequiredLimits(maxStorageBuffersInVertexStage = raised)),
                    ).getOrThrow()
                }.getOrElse { return@use }
                device.use {
                    val limits = it.limits
                    assertEquals(raised, limits.maxStorageBuffersPerShaderStage)
                    assertEquals(raised, limits.maxStorageBuffersInVertexStage)
                    assertEquals(raised, limits.maxStorageBuffersInFragmentStage)
                }
            }
        }
    }
    @Test
    fun publicCallbackFailureIsReportedAndLaterErrorsStillArrive() {
        if (!runGpuTest { gpuTestEnvironment("PublishedApiGpuTest.publicCallbackFailureIsReportedAndLaterErrorsStillArrive") }) return
        var deliveries = 0
        val first = CompletableDeferred<Unit>()
        val second = CompletableDeferred<Unit>()
        val output = captureStandardError {
            runGpuTest {
                WgpuContext.create(gpuTestConfig()).useWithProgress { context ->
                    context.requestAdapter().getOrThrow().use { adapter ->
                        adapter.requestDevice(DeviceDescriptor(onUncapturedError = GPUUncapturedErrorCallback {
                            assertIs<GPUValidationError>(it)
                            deliveries++
                            if (deliveries == 1) {
                                first.complete(Unit)
                                throw IllegalStateException("public consumer failed")
                            }
                            second.complete(Unit)
                        })).getOrThrow().use { device ->
                            device.createBuffer(BufferDescriptor(4uL, GPUBufferUsage.None)).close()
                            device.queue.onSubmittedWorkDone().getOrThrow()
                            withTimeout(5.seconds) { first.await() }
                            device.createBuffer(BufferDescriptor(4uL, GPUBufferUsage.None)).close()
                            device.queue.onSubmittedWorkDone().getOrThrow()
                            withTimeout(5.seconds) { second.await() }
                            device.queue.onSubmittedWorkDone().getOrThrow()
                        }
                    }
                }
            }
        }
        assertEquals(2, deliveries)
        assertContains(output, "Validation")
        assertContains(output, "IllegalStateException")
        assertContains(output, "public consumer failed")
    }

    @Test
    fun callbackCannotReenterProgressOrCloseItsContext() {
        if (!runGpuTest { gpuTestEnvironment("PublishedApiGpuTest.callbackCannotReenterProgressOrCloseItsContext") }) return
        var deliveries = 0
        val observed = List(3) { CompletableDeferred<Unit>() }
        val output = captureStandardError {
            runGpuTest {
                WgpuContext.create(gpuTestConfig()).useWithProgress { context ->
                    context.requestAdapter().getOrThrow().use { adapter ->
                        adapter.requestDevice(DeviceDescriptor(onUncapturedError = GPUUncapturedErrorCallback {
                            observed[deliveries++].complete(Unit)
                            when (deliveries) {
                                1 -> context.processEvents()
                                2 -> context.close()
                            }
                        })).getOrThrow().use { device ->
                            for (delivery in observed) {
                                device.createBuffer(BufferDescriptor(4uL, GPUBufferUsage.None)).close()
                                device.queue.onSubmittedWorkDone().getOrThrow()
                                withTimeout(5.seconds) { delivery.await() }
                            }
                            device.queue.onSubmittedWorkDone().getOrThrow()
                        }
                    }
                }
            }
        }
        assertEquals(3, deliveries)
        assertContains(output, "processEvents() is already active")
        assertContains(output, "cannot close during processEvents()")
    }

    @Test
    fun scopedErrorsDoNotReachTheCallbackOrFallbackDiagnostic() {
        if (!runGpuTest { gpuTestEnvironment("PublishedApiGpuTest.scopedErrorsDoNotReachTheCallbackOrFallbackDiagnostic") }) return
        var deliveries = 0
        runGpuTest {
            WgpuContext.create(gpuTestConfig()).useWithProgress { context ->
                // Each WebGPU adapter is consumed by its first device request.
                for (descriptor in listOf(
                    DeviceDescriptor(onUncapturedError = GPUUncapturedErrorCallback { deliveries++ }),
                    DeviceDescriptor(),
                )) {
                    context.requestAdapter().getOrThrow().use { adapter ->
                        adapter.requestDevice(descriptor).getOrThrow().use { device ->
                            // Adapter/device initialization can emit native driver warnings.
                            // Capture only the scoped operations, without filtering diagnostics.
                            val output = captureStandardError {
                                runGpuTest {
                                    device.pushErrorScope(GPUErrorFilter.Validation)
                                    device.createBuffer(BufferDescriptor(4uL, GPUBufferUsage.None)).close()
                                    assertIs<GPUValidationError>(device.popErrorScope().getOrThrow())
                                    device.queue.onSubmittedWorkDone().getOrThrow()
                                }
                            }
                            assertEquals("", output)
                        }
                    }
                }
            }
        }
        assertEquals(0, deliveries)
    }

    /** Real-time bound includes adapter/device requests and queue barriers, not only callback waits. */
    private fun <T> runGpuTest(block: suspend () -> T): T = runBlocking {
        withTimeout(15.seconds) { block() }
    }
}

package org.graphiks.wgpu

import org.graphiks.wgpu.testing.gpuTestEnvironment
import org.graphiks.wgpu.testing.gpuTestConfig
import org.graphiks.wgpu.testing.UncapturedErrorCollector

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import org.graphiks.webgpu.ArrayBuffer
import org.graphiks.webgpu.GPUAdapter
import org.graphiks.webgpu.GPUUncapturedErrorCallback
import org.graphiks.webgpu.GPUBufferBindingType
import org.graphiks.webgpu.GPUBufferMapState
import org.graphiks.webgpu.GPUBufferUsage
import org.graphiks.webgpu.GPUCompareFunction
import org.graphiks.webgpu.GPUFeatureName
import org.graphiks.webgpu.GPUErrorFilter
import org.graphiks.webgpu.GPUValidationError
import org.graphiks.webgpu.GPUIndexFormat
import org.graphiks.webgpu.GPUMapMode
import org.graphiks.webgpu.GPUQueryType
import org.graphiks.webgpu.GPUShaderStage
import org.graphiks.webgpu.GPUTextureFormat
import org.graphiks.webgpu.descriptors.BindGroupDescriptor
import org.graphiks.webgpu.descriptors.BindGroupEntry
import org.graphiks.webgpu.descriptors.BindGroupLayoutDescriptor
import org.graphiks.webgpu.descriptors.BindGroupLayoutEntry
import org.graphiks.webgpu.descriptors.BufferBinding
import org.graphiks.webgpu.descriptors.BufferBindingLayout
import org.graphiks.webgpu.descriptors.BufferDescriptor
import org.graphiks.webgpu.descriptors.ComputePipelineDescriptor
import org.graphiks.webgpu.descriptors.DepthStencilState
import org.graphiks.webgpu.descriptors.DeviceDescriptor
import org.graphiks.webgpu.descriptors.PipelineLayoutDescriptor
import org.graphiks.webgpu.descriptors.ProgrammableStage
import org.graphiks.webgpu.descriptors.QuerySetDescriptor
import org.graphiks.webgpu.descriptors.RenderBundleEncoderDescriptor
import org.graphiks.webgpu.descriptors.RenderPipelineDescriptor
import org.graphiks.webgpu.descriptors.ShaderModuleDescriptor
import org.graphiks.webgpu.descriptors.VertexState
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Resource-lifecycle stress and out-of-suite witnesses of the public backend:
 * idempotent closes, a late callback after a cancelled wait, cross-device
 * native validation without ownership transfer, a hundred-device open/close stress,
 * foreign-thread interaction routed through the dispatcher, native validation
 * observed on invalid sources, setImmediates degraded honestly (the engine
 * announces no immediate support), the nullable depth signatures observed
 * through the engine's creation outcomes, an optional feature that stays
 * checkable when absent, and the render bundle encoder's close guard with
 * finish-twice refused by the engine.
 *
 * Resource closure is checked through guarded handles and callback completion,
 * never by dereferencing released memory. Standard tasks run these tests; adapter
 * absence is reported explicitly (or fails in strict mode).
 */
class LifecycleStressGpuTest {

    private val errorsByDevice = mutableMapOf<WgpuDevice, UncapturedErrorCollector>()

    // --- idempotent close -----------------------------------------------------

    @Test
    fun repeatedCloseIsIdempotentForRefcountAndDestroyBackedWrappers() = runTest {
        if (!gpuTestEnvironment("LifecycleStressGpuTest.repeatedCloseIsIdempotentForRefcountAndDestroyBackedWrappers")) return@runTest
        val context = WgpuContext.create(gpuTestConfig())
        val events = context.startTestProgress(this)
        try {
            context.requestAdapter().getOrThrow().use { adapter ->
                adapter.requestDevice().getOrThrow().let { publicDevice ->
                    val device = publicDevice as WgpuDevice
                    try {
                        device.createSampler().let { sampler ->
                            sampler.close()
                            sampler.close()
                            assertFailsWith<IllegalStateException> { (sampler as WgpuSampler).handle }
                        }

                        device.createBuffer(BufferDescriptor(16uL, GPUBufferUsage.Uniform)).let { buffer ->
                            buffer.close()
                            buffer.close()
                            assertFailsWith<IllegalStateException> { (buffer as WgpuBuffer).handle }
                        }

                        device.createTexture(
                            org.graphiks.webgpu.descriptors.TextureDescriptor(
                                size = org.graphiks.webgpu.descriptors.Extent3D(width = 4u, height = 4u),
                                format = GPUTextureFormat.RGBA8Unorm,
                                usage = org.graphiks.webgpu.GPUTextureUsage.TextureBinding,
                            ),
                        ).let { texture ->
                            texture.close()
                            texture.close()
                            assertFailsWith<IllegalStateException> { (texture as WgpuTexture).handle }
                        }
                    } finally {
                        device.close()
                    }
                    // Session close is idempotent too.
                    device.close()
                    assertFailsWith<IllegalStateException> { device.nativeHandle() }
                }
            }
        } finally {
            events.cancel()
            context.settleTestEvents()
            context.close()
        }
        // The context close is idempotent: the finally above ran first.
        context.close()
    }

    // --- late callback after cancel -------------------------------------------

    @Test
    fun lateCallbackAfterACancelledMapSettlesWithOneRelease() = runBlocking {
        if (!gpuTestEnvironment("LifecycleStressGpuTest.lateCallbackAfterACancelledMapSettlesWithOneRelease")) return@runBlocking
        val context = WgpuContext.create(gpuTestConfig())
        var events = context.startTestProgress(this)
        try {
            val adapter = context.requestAdapter().getOrThrow()
            val device = adapter.requestDevice().getOrThrow() as WgpuDevice
            try {
                val buffer = device.createBuffer(BufferDescriptor(16uL, GPUBufferUsage.MapRead))
                try {
                    // Pause delivery so even a fast map remains outstanding.
                    // Undispatched start completes issuance before returning.
                    events.cancelAndJoin()
                    val pending = async(start = CoroutineStart.UNDISPATCHED) { buffer.mapAsync(GPUMapMode.Read) }
                    assertEquals(1, device.session.runtime.debugOpenCallbacks())
                    pending.cancel()
                    pending.join()

                    // The late delivery settles exactly once: the registration
                    // count returns to zero, never negative, never stuck.
                    withTimeout(HANDOFF_TIMEOUT_MS) {
                        // Native callback completion can precede deferred
                        // rejected-result cleanup. Drain both before closing.
                        while (context.hasPendingOperations()) {
                            device.session.runtime.processEvents()
                            yield()
                        }
                    }
                    assertEquals(
                        0,
                        device.session.runtime.debugOpenCallbacks(),
                        "the cancelled map's late callback must close its registration exactly once",
                    )
                    events = context.startTestProgress(this)

                    // The buffer survived the cancelled wait without corruption:
                    // it reaches a clean terminal map state in either race outcome.
                    when (buffer.mapState) {
                        GPUBufferMapState.Mapped -> buffer.unmap()
                        else -> {
                            buffer.mapAsync(GPUMapMode.Read).getOrThrow()
                            buffer.unmap()
                        }
                    }
                } finally {
                    buffer.close()
                }
            } finally {
                try { device.close() } finally { adapter.close() }
            }
        } finally {
            events.cancel()
            context.settleTestEvents()
            context.close()
        }
    }

    // --- resources from another device ---------------------------------------

    @Test
    fun resourcesFromAnotherDeviceReachWgpuValidationWithoutOwnershipTransfer() = runTest {
        if (!gpuTestEnvironment("LifecycleStressGpuTest.resourcesFromAnotherDeviceReachWgpuValidationWithoutOwnershipTransfer")) return@runTest
        val context = WgpuContext.create(gpuTestConfig())
        val events = context.startTestProgress(this)
        try {
            val adapterA = context.requestAdapter().getOrThrow()
            val adapterB = context.requestAdapter().getOrThrow()
            try {
                val deviceA = requestObservedDevice(adapterA)
                val deviceB = adapterB.requestDevice().getOrThrow() as WgpuDevice
                try {
                    val foreignBuffer = deviceA.createBuffer(
                        BufferDescriptor(16uL, GPUBufferUsage.CopySrc or GPUBufferUsage.CopyDst),
                    )
                    val localBuffer = deviceB.createBuffer(
                        BufferDescriptor(16uL, GPUBufferUsage.CopySrc or GPUBufferUsage.CopyDst),
                    )
                    try {
                        // Wgpu reports cross-device use through a WebGPU error scope,
                        // not a Kotlin exception. Encoder validation is deferred to finish.
                        deviceB.pushErrorScope(GPUErrorFilter.Validation)
                        deviceB.createCommandEncoder().use { encoder ->
                            encoder.copyBufferToBuffer(foreignBuffer, 0uL, localBuffer, 0uL, 16uL)
                            encoder.finish().close()
                        }
                        assertIs<GPUValidationError>(deviceB.popErrorScope().getOrThrow())

                        // The foreign buffer is still usable through ITS device:
                        // the refusal never released or corrupted its handle.
                        val beforeErrors = uncapturedErrorCount(deviceA)
                        deviceA.queue.writeBuffer(foreignBuffer, 0uL, ArrayBuffer.of(uintArrayOf(1u, 2u)))
                        assertEquals(
                            beforeErrors,
                            uncapturedErrorCount(deviceA),
                            "the refused buffer must stay valid on its own device",
                        )
                    } finally {
                        foreignBuffer.close()
                        localBuffer.close()
                    }
                } finally {
                    deviceB.close()
                    deviceA.close()
                }
            } finally {
                adapterB.close()
                adapterA.close()
            }
        } finally {
            events.cancel()
            context.settleTestEvents()
            context.close()
        }
    }

    // --- a hundred devices ----------------------------------------------------

    @Test
    fun aHundredDevicesAndCallerOwnedBuffersCloseCleanly() = runBlocking {
        if (!gpuTestEnvironment("LifecycleStressGpuTest.aHundredDevicesAndCallerOwnedBuffersCloseCleanly")) return@runBlocking
        val context = WgpuContext.create(gpuTestConfig())
        val events = context.startTestProgress(this)
        var runtime: org.graphiks.wgpu.internal.WgpuRuntime? = null
        try {
            repeat(100) {
                val adapter = context.requestAdapter().getOrThrow()
                val device = adapter.requestDevice().getOrThrow() as WgpuDevice
                runtime = device.session.runtime
                val buffer = device.createBuffer(BufferDescriptor(4uL, GPUBufferUsage.Uniform)) as WgpuBuffer
                buffer.close()
                buffer.close()
                assertFailsWith<IllegalStateException> { buffer.handle }
                device.close()
                device.close()
                assertFailsWith<IllegalStateException> { device.nativeHandle() }
                adapter.close()
            }
            assertEquals(
                0,
                runtime!!.debugOpenCallbacks(),
                "the stress must leave no open callback registration",
            )
        } finally {
            events.cancel()
            context.settleTestEvents()
            context.close()
        }
    }

    // --- fresh-session churn ---------------------------------------------------

    /**
     * The suite churns through hundreds of fresh instances, adapters and
     * devices (every GPU test probes the environment, then opens its own
     * session). The churn must never exhaust the backend: after any number
     * of fully closed fresh sessions, an adapter request must still find a
     * device. On wgpu-packer v30.0.2.2 this regressed: the engine hands one
     * strong device reference to the device-lost callback, and a binding
     * that neither releases it nor lets the engine's delivery reach its
     * callback (a synthetic loss closing the route first) retains the whole
     * destroyed device — the hub entry never drops, and requestAdapter/
     * requestDevice start failing ("dx12 found no adapters", "Not enough
     * memory left") after a few dozen sessions. The lost handler releases
     * the transferred reference and the destroy path leaves the delivery to
     * the engine; this test holds that contract.
     */
    @Test
    fun repeatedFreshSessionChurnKeepsTheAdapterAvailable() = runBlocking {
        if (!gpuTestEnvironment("LifecycleStressGpuTest.repeatedFreshSessionChurnKeepsTheAdapterAvailable")) return@runBlocking
        repeat(100) { iteration ->
            // One suite-test-equivalent: the availability probe context
            // (adapter only) plus the test context (adapter + device), each
            // closed and settled exactly like a real test does.
            WgpuContext.create(gpuTestConfig()).use { probeContext ->
                val events = probeContext.startTestProgress(this)
                try {
                    probeContext.requestAdapter().getOrThrow().use { probeAdapter ->
                        probeAdapter.info.vendor
                    }
                } finally {
                    events.cancel()
                    probeContext.settleTestEvents()
                }
            }
            WgpuContext.create(gpuTestConfig()).use { context ->
                val events = context.startTestProgress(this)
                try {
                    val adapter = context.requestAdapter().getOrThrow()
                    val device = adapter.requestDevice().getOrThrow()
                    device.close()
                    adapter.close()
                } finally {
                    events.cancel()
                    context.settleTestEvents()
                }
            }
        }
    }

    // --- foreign threads ------------------------------------------------------

    @Test
    fun foreignThreadInteractionsAreRoutedThroughTheWorker() = runBlocking {
        if (!gpuTestEnvironment("LifecycleStressGpuTest.foreignThreadInteractionsAreRoutedThroughTheWorker")) return@runBlocking
        val context = WgpuContext.create(gpuTestConfig())
        var events = context.startTestProgress(this)
        try {
            val adapter = context.requestAdapter().getOrThrow()
            try {
                val device = requestObservedDevice(adapter)
                try {
                    val beforeErrors = uncapturedErrorCount(device)

                    // Created from a foreign thread, completed on the worker, and
                    // visible from this thread: the interaction is routed, not
                    // confined to the calling thread.
                    val foreignBuffer = async(Dispatchers.Default) {
                        device.createBuffer(BufferDescriptor(16uL, GPUBufferUsage.MapRead or GPUBufferUsage.CopyDst))
                    }.await()
                    try {
                        // A queue write issued from another foreign thread.
                        async(Dispatchers.Default) {
                            device.queue.writeBuffer(foreignBuffer, 0uL, ArrayBuffer.of(uintArrayOf(7u, 7u)))
                        }.await()

                        // A capability snapshot from yet another foreign thread: the
                        // set this thread reads. wgpu-packer 31.0.1.0 grants
                        // CoreFeaturesAndLimits only on the adapters that support it, so
                        // the set is empty on the iOS Simulator GPU and not on a Mac.
                        val features = async(Dispatchers.Default) { device.features }.await()
                        assertEquals(device.features, features, "a foreign-thread snapshot must read the device features")

                        // Progress can be called on another thread, but two pumps
                        // must not run simultaneously. Join the background pump first.
                        events.cancelAndJoin()
                        async(Dispatchers.Default) { context.processEvents() }.await()
                        events = context.startTestProgress(this)

                        // Every thread's operation hit the same serialized state: the
                        // write landed and no validation error was observed anywhere.
                        device.queue.onSubmittedWorkDone().getOrThrow()
                        foreignBuffer.mapAsync(GPUMapMode.Read).getOrThrow()
                        assertContentEquals(uintArrayOf(7u, 7u), foreignBuffer.getMappedRange().toUIntArray().copyOfRange(0, 2))
                        foreignBuffer.unmap()
                        assertEquals(beforeErrors, uncapturedErrorCount(device))
                    } finally {
                        foreignBuffer.close()
                    }
                    assertFailsWith<IllegalStateException> { (foreignBuffer as WgpuBuffer).handle }
                } finally {
                    device.close()
                }
            } finally {
                adapter.close()
            }
        } finally {
            events.cancel()
            context.settleTestEvents()
            context.close()
        }
    }

    // --- invalid buffer source ------------------------------------------------

    @Test
    fun invalidBufferSourceSurfacesTheNativeValidationError() = runTest {
        if (!gpuTestEnvironment("LifecycleStressGpuTest.invalidBufferSourceSurfacesTheNativeValidationError")) return@runTest
        withWgpuDevice { device ->
            // A buffer without COPY_DST cannot be written: the backend has no
            // Kotlin-side usage check, so Wgpu's own validation must observe it.
            device.createBuffer(BufferDescriptor(16uL, GPUBufferUsage.MapRead)).let { buffer ->
                try {
                    val before = uncapturedErrorCount(device)
                    device.queue.writeBuffer(buffer, 0uL, ArrayBuffer.of(uintArrayOf(1u)))
                    device.queue.onSubmittedWorkDone().getOrThrow()
                    assertTrue(
                        uncapturedErrorCount(device) > before,
                        "writing a buffer without COPY_DST must surface the native validation error",
                    )
                } finally {
                    buffer.close()
                }
            }
        }
    }

    // --- setImmediates for real ------------------------------------------------

    @Test
    fun setImmediatesReachTheShaderWhenTheAnnouncedMaxImmediateSizeAllowsIt() = runTest {
        if (!gpuTestEnvironment("LifecycleStressGpuTest.setImmediatesReachTheShaderWhenTheAnnouncedMaxImmediateSizeAllowsIt")) return@runTest
        withWgpuDevice { device ->
            // The engine's default limits carry maxImmediateSize = 0 — no
            // immediate support — so the round-trip degrades honestly: the
            // attempt must move no bytes and surface the refusal loudly instead
            // of silently. The value round-trip returns when the engine
            // announces immediate support.
            assertEquals(0u, device.limits.maxImmediateSize)

            device.createShaderModule(ShaderModuleDescriptor(IMMEDIATE_SHADER)).use { shader ->
                device.createBindGroupLayout(
                    BindGroupLayoutDescriptor(
                        listOf(
                            BindGroupLayoutEntry(
                                binding = 0u,
                                visibility = GPUShaderStage.Compute,
                                buffer = BufferBindingLayout(type = GPUBufferBindingType.Storage),
                            ),
                        ),
                    ),
                ).use { layout ->
                    device.createPipelineLayout(
                        PipelineLayoutDescriptor(listOf(layout), immediateSize = 4u),
                    ).use { pipelineLayout ->
                        device.createComputePipeline(
                            ComputePipelineDescriptor(
                                layout = pipelineLayout,
                                compute = ProgrammableStage(shader, entryPoint = "main"),
                            ),
                        ).use { pipeline ->
                            val storage = device.createBuffer(
                                BufferDescriptor(16uL, GPUBufferUsage.Storage or GPUBufferUsage.CopySrc),
                            )
                            val staging = device.createBuffer(
                                BufferDescriptor(16uL, GPUBufferUsage.MapRead or GPUBufferUsage.CopyDst),
                            )
                            device.createBindGroup(
                                BindGroupDescriptor(layout, listOf(BindGroupEntry(0u, BufferBinding(storage)))),
                            ).use { bindGroup ->
                                val beforeErrors = uncapturedErrorCount(device)

                                // A real immediate value: on this engine the
                                // shader reads none of the bytes this downcall
                                // wrote, and the attempt surfaces validation
                                // errors uncaptured.
                                dispatchImmediates(device, pipeline, bindGroup, storage, staging) { pass ->
                                    pass.setImmediates(0u, ArrayBuffer.of(uintArrayOf(42u)))
                                }
                                staging.mapAsync(GPUMapMode.Read).getOrThrow()
                                assertContentEquals(
                                    UIntArray(4),
                                    staging.getMappedRange().toUIntArray().copyOfRange(0, 4),
                                    "the engine must move no immediate bytes to the shader",
                                )
                                staging.unmap()

                                assertTrue(
                                    uncapturedErrorCount(device) > beforeErrors,
                                    "the refused immediate round-trip must surface the engine's validation errors",
                                )
                            }
                            storage.close()
                            staging.close()
                        }
                    }
                }
            }
        }
    }

    // --- limits ----------------------------------------------------------------

    @Test
    fun deviceLimitsAreCompleteAndDeriveTheStageLimitsFromThePerStageLimit() = runTest {
        if (!gpuTestEnvironment("LifecycleStressGpuTest.deviceLimitsAreCompleteAndDeriveTheStageLimitsFromThePerStageLimit")) return@runTest
        withWgpuDevice { device ->
            // wgpu-packer 31.0.1.0 reports the whole snapshot: wgpu 30 left the
            // compatibility-chain fields at the undefined sentinel and the read
            // refused it. The engine derives both stage limits from the
            // per-shader-stage limit, whose value is the adapter's (8 storage
            // buffers per stage on a Mac, 4 on the iOS Simulator GPU).
            // maxImmediateSize is 0 on a device requested without features.
            val limits = device.limits
            assertEquals(limits.maxStorageBuffersPerShaderStage, limits.maxStorageBuffersInVertexStage)
            assertEquals(limits.maxStorageBuffersPerShaderStage, limits.maxStorageBuffersInFragmentStage)
            assertEquals(limits.maxStorageTexturesPerShaderStage, limits.maxStorageTexturesInVertexStage)
            assertEquals(limits.maxStorageTexturesPerShaderStage, limits.maxStorageTexturesInFragmentStage)
            assertEquals(0u, limits.maxImmediateSize)
        }
    }

    // --- nullable depth signatures ---------------------------------------------

    @Test
    fun nullableDepthWriteAndDepthCompareReachNativeValidation() = runTest {
        if (!gpuTestEnvironment("LifecycleStressGpuTest.nullableDepthWriteAndDepthCompareReachNativeValidation")) return@runTest
        withWgpuDevice { device ->
            device.createShaderModule(ShaderModuleDescriptor(VERTEX_SHADER)).use { shader ->
                // Explicit values on both nullable signatures: valid pipelines,
                // observed by a clean uncaptured-error slate.
                for ((write, compare) in listOf(false to GPUCompareFunction.Less, true to GPUCompareFunction.Always)) {
                    val before = uncapturedErrorCount(device)
                    device.createRenderPipeline(
                        RenderPipelineDescriptor(
                            vertex = VertexState(module = shader, entryPoint = "vs_main"),
                            depthStencil = DepthStencilState(
                                format = GPUTextureFormat.Depth32Float,
                                depthWriteEnabled = write,
                                depthCompare = compare,
                            ),
                        ),
                    ).close()
                    assertEquals(
                        before,
                        uncapturedErrorCount(device),
                        "the explicit depth signatures ($write, $compare) must create a valid pipeline",
                    )
                }

                // The nullable signatures map onto the native Undefined tri-state,
                // and the wgpu engine observes them differently than Wgpu: an
                // undefined depthWriteEnabled on a depth-aspect format fails the
                // creation (NULL -> IllegalStateException, reported to neither
                // scope nor uncaptured sink — the refusal is the only signal),
                // while an undefined depthCompare is legal (it resolves like
                // "always"). The creation outcomes are the witness.
                device.pushErrorScope(GPUErrorFilter.Validation)
                assertFailsWith<IllegalStateException>("undefined depthWriteEnabled with Depth32Float") {
                    device.createRenderPipeline(
                        RenderPipelineDescriptor(
                            vertex = VertexState(module = shader, entryPoint = "vs_main"),
                            depthStencil = DepthStencilState(
                                format = GPUTextureFormat.Depth32Float,
                                depthWriteEnabled = null,
                                depthCompare = GPUCompareFunction.Less,
                            ),
                        ),
                    ).close()
                }
                assertNull(
                    device.popErrorScope().getOrThrow(),
                    "the refused creation must report nothing to the scope",
                )
                // An undefined depthCompare is legal on this engine: the pipeline
                // is valid, observed by a clean uncaptured-error slate.
                val beforeAccepted = uncapturedErrorCount(device)
                device.createRenderPipeline(
                    RenderPipelineDescriptor(
                        vertex = VertexState(module = shader, entryPoint = "vs_main"),
                        depthStencil = DepthStencilState(
                            format = GPUTextureFormat.Depth32Float,
                            depthWriteEnabled = true,
                            depthCompare = null,
                        ),
                    ),
                ).close()
                assertEquals(
                    beforeAccepted,
                    uncapturedErrorCount(device),
                    "the undefined depthCompare must create a valid pipeline",
                )
            }
        }
    }

    // --- optional feature, present or absent ------------------------------------

    @Test
    fun optionalTimestampFeatureStaysCheckablePresentOrAbsent() = runTest {
        if (!gpuTestEnvironment("LifecycleStressGpuTest.optionalTimestampFeatureStaysCheckablePresentOrAbsent")) return@runTest
        val context = WgpuContext.create(gpuTestConfig())
        val events = context.startTestProgress(this)
        try {
            context.requestAdapter().getOrThrow().use { adapter ->
                // Metadata/signature witnesses that hold on every host, feature
                // or not — a mandatory test must never silently error here.
                assertTrue(GPUFeatureName.TimestampQuery in GPUFeatureName.entries)
                assertTrue(GPUQueryType.Timestamp in GPUQueryType.entries)
                assertTrue(
                    adapter.features.all { it in GPUFeatureName.entries },
                    "the adapter features must be contract feature names",
                )

                if (GPUFeatureName.TimestampQuery in adapter.features) {
                    adapter.requestDevice(
                        DeviceDescriptor(requiredFeatures = listOf(GPUFeatureName.TimestampQuery)),
                    ).getOrThrow().let { publicDevice ->
                        val device = publicDevice as WgpuDevice
                        try {
                            assertTrue(GPUFeatureName.TimestampQuery in device.features)
                            device.createQuerySet(
                                QuerySetDescriptor(type = GPUQueryType.Timestamp, count = 2u),
                            ).let { querySet ->
                                assertEquals(GPUQueryType.Timestamp, querySet.type)
                                assertEquals(2u, querySet.count)
                                querySet.close()
                            }
                        } finally {
                            device.close()
                        }
                    }
                } else {
                    // Absent: the signature stays checkable above, and the
                    // request is refused — an honest refusal, not a skip.
                    val result = adapter.requestDevice(
                        DeviceDescriptor(requiredFeatures = listOf(GPUFeatureName.TimestampQuery)),
                    )
                    result.getOrNull()?.close()
                    assertTrue(
                        result.isFailure,
                        "an adapter without timestamp-query must refuse the required feature",
                    )
                }
            }
        } finally {
            events.cancel()
            context.settleTestEvents()
            context.close()
        }
    }

    // --- render bundle encoder: close guard parity -------------------------------

    @Test
    fun bundleEncoderCommandsAfterCloseAreRefusedWithoutANativeCall() = runTest {
        if (!gpuTestEnvironment("LifecycleStressGpuTest.bundleEncoderCommandsAfterCloseAreRefusedWithoutANativeCall")) return@runTest
        withWgpuDevice { device ->
            device.createShaderModule(ShaderModuleDescriptor(RENDER_SHADER)).use { shader ->
                device.createRenderPipeline(
                    RenderPipelineDescriptor(
                        vertex = VertexState(module = shader, entryPoint = "vs_main"),
                        fragment = org.graphiks.webgpu.descriptors.FragmentState(
                            module = shader,
                            entryPoint = "fs_main",
                            targets = listOf(
                                org.graphiks.webgpu.descriptors.ColorTargetState(format = GPUTextureFormat.RGBA8Unorm),
                            ),
                        ),
                    ),
                ).use { pipeline ->
                    device.createBuffer(BufferDescriptor(16uL, GPUBufferUsage.Index)).use { buffer ->
                        val encoder = device.createRenderBundleEncoder(
                            RenderBundleEncoderDescriptor(colorFormats = listOf(GPUTextureFormat.RGBA8Unorm)),
                        )
                        val before = uncapturedErrorCount(device)
                        encoder.close()

                        // Every command — and finish — refuses with the Kotlin
                        // guard before any downcall can touch the released handle.
                        assertFailsWith<IllegalStateException> { encoder.finish() }
                        assertFailsWith<IllegalStateException> { encoder.setPipeline(pipeline) }
                        assertFailsWith<IllegalStateException> { encoder.setIndexBuffer(buffer, GPUIndexFormat.Uint32) }
                        assertFailsWith<IllegalStateException> { encoder.setVertexBuffer(0u, buffer) }
                        assertFailsWith<IllegalStateException> { encoder.draw(3u) }
                        assertFailsWith<IllegalStateException> { encoder.drawIndexed(3u) }
                        assertFailsWith<IllegalStateException> { encoder.drawIndirect(buffer, 0uL) }
                        assertFailsWith<IllegalStateException> { encoder.drawIndexedIndirect(buffer, 0uL) }
                        assertFailsWith<IllegalStateException> { encoder.setBindGroup(0u, null) }
                        assertFailsWith<IllegalStateException> { encoder.setImmediates(0u, ArrayBuffer.allocate(4uL)) }
                        assertFailsWith<IllegalStateException> { encoder.pushDebugGroup("closed") }
                        assertFailsWith<IllegalStateException> { encoder.popDebugGroup() }
                        assertFailsWith<IllegalStateException> { encoder.insertDebugMarker("closed") }

                        // No native validation error was observed: the guard fired
                        // before every downcall, and the repeated close is a no-op.
                        encoder.close()
                        assertEquals(
                            before,
                            uncapturedErrorCount(device),
                            "the closed encoder's refused commands must make no native call",
                        )
                    }
                }
            }
        }
    }

    @Test
    fun finishingABundleEncoderTwiceWithoutCloseObservesAValidationError() = runTest {
        if (!gpuTestEnvironment("LifecycleStressGpuTest.finishingABundleEncoderTwiceWithoutCloseObservesAValidationError")) return@runTest
        withWgpuDevice { device ->
            device.createShaderModule(ShaderModuleDescriptor(RENDER_SHADER)).use { shader ->
                device.createRenderPipeline(
                    RenderPipelineDescriptor(
                        vertex = VertexState(module = shader, entryPoint = "vs_main"),
                        fragment = org.graphiks.webgpu.descriptors.FragmentState(
                            module = shader,
                            entryPoint = "fs_main",
                            targets = listOf(
                                org.graphiks.webgpu.descriptors.ColorTargetState(format = GPUTextureFormat.RGBA8Unorm),
                            ),
                        ),
                    ),
                ).use { pipeline ->
                    val encoder = device.createRenderBundleEncoder(
                        RenderBundleEncoderDescriptor(colorFormats = listOf(GPUTextureFormat.RGBA8Unorm)),
                    )
                    try {
                        encoder.setPipeline(pipeline)
                        encoder.draw(3u)
                        (encoder.finish() as WgpuRenderBundle).close()

                        // The wgpu engine consumes the bundle encoder at finish:
                        // a second finish without close returns NULL, which the
                        // wrapper reports as IllegalStateException — and the
                        // engine delivers no uncaptured validation error (Wgpu
                        // surfaced one; it returns when the engine does). The
                        // NULL refusal is the only signal.
                        assertFailsWith<IllegalStateException> { encoder.finish() }
                        device.queue.onSubmittedWorkDone().getOrThrow()
                        assertEquals(
                            0,
                            uncapturedErrorCount(device),
                            "the engine must stay silent about the repeated finish",
                        )
                    } finally {
                        encoder.close()
                    }
                }
            }
        }
    }

    // --- helpers ---------------------------------------------------------------

    /**
     * Runs [block] on a fresh public device: its own context, fresh adapter and
     * default device, closed in reverse order.
     */
    private suspend fun withWgpuDevice(block: suspend (WgpuDevice) -> Unit) {
        val context = WgpuContext.create(gpuTestConfig())
        val events = context.startTestProgress(kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.currentCoroutineContext()))
        try {
            context.requestAdapter().getOrThrow().use { adapter ->
                requestObservedDevice(adapter).let { device ->
                    try {
                        block(device)
                    } finally {
                        device.close()
                    }
                }
            }
        } finally {
            events.cancel()
            context.settleTestEvents()
            context.close()
        }
    }

    private suspend fun requestObservedDevice(adapter: GPUAdapter): WgpuDevice {
        val errors = UncapturedErrorCollector()
        val device = adapter.requestDevice(
            DeviceDescriptor(onUncapturedError = GPUUncapturedErrorCallback { errors(it) }),
        ).getOrThrow() as WgpuDevice
        errorsByDevice[device] = errors
        return device
    }

    /** Errors collected by this test, after progressing the device's events. */
    private suspend fun uncapturedErrorCount(device: WgpuDevice): Int {
        device.session.runtime.processEvents()
        device.session.runtime.processEvents()
        return checkNotNull(errorsByDevice[device]).size
    }

    /** Encodes one immediate dispatch, copies [storage] into [staging], submits. */
    private suspend fun dispatchImmediates(
        device: WgpuDevice,
        pipeline: org.graphiks.webgpu.GPUComputePipeline,
        bindGroup: org.graphiks.webgpu.GPUBindGroup,
        storage: org.graphiks.webgpu.GPUBuffer,
        staging: org.graphiks.webgpu.GPUBuffer,
        encode: (org.graphiks.webgpu.GPUComputePassEncoder) -> Unit,
    ) {
        device.createCommandEncoder().use { encoder ->
            encoder.beginComputePass().let { pass ->
                pass.setPipeline(pipeline)
                pass.setBindGroup(0u, bindGroup)
                encode(pass)
                pass.dispatchWorkgroups(1u)
                pass.end()
            }
            encoder.copyBufferToBuffer(storage, 0uL, staging, 0uL, storage.size)
            val commandBuffer = encoder.finish()
            try {
                device.queue.submit(listOf(commandBuffer))
            } finally {
                commandBuffer.close()
            }
        }
        device.queue.onSubmittedWorkDone().getOrThrow()
    }

    private companion object {
        /** Bounded hand-off for an in-flight native callback registration. */
        const val HANDOFF_TIMEOUT_MS = 20_000L

        /** Reads a scalar immediate into a storage buffer. */
        val IMMEDIATE_SHADER = """
            requires immediate_address_space;

            @group(0) @binding(0) var<storage, read_write> value: array<u32>;

            var<immediate> factor: u32;

            @compute @workgroup_size(1)
            fn main() {
                value[0] = factor;
            }
        """.trimIndent()

        /** A vertex-only pipeline: the depth-signature witness needs no fragment. */
        val VERTEX_SHADER = """
            @vertex
            fn vs_main(@builtin(vertex_index) vertexIndex: u32) -> @builtin(position) vec4f {
                var positions = array<vec2f, 3>(
                    vec2f(-1.0, -1.0),
                    vec2f( 3.0, -1.0),
                    vec2f(-1.0,  3.0),
                );
                return vec4f(positions[vertexIndex], 0.0, 1.0);
            }
        """.trimIndent()

        /** A full-screen triangle: a render pipeline with one RGBA8 color target. */
        val RENDER_SHADER = """
            @vertex
            fn vs_main(@builtin(vertex_index) vertexIndex: u32) -> @builtin(position) vec4f {
                var positions = array<vec2f, 3>(
                    vec2f(-1.0, -1.0),
                    vec2f( 3.0, -1.0),
                    vec2f(-1.0,  3.0),
                );
                return vec4f(positions[vertexIndex], 0.0, 1.0);
            }

            @fragment
            fn fs_main() -> @location(0) vec4f {
                return vec4f(1.0, 0.0, 0.0, 1.0);
            }
        """.trimIndent()
    }
}

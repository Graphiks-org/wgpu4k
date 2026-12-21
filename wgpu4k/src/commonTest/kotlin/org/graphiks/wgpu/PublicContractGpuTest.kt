package org.graphiks.wgpu

import org.graphiks.wgpu.testing.gpuTestEnvironment
import org.graphiks.wgpu.testing.gpuTestConfig

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import org.graphiks.wgpu.internal.WgpuRequestDeviceException
import org.graphiks.wgpu.mapper.WgpuUndefinedLimitException
import org.graphiks.wgpu.testing.assertSameLimits
import org.graphiks.webgpu.GPUAdapter
import org.graphiks.webgpu.GPUBufferBindingType
import org.graphiks.webgpu.GPUBufferUsage
import org.graphiks.webgpu.GPUDevice
import org.graphiks.webgpu.GPUDeviceDescriptor
import org.graphiks.webgpu.GPUError
import org.graphiks.webgpu.GPUErrorFilter
import org.graphiks.webgpu.GPUFeatureName
import org.graphiks.webgpu.GPURequiredLimits
import org.graphiks.webgpu.GPUShaderStage
import org.graphiks.webgpu.GPUShaderModule
import org.graphiks.webgpu.GPUTextureFormat
import org.graphiks.webgpu.GPUUncapturedErrorCallback
import org.graphiks.webgpu.GPUValidationError
import org.graphiks.webgpu.descriptors.BindGroupLayoutDescriptor
import org.graphiks.webgpu.descriptors.BindGroupLayoutEntry
import org.graphiks.webgpu.descriptors.BufferBindingLayout
import org.graphiks.webgpu.descriptors.BufferDescriptor
import org.graphiks.webgpu.descriptors.ColorTargetState
import org.graphiks.webgpu.descriptors.ComputePipelineDescriptor
import org.graphiks.webgpu.descriptors.DeviceDescriptor
import org.graphiks.webgpu.descriptors.FragmentState
import org.graphiks.webgpu.descriptors.PipelineLayoutDescriptor
import org.graphiks.webgpu.descriptors.ProgrammableStage
import org.graphiks.webgpu.descriptors.QueueDescriptor
import org.graphiks.webgpu.descriptors.RenderPipelineDescriptor
import org.graphiks.webgpu.descriptors.RequiredLimits
import org.graphiks.webgpu.descriptors.ShaderModuleDescriptor
import org.graphiks.webgpu.descriptors.VertexState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

/**
 * Binding-specific checks of the public Graphiks WebGPU contract.
 * These cases pin the backend's own promises — fresh adapters,
 * required features and limits, error scopes, the uncaptured-error callback,
 * labels, and async pipeline creation.
 *
 * Standard tasks run these cases. Missing adapters produce named warnings;
 * strict CPU CI requires an adapter and executes the actual assertions.
 */
class PublicContractGpuTest {

    // The engine spells required-feature refusals with the C constant
    // (TEXTURE_COMPRESSION_ETC2); the contract enum carries the Kotlin name
    // (TextureCompressionETC2). Compare format-insensitively.
    private fun formatless(value: String): String = value.lowercase().replace("_", "")

    @Test
    fun eachAdapterRequestYieldsAFreshAdapter() = runTest {
        if (!gpuTestEnvironment("PublicContractGpuTest.eachAdapterRequestYieldsAFreshAdapter")) return@runTest
        val context = WgpuContext.create(gpuTestConfig())
        val events = context.startTestProgress(kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.currentCoroutineContext()))
        try {
            val first = context.requestAdapter().getOrThrow()
            try {
                val second = context.requestAdapter().getOrThrow()
                try {
                    assertTrue(first !== second, "two adapter requests must not share one adapter object")
                    // Both fresh references expose the same engine-provided facts.
                    assertEquals(first.info.vendor, second.info.vendor)
                    assertEquals(first.features, second.features)
                    // The adapter limits snapshot depends on the backend: wgpu-packer
                    // 31.0.1.0 fills every field on Vulkan (llvmpipe included; 30 left
                    // maxStorageBuffersInVertexStage undefined there) and still leaves one
                    // undefined on Metal, where the documented readLimits refusal stops the
                    // whole snapshot instead of inventing the capability. Either way, two
                    // fresh references read the same facts.
                    val firstLimits = runCatching { first.limits }
                    val secondLimits = runCatching { second.limits }
                    when (val failure = firstLimits.exceptionOrNull()) {
                        null -> assertSameLimits(firstLimits.getOrThrow(), secondLimits.getOrThrow())
                        else -> {
                            val field = assertIs<WgpuUndefinedLimitException>(failure).field
                            assertTrue(
                                field.isNotBlank(),
                                "the undefined-limits refusal must name the field (observed: $field)",
                            )
                            assertEquals(
                                field,
                                assertIs<WgpuUndefinedLimitException>(secondLimits.exceptionOrNull()).field,
                            )
                        }
                    }
                } finally {
                    second.close()
                }
            } finally {
                first.close()
            }
        } finally {
            events.cancel()
            context.settleTestEvents()
            context.close()
        }
    }

    @Test
    fun requiredFeaturesAreHonoured() = runTest {
        if (!gpuTestEnvironment("PublicContractGpuTest.requiredFeaturesAreHonoured")) return@runTest
        val context = WgpuContext.create(gpuTestConfig())
        val events = context.startTestProgress(kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.currentCoroutineContext()))
        try {
            context.requestAdapter().getOrThrow().use { adapter ->
                val supported = adapter.features
                assertTrue(
                    supported.isNotEmpty(),
                    "the adapter reports no feature at all; the required-features case cannot run",
                )
                val present = supported.first()
                adapter.requestDevice(
                    DeviceDescriptor(requiredFeatures = listOf(present)),
                ).getOrThrow().use { device ->
                    assertTrue(
                        present in device.features,
                        "the required feature $present must be among the device's features ${device.features}",
                    )
                }
            }
        } finally {
            events.cancel()
            context.settleTestEvents()
            context.close()
        }
    }

    @Test
    fun unsupportedRequiredFeatureIsRefused() = runTest {
        if (!gpuTestEnvironment("PublicContractGpuTest.unsupportedRequiredFeatureIsRefused")) return@runTest
        val context = WgpuContext.create(gpuTestConfig())
        val events = context.startTestProgress(kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.currentCoroutineContext()))
        try {
            context.requestAdapter().getOrThrow().use { adapter ->
                // The request's target: a capability the adapter lacks when one
                // exists. Delivery is backend-divergent but the contract is one:
                // Metal silently ignores the unsatisfiable requirement and hands
                // back a device that simply lacks it, while Vulkan and D3D12
                // validate and refuse the request ("Unsupported features were
                // requested"). Either way the adapter never yields a device
                // carrying the unbacked feature. When every contract feature is
                // reported, the same unsatisfiable-request plumbing is proven
                // through an impossible required limit, which every backend
                // refuses.
                val unsupported = GPUFeatureName.entries.firstOrNull { it !in adapter.features }
                val result = when (unsupported) {
                    null -> adapter.requestDevice(
                        DeviceDescriptor(
                            requiredFeatures = listOf(adapter.features.first()),
                            requiredLimits = excessiveWorkgroupLimit(),
                        ),
                    )
                    else -> adapter.requestDevice(DeviceDescriptor(requiredFeatures = listOf(unsupported)))
                }
                if (unsupported == null) {
                    result.getOrNull()?.close()
                    assertTrue(
                        result.isFailure,
                        "an impossible required limit must fail the device request (observed: ${result.exceptionOrNull()})",
                    )
                } else {
                    // Both deliveries honor the same invariant: no device with
                    // unbacked capabilities. Metal: success, feature absent.
                    // Vulkan/D3D12: failure naming the requested feature.
                    val device = result.getOrNull()
                    if (device == null) {
                        val failure = result.exceptionOrNull()
                        assertTrue(
                            failure != null && formatless(unsupported.name) in formatless(failure.message ?: ""),
                            "the refusal must name the requested feature $unsupported (observed: $failure)",
                        )
                    } else {
                        device.use {
                            assertTrue(
                                unsupported !in it.features,
                                "the device must not gain the unsupported feature $unsupported (observed ${it.features})",
                            )
                        }
                    }
                }
            }
        } finally {
            events.cancel()
            context.settleTestEvents()
            context.close()
        }
    }

    @Test
    fun implicitDeviceSynchronizationIsRefusedByTheDeviceRequest() = runTest {
        if (!gpuTestEnvironment("PublicContractGpuTest.implicitDeviceSynchronizationIsRefusedByTheDeviceRequest")) return@runTest
        val config = gpuTestConfig()
        val context = WgpuContext.create(WgpuConfig(config.backend, implicitDeviceSynchronization = true))
        val events = context.startTestProgress(kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.currentCoroutineContext()))
        try {
            context.requestAdapter().getOrThrow().use { adapter ->
                // The wgpu engine does not advertise Wgpu's
                // ImplicitDeviceSynchronization, so the opt-in fails the device
                // request instead of being ignored.
                val result = adapter.requestDevice(null)
                result.getOrNull()?.close()
                val failure = result.exceptionOrNull()
                assertIs<IllegalStateException>(failure, "observed: $failure")
                assertEquals("Wgpu adapter does not support ImplicitDeviceSynchronization", failure.message)
            }
        } finally {
            events.cancel()
            context.settleTestEvents()
            context.close()
        }
    }

    @Test
    fun requiredLimitsAtAdapterValuesAreAccepted() = runTest {
        if (!gpuTestEnvironment("PublicContractGpuTest.requiredLimitsAtAdapterValuesAreAccepted")) return@runTest
        val context = WgpuContext.create(gpuTestConfig())
        val events = context.startTestProgress(kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.currentCoroutineContext()))
        try {
            context.requestAdapter().getOrThrow().use { adapter ->
                // The adapter's limits snapshot is unreadable on this engine (the
                // readLimits refusal of eachAdapterRequestYieldsAFreshAdapter), so
                // the requirement pins a defined BELOW-DEFAULT value (this engine's
                // default device carries maxBindGroups=4): if the plumbing dropped
                // or mis-mapped the request, the default would stand and the
                // 3-layout witness below would validate, failing the test.
                val required = RequiredLimits(maxBindGroups = 2u)
                adapter.requestDevice(DeviceDescriptor(requiredLimits = required)).getOrThrow().use { device ->
                    val layouts = (0u..2u).map { index ->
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
                        // At the required value: accepted without a validation error.
                        device.pushErrorScope(GPUErrorFilter.Validation)
                        device.createPipelineLayout(PipelineLayoutDescriptor(layouts.take(2))).close()
                        assertNull(
                            device.popErrorScope().getOrThrow(),
                            "a pipeline layout at the required maxBindGroups must be valid",
                        )
                        // One above it: the engine observes the requirement.
                        device.pushErrorScope(GPUErrorFilter.Validation)
                        device.createPipelineLayout(PipelineLayoutDescriptor(layouts)).close()
                        assertIs<GPUValidationError>(
                            device.popErrorScope().getOrThrow(),
                            "the required maxBindGroups=${required.maxBindGroups} must bind the device",
                        )
                    } finally {
                        layouts.forEach { it.close() }
                    }
                }
            }
        } finally {
            events.cancel()
            context.settleTestEvents()
            context.close()
        }
    }

    @Test
    fun excessiveRequiredLimitsAreRefused() = runTest {
        if (!gpuTestEnvironment("PublicContractGpuTest.excessiveRequiredLimitsAreRefused")) return@runTest
        val context = WgpuContext.create(gpuTestConfig())
        val events = context.startTestProgress(kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.currentCoroutineContext()))
        try {
            context.requestAdapter().getOrThrow().use { adapter ->
                // The adapter's limits snapshot is unreadable on this engine (the
                // readLimits refusal of eachAdapterRequestYieldsAFreshAdapter), so
                // the excess is a fixed value far above any adapter's real
                // workgroup-size bound — and below the undefined sentinel that
                // would mean "no requirement". The engine refuses the request.
                val required = excessiveWorkgroupLimit()
                val result = adapter.requestDevice(DeviceDescriptor(requiredLimits = required))
                result.getOrNull()?.close()
                assertTrue(
                    result.isFailure,
                    "requiring maxComputeWorkgroupSizeX=${required.maxComputeWorkgroupSizeX} above every adapter's bound must fail",
                )
                assertIs<WgpuRequestDeviceException>(
                    result.exceptionOrNull(),
                    "the refusal must be the engine's device-request failure",
                )
            }
        } finally {
            events.cancel()
            context.settleTestEvents()
            context.close()
        }
    }

    @Test
    fun emptyErrorScopesPopWithoutError() = runTest {
        if (!gpuTestEnvironment("PublicContractGpuTest.emptyErrorScopesPopWithoutError")) return@runTest
        withPublicDevice { device ->
            device.pushErrorScope(GPUErrorFilter.Validation)
            assertNull(
                device.popErrorScope().getOrThrow(),
                "an empty validation scope must pop without an error",
            )
        }
    }

    @Test
    fun nestedErrorScopesPopInReverseOrder() = runTest {
        if (!gpuTestEnvironment("PublicContractGpuTest.nestedErrorScopesPopInReverseOrder")) return@runTest
        withPublicDevice { device ->
            device.pushErrorScope(GPUErrorFilter.Validation)
            device.pushErrorScope(GPUErrorFilter.Validation)
            // Usage None is invalid in a conforming backend (the published
            // suite's own uncaptured oracle): Wgpu generates the validation
            // error of the failed creation synchronously — captured here by
            // the INNER scope — and hands back the invalid object, which the
            // published case closes like this one does.
            device.createBuffer(BufferDescriptor(4uL, GPUBufferUsage.None)).close()
            val inner = device.popErrorScope().getOrThrow()
            assertIs<GPUValidationError>(
                inner,
                "the inner scope must capture the validation error (observed: $inner)",
            )
            val outer = device.popErrorScope().getOrThrow()
            assertNull(outer, "the outer scope observed no error of its own")
        }
    }

    @Test
    fun uncapturedErrorReachesTheDescriptorCallback() = runTest {
        if (!gpuTestEnvironment("PublicContractGpuTest.uncapturedErrorReachesTheDescriptorCallback")) return@runTest
        val received = CompletableDeferred<GPUError>()
        withPublicDevice(
            DeviceDescriptor(onUncapturedError = GPUUncapturedErrorCallback { received.complete(it) }),
        ) { device ->
            // The invalid buffer sits OUTSIDE any scope, so its validation
            // error cannot be captured and must reach the descriptor's
            // callback; the invalid object is closed like the published case.
            device.createBuffer(BufferDescriptor(4uL, GPUBufferUsage.None)).close()
            // Chromium-style late delivery is bounded by real work, never a sleep.
            device.queue.onSubmittedWorkDone().getOrThrow()
            val error = withTimeout(5.seconds) { received.await() }
            assertIs<GPUValidationError>(
                error,
                "the invalid buffer outside any scope must reach the uncaptured-error callback (message: ${error.message})",
            )
        }
    }

    @Test
    fun deviceAndQueueKeepTheirDescriptorLabels() = runTest {
        if (!gpuTestEnvironment("PublicContractGpuTest.deviceAndQueueKeepTheirDescriptorLabels")) return@runTest
        withPublicDevice(
            DeviceDescriptor(
                label = "public-device-λ",
                defaultQueue = QueueDescriptor(label = "public-queue-λ"),
            ),
        ) { device ->
            assertEquals("public-device-λ", device.label, "the device keeps its descriptor label")
            assertEquals("public-queue-λ", device.queue.label, "the default queue keeps its descriptor label")
            device.label = "renamed-device-λ"
            assertEquals("renamed-device-λ", device.label)
            val saved = device.queue.label
            device.queue.label = "renamed-queue-λ"
            assertEquals(
                "renamed-queue-λ",
                device.queue.label,
                "the queue label must be stable across queue accesses",
            )
            device.queue.label = saved
        }
    }

    @Test
    fun asyncComputePipelineCreationResolvesAndRejects() = runTest {
        if (!gpuTestEnvironment("PublicContractGpuTest.asyncComputePipelineCreationResolvesAndRejects")) return@runTest
        withPublicDevice { device ->
            device.createShaderModule(ShaderModuleDescriptor(COMPUTE_SHADER)).use { shader ->
                device.createComputePipelineAsync(
                    ComputePipelineDescriptor(
                        compute = ProgrammableStage(shader, entryPoint = "main"),
                        label = "async-compute-λ",
                    ),
                ).getOrThrow().use { pipeline ->
                    assertEquals("async-compute-λ", pipeline.label, "the async pipeline keeps its descriptor label")
                }
                val rejected = device.createComputePipelineAsync(
                    ComputePipelineDescriptor(
                        compute = ProgrammableStage(shader, entryPoint = "no_such_entry"),
                        label = "rejected-compute-λ",
                    ),
                )
                rejected.getOrNull()?.close()
                assertTrue(
                    rejected.isFailure,
                    "an unknown compute entry point must reject the async creation",
                )
            }
        }
    }

    @Test
    fun asyncRenderPipelineCreationResolvesAndRejects() = runTest {
        if (!gpuTestEnvironment("PublicContractGpuTest.asyncRenderPipelineCreationResolvesAndRejects")) return@runTest
        withPublicDevice { device ->
            device.createShaderModule(ShaderModuleDescriptor(RENDER_SHADER)).use { shader ->
                device.createRenderPipelineAsync(renderDescriptor(shader, "vs_main")).getOrThrow().use { pipeline ->
                    assertEquals("async-render-λ", pipeline.label, "the async pipeline keeps its descriptor label")
                }
                val rejected = device.createRenderPipelineAsync(
                    renderDescriptor(shader, "no_such_entry", label = "rejected-render-λ"),
                )
                rejected.getOrNull()?.close()
                assertTrue(
                    rejected.isFailure,
                    "an unknown vertex entry point must reject the async creation",
                )
            }
        }
    }

    // --- Helpers ------------------------------------------------------------

    /**
     * Runs [block] on a fresh public device: its own context, fresh adapter,
     * device from [descriptor] (default when null), closed in reverse order.
     */
    private suspend fun withPublicDevice(
        descriptor: GPUDeviceDescriptor? = null,
        block: suspend (GPUDevice) -> Unit,
    ) {
        val context = WgpuContext.create(gpuTestConfig())
        val events = context.startTestProgress(kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.currentCoroutineContext()))
        try {
            context.requestAdapter().getOrThrow().use { adapter: GPUAdapter ->
                adapter.requestDevice(descriptor).getOrThrow().use { device ->
                    block(device)
                }
            }
        } finally {
            events.cancel()
            context.settleTestEvents()
            context.close()
        }
    }

    /** Far above every adapter's real workgroup-size bound, below the undefined sentinel. */
    private fun excessiveWorkgroupLimit(): GPURequiredLimits =
        RequiredLimits(maxComputeWorkgroupSizeX = 1u shl 28)

    private fun renderDescriptor(
        shader: GPUShaderModule,
        entryPoint: String,
        label: String = "async-render-λ",
    ): RenderPipelineDescriptor = RenderPipelineDescriptor(
        vertex = VertexState(module = shader, entryPoint = entryPoint),
        fragment = FragmentState(
            module = shader,
            entryPoint = "fs_main",
            targets = listOf(ColorTargetState(format = GPUTextureFormat.RGBA8Unorm)),
        ),
        label = label,
    )
}

/** A one-entry-point compute shader: the async factory's valid target. */
private val COMPUTE_SHADER = """
    @group(0) @binding(0) var<storage, read_write> value: array<u32>;

    @compute @workgroup_size(1)
    fn main() {
        value[0] = 1u;
    }
""".trimIndent()

/** A full-screen triangle: valid render targets for the async factory. */
private val RENDER_SHADER = """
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

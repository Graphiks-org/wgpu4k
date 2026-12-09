package org.graphiks.bench

import kotlinx.coroutines.runBlocking
import org.graphiks.wgpu.WgpuBackend
import org.graphiks.wgpu.WgpuConfig
import org.graphiks.wgpu.WgpuContext
import org.graphiks.webgpu.ArrayBuffer
import org.graphiks.webgpu.GPUAddressMode
import org.graphiks.webgpu.GPUBufferUsage
import org.graphiks.webgpu.GPUBufferBindingType
import org.graphiks.webgpu.GPUBlendFactor
import org.graphiks.webgpu.GPUDevice
import org.graphiks.webgpu.GPUError
import org.graphiks.webgpu.GPUFeatureName
import org.graphiks.webgpu.GPUFilterMode
import org.graphiks.webgpu.GPULoadOp
import org.graphiks.webgpu.GPUMapMode
import org.graphiks.webgpu.GPUPowerPreference
import org.graphiks.webgpu.GPUQuerySet
import org.graphiks.webgpu.GPUQueryType
import org.graphiks.webgpu.GPUQueue
import org.graphiks.webgpu.GPUSamplerBindingType
import org.graphiks.webgpu.GPUShaderStage
import org.graphiks.webgpu.GPUStoreOp
import org.graphiks.webgpu.GPUTextureFormat
import org.graphiks.webgpu.GPUTextureSampleType
import org.graphiks.webgpu.GPUTextureUsage
import org.graphiks.webgpu.GPUTextureView
import org.graphiks.webgpu.GPUVertexFormat
import org.graphiks.webgpu.descriptors.BindGroupDescriptor
import org.graphiks.webgpu.descriptors.BindGroupEntry
import org.graphiks.webgpu.descriptors.BindGroupLayoutDescriptor
import org.graphiks.webgpu.descriptors.BindGroupLayoutEntry
import org.graphiks.webgpu.descriptors.BlendComponent
import org.graphiks.webgpu.descriptors.BlendState
import org.graphiks.webgpu.descriptors.BufferBinding
import org.graphiks.webgpu.descriptors.BufferBindingLayout
import org.graphiks.webgpu.descriptors.BufferDescriptor
import org.graphiks.webgpu.descriptors.Color
import org.graphiks.webgpu.descriptors.ColorTargetState
import org.graphiks.webgpu.descriptors.DeviceDescriptor
import org.graphiks.webgpu.descriptors.Extent3D
import org.graphiks.webgpu.descriptors.FragmentState
import org.graphiks.webgpu.descriptors.PipelineLayoutDescriptor
import org.graphiks.webgpu.descriptors.QuerySetDescriptor
import org.graphiks.webgpu.descriptors.RenderPassColorAttachment
import org.graphiks.webgpu.descriptors.RenderPassDescriptor
import org.graphiks.webgpu.descriptors.RenderPassTimestampWrites
import org.graphiks.webgpu.descriptors.RenderPipelineDescriptor
import org.graphiks.webgpu.descriptors.RequestAdapterOptions
import org.graphiks.webgpu.descriptors.SamplerBindingLayout
import org.graphiks.webgpu.descriptors.SamplerDescriptor
import org.graphiks.webgpu.descriptors.ShaderModuleDescriptor
import org.graphiks.webgpu.descriptors.TexelCopyBufferLayout
import org.graphiks.webgpu.descriptors.TexelCopyTextureInfo
import org.graphiks.webgpu.descriptors.TextureBindingLayout
import org.graphiks.webgpu.descriptors.TextureDescriptor
import org.graphiks.webgpu.descriptors.TextureViewDescriptor
import org.graphiks.webgpu.descriptors.VertexAttribute
import org.graphiks.webgpu.descriptors.VertexBufferLayout
import org.graphiks.webgpu.descriptors.VertexState
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import java.util.Random
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import java.util.concurrent.locks.LockSupport
import kotlin.concurrent.thread
import kotlin.math.roundToLong

/**
 * Stacked layers versus one shared texture: per-frame cost of presenting the
 * same scene through N GPU-backed views.
 *
 * - A (layers):   N render passes per frame — each layer texture renders the
 *                 whole scene (clear + 400 instanced textured quads).
 * - B1 (compose): 1 scene pass into a shared texture, then N fullscreen
 *                 compose draw passes, one per layer texture.
 * - B2 (copy):    1 scene pass into a shared texture, then N
 *                 copyTextureToTexture blits, one per layer texture.
 *
 * Everything runs offscreen (no surface, no present): this is the cost of
 * producing N view textures per frame, not of the OS compositor.
 *
 * Protocol: per config, 3 repeats of warmup + measured frames; the summary
 * pools all repeats' samples (per-repeat rows are printed along the way).
 *
 * Timing modes:
 * - sync:     submit, then wait for the queue every frame — per-frame round trip.
 * - pipelined: submit and keep going, draining every 32 frames outside the
 *              timed window — throughput frame time (encode + submit).
 * - gpu:      render-pass timestamp queries over 60 frames, resolved once.
 *
 * Env knobs: WGPU_BENCH_BACKEND (Metal|Vulkan), WGPU_BENCH_SIZES ("2,4,8"),
 * WGPU_BENCH_QUADS, WGPU_BENCH_WIDTH, WGPU_BENCH_HEIGHT, WGPU_BENCH_REPEATS,
 * WGPU_BENCH_MEASURED, WGPU_BENCH_WARMUP.
 */

// ---------- scene / protocol constants ----------

val WIDTH = System.getenv("WGPU_BENCH_WIDTH")?.toIntOrNull() ?: 800
val HEIGHT = System.getenv("WGPU_BENCH_HEIGHT")?.toIntOrNull() ?: 600
val QUADS = System.getenv("WGPU_BENCH_QUADS")?.toIntOrNull() ?: 400
val WARMUP = System.getenv("WGPU_BENCH_WARMUP")?.toIntOrNull() ?: 60
val MEASURED = System.getenv("WGPU_BENCH_MEASURED")?.toIntOrNull() ?: 300
val REPEATS = System.getenv("WGPU_BENCH_REPEATS")?.toIntOrNull() ?: 3
val LAYER_COUNTS: List<Int> =
    System.getenv("WGPU_BENCH_SIZES")?.split(',')?.map { it.trim().toInt() } ?: listOf(2, 4, 8)
const val RING = 64 // uniform/bind-group ring depth; must exceed the drain window
const val DRAIN_EVERY = 32
const val TIMESTAMP_FRAMES = 60

const val INSTANCE_STRIDE_FLOATS = 9 // center.xy, halfSize.xy, phase, tint.rgba
const val INSTANCE_STRIDE_BYTES = INSTANCE_STRIDE_FLOATS * 4

enum class Approach(val label: String) {
    Layers("A layers"),
    SharedCompose("B1 shared+compose"),
    SharedCopy("B2 shared+copy"),
}

// ---------- shaders ----------

val SCENE_SHADER = """
    struct Frame {
        t: f32,
        pad0: f32,
        pad1: f32,
        pad2: f32,
    }
    @group(0) @binding(0) var<uniform> frame: Frame;
    @group(0) @binding(1) var src: texture_2d<f32>;
    @group(0) @binding(2) var srcSampler: sampler;

    @vertex
    fn vs_main(
        @builtin(vertex_index) vi: u32,
        @location(0) center: vec2f,
        @location(1) halfSize: vec2f,
        @location(2) phase: f32,
        @location(3) tint: vec4f,
    ) -> VSOut {
        var corners = array<vec2f, 6>(
            vec2f(-1.0, -1.0), vec2f(1.0, -1.0), vec2f(-1.0, 1.0),
            vec2f(-1.0, 1.0), vec2f(1.0, -1.0), vec2f(1.0, 1.0),
        );
        let corner = corners[vi];
        let a = frame.t * 0.8 + phase;
        let ca = cos(a);
        let sa = sin(a);
        let rotated = vec2f(
            ca * corner.x * halfSize.x - sa * corner.y * halfSize.y,
            sa * corner.x * halfSize.x + ca * corner.y * halfSize.y,
        );
        var out: VSOut;
        out.position = vec4f(center + rotated, 0.0, 1.0);
        out.uv = corner * 0.5 + vec2f(0.5, 0.5);
        out.tint = tint;
        return out;
    }

    struct VSOut {
        @builtin(position) position: vec4f,
        @location(0) uv: vec2f,
        @location(1) tint: vec4f,
    }

    @fragment
    fn fs_main(in: VSOut) -> @location(0) vec4f {
        let texel = textureSample(src, srcSampler, in.uv);
        return texel * in.tint;
    }
""".trimIndent()

val COMPOSE_SHADER = """
    @group(0) @binding(0) var src: texture_2d<f32>;
    @group(0) @binding(1) var srcSampler: sampler;

    @vertex
    fn vs_main(@builtin(vertex_index) vi: u32) -> @builtin(position) vec4f {
        var corners = array<vec2f, 3>(
            vec2f(-1.0, -1.0), vec2f(3.0, -1.0), vec2f(-1.0, 3.0),
        );
        return vec4f(corners[vi], 0.0, 1.0);
    }

    @fragment
    fn fs_main(@builtin(position) pos: vec4f) -> @location(0) vec4f {
        let uv = pos.xy / vec2f($WIDTH.0, $HEIGHT.0);
        return textureSample(src, srcSampler, uv);
    }
""".trimIndent()

// ---------- stats ----------

class Stats(val samplesMicros: LongArray) {
    val median: Double
    val p95: Double
    val mean: Double
    val min: Double

    init {
        val sorted = samplesMicros.sortedArray()
        fun at(fraction: Double): Double {
            val index = (fraction * (sorted.size - 1)).roundToLong().toInt()
            return sorted[index] / 1000.0
        }
        median = at(0.5)
        p95 = at(0.95)
        mean = sorted.average() / 1000.0
        min = sorted.first() / 1000.0
    }
}

// ---------- benchmark ----------

fun main(): Unit = runBlocking {
    Locale.setDefault(Locale.ROOT)
    val backend = WgpuBackend.valueOf(System.getenv("WGPU_BENCH_BACKEND") ?: "Metal")

    println("# perf-layers bench")
    println("# scene: $QUADS instanced textured quads, ${WIDTH}x$HEIGHT RGBA8Unorm, animated (time uniform), alpha-blended")
    println("# protocol: warmup=$WARMUP measured=$MEASURED repeats=$REPEATS (pooled ${REPEATS * MEASURED} samples), N=$LAYER_COUNTS")
    println("# backend: $backend")

    val context = WgpuContext.create(WgpuConfig(backend))
    // Callbacks settle only through processEvents(); one pump thread owns every
    // call so the measured thread never races it.
    val pumping = AtomicBoolean(true)
    val failure = AtomicReference<Throwable?>()
    val pump = thread(start = true, isDaemon = true, name = "wgpu-event-pump") {
        while (pumping.get()) {
            try {
                context.processEvents()
            } catch (callbackFailure: Throwable) {
                // Callback deliveries must never kill the pump; record and keep going.
                failure.compareAndSet(null, callbackFailure)
            }
            LockSupport.parkNanos(50_000)
        }
    }

    var adapter: org.graphiks.webgpu.GPUAdapter? = null
    var device: GPUDevice? = null
    try {
        val requested = context.requestAdapter(
            RequestAdapterOptions(powerPreference = GPUPowerPreference.HighPerformance),
        ).getOrThrow()
        adapter = requested
        val info = requested.info
        println("# adapter: vendor=${info.vendor} device=${info.device} architecture=${info.architecture} fallback=${info.isFallbackAdapter}")

        val timestampFeature = GPUFeatureName.TimestampQuery in requested.features
        if (!timestampFeature) println("# timestamps: not offered by adapter; gpu mode skipped")

        val opened = requested.requestDevice(
            DeviceDescriptor(
                label = "perf-layers-bench",
                requiredFeatures = if (timestampFeature) listOf(GPUFeatureName.TimestampQuery) else emptyList(),
                onUncapturedError = { error: GPUError ->
                    failure.compareAndSet(null, IllegalStateException("uncaptured GPU error: ${error.message}"))
                },
            ),
        ).getOrThrow()
        device = opened
        val queue = opened.queue

        val bench = Bench(opened, queue, timestampFeature, failure)
        bench.run()

        queue.onSubmittedWorkDone().getOrThrow()
        bench.closeResources()
    } finally {
        pumping.set(false)
        pump.join(2_000)
        // The context refuses to close while children are open: close device
        // and adapter first, settling their teardown callbacks on the way.
        runCatching { context.processEvents() }
        device?.let { runCatching { it.close() } }
        runCatching { context.processEvents() }
        adapter?.let { runCatching { it.close() } }
        runCatching { context.processEvents() }
        runCatching { context.close() }
    }
    failure.get()?.let { throw IllegalStateException("run had failures", it) }
}

private class Bench(
    private val device: GPUDevice,
    private val queue: GPUQueue,
    private val timestampsSupported: Boolean,
    private val failure: AtomicReference<Throwable?>,
) {
    // --- static resources ---------------------------------------------------

    private val checker = device.createTexture(
        TextureDescriptor(
            size = Extent3D(width = 64u, height = 64u),
            format = GPUTextureFormat.RGBA8Unorm,
            usage = GPUTextureUsage.TextureBinding or GPUTextureUsage.CopyDst,
            label = "checker",
        ),
    )
    private val sampler = device.createSampler(
        SamplerDescriptor(
            addressModeU = GPUAddressMode.ClampToEdge,
            addressModeV = GPUAddressMode.ClampToEdge,
            magFilter = GPUFilterMode.Linear,
            minFilter = GPUFilterMode.Linear,
        ),
    )
    private val instanceBuffer = device.createBuffer(
        BufferDescriptor(
            size = (QUADS * INSTANCE_STRIDE_BYTES).toULong(),
            usage = GPUBufferUsage.Vertex or GPUBufferUsage.CopyDst,
            label = "instances",
        ),
    )
    private val uniformRing = Array(RING) {
        device.createBuffer(
            BufferDescriptor(size = 16uL, usage = GPUBufferUsage.Uniform or GPUBufferUsage.CopyDst, label = "frame-$it"),
        )
    }
    private val checkerView = checker.createView(TextureViewDescriptor(label = "checker-view"))
    private val sharedTexture = device.createTexture(
        TextureDescriptor(
            size = Extent3D(width = WIDTH.toUInt(), height = HEIGHT.toUInt()),
            format = GPUTextureFormat.RGBA8Unorm,
            usage = GPUTextureUsage.RenderAttachment or GPUTextureUsage.TextureBinding or GPUTextureUsage.CopySrc,
            label = "shared-scene",
        ),
    )
    private val sharedView = sharedTexture.createView(TextureViewDescriptor(label = "shared-view"))

    private val sceneLayout = device.createBindGroupLayout(
        BindGroupLayoutDescriptor(
            entries = listOf(
                BindGroupLayoutEntry(binding = 0u, visibility = GPUShaderStage.Vertex, buffer = BufferBindingLayout(type = GPUBufferBindingType.Uniform)),
                BindGroupLayoutEntry(binding = 1u, visibility = GPUShaderStage.Fragment, texture = TextureBindingLayout(sampleType = GPUTextureSampleType.Float)),
                BindGroupLayoutEntry(binding = 2u, visibility = GPUShaderStage.Fragment, sampler = SamplerBindingLayout(type = GPUSamplerBindingType.Filtering)),
            ),
            label = "scene-layout",
        ),
    )
    private val composeLayout = device.createBindGroupLayout(
        BindGroupLayoutDescriptor(
            entries = listOf(
                BindGroupLayoutEntry(binding = 0u, visibility = GPUShaderStage.Fragment, texture = TextureBindingLayout(sampleType = GPUTextureSampleType.Float)),
                BindGroupLayoutEntry(binding = 1u, visibility = GPUShaderStage.Fragment, sampler = SamplerBindingLayout(type = GPUSamplerBindingType.Filtering)),
            ),
            label = "compose-layout",
        ),
    )
    // One bind group per ring slot so a frame never rebinds a uniform the GPU
    // may still be reading from a previous frame.
    private val sceneBindGroups: List<org.graphiks.webgpu.GPUBindGroup> = uniformRing.map { uniform ->
        device.createBindGroup(
            BindGroupDescriptor(
                layout = sceneLayout,
                entries = listOf(
                    BindGroupEntry(binding = 0u, resource = BufferBinding(uniform)),
                    BindGroupEntry(binding = 1u, resource = checkerView),
                    BindGroupEntry(binding = 2u, resource = sampler),
                ),
                label = "scene-bind",
            ),
        )
    }
    private val composeBindGroup = device.createBindGroup(
        BindGroupDescriptor(
            layout = composeLayout,
            entries = listOf(
                BindGroupEntry(binding = 0u, resource = sharedView),
                BindGroupEntry(binding = 1u, resource = sampler),
            ),
            label = "compose-bind",
        ),
    )

    private val shader = device.createShaderModule(ShaderModuleDescriptor(SCENE_SHADER, label = "scene"))
    private val composeShader = device.createShaderModule(ShaderModuleDescriptor(COMPOSE_SHADER, label = "compose"))

    private val scenePipeline = device.createRenderPipeline(
        RenderPipelineDescriptor(
            vertex = VertexState(
                module = shader,
                entryPoint = "vs_main",
                buffers = listOf(
                    VertexBufferLayout(
                        arrayStride = INSTANCE_STRIDE_BYTES.toULong(),
                        attributes = listOf(
                            VertexAttribute(format = GPUVertexFormat.Float32x2, offset = 0uL, shaderLocation = 0u),
                            VertexAttribute(format = GPUVertexFormat.Float32x2, offset = 8uL, shaderLocation = 1u),
                            VertexAttribute(format = GPUVertexFormat.Float32, offset = 16uL, shaderLocation = 2u),
                            VertexAttribute(format = GPUVertexFormat.Float32x4, offset = 20uL, shaderLocation = 3u),
                        ),
                    ),
                ),
            ),
            fragment = FragmentState(
                module = shader,
                entryPoint = "fs_main",
                targets = listOf(
                    ColorTargetState(
                        format = GPUTextureFormat.RGBA8Unorm,
                        blend = BlendState(
                            color = BlendComponent(srcFactor = GPUBlendFactor.SrcAlpha, dstFactor = GPUBlendFactor.OneMinusSrcAlpha),
                            alpha = BlendComponent(srcFactor = GPUBlendFactor.One, dstFactor = GPUBlendFactor.OneMinusSrcAlpha),
                        ),
                    ),
                ),
            ),
            layout = device.createPipelineLayout(PipelineLayoutDescriptor(bindGroupLayouts = listOf(sceneLayout))),
            label = "scene-pipeline",
        ),
    )
    private val composePipeline = device.createRenderPipeline(
        RenderPipelineDescriptor(
            vertex = VertexState(module = composeShader, entryPoint = "vs_main"),
            fragment = FragmentState(
                module = composeShader,
                entryPoint = "fs_main",
                targets = listOf(
                    ColorTargetState(
                        format = GPUTextureFormat.RGBA8Unorm,
                        blend = BlendState(
                            color = BlendComponent(srcFactor = GPUBlendFactor.SrcAlpha, dstFactor = GPUBlendFactor.OneMinusSrcAlpha),
                            alpha = BlendComponent(srcFactor = GPUBlendFactor.One, dstFactor = GPUBlendFactor.OneMinusSrcAlpha),
                        ),
                    ),
                ),
            ),
            layout = device.createPipelineLayout(PipelineLayoutDescriptor(bindGroupLayouts = listOf(composeLayout))),
            label = "compose-pipeline",
        ),
    )

    private val CLOSEABLES: List<AutoCloseable> by lazy {
        buildList {
            add(shader); add(composeShader); add(scenePipeline); add(composePipeline)
            add(sceneLayout); add(composeLayout); add(composeBindGroup)
            add(checkerView); add(sharedView); add(sharedTexture)
            add(checker); add(sampler); add(instanceBuffer)
            addAll(sceneBindGroups); addAll(uniformRing)
        }
    }

    /** Releases every static resource; call after the last frame has settled. */
    fun closeResources() {
        CLOSEABLES.forEach { runCatching { it.close() } }
    }

    init {
        uploadStaticData()
    }

    private fun uploadStaticData() {
        // 8x8-block checker with a varying alpha so blending does real work.
        val bytes = ByteArray(64 * 64 * 4)
        for (y in 0 until 64) {
            for (x in 0 until 64) {
                val on = ((x / 8) + (y / 8)) % 2 == 0
                val i = (y * 64 + x) * 4
                bytes[i] = if (on) 0xE0.toByte() else 0x40
                bytes[i + 1] = if (on) 0x60.toByte() else 0xA0.toByte()
                bytes[i + 2] = if (on) 0x20.toByte() else 0xE0.toByte()
                bytes[i + 3] = (150 + ((x + y) % 2) * 100).toByte()
            }
        }
        queue.writeTexture(
            TexelCopyTextureInfo(texture = checker),
            ArrayBuffer.of(bytes),
            TexelCopyBufferLayout(bytesPerRow = 256u, rowsPerImage = 64u),
            Extent3D(width = 64u, height = 64u),
        )
        val random = Random(42)
        val instances = FloatArray(QUADS * INSTANCE_STRIDE_FLOATS)
        for (q in 0 until QUADS) {
            val gridX = q % 20
            val gridY = q / 20
            val o = q * INSTANCE_STRIDE_FLOATS
            instances[o + 0] = (gridX + 0.5f) * WIDTH / 20f + (random.nextFloat() - 0.5f) * 18f
            instances[o + 1] = (gridY + 0.5f) * HEIGHT / 20f + (random.nextFloat() - 0.5f) * 18f
            instances[o + 2] = 18f + random.nextFloat() * 22f
            instances[o + 3] = 18f + random.nextFloat() * 22f
            instances[o + 4] = random.nextFloat() * (2f * Math.PI.toFloat())
            instances[o + 5] = random.nextFloat()
            instances[o + 6] = random.nextFloat() * 0.5f + 0.5f
            instances[o + 7] = random.nextFloat() * 0.5f + 0.5f
            instances[o + 8] = 0.6f + random.nextFloat() * 0.4f
        }
        queue.writeBuffer(instanceBuffer, 0uL, ArrayBuffer.of(instances), 0uL, null)
    }

    // --- layers per config ---------------------------------------------------

    private class Layers(val textures: List<org.graphiks.webgpu.GPUTexture>, val views: List<GPUTextureView>) : java.io.Closeable {
        override fun close() {
            views.forEach { it.close() }
            textures.forEach { it.close() }
        }
    }

    private fun createLayers(n: Int): Layers {
        val textures = (0 until n).map {
            device.createTexture(
                TextureDescriptor(
                    size = Extent3D(width = WIDTH.toUInt(), height = HEIGHT.toUInt()),
                    format = GPUTextureFormat.RGBA8Unorm,
                    usage = GPUTextureUsage.RenderAttachment or GPUTextureUsage.CopyDst,
                    label = "layer-$it",
                ),
            )
        }
        val views = textures.map { it.createView(TextureViewDescriptor(label = "layer-view")) }
        return Layers(textures, views)
    }

    // --- frame encoding -------------------------------------------------------

    private fun encodeFrame(
        approach: Approach,
        layers: Layers,
        frameIndex: Int,
        querySet: GPUQuerySet?,
        queryCursor: IntArray,
    ): Int {
        // One uniform write per frame on a deep ring so the CPU never writes a
        // buffer that may still be in flight (ring 64 >> drain window 32).
        val slot = frameIndex % RING
        val time = frameIndex / 60f
        queue.writeBuffer(uniformRing[slot], 0uL, ArrayBuffer.of(floatArrayOf(time, 0f, 0f, 0f)), 0uL, null)
        val sceneBindGroup = sceneBindGroups[slot]

        val encoder = device.createCommandEncoder()
        try {
            fun timestamps(): RenderPassTimestampWrites? {
                querySet ?: return null
                val begin = queryCursor[0]
                queryCursor[0] += 2
                return RenderPassTimestampWrites(
                    querySet = querySet,
                    beginningOfPassWriteIndex = begin.toUInt(),
                    endOfPassWriteIndex = (begin + 1).toUInt(),
                )
            }
            when (approach) {
                Approach.Layers -> for (view in layers.views) {
                    val pass = encoder.beginRenderPass(
                        RenderPassDescriptor(
                            colorAttachments = listOf(
                                RenderPassColorAttachment(view = view, loadOp = GPULoadOp.Clear, storeOp = GPUStoreOp.Store, clearValue = CLEAR),
                            ),
                            timestampWrites = timestamps(),
                            label = "scene-into-layer",
                        ),
                    )
                    pass.setPipeline(scenePipeline)
                    pass.setBindGroup(0u, sceneBindGroup, emptyList())
                    pass.setVertexBuffer(0u, instanceBuffer)
                    pass.draw(6u, QUADS.toUInt())
                    pass.end()
                }

                Approach.SharedCompose -> {
                    val scenePass = encoder.beginRenderPass(
                        RenderPassDescriptor(
                            colorAttachments = listOf(
                                RenderPassColorAttachment(view = sharedView, loadOp = GPULoadOp.Clear, storeOp = GPUStoreOp.Store, clearValue = CLEAR),
                            ),
                            timestampWrites = timestamps(),
                            label = "scene-into-shared",
                        ),
                    )
                    scenePass.setPipeline(scenePipeline)
                    scenePass.setBindGroup(0u, sceneBindGroup, emptyList())
                    scenePass.setVertexBuffer(0u, instanceBuffer)
                    scenePass.draw(6u, QUADS.toUInt())
                    scenePass.end()
                    for (view in layers.views) {
                        val pass = encoder.beginRenderPass(
                            RenderPassDescriptor(
                                colorAttachments = listOf(
                                    RenderPassColorAttachment(view = view, loadOp = GPULoadOp.Load, storeOp = GPUStoreOp.Store),
                                ),
                                timestampWrites = timestamps(),
                                label = "compose-onto-layer",
                            ),
                        )
                        pass.setPipeline(composePipeline)
                        pass.setBindGroup(0u, composeBindGroup, emptyList())
                        pass.draw(3u)
                        pass.end()
                    }
                }

                Approach.SharedCopy -> {
                    val scenePass = encoder.beginRenderPass(
                        RenderPassDescriptor(
                            colorAttachments = listOf(
                                RenderPassColorAttachment(view = sharedView, loadOp = GPULoadOp.Clear, storeOp = GPUStoreOp.Store, clearValue = CLEAR),
                            ),
                            timestampWrites = timestamps(),
                            label = "scene-into-shared",
                        ),
                    )
                    scenePass.setPipeline(scenePipeline)
                    scenePass.setBindGroup(0u, sceneBindGroup, emptyList())
                    scenePass.setVertexBuffer(0u, instanceBuffer)
                    scenePass.draw(6u, QUADS.toUInt())
                    scenePass.end()
                    for (texture in layers.textures) {
                        encoder.copyTextureToTexture(
                            source = TexelCopyTextureInfo(texture = sharedTexture),
                            destination = TexelCopyTextureInfo(texture = texture),
                            copySize = Extent3D(width = WIDTH.toUInt(), height = HEIGHT.toUInt()),
                        )
                    }
                }
            }
            val commandBuffer = encoder.finish()
            queue.submit(listOf(commandBuffer))
            commandBuffer.close()
        } finally {
            encoder.close()
        }
        return queryCursor[0]
    }

    private suspend fun drain() {
        queue.onSubmittedWorkDone().getOrThrow()
    }

    // --- wall-clock runs -------------------------------------------------------

    private class WallResult(val approach: Approach, val n: Int, val mode: String, val samples: MutableList<Long>)

    suspend fun run() {
        val wall = mutableListOf<WallResult>()
        for (approach in Approach.entries) {
            for (n in LAYER_COUNTS) {
                createLayers(n).use { layers ->
                    println("# ${approach.label} N=$n")
                    wall += runSync(approach, n, layers)
                    wall += runPipelined(approach, n, layers)
                }
            }
        }
        if (timestampsSupported) runGpuTimestamps()

        println()
        println("# summary — wall clock per frame (pooled ${REPEATS * MEASURED} frames per row)")
        println("| approach | N | mode | median ms | p95 ms | mean ms | min ms |")
        println("|---|---|---|---|---|---|---|")
        for (result in wall) {
            val stats = Stats(result.samples.toLongArray())
            println(
                "| ${result.approach.label} | ${result.n} | ${result.mode} | " +
                    "%.3f | %.3f | %.3f | %.3f |".format(stats.median, stats.p95, stats.mean, stats.min),
            )
        }
        failure.get()?.let { throw IllegalStateException("run had failures", it) }
    }

    /** Submit + wait for the queue every frame: per-frame round trip. */
    private suspend fun runSync(approach: Approach, n: Int, layers: Layers): WallResult {
        val samples = mutableListOf<Long>()
        val result = WallResult(approach, n, "sync", samples)
        repeat(REPEATS) { repeatIndex ->
            var frame = 0
            repeat(WARMUP) {
                encodeFrame(approach, layers, frame++, null, NULL_CURSOR)
                drain()
            }
            val measured = LongArray(MEASURED)
            for (s in 0 until MEASURED) {
                val start = System.nanoTime()
                encodeFrame(approach, layers, frame++, null, NULL_CURSOR)
                drain()
                measured[s] = (System.nanoTime() - start) / 1_000
            }
            val stats = Stats(measured)
            println("  sync   r$repeatIndex  median %.3f ms  p95 %.3f ms".format(stats.median, stats.p95))
            samples += measured.toList()
        }
        return result
    }

    /** Submit and keep going, draining every 32 frames outside the timed window. */
    private suspend fun runPipelined(approach: Approach, n: Int, layers: Layers): WallResult {
        val samples = mutableListOf<Long>()
        val result = WallResult(approach, n, "pipelined", samples)
        repeat(REPEATS) { repeatIndex ->
            var frame = 0
            repeat(WARMUP) {
                encodeFrame(approach, layers, frame++, null, NULL_CURSOR)
                if (frame % DRAIN_EVERY == 0) drain()
            }
            drain()
            val measured = LongArray(MEASURED)
            for (s in 0 until MEASURED) {
                val start = System.nanoTime()
                encodeFrame(approach, layers, frame++, null, NULL_CURSOR)
                measured[s] = (System.nanoTime() - start) / 1_000
                if (frame % DRAIN_EVERY == 0) drain() // back-pressure pause, not part of any sample
            }
            drain()
            val stats = Stats(measured)
            println("  pipe   r$repeatIndex  median %.3f ms  p95 %.3f ms".format(stats.median, stats.p95))
            samples += measured.toList()
        }
        return result
    }

    // --- gpu timestamps ---------------------------------------------------------

    /** Render-pass timestamp pairs over [TIMESTAMP_FRAMES] frames, resolved once at the end. */
    private suspend fun runGpuTimestamps() {
        println("# gpu timestamps: $TIMESTAMP_FRAMES frames per config, ns resolved once at the end")
        for (approach in Approach.entries) {
            for (n in LAYER_COUNTS) {
                val passesPerFrame = when (approach) {
                    Approach.Layers -> n
                    Approach.SharedCompose -> n + 1
                    Approach.SharedCopy -> 1 // copies carry no timestamps
                }
                val queryCount = TIMESTAMP_FRAMES * passesPerFrame * 2
                val querySet = device.createQuerySet(
                    QuerySetDescriptor(type = GPUQueryType.Timestamp, count = queryCount.toUInt(), label = "ts"),
                )
                // Resolve target and the CPU-readable staging are separate: wgpu
                // rejects MapRead combined with QueryResolve at creation, which
                // yields an invalid buffer whose failures only surface at map.
                val resolveBuffer = device.createBuffer(
                    BufferDescriptor(
                        size = queryCount.toULong() * 8uL,
                        usage = GPUBufferUsage.QueryResolve or GPUBufferUsage.CopySrc,
                        label = "ts-resolve",
                    ),
                )
                val staging = device.createBuffer(
                    BufferDescriptor(
                        size = queryCount.toULong() * 8uL,
                        usage = GPUBufferUsage.CopyDst or GPUBufferUsage.MapRead,
                        label = "ts-staging",
                    ),
                )
                try {
                    createLayers(n).use { layers ->
                        val cursor = intArrayOf(0)
                        var frame = 0
                        repeat(TIMESTAMP_FRAMES) {
                            encodeFrame(approach, layers, frame++, querySet, cursor)
                            if (frame % DRAIN_EVERY == 0) drain()
                        }
                        drain()
                        val encoder = device.createCommandEncoder()
                        encoder.resolveQuerySet(querySet, 0u, cursor[0].toUInt(), resolveBuffer, 0uL)
                        encoder.copyBufferToBuffer(resolveBuffer, 0uL, staging, 0uL, resolveBuffer.size)
                        val cb = encoder.finish()
                        queue.submit(listOf(cb))
                        cb.close()
                        encoder.close()
                        drain()
                        staging.mapAsync(GPUMapMode.Read).getOrThrow()
                        val longs = ByteBuffer.wrap(staging.getMappedRange().toByteArray())
                            .order(ByteOrder.LITTLE_ENDIAN).asLongBuffer()
                        val microsPerPass = DoubleArray(passesPerFrame)
                        for (f in 0 until TIMESTAMP_FRAMES) {
                            for (p in 0 until passesPerFrame) {
                                val index = f * passesPerFrame + p
                                val begin = longs.get(index * 2)
                                val end = longs.get(index * 2 + 1)
                                check(end >= begin) { "timestamp went backwards: $end < $begin" }
                                microsPerPass[p] += (end - begin) / 1000.0 / TIMESTAMP_FRAMES
                            }
                        }
                        staging.unmap()
                        when (approach) {
                            Approach.Layers -> println(
                                "  gpu    N=$n  scenePass %.3f us x$n = %.3f us/frame".format(microsPerPass[0], microsPerPass.sum()),
                            )
                            Approach.SharedCompose -> println(
                                "  gpu    N=$n  scene %.3f us + compose x$n %.3f us = %.3f us/frame".format(
                                    microsPerPass[0], microsPerPass.drop(1).sum(), microsPerPass.sum(),
                                ),
                            )
                            Approach.SharedCopy -> println(
                                "  gpu    N=$n  scene %.3f us (+ copies carry no timestamps; see sync rows)".format(microsPerPass[0]),
                            )
                        }
                    }
                } finally {
                    querySet.close()
                    resolveBuffer.close()
                    staging.close()
                }
            }
        }
    }

    companion object {
        val CLEAR = Color(0.05, 0.06, 0.08, 1.0)
        val NULL_CURSOR = intArrayOf(0)
    }
}

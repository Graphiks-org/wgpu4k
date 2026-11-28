package org.graphiks.wgpu.testing

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import org.graphiks.wgpu.startTestProgress
import org.graphiks.wgpu.settleTestEvents

import org.graphiks.wgpu.WgpuBindGroup
import org.graphiks.wgpu.WgpuBuffer
import org.graphiks.wgpu.WgpuCommandEncoder
import org.graphiks.wgpu.WgpuComputePipeline
import org.graphiks.wgpu.WgpuQuerySet
import org.graphiks.wgpu.WgpuQueue
import org.graphiks.wgpu.WgpuRenderBundleEncoder
import org.graphiks.wgpu.WgpuRenderPipeline
import org.graphiks.wgpu.WgpuSampler
import org.graphiks.wgpu.WgpuShaderModule
import org.graphiks.wgpu.WgpuTexture
import org.graphiks.wgpu.createBindGroup
import org.graphiks.wgpu.createBuffer
import org.graphiks.wgpu.createCommandEncoder
import org.graphiks.wgpu.createComputePipeline
import org.graphiks.wgpu.createQuerySet
import org.graphiks.wgpu.createRenderBundleEncoder
import org.graphiks.wgpu.createRenderPipeline
import org.graphiks.wgpu.createSampler
import org.graphiks.wgpu.createShaderModule
import org.graphiks.wgpu.createTexture
import org.graphiks.wgpu.internal.WgpuRuntime
import org.graphiks.wgpu.internal.DeviceSession
import org.graphiks.wgpu.onSubmittedWorkDone
import org.graphiks.webgpu.GPUBufferDescriptor
import org.graphiks.webgpu.GPUBufferUsage
import org.graphiks.webgpu.GPUComputePipelineDescriptor
import org.graphiks.webgpu.GPULoadOp
import org.graphiks.webgpu.GPUMapMode
import org.graphiks.webgpu.GPUQuerySetDescriptor
import org.graphiks.webgpu.GPURenderBundleEncoderDescriptor
import org.graphiks.webgpu.GPURenderPipelineDescriptor
import org.graphiks.webgpu.GPUSamplerDescriptor
import org.graphiks.webgpu.GPUShaderModuleDescriptor
import org.graphiks.webgpu.GPUStoreOp
import org.graphiks.webgpu.GPUTextureDescriptor
import org.graphiks.webgpu.GPUTextureFormat
import org.graphiks.webgpu.GPUTextureUsage
import org.graphiks.webgpu.descriptors.BindGroupDescriptor
import org.graphiks.webgpu.descriptors.BindGroupEntry
import org.graphiks.webgpu.descriptors.BufferDescriptor
import org.graphiks.webgpu.descriptors.Color
import org.graphiks.webgpu.descriptors.ColorTargetState
import org.graphiks.webgpu.descriptors.Extent3D
import org.graphiks.webgpu.descriptors.FragmentState
import org.graphiks.webgpu.descriptors.RenderPassColorAttachment
import org.graphiks.webgpu.descriptors.RenderPassDescriptor
import org.graphiks.webgpu.descriptors.RenderPipelineDescriptor
import org.graphiks.webgpu.descriptors.ShaderModuleDescriptor
import org.graphiks.webgpu.descriptors.TexelCopyBufferInfo
import org.graphiks.webgpu.descriptors.TexelCopyTextureInfo
import org.graphiks.webgpu.descriptors.TextureDescriptor
import org.graphiks.webgpu.descriptors.VertexState
import org.graphiks.webgpu.descriptors.VertexBufferLayout
import kotlin.test.assertContentEquals

/**
 * One raw GPU session for the tests of this module: a [WgpuRuntime] and one
 * already-opened [DeviceSession], closed together in reverse order. The command
 * paths (copies, dispatches, renders) go through the public wrappers added by
 * the command-surface task; the raw Wgpu bindings remain available to the
 * wrappers themselves, but are no longer exercised here.
 */
internal class NativeFixture(
    internal val runtime: WgpuRuntime,
    internal val session: DeviceSession,
    private val events: Job,
) : AutoCloseable {

    internal val uncapturedErrors = UncapturedErrorCollector()

    init {
        session.callbacks.uncapturedErrorSink = uncapturedErrors
    }

    /** The session's owned queue, wrapped. */
    internal val queue: WgpuQueue
        get() = session.queue

    companion object {
        suspend fun open(): NativeFixture {
            val runtime = WgpuRuntime(gpuTestConfig())
            val events = runtime.startTestProgress(CoroutineScope(currentCoroutineContext()))
            try {
                val session = runtime.openSession()
                return NativeFixture(runtime, session, events)
            } catch (failure: Throwable) {
                events.cancel()
                try {
                    runtime.close()
                } catch (cleanup: Throwable) {
                    failure.addSuppressed(cleanup)
                }
                throw failure
            }
        }
    }

    /** Creates a raw [WgpuBuffer] on the fixture's session. */
    fun createBuffer(descriptor: GPUBufferDescriptor): WgpuBuffer =
        session.createBuffer(descriptor)

    /** Creates a raw [WgpuShaderModule] on the fixture's session. */
    fun createShaderModule(descriptor: GPUShaderModuleDescriptor): WgpuShaderModule =
        session.createShaderModule(descriptor)

    /** Creates a raw [WgpuComputePipeline] on the fixture's session. */
    fun createComputePipeline(descriptor: GPUComputePipelineDescriptor): WgpuComputePipeline =
        session.createComputePipeline(descriptor)

    /** Creates a raw [WgpuTexture] on the fixture's session. */
    fun createTexture(descriptor: GPUTextureDescriptor): WgpuTexture =
        session.createTexture(descriptor)

    /** Creates a raw [WgpuSampler] on the fixture's session. */
    fun createSampler(descriptor: GPUSamplerDescriptor): WgpuSampler =
        session.createSampler(descriptor)

    /** Creates a raw [WgpuRenderPipeline] on the fixture's session. */
    fun createRenderPipeline(descriptor: GPURenderPipelineDescriptor): WgpuRenderPipeline =
        session.createRenderPipeline(descriptor)

    /** Creates a raw [WgpuQuerySet] on the fixture's session. */
    fun createQuerySet(descriptor: GPUQuerySetDescriptor): WgpuQuerySet =
        session.createQuerySet(descriptor)

    /** Creates a command encoder on the fixture's session. */
    fun createEncoder(): WgpuCommandEncoder = session.createCommandEncoder()

    /** Creates a render bundle encoder on the fixture's session. */
    fun createRenderBundleEncoder(descriptor: GPURenderBundleEncoderDescriptor): WgpuRenderBundleEncoder =
        session.createRenderBundleEncoder(descriptor)

    /**
     * Finishes [encoder] into a command buffer, submits it on the fixture's
     * queue, and releases the command buffer.
     */
    fun submit(encoder: WgpuCommandEncoder) {
        val commandBuffer = encoder.finish()
        try {
            queue.submit(listOf(commandBuffer))
        } finally {
            commandBuffer.close()
        }
    }

    /**
     * Standalone render oracle: draws a full-screen red triangle into a 4x4
     * texture of [format], copies it (bytesPerRow=256) into a staging buffer, and
     * returns the first pixel (RGBA8 = 4 bytes) with the row padding removed. The
     * render pass stores (it is the fragment shader, not a clear, that produces
     * the readback color). The temporary attachment view is created by
     * [WgpuCommandEncoder.beginRenderPass] for the [GPUTexture] attachment and
     * released when the pass ends.
     */
    suspend fun renderPixel(format: GPUTextureFormat, sparseSlots: Boolean = false): ByteArray {
        val texture = createTexture(
            TextureDescriptor(
                size = Extent3D(width = 4u, height = 4u),
                format = format,
                usage = GPUTextureUsage.RenderAttachment or GPUTextureUsage.CopySrc,
            ),
        )
        // 256 bytes/row * 4 rows: the Metal copy-buffer row alignment.
        val staging = createBuffer(BufferDescriptor(1024uL, GPUBufferUsage.MapRead or GPUBufferUsage.CopyDst))
        val vertices = if (sparseSlots) createBuffer(BufferDescriptor(4uL, GPUBufferUsage.Vertex)) else null
        try {
            val source = if (sparseSlots) RENDER_SHADER.replace("@location(0)", "@location(1)") else RENDER_SHADER
            createShaderModule(ShaderModuleDescriptor(source)).use { shader ->
                createRenderPipeline(
                    RenderPipelineDescriptor(
                        vertex = VertexState(
                            module = shader, entryPoint = "vs_main",
                            buffers = if (sparseSlots) listOf(null, VertexBufferLayout(0uL, emptyList())) else emptyList(),
                        ),
                        fragment = FragmentState(
                            module = shader,
                            entryPoint = "fs_main",
                            targets = if (sparseSlots) listOf(null, ColorTargetState(format = format))
                                else listOf(ColorTargetState(format = format)),
                        ),
                    ),
                ).use { pipeline ->
                    createEncoder().use { encoder ->
                        encoder.beginRenderPass(
                            RenderPassDescriptor(
                                colorAttachments = (if (sparseSlots) listOf(null) else emptyList()) + listOf(
                                    RenderPassColorAttachment(
                                        view = texture,
                                        loadOp = GPULoadOp.Clear,
                                        storeOp = GPUStoreOp.Store,
                                        clearValue = Color(0.0, 0.0, 1.0, 1.0),
                                    ),
                                ),
                            ),
                        ).use { pass ->
                            pass.setPipeline(pipeline)
                            vertices?.let { pass.setVertexBuffer(1u, it) }
                            pass.draw(3u)
                            pass.end()
                        }
                        encoder.copyTextureToBuffer(
                            source = TexelCopyTextureInfo(texture),
                            destination = TexelCopyBufferInfo(staging, bytesPerRow = 256u, rowsPerImage = 4u),
                            copySize = Extent3D(width = 4u, height = 4u),
                        )
                        submit(encoder)
                    }
                    session.onSubmittedWorkDone().getOrThrow()
                    staging.mapAsync(GPUMapMode.Read).getOrThrow()
                    val bytes = staging.getMappedRange().toByteArray()
                    staging.unmap()
                    return bytes.copyOfRange(0, 4)
                }
            }
        } finally {
            vertices?.close()
            texture.close()
            staging.close()
        }
    }

    /**
     * Buffer-to-buffer copy via the public command encoder and queue, submitted
     * and awaited to completion.
     */
    suspend fun copyAndSubmit(source: WgpuBuffer, destination: WgpuBuffer, size: ULong) {
        createEncoder().use { encoder ->
            encoder.copyBufferToBuffer(source, 0uL, destination, 0uL, size)
            submit(encoder)
        }
        session.onSubmittedWorkDone().getOrThrow()
    }

    /**
     * Compute dispatch via the public wrappers: a compute pass that sets
     * [pipeline] and [bindGroup], dispatches [workgroupCountX] workgroups, copies
     * [storage] into [staging], submits, and waits for the work to complete. The
     * caller maps and reads [staging] afterwards.
     */
    suspend fun dispatchWorkgroups(
        pipeline: WgpuComputePipeline,
        bindGroup: WgpuBindGroup,
        storage: WgpuBuffer,
        staging: WgpuBuffer,
        workgroupCountX: UInt,
        dynamicOffsets: UIntArray = uintArrayOf(),
    ) {
        createEncoder().use { encoder ->
            encoder.beginComputePass().use { pass ->
                pass.setPipeline(pipeline)
                pass.setBindGroup(0u, bindGroup, dynamicOffsets.toList())
                pass.dispatchWorkgroups(workgroupCountX)
                pass.end()
            }
            encoder.copyBufferToBuffer(storage, 0uL, staging, 0uL, storage.size)
            submit(encoder)
        }
        session.onSubmittedWorkDone().getOrThrow()
    }

    /**
     * Standalone compute oracle: a 16-byte storage buffer bound at the pipeline's
     * own group 0 layout, 4 workgroups, copy to a 16-byte staging buffer, map and
     * compare against [expected]. The temporary bind-group layout and bind group
     * are released before returning.
     */
    suspend fun dispatchAndReadback(pipeline: WgpuComputePipeline, expected: UIntArray) {
        val storage = createBuffer(BufferDescriptor(16uL, GPUBufferUsage.Storage or GPUBufferUsage.CopySrc))
        val staging = createBuffer(BufferDescriptor(16uL, GPUBufferUsage.MapRead or GPUBufferUsage.CopyDst))
        try {
            pipeline.getBindGroupLayout(0u).use { layout ->
                session.createBindGroup(BindGroupDescriptor(layout, listOf(BindGroupEntry(0u, storage)))).use { bindGroup ->
                    dispatchWorkgroups(pipeline, bindGroup, storage, staging, workgroupCountX = 4u)
                    staging.mapAsync(GPUMapMode.Read).getOrThrow()
                    assertContentEquals(expected, staging.getMappedRange().toUIntArray())
                    staging.unmap()
                }
            }
        } finally {
            storage.close()
            staging.close()
        }
    }

    override fun close() {
        events.cancel()
        runtime.settleTestEvents()
        session.close()
        runtime.settleTestEvents()
        runtime.close()
    }
}

/**
 * A full-screen triangle: the vertex shader synthesizes the three vertices from
 * the vertex index (no vertex buffer), and the fragment shader outputs opaque red.
 */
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

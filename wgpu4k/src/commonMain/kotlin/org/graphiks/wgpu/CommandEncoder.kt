package org.graphiks.wgpu

import org.graphiks.wgpu.internal.DeviceSession
import org.graphiks.wgpu.internal.OwnedReference
import org.graphiks.wgpu.internal.transferOwnership
import org.graphiks.wgpu.native.wgpuRenderPassEncoderRelease
import org.graphiks.wgpu.native.wgpuComputePassEncoderRelease
import org.graphiks.wgpu.native.wgpuCommandBufferRelease
import org.graphiks.wgpu.internal.checkedRange
import org.graphiks.wgpu.mapper.allocateComputePassDescriptor
import org.graphiks.wgpu.mapper.allocateExtent3D
import org.graphiks.wgpu.mapper.allocateRenderPassDescriptor
import org.graphiks.wgpu.mapper.allocateTexelCopyBufferInfo
import org.graphiks.wgpu.mapper.allocateTexelCopyTextureInfo
import org.graphiks.wgpu.mapper.initNull
import org.graphiks.wgpu.native.WGPUCommandBufferDescriptor
import org.graphiks.wgpu.native.WGPUCommandEncoder
import org.graphiks.wgpu.native.WGPUCommandEncoderDescriptor
import org.graphiks.wgpu.native.wgpuCommandEncoderBeginComputePass
import org.graphiks.wgpu.native.wgpuCommandEncoderBeginRenderPass
import org.graphiks.wgpu.native.wgpuCommandEncoderClearBuffer
import org.graphiks.wgpu.native.wgpuCommandEncoderCopyBufferToBuffer
import org.graphiks.wgpu.native.wgpuCommandEncoderCopyBufferToTexture
import org.graphiks.wgpu.native.wgpuCommandEncoderCopyTextureToBuffer
import org.graphiks.wgpu.native.wgpuCommandEncoderCopyTextureToTexture
import org.graphiks.wgpu.native.wgpuCommandEncoderFinish
import org.graphiks.wgpu.native.wgpuCommandEncoderInsertDebugMarker
import org.graphiks.wgpu.native.wgpuCommandEncoderPopDebugGroup
import org.graphiks.wgpu.native.wgpuCommandEncoderPushDebugGroup
import org.graphiks.wgpu.native.wgpuCommandEncoderRelease
import org.graphiks.wgpu.native.wgpuCommandEncoderResolveQuerySet
import org.graphiks.wgpu.native.wgpuDeviceCreateCommandEncoder
import org.graphiks.kffi.MemoryAllocator
import org.graphiks.kffi.memoryScope
import org.graphiks.webgpu.GPUBuffer
import org.graphiks.webgpu.GPUCommandBuffer
import org.graphiks.webgpu.GPUCommandBufferDescriptor
import org.graphiks.webgpu.GPUCommandEncoder
import org.graphiks.webgpu.GPUCommandEncoderDescriptor
import org.graphiks.webgpu.GPUComputePassDescriptor
import org.graphiks.webgpu.GPUComputePassEncoder
import org.graphiks.webgpu.GPUExtent3D
import org.graphiks.webgpu.GPUQuerySet
import org.graphiks.webgpu.GPURenderPassDescriptor
import org.graphiks.webgpu.GPURenderPassEncoder
import org.graphiks.webgpu.GPUSize32
import org.graphiks.webgpu.GPUSize64
import org.graphiks.webgpu.GPUTexelCopyBufferInfo
import org.graphiks.webgpu.GPUTexelCopyTextureInfo

/**
 * One caller exclusively owns an encoder and its passes. Independent encoders
 * may run on different consumer threads; join users before close or submit.
 * A raw [GPUCommandEncoder] backed by a Wgpu `WGPUCommandEncoder`. Refcount-only:
 * [close] releases the reference immediately. [finish] does NOT release the
 * handle — it returns the command buffer and lets Wgpu own the "already finished"
 * state, so a second [finish] surfaces Wgpu's validation error rather than a
 * Kotlin-side guard.
 */
class WgpuCommandEncoder internal constructor(
    internal val session: DeviceSession,
    handle: WGPUCommandEncoder,
    label: String,
) : GPUCommandEncoder {

    override var label: String = label

    private val reference = OwnedReference(handle, release = { wgpuCommandEncoderRelease(it) })
    internal val handle: WGPUCommandEncoder
        get() { session.requireOpen(); return reference.handle }

    override fun beginRenderPass(descriptor: GPURenderPassDescriptor): WgpuRenderPassEncoder {
        val nativeHandle = handle
        val label = descriptor.label
        val temporaryViews = mutableListOf<WgpuTextureView>()
        return withTemporaryViews(temporaryViews) {
            memoryScope { allocator ->
                val native = allocator.allocateRenderPassDescriptor(descriptor, temporaryViews)
                val pass = wgpuCommandEncoderBeginRenderPass(nativeHandle, native)
                    ?: throw IllegalStateException("wgpuCommandEncoderBeginRenderPass returned no pass")
                transferOwnership(pass, release = { wgpuRenderPassEncoderRelease(it) }) {
                    WgpuRenderPassEncoder(session, it, temporaryViews, label)
                }
            }
        }
    }

    override fun beginComputePass(descriptor: GPUComputePassDescriptor?): WgpuComputePassEncoder =
        run {
            val nativeHandle = handle
            val label = descriptor?.label ?: ""
            memoryScope { allocator ->
                val native = descriptor?.let { allocator.allocateComputePassDescriptor(it) }
                val pass = wgpuCommandEncoderBeginComputePass(nativeHandle, native)
                    ?: throw IllegalStateException("wgpuCommandEncoderBeginComputePass returned no pass")
                transferOwnership(pass, release = { wgpuComputePassEncoderRelease(it) }) {
                    WgpuComputePassEncoder(session, it, label)
                }
            }
        }

    override fun copyBufferToBuffer(
        source: GPUBuffer,
        sourceOffset: GPUSize64,
        destination: GPUBuffer,
        destinationOffset: GPUSize64,
        size: GPUSize64?,
    ) {
        val copySize = size ?: checkedRange(source.size, sourceOffset, null).size
        val wgpuSource = source as WgpuBuffer
        val wgpuDestination = destination as WgpuBuffer
        run {
            wgpuCommandEncoderCopyBufferToBuffer(
                handle,
                wgpuSource.handle,
                sourceOffset,
                wgpuDestination.handle,
                destinationOffset,
                copySize,
            )
        }
    }

    override fun copyBufferToTexture(
        source: GPUTexelCopyBufferInfo,
        destination: GPUTexelCopyTextureInfo,
        copySize: GPUExtent3D,
    ) {
        run {
            memoryScope { allocator ->
                wgpuCommandEncoderCopyBufferToTexture(
                    handle,
                    allocator.allocateTexelCopyBufferInfo(source),
                    allocator.allocateTexelCopyTextureInfo(destination),
                    allocator.allocateExtent3D(copySize),
                )
            }
        }
    }

    override fun copyTextureToBuffer(
        source: GPUTexelCopyTextureInfo,
        destination: GPUTexelCopyBufferInfo,
        copySize: GPUExtent3D,
    ) {
        run {
            memoryScope { allocator ->
                wgpuCommandEncoderCopyTextureToBuffer(
                    handle,
                    allocator.allocateTexelCopyTextureInfo(source),
                    allocator.allocateTexelCopyBufferInfo(destination),
                    allocator.allocateExtent3D(copySize),
                )
            }
        }
    }

    override fun copyTextureToTexture(
        source: GPUTexelCopyTextureInfo,
        destination: GPUTexelCopyTextureInfo,
        copySize: GPUExtent3D,
    ) {
        run {
            memoryScope { allocator ->
                wgpuCommandEncoderCopyTextureToTexture(
                    handle,
                    allocator.allocateTexelCopyTextureInfo(source),
                    allocator.allocateTexelCopyTextureInfo(destination),
                    allocator.allocateExtent3D(copySize),
                )
            }
        }
    }

    override fun clearBuffer(buffer: GPUBuffer, offset: GPUSize64, size: GPUSize64?) {
        val clearSize = size ?: checkedRange(buffer.size, offset, null).size
        val wgpu = buffer as WgpuBuffer
        run {
            wgpuCommandEncoderClearBuffer(handle, wgpu.handle, offset, clearSize)
        }
    }

    override fun resolveQuerySet(
        querySet: GPUQuerySet,
        firstQuery: GPUSize32,
        queryCount: GPUSize32,
        destination: GPUBuffer,
        destinationOffset: GPUSize64,
    ) {
        val wgpuQuerySet = querySet as WgpuQuerySet
        val wgpuDestination = destination as WgpuBuffer
        run {
            wgpuCommandEncoderResolveQuerySet(
                handle,
                wgpuQuerySet.handle,
                firstQuery,
                queryCount,
                wgpuDestination.handle,
                destinationOffset,
            )
        }
    }

    override fun finish(descriptor: GPUCommandBufferDescriptor?): GPUCommandBuffer {
        val buffer = run {
            memoryScope { allocator ->
                wgpuCommandEncoderFinish(handle, descriptor?.let { allocator.allocateCommandBufferDescriptor(it) })
            }
        } ?: throw IllegalStateException("wgpuCommandEncoderFinish returned no command buffer")
        return transferOwnership(buffer, release = { wgpuCommandBufferRelease(it) }) {
            WgpuCommandBuffer(session, it, descriptor?.label ?: "")
        }
    }

    override fun pushDebugGroup(groupLabel: String) {
        run {
            memoryScope { allocator ->
                wgpuCommandEncoderPushDebugGroup(handle, allocator.allocateLabel(groupLabel))
            }
        }
    }

    override fun popDebugGroup() {
        wgpuCommandEncoderPopDebugGroup(handle)
    }

    override fun insertDebugMarker(markerLabel: String) {
        run {
            memoryScope { allocator ->
                wgpuCommandEncoderInsertDebugMarker(handle, allocator.allocateLabel(markerLabel))
            }
        }
    }

    override fun close() {
        reference.close()
    }
}

/** Owns attachment views until construction transfers them to a render pass. */
internal inline fun <R> withTemporaryViews(views: MutableList<WgpuTextureView>, block: () -> R): R =
    transferOwnership(views, release = { acquired ->
        var failure: Throwable? = null
        acquired.forEach { view ->
            try { view.close() } catch (cleanup: Throwable) {
                val first = failure
                if (first == null) failure = cleanup else first.addSuppressed(cleanup)
            }
        }
        failure?.let { throw it }
    }) { block() }

/** `WGPU_COMMAND_BUFFER_DESCRIPTOR_INIT` equivalent. */
private fun MemoryAllocator.allocateCommandBufferDescriptor(descriptor: GPUCommandBufferDescriptor): WGPUCommandBufferDescriptor {
    val native = WGPUCommandBufferDescriptor.allocate(this)
    native.nextInChain = null
    native.label.initNull()
    return native
}

/** Creates a caller-owned [WgpuCommandEncoder] on [this] session. */
internal fun DeviceSession.createCommandEncoder(descriptor: GPUCommandEncoderDescriptor? = null): WgpuCommandEncoder =
    run {
        memoryScope { allocator ->
            val native = descriptor?.let {
                WGPUCommandEncoderDescriptor.allocate(allocator).also { descriptorNative ->
                    descriptorNative.nextInChain = null
                    descriptorNative.label.initNull()
                }
            }
            val handle = wgpuDeviceCreateCommandEncoder(this.handle, native)
                ?: throw IllegalStateException("wgpuDeviceCreateCommandEncoder returned no encoder")
            transferOwnership(handle, release = { wgpuCommandEncoderRelease(it) }) { WgpuCommandEncoder(this, it, descriptor?.label ?: "") }
        }
    }

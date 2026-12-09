package org.graphiks.wgpu

import org.graphiks.wgpu.internal.DeviceSession
import org.graphiks.wgpu.internal.OwnedReference
import org.graphiks.wgpu.internal.transferOwnership
import org.graphiks.wgpu.native.wgpuRenderBundleRelease
import org.graphiks.wgpu.internal.uploadAddress
import org.graphiks.wgpu.mapper.allocateRenderBundleDescriptor
import org.graphiks.wgpu.mapper.allocateRenderBundleEncoderDescriptor
import org.graphiks.wgpu.mapper.dataSlice
import org.graphiks.wgpu.mapper.WGPU_WHOLE_SIZE
import org.graphiks.wgpu.native.WGPURenderBundleEncoder
import org.graphiks.wgpu.native.wgpuDeviceCreateRenderBundleEncoder
import org.graphiks.wgpu.native.wgpuRenderBundleEncoderDraw
import org.graphiks.wgpu.native.wgpuRenderBundleEncoderDrawIndexed
import org.graphiks.wgpu.native.wgpuRenderBundleEncoderDrawIndexedIndirect
import org.graphiks.wgpu.native.wgpuRenderBundleEncoderDrawIndirect
import org.graphiks.wgpu.native.wgpuRenderBundleEncoderFinish
import org.graphiks.wgpu.native.wgpuRenderBundleEncoderInsertDebugMarker
import org.graphiks.wgpu.native.wgpuRenderBundleEncoderPopDebugGroup
import org.graphiks.wgpu.native.wgpuRenderBundleEncoderPushDebugGroup
import org.graphiks.wgpu.native.wgpuRenderBundleEncoderRelease
import org.graphiks.wgpu.native.wgpuRenderBundleEncoderSetBindGroup
import org.graphiks.wgpu.native.wgpuRenderBundleEncoderSetImmediates
import org.graphiks.wgpu.native.wgpuRenderBundleEncoderSetIndexBuffer
import org.graphiks.wgpu.native.wgpuRenderBundleEncoderSetPipeline
import org.graphiks.wgpu.native.wgpuRenderBundleEncoderSetVertexBuffer
import org.graphiks.kffi.memoryScope
import org.graphiks.webgpu.ArrayBuffer
import org.graphiks.webgpu.GPUBindGroup
import org.graphiks.webgpu.GPUBuffer
import org.graphiks.webgpu.GPUIndex32
import org.graphiks.webgpu.GPUIndexFormat
import org.graphiks.webgpu.GPURenderBundle
import org.graphiks.webgpu.GPURenderBundleDescriptor
import org.graphiks.webgpu.GPURenderBundleEncoder
import org.graphiks.webgpu.GPURenderBundleEncoderDescriptor
import org.graphiks.webgpu.GPURenderPipeline
import org.graphiks.webgpu.GPUSize32
import org.graphiks.webgpu.GPUSize64
import org.graphiks.webgpu.GPUSignedOffset32

/**
 * A raw [GPURenderBundleEncoder] backed by a Wgpu `WGPURenderBundleEncoder`.
 * Exclusively owned by one caller; independent bundle encoders may run on
 * different consumer threads. Join users before closing resources.
 * Refcount-only: [close] releases the reference immediately, so any command or
 * [finish] after it would dereference a freed handle. A local ownership guard
 * refuses them with an [IllegalStateException] before a downcall — mirroring
 * the pass encoders. [finish] itself does NOT release the handle (only [close]
 * does), so finishing twice WITHOUT closing stays valid and a second [finish]
 * surfaces Wgpu's validation error, never a Kotlin guard.
 */
class WgpuRenderBundleEncoder internal constructor(
    internal val session: DeviceSession,
    handle: WGPURenderBundleEncoder,
    label: String,
) : GPURenderBundleEncoder {

    override var label: String = label

    private val reference = OwnedReference(handle, release = { wgpuRenderBundleEncoderRelease(it) })
    internal val handle: WGPURenderBundleEncoder
        get() { session.requireOpen(); return reference.handle }

    private fun requireOpen() {
        handle
    }

    override fun setPipeline(pipeline: GPURenderPipeline) {
        requireOpen()
        val wgpu = pipeline as WgpuRenderPipeline
        wgpuRenderBundleEncoderSetPipeline(handle, wgpu.handle)
    }

    override fun setIndexBuffer(buffer: GPUBuffer, indexFormat: GPUIndexFormat, offset: GPUSize64, size: GPUSize64?) {
        requireOpen()
        val wgpu = buffer as WgpuBuffer
        run {
            wgpuRenderBundleEncoderSetIndexBuffer(handle, wgpu.handle, indexFormat.value, offset, size ?: WGPU_WHOLE_SIZE)
        }
    }

    override fun setVertexBuffer(slot: GPUIndex32, buffer: GPUBuffer?, offset: GPUSize64, size: GPUSize64?) {
        requireOpen()
        val wgpu = buffer as WgpuBuffer?
        run {
            wgpuRenderBundleEncoderSetVertexBuffer(handle, slot, wgpu?.handle, offset, size ?: WGPU_WHOLE_SIZE)
        }
    }

    override fun draw(vertexCount: GPUSize32, instanceCount: GPUSize32, firstVertex: GPUSize32, firstInstance: GPUSize32) {
        requireOpen()
        run {
            wgpuRenderBundleEncoderDraw(handle, vertexCount, instanceCount, firstVertex, firstInstance)
        }
    }

    override fun drawIndexed(
        indexCount: GPUSize32,
        instanceCount: GPUSize32,
        firstIndex: GPUSize32,
        baseVertex: GPUSignedOffset32,
        firstInstance: GPUSize32,
    ) {
        requireOpen()
        run {
            wgpuRenderBundleEncoderDrawIndexed(handle, indexCount, instanceCount, firstIndex, baseVertex, firstInstance)
        }
    }

    override fun drawIndirect(indirectBuffer: GPUBuffer, indirectOffset: GPUSize64) {
        requireOpen()
        val wgpu = indirectBuffer as WgpuBuffer
        wgpuRenderBundleEncoderDrawIndirect(handle, wgpu.handle, indirectOffset)
    }

    override fun drawIndexedIndirect(indirectBuffer: GPUBuffer, indirectOffset: GPUSize64) {
        requireOpen()
        val wgpu = indirectBuffer as WgpuBuffer
        wgpuRenderBundleEncoderDrawIndexedIndirect(handle, wgpu.handle, indirectOffset)
    }

    override fun setBindGroup(index: GPUIndex32, bindGroup: GPUBindGroup?, dynamicOffsetsData: List<UInt>) {
        requireOpen()
        val wgpu = bindGroup as WgpuBindGroup?
        run {
            memoryScope { allocator ->
                wgpuRenderBundleEncoderSetBindGroup(
                    handle,
                    index,
                    wgpu?.handle,
                    dynamicOffsetsData.size.toULong(),
                    allocator.dynamicOffsetsBuffer(dynamicOffsetsData),
                )
            }
        }
    }

    override fun setImmediates(rangeOffset: GPUSize32, data: ArrayBuffer, dataOffset: GPUSize64, dataSize: GPUSize64?) {
        requireOpen()
        val slice = dataSlice(data.size, dataOffset, dataSize)
        run {
            memoryScope { allocator ->
                val address = uploadAddress(allocator, data, slice.offset, slice.size)
                wgpuRenderBundleEncoderSetImmediates(handle, rangeOffset, address, slice.size)
            }
        }
    }

    override fun pushDebugGroup(groupLabel: String) {
        requireOpen()
        run {
            memoryScope { allocator -> wgpuRenderBundleEncoderPushDebugGroup(handle, allocator.allocateLabel(groupLabel)) }
        }
    }

    override fun popDebugGroup() {
        requireOpen()
        wgpuRenderBundleEncoderPopDebugGroup(handle)
    }

    override fun insertDebugMarker(markerLabel: String) {
        requireOpen()
        run {
            memoryScope { allocator -> wgpuRenderBundleEncoderInsertDebugMarker(handle, allocator.allocateLabel(markerLabel)) }
        }
    }

    override fun finish(descriptor: GPURenderBundleDescriptor?): WgpuRenderBundle {
        requireOpen()
        val bundle = run {
            memoryScope { allocator ->
                wgpuRenderBundleEncoderFinish(handle, descriptor?.let { allocator.allocateRenderBundleDescriptor(it) })
            }
        } ?: throw IllegalStateException("wgpuRenderBundleEncoderFinish returned no bundle")
        return transferOwnership(bundle, release = { wgpuRenderBundleRelease(it) }) {
            WgpuRenderBundle(session, it, descriptor?.label ?: "")
        }
    }

    override fun close() {
        reference.close()
    }
}

/** Creates a caller-owned [WgpuRenderBundleEncoder] on [this] session. */
internal fun DeviceSession.createRenderBundleEncoder(descriptor: GPURenderBundleEncoderDescriptor): WgpuRenderBundleEncoder =
    run {
        memoryScope { allocator ->
            val native = allocator.allocateRenderBundleEncoderDescriptor(descriptor)
            val handle = wgpuDeviceCreateRenderBundleEncoder(this.handle, native)
                ?: throw IllegalStateException("wgpuDeviceCreateRenderBundleEncoder returned no encoder")
            transferOwnership(handle, release = { wgpuRenderBundleEncoderRelease(it) }) { WgpuRenderBundleEncoder(this, it, descriptor.label) }
        }
    }

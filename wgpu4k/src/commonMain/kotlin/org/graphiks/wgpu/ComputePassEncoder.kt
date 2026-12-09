package org.graphiks.wgpu

import org.graphiks.wgpu.internal.DeviceSession
import org.graphiks.wgpu.internal.OwnedReference
import org.graphiks.wgpu.internal.uploadAddress
import org.graphiks.wgpu.mapper.dataSlice
import org.graphiks.wgpu.mapper.initFrom
import org.graphiks.wgpu.native.WGPUComputePassEncoder
import org.graphiks.wgpu.native.WGPUStringView
import org.graphiks.wgpu.native.wgpuComputePassEncoderDispatchWorkgroups
import org.graphiks.wgpu.native.wgpuComputePassEncoderDispatchWorkgroupsIndirect
import org.graphiks.wgpu.native.wgpuComputePassEncoderEnd
import org.graphiks.wgpu.native.wgpuComputePassEncoderInsertDebugMarker
import org.graphiks.wgpu.native.wgpuComputePassEncoderPopDebugGroup
import org.graphiks.wgpu.native.wgpuComputePassEncoderPushDebugGroup
import org.graphiks.wgpu.native.wgpuComputePassEncoderRelease
import org.graphiks.wgpu.native.wgpuComputePassEncoderSetBindGroup
import org.graphiks.wgpu.native.wgpuComputePassEncoderSetImmediates
import org.graphiks.wgpu.native.wgpuComputePassEncoderSetPipeline
import org.graphiks.kffi.MemoryAllocator
import org.graphiks.kffi.NativeAddress
import org.graphiks.kffi.memoryScope
import org.graphiks.webgpu.ArrayBuffer
import org.graphiks.webgpu.GPUBindGroup
import org.graphiks.webgpu.GPUComputePassEncoder
import org.graphiks.webgpu.GPUComputePipeline
import org.graphiks.webgpu.GPUBuffer
import org.graphiks.webgpu.GPUIndex32
import org.graphiks.webgpu.GPUSize32
import org.graphiks.webgpu.GPUSize64

/**
 * The pass and its parent encoder require exclusive caller use, without scheduling.
 * A caller-owned [GPUComputePassEncoder]. [end] releases its native reference;
 * [close] releases an abandoned pass without implicitly ending it.
 *
 * [end] releases the native handle, so any command after it would dereference a
 * freed handle. A local ownership guard refuses both a second [end] and any later
 * command with an [IllegalStateException] before a downcall — unlike the command
 * encoder's [WgpuCommandEncoder.finish], whose "finish twice" validation error is
 * deliberately left to Wgpu (the encoder handle is only released by [close]).
 */
class WgpuComputePassEncoder internal constructor(
    internal val session: DeviceSession,
    handle: WGPUComputePassEncoder,
    label: String,
) : GPUComputePassEncoder, AutoCloseable {

    override var label: String = label

    private val reference = OwnedReference(handle, release = { wgpuComputePassEncoderRelease(it) })
    internal val handle: WGPUComputePassEncoder
        get() { session.requireOpen(); return reference.handle }

    private fun requireOpen() {
        handle
    }

    override fun setPipeline(pipeline: GPUComputePipeline) {
        requireOpen()
        val wgpu = pipeline as WgpuComputePipeline
        wgpuComputePassEncoderSetPipeline(handle, wgpu.handle)
    }

    override fun dispatchWorkgroups(workgroupCountX: GPUSize32, workgroupCountY: GPUSize32, workgroupCountZ: GPUSize32) {
        requireOpen()
        run {
            wgpuComputePassEncoderDispatchWorkgroups(handle, workgroupCountX, workgroupCountY, workgroupCountZ)
        }
    }

    override fun dispatchWorkgroupsIndirect(indirectBuffer: GPUBuffer, indirectOffset: GPUSize64) {
        requireOpen()
        val wgpu = indirectBuffer as WgpuBuffer
        run {
            wgpuComputePassEncoderDispatchWorkgroupsIndirect(handle, wgpu.handle, indirectOffset)
        }
    }

    override fun setBindGroup(index: GPUIndex32, bindGroup: GPUBindGroup?, dynamicOffsetsData: List<UInt>) {
        requireOpen()
        val wgpu = bindGroup as WgpuBindGroup?
        run {
            memoryScope { allocator ->
                wgpuComputePassEncoderSetBindGroup(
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
        // A real SetImmediates downcall; Wgpu validates the range against the
        // pipeline layout's immediate size and the device's maxImmediateSize.
        requireOpen()
        val slice = dataSlice(data.size, dataOffset, dataSize)
        run {
            memoryScope { allocator ->
                val address = uploadAddress(allocator, data, slice.offset, slice.size)
                wgpuComputePassEncoderSetImmediates(handle, rangeOffset, address, slice.size)
            }
        }
    }

    override fun pushDebugGroup(groupLabel: String) {
        requireOpen()
        run {
            memoryScope { allocator ->
                wgpuComputePassEncoderPushDebugGroup(handle, allocator.allocateLabel(groupLabel))
            }
        }
    }

    override fun popDebugGroup() {
        requireOpen()
        wgpuComputePassEncoderPopDebugGroup(handle)
    }

    override fun insertDebugMarker(markerLabel: String) {
        requireOpen()
        run {
            memoryScope { allocator ->
                wgpuComputePassEncoderInsertDebugMarker(handle, allocator.allocateLabel(markerLabel))
            }
        }
    }

    override fun end() {
        requireOpen()
        try { wgpuComputePassEncoderEnd(handle) } finally { close() }
    }

    /** Releases an abandoned pass without implicitly issuing native end. */
    override fun close() = reference.close()
}

/**
 * Writes [offsets] into an allocator-allocated UInt array; null when empty (the
 * C default `dynamicOffsets = NULL, dynamicOffsetCount = 0`).
 */
internal fun MemoryAllocator.dynamicOffsetsBuffer(offsets: List<UInt>): NativeAddress? =
    if (offsets.isEmpty()) {
        null
    } else {
        allocateBuffer((offsets.size * 4).toULong()).apply { writeUInts(offsets.toUIntArray()) }.handler
    }

/** Allocates a `WGPU_STRING_VIEW_INIT` pointing at [label] for a debug command. */
internal fun MemoryAllocator.allocateLabel(label: String): WGPUStringView =
    WGPUStringView.allocate(this).also { it.initFrom(label, this) }

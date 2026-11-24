package org.graphiks.wgpu

import kotlinx.coroutines.CancellationException
import org.graphiks.wgpu.internal.DeviceSession
import org.graphiks.wgpu.internal.OwnedReference
import org.graphiks.wgpu.internal.transferOwnership
import org.graphiks.wgpu.internal.PendingOperation
import org.graphiks.wgpu.internal.copyToString
import org.graphiks.wgpu.mapper.allocateComputePipelineDescriptor
import org.graphiks.wgpu.native.WGPUCallbackMode_AllowProcessEvents
import org.graphiks.wgpu.native.WGPUComputePipeline
import org.graphiks.wgpu.native.WGPUCreateComputePipelineAsyncCallback
import org.graphiks.wgpu.native.WGPUCreateComputePipelineAsyncCallbackInfo
import org.graphiks.wgpu.native.WGPUCreatePipelineAsyncStatus
import org.graphiks.wgpu.native.WGPUCreatePipelineAsyncStatus_Success
import org.graphiks.wgpu.native.allocate
import org.graphiks.wgpu.native.register
import org.graphiks.wgpu.native.wgpuComputePipelineGetBindGroupLayout
import org.graphiks.wgpu.native.wgpuComputePipelineRelease
import org.graphiks.wgpu.native.wgpuDeviceCreateComputePipeline
import org.graphiks.wgpu.native.wgpuDeviceCreateComputePipelineAsync
import org.graphiks.kffi.CallbackPolicy
import org.graphiks.kffi.CallbackRegistration
import org.graphiks.kffi.memoryScope
import org.graphiks.webgpu.GPUBindGroupLayout
import org.graphiks.webgpu.GPUComputePipeline
import org.graphiks.webgpu.GPUComputePipelineDescriptor

/**
 * A raw [GPUComputePipeline] backed by a Wgpu `WGPUComputePipeline`. Refcount-only:
 * [close] releases the reference immediately.
 */
class WgpuComputePipeline internal constructor(
    internal val session: DeviceSession,
    handle: WGPUComputePipeline,
    label: String,
) : GPUComputePipeline {

    override var label: String = label

    private val reference = OwnedReference(handle, release = { wgpuComputePipelineRelease(it) })
    internal val handle: WGPUComputePipeline
        get() { session.requireOpen(); return reference.handle }

    /**
     * The owned bind group layout at [index]. The native call returns a NEW
     * reference; the returned [WgpuBindGroupLayout] owns it, and its [close]
     * releases it.
     */
    override fun getBindGroupLayout(index: UInt): GPUBindGroupLayout {
        val layoutHandle = wgpuComputePipelineGetBindGroupLayout(handle, index)
            ?: throw IllegalStateException("wgpuComputePipelineGetBindGroupLayout returned no layout")
        return WgpuBindGroupLayout(session, layoutHandle, "")
    }

    override fun close() {
        reference.close()
    }
}

/** Creates a caller-owned [WgpuComputePipeline] on [this] session. */
internal fun DeviceSession.createComputePipeline(descriptor: GPUComputePipelineDescriptor): WgpuComputePipeline =
    run {
        memoryScope { allocator ->
            val native = allocator.allocateComputePipelineDescriptor(descriptor)
            val handle = wgpuDeviceCreateComputePipeline(this.handle, native)
                ?: throw IllegalStateException("wgpuDeviceCreateComputePipeline returned no pipeline")
            transferOwnership(handle, release = { wgpuComputePipelineRelease(it) }) { WgpuComputePipeline(this, it, descriptor.label) }
        }
    }

/**
 * Creates a [WgpuComputePipeline] asynchronously, resolving the returned [Result]
 * when the caller explicitly progresses the callback through
 * [org.graphiks.wgpu.WgpuContext.processEvents]. A rejected creation returns
 * [Result.failure] with a [WgpuPipelineException]. A creation issued against a
 * closed runtime returns failure; closure with an outstanding operation is
 * refused. Coroutine cancellation stays a cancellation.
 */
internal suspend fun DeviceSession.createComputePipelineAsync(
    descriptor: GPUComputePipelineDescriptor,
): Result<WgpuComputePipeline> = try {
    createComputePipelineAsyncOnSession(descriptor)
} catch (cancellation: CancellationException) {
    throw cancellation
} catch (failure: Throwable) {
    Result.failure(failure)
}

/** Issues the native creation and maps its settled outcome onto the contract. */
private suspend fun DeviceSession.createComputePipelineAsyncOnSession(
    descriptor: GPUComputePipelineDescriptor,
): Result<WgpuComputePipeline> {
    val label = descriptor.label
    val operation = runtime.pending<ComputePipelineOutcome>(this) { outcome ->
        // A rejected result is released during explicit callback progression.
        outcome.pipeline?.let { wgpuComputePipelineRelease(it) }
    }
    run {
        var registration: CallbackRegistration<WGPUCreateComputePipelineAsyncCallback>? = null
        runtime.beginSubdeviceOperation(
            operation = operation,
            issue = {
                registration = WGPUCreateComputePipelineAsyncCallback.register(
                    policy = CallbackPolicy.ONCE,
                    callback = { status, pipeline, message, _ ->
                        // Callback thread: copy the borrowed message before returning.
                        val outcome = ComputePipelineOutcome(status, pipeline, message.copyToString())
                        runtime.postCallback {
                            runtime.finishSubdeviceOperation(operation, registration!!, Result.success(outcome))
                        }
                    },
                )
                memoryScope { allocator ->
                    val native = allocator.allocateComputePipelineDescriptor(descriptor)
                    val callbackInfo = WGPUCreateComputePipelineAsyncCallbackInfo.allocate(
                        allocator = allocator,
                        mode = WGPUCallbackMode_AllowProcessEvents,
                        registration = registration,
                    ).also { it.nextInChain = null }
                    wgpuDeviceCreateComputePipelineAsync(allocator, this.handle, native, callbackInfo)
                }
            },
            closeRegistration = { registration?.close() },
        )
    }
    val result = operation.await()
    try {
    val outcome = result.getOrThrow()
    val handle = outcome.pipeline
    if (outcome.status != WGPUCreatePipelineAsyncStatus_Success || handle == null) {
        handle?.let { wgpuComputePipelineRelease(it) }
        return Result.failure(WgpuPipelineException(outcome.status, outcome.message))
    }
    return Result.success(transferOwnership(handle, release = { wgpuComputePipelineRelease(it) }) {
        WgpuComputePipeline(this, it, label)
    })
    } finally { operation.acceptOwnership() }
}

/** The settled outcome of a native async pipeline creation; owns its pipeline. */
private class ComputePipelineOutcome(
    val status: WGPUCreatePipelineAsyncStatus,
    val pipeline: WGPUComputePipeline?,
    val message: String,
)

/** A compute pipeline creation rejected by the native layer. */
internal class WgpuPipelineException(
    val status: WGPUCreatePipelineAsyncStatus,
    message: String,
) : IllegalStateException("the compute pipeline creation failed (status=$status): $message")

package org.graphiks.wgpu.internal

import org.graphiks.wgpu.native.WGPUDeviceLostReason
import org.graphiks.wgpu.native.WGPUErrorType
import org.graphiks.wgpu.native.WGPUErrorType_Internal
import org.graphiks.wgpu.native.WGPUErrorType_OutOfMemory
import org.graphiks.wgpu.native.WGPUErrorType_Validation
import org.graphiks.wgpu.native.WGPUPopErrorScopeStatus
import org.graphiks.wgpu.native.WGPURequestAdapterStatus
import org.graphiks.wgpu.native.WGPURequestDeviceStatus
import org.graphiks.wgpu.native.WGPUStatus
import org.graphiks.wgpu.native.WGPUStatus_Success
import org.graphiks.webgpu.GPUDeviceLostInfo
import org.graphiks.webgpu.GPUDeviceLostReason
import org.graphiks.webgpu.GPUError
import org.graphiks.webgpu.GPUInternalError
import org.graphiks.webgpu.GPUOutOfMemoryError
import org.graphiks.webgpu.GPUValidationError

/**
 * Public-facing representation of mapped native errors; the mapped
 * errors themselves implement the WebGPU leaf interfaces, so [gpuError] hands
 * out the public face without a cast.
 */
internal interface WgpuNativeError {
    val message: String

    /** The WebGPU error face of this mapped error (this very object). */
    val gpuError: GPUError
}

// GPUError is sealed inside the webgpu-api module, so the raw runtime maps each
// native error onto its leaf subtype — the only sanctioned indirect
// implementation of the sealed hierarchy from this module.

/** The validation error of an uncaptured WebGPU validation failure. */
internal class WgpuValidationError(override val message: String) : GPUValidationError, WgpuNativeError {
    override val gpuError: GPUError get() = this
}

/** The out-of-memory error of an uncaptured WebGPU OOM failure. */
internal class WgpuOutOfMemoryError(override val message: String) : GPUOutOfMemoryError, WgpuNativeError {
    override val gpuError: GPUError get() = this
}

/** The internal error of an uncaptured implementation-specific failure. */
internal class WgpuInternalError(override val message: String) : GPUInternalError, WgpuNativeError {
    override val gpuError: GPUError get() = this
}

/**
 * Maps a native error type onto its WebGPU error for the error-scope and
 * uncaptured-error routes: null for the native `NoError` and `Unknown` types,
 * which have no WebGPU error interface.
 */
internal fun scopeError(type: WGPUErrorType, message: String): GPUError? = when (type) {
    WGPUErrorType_Validation -> WgpuValidationError(message)
    WGPUErrorType_OutOfMemory -> WgpuOutOfMemoryError(message)
    WGPUErrorType_Internal -> WgpuInternalError(message)
    else -> null
}

/**
 * Maps an uncaptured-error type to its WebGPU error; null for the native
 * `NoError` and `Unknown` types, which have no WebGPU error interface.
 */
internal fun uncapturedError(type: WGPUErrorType, message: String): WgpuNativeError? =
    scopeError(type, message) as WgpuNativeError?

/** Requires a native status call to have succeeded, with the call named in the diagnostic. */
internal fun requireWgpuSuccess(status: WGPUStatus, call: String) {
    if (status != WGPUStatus_Success) {
        throw IllegalStateException("$call failed (status=$status)")
    }
}

/** A native error-scope pop completed without a usable outcome. */
internal class WgpuPopErrorScopeException(status: WGPUPopErrorScopeStatus, message: String) :
    IllegalStateException("the error scope pop failed (status=$status): $message")

/** The factual loss report carried by the session's terminal marker. */
internal class WgpuDeviceLost(
    override val reason: GPUDeviceLostReason,
    override val message: String,
) : GPUDeviceLostInfo

/** Maps the native device-lost reason onto its WebGPU enumeration. */
internal fun deviceLostReason(reason: WGPUDeviceLostReason): GPUDeviceLostReason =
    GPUDeviceLostReason.of(reason) ?: GPUDeviceLostReason.Unknown

/**
 * The loss the wrapper reports itself when a device leaves and the engine
 * delivers none: the wgpu engine routes the destroy loss through a
 * wgpu-core closure its C API never registers, so destroying or releasing a
 * device produces no native loss callback.
 */
internal fun destroyedDeviceLoss(): WgpuDeviceLost =
    WgpuDeviceLost(GPUDeviceLostReason.Destroyed, "the device was destroyed")

/** Abandonment diagnostic: a device loss interrupted a wait. */
internal class WgpuDeviceLostException(val info: WgpuDeviceLost) :
    IllegalStateException("the device was lost (${info.reason}): ${info.message}")

/** Abandonment diagnostic: the runtime closed while an operation was in flight. */
internal class WgpuRuntimeClosedException :
    IllegalStateException("the wgpu runtime is closed")

/** A native adapter request completed without a usable adapter. */
internal class WgpuRequestAdapterException(val status: WGPURequestAdapterStatus, message: String) :
    IllegalStateException("the adapter request failed (status=$status): $message")

/** A native device request completed without a usable device. */
internal class WgpuRequestDeviceException(status: WGPURequestDeviceStatus, message: String) :
    IllegalStateException("the device request failed (status=$status): $message")

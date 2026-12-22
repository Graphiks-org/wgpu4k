package org.graphiks.wgpu.native

import org.graphiks.kffi.NativeAddress
import org.graphiks.kffi.Callback
import org.graphiks.kffi.CallbackExceptionHandler
import org.graphiks.kffi.CallbackPolicy
import org.graphiks.kffi.CallbackRegistration
import org.graphiks.kffi.CallbackRuntimeApi
import org.graphiks.kffi.CallbackType
import org.graphiks.kffi.PreparedCallbackRegistration
import org.graphiks.kffi.UnsafeCallbackRearmApi
import org.graphiks.kffi.CString
import org.graphiks.kffi.ArrayHolder
import org.graphiks.kffi.MemoryAllocator
import kotlin.OptIn

typealias WGPUBufferUsage = ULong
const val WGPUBufferUsage_None : WGPUBufferUsage = 0uL
const val WGPUBufferUsage_MapRead : WGPUBufferUsage = 1uL
const val WGPUBufferUsage_MapWrite : WGPUBufferUsage = 2uL
const val WGPUBufferUsage_CopySrc : WGPUBufferUsage = 4uL
const val WGPUBufferUsage_CopyDst : WGPUBufferUsage = 8uL
const val WGPUBufferUsage_Index : WGPUBufferUsage = 16uL
const val WGPUBufferUsage_Vertex : WGPUBufferUsage = 32uL
const val WGPUBufferUsage_Uniform : WGPUBufferUsage = 64uL
const val WGPUBufferUsage_Storage : WGPUBufferUsage = 128uL
const val WGPUBufferUsage_Indirect : WGPUBufferUsage = 256uL
const val WGPUBufferUsage_QueryResolve : WGPUBufferUsage = 512uL
const val WGPUBufferUsage_TexelBuffer : WGPUBufferUsage = 1024uL
const val WGPUNativeBufferUsage_BlasInput : WGPUBufferUsage = 4294967296uL
const val WGPUNativeBufferUsage_TlasInput : WGPUBufferUsage = 8589934592uL

typealias WGPUColorWriteMask = ULong
const val WGPUColorWriteMask_None : WGPUColorWriteMask = 0uL
const val WGPUColorWriteMask_Red : WGPUColorWriteMask = 1uL
const val WGPUColorWriteMask_Green : WGPUColorWriteMask = 2uL
const val WGPUColorWriteMask_Blue : WGPUColorWriteMask = 4uL
const val WGPUColorWriteMask_Alpha : WGPUColorWriteMask = 8uL
const val WGPUColorWriteMask_All : WGPUColorWriteMask = 15uL

typealias WGPUMapMode = ULong
const val WGPUMapMode_None : WGPUMapMode = 0uL
const val WGPUMapMode_Read : WGPUMapMode = 1uL
const val WGPUMapMode_Write : WGPUMapMode = 2uL

typealias WGPUShaderStage = ULong
const val WGPUShaderStage_None : WGPUShaderStage = 0uL
const val WGPUShaderStage_Vertex : WGPUShaderStage = 1uL
const val WGPUShaderStage_Fragment : WGPUShaderStage = 2uL
const val WGPUShaderStage_Compute : WGPUShaderStage = 4uL
const val WGPUNativeShaderStage_Task : WGPUShaderStage = 4294967296uL
const val WGPUNativeShaderStage_Mesh : WGPUShaderStage = 8589934592uL
const val WGPUNativeShaderStage_RayGeneration : WGPUShaderStage = 17179869184uL
const val WGPUNativeShaderStage_AnyHit : WGPUShaderStage = 34359738368uL
const val WGPUNativeShaderStage_ClosestHit : WGPUShaderStage = 68719476736uL
const val WGPUNativeShaderStage_Miss : WGPUShaderStage = 137438953472uL

typealias WGPUTextureUsage = ULong
const val WGPUTextureUsage_None : WGPUTextureUsage = 0uL
const val WGPUTextureUsage_CopySrc : WGPUTextureUsage = 1uL
const val WGPUTextureUsage_CopyDst : WGPUTextureUsage = 2uL
const val WGPUTextureUsage_TextureBinding : WGPUTextureUsage = 4uL
const val WGPUTextureUsage_StorageBinding : WGPUTextureUsage = 8uL
const val WGPUTextureUsage_RenderAttachment : WGPUTextureUsage = 16uL
const val WGPUTextureUsage_TransientAttachment : WGPUTextureUsage = 32uL
const val WGPUTextureUsage_StorageAttachment : WGPUTextureUsage = 64uL

/**
 * Bitflags selecting which graphics backends the @ref WGPUInstance should
 * enable.
 *
 * Pass in the @c backends field of @ref WGPUInstanceExtras.
 */
typealias WGPUInstanceBackend = ULong
const val WGPUInstanceBackend_All : WGPUInstanceBackend = 0uL
const val WGPUInstanceBackend_Vulkan : WGPUInstanceBackend = 1uL
const val WGPUInstanceBackend_GL : WGPUInstanceBackend = 2uL
const val WGPUInstanceBackend_Metal : WGPUInstanceBackend = 4uL
const val WGPUInstanceBackend_DX12 : WGPUInstanceBackend = 8uL
const val WGPUInstanceBackend_BrowserWebGPU : WGPUInstanceBackend = 32uL
const val WGPUInstanceBackend_Primary : WGPUInstanceBackend = 45uL
const val WGPUInstanceBackend_Secondary : WGPUInstanceBackend = 2uL
const val WGPUInstanceBackend_Force32 : WGPUInstanceBackend = 2147483647uL
const val WGPUInstanceBackend_Noop : WGPUInstanceBackend = 64uL

/**
 * Bitflags controlling instance debugging and validation behavior.
 *
 * These are not part of the WebGPU standard.
 *
 * Pass in the @c flags field of @ref WGPUInstanceExtras.
 */
typealias WGPUInstanceFlag = ULong
const val WGPUInstanceFlag_Empty : WGPUInstanceFlag = 0uL
const val WGPUInstanceFlag_Debug : WGPUInstanceFlag = 1uL
const val WGPUInstanceFlag_Validation : WGPUInstanceFlag = 2uL
const val WGPUInstanceFlag_DiscardHalLabels : WGPUInstanceFlag = 4uL
const val WGPUInstanceFlag_AllowUnderlyingNoncompliantAdapter : WGPUInstanceFlag = 8uL
const val WGPUInstanceFlag_GPUBasedValidation : WGPUInstanceFlag = 16uL
const val WGPUInstanceFlag_ValidationIndirectCall : WGPUInstanceFlag = 32uL
const val WGPUInstanceFlag_AutomaticTimestampNormalization : WGPUInstanceFlag = 64uL
const val WGPUInstanceFlag_Default : WGPUInstanceFlag = 16777216uL
const val WGPUInstanceFlag_Debugging : WGPUInstanceFlag = 33554432uL
const val WGPUInstanceFlag_AdvancedDebugging : WGPUInstanceFlag = 67108864uL
const val WGPUInstanceFlag_WithEnv : WGPUInstanceFlag = 134217728uL
const val WGPUInstanceFlag_StrictWebGPUCompliance : WGPUInstanceFlag = 128uL
const val WGPUInstanceFlag_DebugPrintf : WGPUInstanceFlag = 256uL
const val WGPUInstanceFlag_Force32 : WGPUInstanceFlag = 2147483647uL

/**
 * Describes how shader bound checks should be performed.
 */
typealias WGPUShaderRuntimeChecks = ULong
const val WGPUShaderRuntimeChecks_None : WGPUShaderRuntimeChecks = 0uL
const val WGPUShaderRuntimeChecks_BoundsChecks : WGPUShaderRuntimeChecks = 1uL
const val WGPUShaderRuntimeChecks_ForceLoopBounding : WGPUShaderRuntimeChecks = 2uL
const val WGPUShaderRuntimeChecks_RayQueryInitializationTracking : WGPUShaderRuntimeChecks = 4uL
const val WGPUShaderRuntimeChecks_TaskShaderDispatchTracking : WGPUShaderRuntimeChecks = 8uL
const val WGPUShaderRuntimeChecks_MeshShaderPrimitiveIndicesClamp : WGPUShaderRuntimeChecks = 16uL
const val WGPUShaderRuntimeChecks_IntDivChecks : WGPUShaderRuntimeChecks = 32uL

/**
 * Color spaces a surface format can be presented in: wgpu-types'
 * SurfaceColorSpaces, bit for bit.
 */
typealias WGPUNativeSurfaceColorSpaceFlags = ULong
const val WGPUNativeSurfaceColorSpaceFlags_None : WGPUNativeSurfaceColorSpaceFlags = 0uL
const val WGPUNativeSurfaceColorSpaceFlags_Srgb : WGPUNativeSurfaceColorSpaceFlags = 1uL
const val WGPUNativeSurfaceColorSpaceFlags_ExtendedSrgbLinear : WGPUNativeSurfaceColorSpaceFlags = 2uL
const val WGPUNativeSurfaceColorSpaceFlags_DisplayP3 : WGPUNativeSurfaceColorSpaceFlags = 4uL
const val WGPUNativeSurfaceColorSpaceFlags_Bt2100Pq : WGPUNativeSurfaceColorSpaceFlags = 8uL
const val WGPUNativeSurfaceColorSpaceFlags_Bt2100Hlg : WGPUNativeSurfaceColorSpaceFlags = 16uL
const val WGPUNativeSurfaceColorSpaceFlags_ExtendedSrgb : WGPUNativeSurfaceColorSpaceFlags = 32uL
const val WGPUNativeSurfaceColorSpaceFlags_ExtendedDisplayP3 : WGPUNativeSurfaceColorSpaceFlags = 64uL
const val WGPUNativeSurfaceColorSpaceFlags_PassThrough : WGPUNativeSurfaceColorSpaceFlags = 128uL

expect interface WGPUStringView {
    var data: CString?
    var length: ULong
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUStringView
        fun allocate(allocator: MemoryAllocator): WGPUStringView
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUStringView) -> Unit): ArrayHolder<WGPUStringView>
    }
}

expect value class WGPUAdapter(val handler: NativeAddress)

expect value class WGPUBindGroup(val handler: NativeAddress)

expect value class WGPUBindGroupLayout(val handler: NativeAddress)

expect value class WGPUBuffer(val handler: NativeAddress)

expect value class WGPUCommandBuffer(val handler: NativeAddress)

expect value class WGPUCommandEncoder(val handler: NativeAddress)

expect value class WGPUComputePassEncoder(val handler: NativeAddress)

expect value class WGPUComputePipeline(val handler: NativeAddress)

expect value class WGPUDevice(val handler: NativeAddress)

expect value class WGPUExternalTexture(val handler: NativeAddress)

expect value class WGPUInstance(val handler: NativeAddress)

expect value class WGPUPipelineLayout(val handler: NativeAddress)

expect value class WGPUQuerySet(val handler: NativeAddress)

expect value class WGPUQueue(val handler: NativeAddress)

expect value class WGPURenderBundle(val handler: NativeAddress)

expect value class WGPURenderBundleEncoder(val handler: NativeAddress)

expect value class WGPURenderPassEncoder(val handler: NativeAddress)

expect value class WGPURenderPipeline(val handler: NativeAddress)

expect value class WGPUSampler(val handler: NativeAddress)

expect value class WGPUShaderModule(val handler: NativeAddress)

expect value class WGPUSurface(val handler: NativeAddress)

expect value class WGPUTexture(val handler: NativeAddress)

expect value class WGPUTextureView(val handler: NativeAddress)

typealias WGPUAdapterType = UInt
const val WGPUAdapterType_DiscreteGPU : WGPUAdapterType = 1u
const val WGPUAdapterType_IntegratedGPU : WGPUAdapterType = 2u
const val WGPUAdapterType_CPU : WGPUAdapterType = 3u
const val WGPUAdapterType_Unknown : WGPUAdapterType = 4u
const val WGPUAdapterType_Force32 : WGPUAdapterType = 2147483647u

typealias WGPUAddressMode = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUAddressMode_Undefined : WGPUAddressMode = 0u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUAddressMode_ClampToEdge : WGPUAddressMode = 1u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUAddressMode_Repeat : WGPUAddressMode = 2u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUAddressMode_MirrorRepeat : WGPUAddressMode = 3u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUAddressMode_Force32 : WGPUAddressMode = 2147483647u

typealias WGPUBackendType = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBackendType_Undefined : WGPUBackendType = 0u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBackendType_Null : WGPUBackendType = 1u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBackendType_WebGPU : WGPUBackendType = 2u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBackendType_D3D11 : WGPUBackendType = 3u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBackendType_D3D12 : WGPUBackendType = 4u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBackendType_Metal : WGPUBackendType = 5u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBackendType_Vulkan : WGPUBackendType = 6u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBackendType_OpenGL : WGPUBackendType = 7u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBackendType_OpenGLES : WGPUBackendType = 8u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBackendType_Force32 : WGPUBackendType = 2147483647u

typealias WGPUBlendFactor = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendFactor_Undefined : WGPUBlendFactor = 0u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendFactor_Zero : WGPUBlendFactor = 1u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendFactor_One : WGPUBlendFactor = 2u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendFactor_Src : WGPUBlendFactor = 3u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendFactor_OneMinusSrc : WGPUBlendFactor = 4u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendFactor_SrcAlpha : WGPUBlendFactor = 5u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendFactor_OneMinusSrcAlpha : WGPUBlendFactor = 6u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendFactor_Dst : WGPUBlendFactor = 7u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendFactor_OneMinusDst : WGPUBlendFactor = 8u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendFactor_DstAlpha : WGPUBlendFactor = 9u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendFactor_OneMinusDstAlpha : WGPUBlendFactor = 10u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendFactor_SrcAlphaSaturated : WGPUBlendFactor = 11u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendFactor_Constant : WGPUBlendFactor = 12u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendFactor_OneMinusConstant : WGPUBlendFactor = 13u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendFactor_Src1 : WGPUBlendFactor = 14u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendFactor_OneMinusSrc1 : WGPUBlendFactor = 15u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendFactor_Src1Alpha : WGPUBlendFactor = 16u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendFactor_OneMinusSrc1Alpha : WGPUBlendFactor = 17u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendFactor_Force32 : WGPUBlendFactor = 2147483647u

typealias WGPUBlendOperation = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendOperation_Undefined : WGPUBlendOperation = 0u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendOperation_Add : WGPUBlendOperation = 1u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendOperation_Subtract : WGPUBlendOperation = 2u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendOperation_ReverseSubtract : WGPUBlendOperation = 3u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendOperation_Min : WGPUBlendOperation = 4u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendOperation_Max : WGPUBlendOperation = 5u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBlendOperation_Force32 : WGPUBlendOperation = 2147483647u

typealias WGPUBufferBindingType = UInt
/**
 * `0`. Indicates that this @ref WGPUBufferBindingLayout member of
 * its parent @ref WGPUBindGroupLayoutEntry is not used.
 * (See also @ref SentinelValues.)
 */
const val WGPUBufferBindingType_BindingNotUsed : WGPUBufferBindingType = 0u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBufferBindingType_Undefined : WGPUBufferBindingType = 1u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBufferBindingType_Uniform : WGPUBufferBindingType = 2u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBufferBindingType_Storage : WGPUBufferBindingType = 3u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBufferBindingType_ReadOnlyStorage : WGPUBufferBindingType = 4u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUBufferBindingType_Force32 : WGPUBufferBindingType = 2147483647u

typealias WGPUBufferMapState = UInt
const val WGPUBufferMapState_Unmapped : WGPUBufferMapState = 1u
const val WGPUBufferMapState_Pending : WGPUBufferMapState = 2u
const val WGPUBufferMapState_Mapped : WGPUBufferMapState = 3u
const val WGPUBufferMapState_Force32 : WGPUBufferMapState = 2147483647u

typealias WGPUCallbackMode = UInt
/**
 * Callbacks created with `WGPUCallbackMode_WaitAnyOnly`:
 * - fire when the asynchronous operation's future is passed to a call to @ref wgpuInstanceWaitAny
 * AND the operation has already completed or it completes inside the call to @ref wgpuInstanceWaitAny.
 */
const val WGPUCallbackMode_WaitAnyOnly : WGPUCallbackMode = 1u
/**
 * Callbacks created with `WGPUCallbackMode_AllowProcessEvents`:
 * - fire for the same reasons as callbacks created with `WGPUCallbackMode_WaitAnyOnly`
 * - fire inside a call to @ref wgpuInstanceProcessEvents if the asynchronous operation is complete.
 */
const val WGPUCallbackMode_AllowProcessEvents : WGPUCallbackMode = 2u
/**
 * Callbacks created with `WGPUCallbackMode_AllowSpontaneous`:
 * - fire for the same reasons as callbacks created with `WGPUCallbackMode_AllowProcessEvents`
 * - **may** fire spontaneously on an arbitrary or application thread, when the WebGPU implementations discovers that the asynchronous operation is complete.
 *
 * Implementations _should_ fire spontaneous callbacks as soon as possible.
 *
 * @note Because spontaneous callbacks may fire at an arbitrary time on an arbitrary thread, applications should take extra care when acquiring locks or mutating state inside the callback. It undefined behavior to re-entrantly call into the webgpu.h API if the callback fires while inside the callstack of another webgpu.h function that is not `wgpuInstanceWaitAny` or `wgpuInstanceProcessEvents`.
 */
const val WGPUCallbackMode_AllowSpontaneous : WGPUCallbackMode = 3u
/**
 * Callbacks created with `WGPUCallbackMode_AllowSpontaneous`:
 * - fire for the same reasons as callbacks created with `WGPUCallbackMode_AllowProcessEvents`
 * - **may** fire spontaneously on an arbitrary or application thread, when the WebGPU implementations discovers that the asynchronous operation is complete.
 *
 * Implementations _should_ fire spontaneous callbacks as soon as possible.
 *
 * @note Because spontaneous callbacks may fire at an arbitrary time on an arbitrary thread, applications should take extra care when acquiring locks or mutating state inside the callback. It undefined behavior to re-entrantly call into the webgpu.h API if the callback fires while inside the callstack of another webgpu.h function that is not `wgpuInstanceWaitAny` or `wgpuInstanceProcessEvents`.
 */
const val WGPUCallbackMode_Force32 : WGPUCallbackMode = 2147483647u

typealias WGPUCompareFunction = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUCompareFunction_Undefined : WGPUCompareFunction = 0u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUCompareFunction_Never : WGPUCompareFunction = 1u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUCompareFunction_Less : WGPUCompareFunction = 2u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUCompareFunction_Equal : WGPUCompareFunction = 3u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUCompareFunction_LessEqual : WGPUCompareFunction = 4u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUCompareFunction_Greater : WGPUCompareFunction = 5u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUCompareFunction_NotEqual : WGPUCompareFunction = 6u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUCompareFunction_GreaterEqual : WGPUCompareFunction = 7u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUCompareFunction_Always : WGPUCompareFunction = 8u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUCompareFunction_Force32 : WGPUCompareFunction = 2147483647u

typealias WGPUCompilationInfoRequestStatus = UInt
const val WGPUCompilationInfoRequestStatus_Success : WGPUCompilationInfoRequestStatus = 1u
/**
 * See @ref CallbackStatuses.
 */
const val WGPUCompilationInfoRequestStatus_CallbackCancelled : WGPUCompilationInfoRequestStatus = 2u
/**
 * See @ref CallbackStatuses.
 */
const val WGPUCompilationInfoRequestStatus_Force32 : WGPUCompilationInfoRequestStatus = 2147483647u

typealias WGPUCompilationMessageType = UInt
const val WGPUCompilationMessageType_Error : WGPUCompilationMessageType = 1u
const val WGPUCompilationMessageType_Warning : WGPUCompilationMessageType = 2u
const val WGPUCompilationMessageType_Info : WGPUCompilationMessageType = 3u
const val WGPUCompilationMessageType_Force32 : WGPUCompilationMessageType = 2147483647u

typealias WGPUComponentSwizzle = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUComponentSwizzle_Undefined : WGPUComponentSwizzle = 0u
/**
 * Force its value to 0.
 */
const val WGPUComponentSwizzle_Zero : WGPUComponentSwizzle = 1u
/**
 * Force its value to 1.
 */
const val WGPUComponentSwizzle_One : WGPUComponentSwizzle = 2u
/**
 * Take its value from the red channel of the texture.
 */
const val WGPUComponentSwizzle_R : WGPUComponentSwizzle = 3u
/**
 * Take its value from the green channel of the texture.
 */
const val WGPUComponentSwizzle_G : WGPUComponentSwizzle = 4u
/**
 * Take its value from the blue channel of the texture.
 */
const val WGPUComponentSwizzle_B : WGPUComponentSwizzle = 5u
/**
 * Take its value from the alpha channel of the texture.
 */
const val WGPUComponentSwizzle_A : WGPUComponentSwizzle = 6u
/**
 * Take its value from the alpha channel of the texture.
 */
const val WGPUComponentSwizzle_Force32 : WGPUComponentSwizzle = 2147483647u

typealias WGPUCompositeAlphaMode = UInt
/**
 * `0`. Lets the WebGPU implementation choose the best mode (supported, and with the best performance) between @ref WGPUCompositeAlphaMode_Opaque or @ref WGPUCompositeAlphaMode_Inherit.
 */
const val WGPUCompositeAlphaMode_Auto : WGPUCompositeAlphaMode = 0u
/**
 * The alpha component of the image is ignored and teated as if it is always 1.0.
 */
const val WGPUCompositeAlphaMode_Opaque : WGPUCompositeAlphaMode = 1u
/**
 * The alpha component is respected and non-alpha components are assumed to be already multiplied with the alpha component. For example, (0.5, 0, 0, 0.5) is semi-transparent bright red.
 */
const val WGPUCompositeAlphaMode_Premultiplied : WGPUCompositeAlphaMode = 2u
/**
 * The alpha component is respected and non-alpha components are assumed to NOT be already multiplied with the alpha component. For example, (1.0, 0, 0, 0.5) is semi-transparent bright red.
 */
const val WGPUCompositeAlphaMode_Unpremultiplied : WGPUCompositeAlphaMode = 3u
/**
 * The handling of the alpha component is unknown to WebGPU and should be handled by the application using system-specific APIs. This mode may be unavailable (for example on Wasm).
 */
const val WGPUCompositeAlphaMode_Inherit : WGPUCompositeAlphaMode = 4u
/**
 * The handling of the alpha component is unknown to WebGPU and should be handled by the application using system-specific APIs. This mode may be unavailable (for example on Wasm).
 */
const val WGPUCompositeAlphaMode_Force32 : WGPUCompositeAlphaMode = 2147483647u

typealias WGPUCreatePipelineAsyncStatus = UInt
const val WGPUCreatePipelineAsyncStatus_Success : WGPUCreatePipelineAsyncStatus = 1u
/**
 * See @ref CallbackStatuses.
 */
const val WGPUCreatePipelineAsyncStatus_CallbackCancelled : WGPUCreatePipelineAsyncStatus = 2u
/**
 * See @ref CallbackStatuses.
 */
const val WGPUCreatePipelineAsyncStatus_ValidationError : WGPUCreatePipelineAsyncStatus = 3u
/**
 * See @ref CallbackStatuses.
 */
const val WGPUCreatePipelineAsyncStatus_InternalError : WGPUCreatePipelineAsyncStatus = 4u
/**
 * See @ref CallbackStatuses.
 */
const val WGPUCreatePipelineAsyncStatus_Force32 : WGPUCreatePipelineAsyncStatus = 2147483647u

typealias WGPUCullMode = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUCullMode_Undefined : WGPUCullMode = 0u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUCullMode_None : WGPUCullMode = 1u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUCullMode_Front : WGPUCullMode = 2u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUCullMode_Back : WGPUCullMode = 3u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUCullMode_Force32 : WGPUCullMode = 2147483647u

typealias WGPUDeviceLostReason = UInt
const val WGPUDeviceLostReason_Unknown : WGPUDeviceLostReason = 1u
const val WGPUDeviceLostReason_Destroyed : WGPUDeviceLostReason = 2u
/**
 * See @ref CallbackStatuses.
 */
const val WGPUDeviceLostReason_CallbackCancelled : WGPUDeviceLostReason = 3u
/**
 * See @ref CallbackStatuses.
 */
const val WGPUDeviceLostReason_FailedCreation : WGPUDeviceLostReason = 4u
/**
 * See @ref CallbackStatuses.
 */
const val WGPUDeviceLostReason_Force32 : WGPUDeviceLostReason = 2147483647u

typealias WGPUErrorFilter = UInt
const val WGPUErrorFilter_Validation : WGPUErrorFilter = 1u
const val WGPUErrorFilter_OutOfMemory : WGPUErrorFilter = 2u
const val WGPUErrorFilter_Internal : WGPUErrorFilter = 3u
const val WGPUErrorFilter_Force32 : WGPUErrorFilter = 2147483647u

typealias WGPUErrorType = UInt
const val WGPUErrorType_NoError : WGPUErrorType = 1u
const val WGPUErrorType_Validation : WGPUErrorType = 2u
const val WGPUErrorType_OutOfMemory : WGPUErrorType = 3u
const val WGPUErrorType_Internal : WGPUErrorType = 4u
const val WGPUErrorType_Unknown : WGPUErrorType = 5u
const val WGPUErrorType_Force32 : WGPUErrorType = 2147483647u

typealias WGPUFeatureLevel = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUFeatureLevel_Undefined : WGPUFeatureLevel = 0u
/**
 * "Compatibility" profile which can be supported on OpenGL ES 3.1 and D3D11.
 */
const val WGPUFeatureLevel_Compatibility : WGPUFeatureLevel = 1u
/**
 * "Core" profile which can be supported on Vulkan/Metal/D3D12 (at least).
 */
const val WGPUFeatureLevel_Core : WGPUFeatureLevel = 2u
/**
 * "Core" profile which can be supported on Vulkan/Metal/D3D12 (at least).
 */
const val WGPUFeatureLevel_Force32 : WGPUFeatureLevel = 2147483647u

typealias WGPUFeatureName = UInt
const val WGPUFeatureName_CoreFeaturesAndLimits : WGPUFeatureName = 1u
const val WGPUFeatureName_DepthClipControl : WGPUFeatureName = 2u
const val WGPUFeatureName_Depth32FloatStencil8 : WGPUFeatureName = 3u
const val WGPUFeatureName_TextureCompressionBC : WGPUFeatureName = 4u
const val WGPUFeatureName_TextureCompressionBCSliced3D : WGPUFeatureName = 5u
const val WGPUFeatureName_TextureCompressionETC2 : WGPUFeatureName = 6u
const val WGPUFeatureName_TextureCompressionASTC : WGPUFeatureName = 7u
const val WGPUFeatureName_TextureCompressionASTCSliced3D : WGPUFeatureName = 8u
const val WGPUFeatureName_TimestampQuery : WGPUFeatureName = 9u
const val WGPUFeatureName_IndirectFirstInstance : WGPUFeatureName = 10u
const val WGPUFeatureName_ShaderF16 : WGPUFeatureName = 11u
const val WGPUFeatureName_RG11B10UfloatRenderable : WGPUFeatureName = 12u
const val WGPUFeatureName_BGRA8UnormStorage : WGPUFeatureName = 13u
const val WGPUFeatureName_Float32Filterable : WGPUFeatureName = 14u
const val WGPUFeatureName_Float32Blendable : WGPUFeatureName = 15u
const val WGPUFeatureName_ClipDistances : WGPUFeatureName = 16u
const val WGPUFeatureName_DualSourceBlending : WGPUFeatureName = 17u
const val WGPUFeatureName_Subgroups : WGPUFeatureName = 18u
const val WGPUFeatureName_TextureFormatsTier1 : WGPUFeatureName = 19u
const val WGPUFeatureName_TextureFormatsTier2 : WGPUFeatureName = 20u
const val WGPUFeatureName_PrimitiveIndex : WGPUFeatureName = 21u
const val WGPUFeatureName_TextureComponentSwizzle : WGPUFeatureName = 22u
const val WGPUFeatureName_SubgroupSizeControl : WGPUFeatureName = 23u
const val WGPUFeatureName_TextureCompressionUnaligned : WGPUFeatureName = 24u
const val WGPUFeatureName_AtomicVec2uMinMax : WGPUFeatureName = 25u
const val WGPUFeatureName_Force32 : WGPUFeatureName = 2147483647u

typealias WGPUFilterMode = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUFilterMode_Undefined : WGPUFilterMode = 0u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUFilterMode_Nearest : WGPUFilterMode = 1u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUFilterMode_Linear : WGPUFilterMode = 2u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUFilterMode_Force32 : WGPUFilterMode = 2147483647u

typealias WGPUFrontFace = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUFrontFace_Undefined : WGPUFrontFace = 0u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUFrontFace_CCW : WGPUFrontFace = 1u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUFrontFace_CW : WGPUFrontFace = 2u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUFrontFace_Force32 : WGPUFrontFace = 2147483647u

typealias WGPUIndexFormat = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUIndexFormat_Undefined : WGPUIndexFormat = 0u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUIndexFormat_Uint16 : WGPUIndexFormat = 1u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUIndexFormat_Uint32 : WGPUIndexFormat = 2u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUIndexFormat_Force32 : WGPUIndexFormat = 2147483647u

typealias WGPUInstanceFeatureName = UInt
/**
 * Enable use of ::wgpuInstanceWaitAny with `timeoutNS > 0`.
 */
const val WGPUInstanceFeatureName_TimedWaitAny : WGPUInstanceFeatureName = 1u
/**
 * Enable passing SPIR-V shaders to @ref wgpuDeviceCreateShaderModule,
 * via @ref WGPUShaderSourceSPIRV.
 */
const val WGPUInstanceFeatureName_ShaderSourceSPIRV : WGPUInstanceFeatureName = 2u
/**
 * Normally, a @ref WGPUAdapter can only create a single device. If this is
 * available and enabled, then adapters won't immediately expire when they
 * create a device, so can be reused to make multiple devices. They may
 * still expire for other reasons.
 */
const val WGPUInstanceFeatureName_MultipleDevicesPerAdapter : WGPUInstanceFeatureName = 3u
/**
 * Normally, a @ref WGPUAdapter can only create a single device. If this is
 * available and enabled, then adapters won't immediately expire when they
 * create a device, so can be reused to make multiple devices. They may
 * still expire for other reasons.
 */
const val WGPUInstanceFeatureName_Force32 : WGPUInstanceFeatureName = 2147483647u

typealias WGPULoadOp = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPULoadOp_Undefined : WGPULoadOp = 0u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPULoadOp_Load : WGPULoadOp = 1u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPULoadOp_Clear : WGPULoadOp = 2u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPULoadOp_Force32 : WGPULoadOp = 2147483647u

typealias WGPUMapAsyncStatus = UInt
const val WGPUMapAsyncStatus_Success : WGPUMapAsyncStatus = 1u
/**
 * See @ref CallbackStatuses.
 */
const val WGPUMapAsyncStatus_CallbackCancelled : WGPUMapAsyncStatus = 2u
/**
 * See @ref CallbackStatuses.
 */
const val WGPUMapAsyncStatus_Error : WGPUMapAsyncStatus = 3u
/**
 * See @ref CallbackStatuses.
 */
const val WGPUMapAsyncStatus_Aborted : WGPUMapAsyncStatus = 4u
/**
 * See @ref CallbackStatuses.
 */
const val WGPUMapAsyncStatus_Force32 : WGPUMapAsyncStatus = 2147483647u

typealias WGPUMipmapFilterMode = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUMipmapFilterMode_Undefined : WGPUMipmapFilterMode = 0u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUMipmapFilterMode_Nearest : WGPUMipmapFilterMode = 1u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUMipmapFilterMode_Linear : WGPUMipmapFilterMode = 2u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUMipmapFilterMode_Force32 : WGPUMipmapFilterMode = 2147483647u

typealias WGPUOptionalBool = UInt
/**
 * `0`.
 */
const val WGPUOptionalBool_False : WGPUOptionalBool = 0u
/**
 * `0`.
 */
const val WGPUOptionalBool_True : WGPUOptionalBool = 1u
/**
 * `0`.
 */
const val WGPUOptionalBool_Undefined : WGPUOptionalBool = 2u
/**
 * `0`.
 */
const val WGPUOptionalBool_Force32 : WGPUOptionalBool = 2147483647u

typealias WGPUPopErrorScopeStatus = UInt
/**
 * The error scope stack was successfully popped and a result was reported.
 */
const val WGPUPopErrorScopeStatus_Success : WGPUPopErrorScopeStatus = 1u
/**
 * See @ref CallbackStatuses.
 */
const val WGPUPopErrorScopeStatus_CallbackCancelled : WGPUPopErrorScopeStatus = 2u
/**
 * The error scope stack could not be popped, because it was empty.
 */
const val WGPUPopErrorScopeStatus_Error : WGPUPopErrorScopeStatus = 3u
/**
 * The error scope stack could not be popped, because it was empty.
 */
const val WGPUPopErrorScopeStatus_Force32 : WGPUPopErrorScopeStatus = 2147483647u

typealias WGPUPowerPreference = UInt
/**
 * `0`. No preference. (See also @ref SentinelValues.)
 */
const val WGPUPowerPreference_Undefined : WGPUPowerPreference = 0u
/**
 * `0`. No preference. (See also @ref SentinelValues.)
 */
const val WGPUPowerPreference_LowPower : WGPUPowerPreference = 1u
/**
 * `0`. No preference. (See also @ref SentinelValues.)
 */
const val WGPUPowerPreference_HighPerformance : WGPUPowerPreference = 2u
/**
 * `0`. No preference. (See also @ref SentinelValues.)
 */
const val WGPUPowerPreference_Force32 : WGPUPowerPreference = 2147483647u

typealias WGPUPredefinedColorSpace = UInt
const val WGPUPredefinedColorSpace_SRGB : WGPUPredefinedColorSpace = 1u
const val WGPUPredefinedColorSpace_DisplayP3 : WGPUPredefinedColorSpace = 2u
const val WGPUPredefinedColorSpace_Force32 : WGPUPredefinedColorSpace = 2147483647u

typealias WGPUPresentMode = UInt
/**
 * `0`. Present mode is not specified. Use the default.
 */
const val WGPUPresentMode_Undefined : WGPUPresentMode = 0u
/**
 * The presentation of the image to the user waits for the next vertical blanking period to update in a first-in, first-out manner.
 * Tearing cannot be observed and frame-loop will be limited to the display's refresh rate.
 * This is the only mode that's always available.
 */
const val WGPUPresentMode_Fifo : WGPUPresentMode = 1u
/**
 * The presentation of the image to the user tries to wait for the next vertical blanking period but may decide to not wait if a frame is presented late.
 * Tearing can sometimes be observed but late-frame don't produce a full-frame stutter in the presentation.
 * This is still a first-in, first-out mechanism so a frame-loop will be limited to the display's refresh rate.
 */
const val WGPUPresentMode_FifoRelaxed : WGPUPresentMode = 2u
/**
 * The presentation of the image to the user is updated immediately without waiting for a vertical blank.
 * Tearing can be observed but latency is minimized.
 */
const val WGPUPresentMode_Immediate : WGPUPresentMode = 3u
/**
 * The presentation of the image to the user waits for the next vertical blanking period to update to the latest provided image.
 * Tearing cannot be observed and a frame-loop is not limited to the display's refresh rate.
 */
const val WGPUPresentMode_Mailbox : WGPUPresentMode = 4u
/**
 * The presentation of the image to the user waits for the next vertical blanking period to update to the latest provided image.
 * Tearing cannot be observed and a frame-loop is not limited to the display's refresh rate.
 */
const val WGPUPresentMode_Force32 : WGPUPresentMode = 2147483647u

typealias WGPUPrimitiveTopology = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUPrimitiveTopology_Undefined : WGPUPrimitiveTopology = 0u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUPrimitiveTopology_PointList : WGPUPrimitiveTopology = 1u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUPrimitiveTopology_LineList : WGPUPrimitiveTopology = 2u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUPrimitiveTopology_LineStrip : WGPUPrimitiveTopology = 3u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUPrimitiveTopology_TriangleList : WGPUPrimitiveTopology = 4u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUPrimitiveTopology_TriangleStrip : WGPUPrimitiveTopology = 5u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUPrimitiveTopology_Force32 : WGPUPrimitiveTopology = 2147483647u

typealias WGPUQueryType = UInt
const val WGPUQueryType_Occlusion : WGPUQueryType = 1u
const val WGPUQueryType_Timestamp : WGPUQueryType = 2u
const val WGPUQueryType_Force32 : WGPUQueryType = 2147483647u

typealias WGPUQueueWorkDoneStatus = UInt
const val WGPUQueueWorkDoneStatus_Success : WGPUQueueWorkDoneStatus = 1u
/**
 * See @ref CallbackStatuses.
 */
const val WGPUQueueWorkDoneStatus_CallbackCancelled : WGPUQueueWorkDoneStatus = 2u
/**
 * There was some deterministic error. (Note this is currently never used,
 * but it will be relevant when it's possible to create a queue object.)
 */
const val WGPUQueueWorkDoneStatus_Error : WGPUQueueWorkDoneStatus = 3u
/**
 * There was some deterministic error. (Note this is currently never used,
 * but it will be relevant when it's possible to create a queue object.)
 */
const val WGPUQueueWorkDoneStatus_Force32 : WGPUQueueWorkDoneStatus = 2147483647u

typealias WGPURequestAdapterStatus = UInt
const val WGPURequestAdapterStatus_Success : WGPURequestAdapterStatus = 1u
/**
 * See @ref CallbackStatuses.
 */
const val WGPURequestAdapterStatus_CallbackCancelled : WGPURequestAdapterStatus = 2u
/**
 * See @ref CallbackStatuses.
 */
const val WGPURequestAdapterStatus_Unavailable : WGPURequestAdapterStatus = 3u
/**
 * See @ref CallbackStatuses.
 */
const val WGPURequestAdapterStatus_Error : WGPURequestAdapterStatus = 4u
/**
 * See @ref CallbackStatuses.
 */
const val WGPURequestAdapterStatus_Force32 : WGPURequestAdapterStatus = 2147483647u

typealias WGPURequestDeviceStatus = UInt
const val WGPURequestDeviceStatus_Success : WGPURequestDeviceStatus = 1u
/**
 * See @ref CallbackStatuses.
 */
const val WGPURequestDeviceStatus_CallbackCancelled : WGPURequestDeviceStatus = 2u
/**
 * See @ref CallbackStatuses.
 */
const val WGPURequestDeviceStatus_Error : WGPURequestDeviceStatus = 3u
/**
 * See @ref CallbackStatuses.
 */
const val WGPURequestDeviceStatus_Force32 : WGPURequestDeviceStatus = 2147483647u

typealias WGPUSamplerBindingType = UInt
/**
 * `0`. Indicates that this @ref WGPUSamplerBindingLayout member of
 * its parent @ref WGPUBindGroupLayoutEntry is not used.
 * (See also @ref SentinelValues.)
 */
const val WGPUSamplerBindingType_BindingNotUsed : WGPUSamplerBindingType = 0u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUSamplerBindingType_Undefined : WGPUSamplerBindingType = 1u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUSamplerBindingType_Filtering : WGPUSamplerBindingType = 2u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUSamplerBindingType_NonFiltering : WGPUSamplerBindingType = 3u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUSamplerBindingType_Comparison : WGPUSamplerBindingType = 4u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUSamplerBindingType_Force32 : WGPUSamplerBindingType = 2147483647u

typealias WGPUStatus = UInt
const val WGPUStatus_Success : WGPUStatus = 1u
const val WGPUStatus_Error : WGPUStatus = 2u
const val WGPUStatus_Force32 : WGPUStatus = 2147483647u

typealias WGPUStencilOperation = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUStencilOperation_Undefined : WGPUStencilOperation = 0u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUStencilOperation_Keep : WGPUStencilOperation = 1u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUStencilOperation_Zero : WGPUStencilOperation = 2u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUStencilOperation_Replace : WGPUStencilOperation = 3u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUStencilOperation_Invert : WGPUStencilOperation = 4u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUStencilOperation_IncrementClamp : WGPUStencilOperation = 5u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUStencilOperation_DecrementClamp : WGPUStencilOperation = 6u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUStencilOperation_IncrementWrap : WGPUStencilOperation = 7u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUStencilOperation_DecrementWrap : WGPUStencilOperation = 8u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUStencilOperation_Force32 : WGPUStencilOperation = 2147483647u

typealias WGPUStorageTextureAccess = UInt
/**
 * `0`. Indicates that this @ref WGPUStorageTextureBindingLayout member of
 * its parent @ref WGPUBindGroupLayoutEntry is not used.
 * (See also @ref SentinelValues.)
 */
const val WGPUStorageTextureAccess_BindingNotUsed : WGPUStorageTextureAccess = 0u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUStorageTextureAccess_Undefined : WGPUStorageTextureAccess = 1u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUStorageTextureAccess_WriteOnly : WGPUStorageTextureAccess = 2u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUStorageTextureAccess_ReadOnly : WGPUStorageTextureAccess = 3u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUStorageTextureAccess_ReadWrite : WGPUStorageTextureAccess = 4u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUStorageTextureAccess_Force32 : WGPUStorageTextureAccess = 2147483647u

typealias WGPUStoreOp = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUStoreOp_Undefined : WGPUStoreOp = 0u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUStoreOp_Store : WGPUStoreOp = 1u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUStoreOp_Discard : WGPUStoreOp = 2u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUStoreOp_Force32 : WGPUStoreOp = 2147483647u

typealias WGPUSType = UInt
const val WGPUSType_ShaderSourceSPIRV : WGPUSType = 1u
const val WGPUSType_ShaderSourceWGSL : WGPUSType = 2u
const val WGPUSType_RenderPassMaxDrawCount : WGPUSType = 3u
const val WGPUSType_SurfaceSourceMetalLayer : WGPUSType = 4u
const val WGPUSType_SurfaceSourceWindowsHWND : WGPUSType = 5u
const val WGPUSType_SurfaceSourceXlibWindow : WGPUSType = 6u
const val WGPUSType_SurfaceSourceWaylandSurface : WGPUSType = 7u
const val WGPUSType_SurfaceSourceAndroidNativeWindow : WGPUSType = 8u
const val WGPUSType_SurfaceSourceXCBWindow : WGPUSType = 9u
const val WGPUSType_SurfaceColorManagement : WGPUSType = 10u
const val WGPUSType_RequestAdapterWebXROptions : WGPUSType = 11u
const val WGPUSType_TextureComponentSwizzleDescriptor : WGPUSType = 12u
const val WGPUSType_ExternalTextureBindingLayout : WGPUSType = 13u
const val WGPUSType_ExternalTextureBindingEntry : WGPUSType = 14u
const val WGPUSType_CompatibilityModeLimits : WGPUSType = 15u
const val WGPUSType_TextureBindingViewDimension : WGPUSType = 16u
const val WGPUSType_Force32 : WGPUSType = 2147483647u

typealias WGPUSurfaceGetCurrentTextureStatus = UInt
/**
 * Yay! Everything is good and we can render this frame.
 */
const val WGPUSurfaceGetCurrentTextureStatus_SuccessOptimal : WGPUSurfaceGetCurrentTextureStatus = 1u
/**
 * Still OK - the surface can present the frame, but in a suboptimal way. The surface may need reconfiguration.
 */
const val WGPUSurfaceGetCurrentTextureStatus_SuccessSuboptimal : WGPUSurfaceGetCurrentTextureStatus = 2u
/**
 * Some operation timed out while trying to acquire the frame.
 */
const val WGPUSurfaceGetCurrentTextureStatus_Timeout : WGPUSurfaceGetCurrentTextureStatus = 3u
/**
 * The surface is too different to be used, compared to when it was originally created.
 */
const val WGPUSurfaceGetCurrentTextureStatus_Outdated : WGPUSurfaceGetCurrentTextureStatus = 4u
/**
 * The connection to whatever owns the surface was lost, or generally needs to be fully reinitialized.
 */
const val WGPUSurfaceGetCurrentTextureStatus_Lost : WGPUSurfaceGetCurrentTextureStatus = 5u
/**
 * There was some deterministic error (for example, the surface is not configured, or there was an @ref OutStructChainError). Should produce @ref ImplementationDefinedLogging containing details.
 */
const val WGPUSurfaceGetCurrentTextureStatus_Error : WGPUSurfaceGetCurrentTextureStatus = 6u
/**
 * There was some deterministic error (for example, the surface is not configured, or there was an @ref OutStructChainError). Should produce @ref ImplementationDefinedLogging containing details.
 */
const val WGPUSurfaceGetCurrentTextureStatus_Force32 : WGPUSurfaceGetCurrentTextureStatus = 2147483647u

typealias WGPUTextureAspect = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureAspect_Undefined : WGPUTextureAspect = 0u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureAspect_All : WGPUTextureAspect = 1u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureAspect_StencilOnly : WGPUTextureAspect = 2u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureAspect_DepthOnly : WGPUTextureAspect = 3u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureAspect_Force32 : WGPUTextureAspect = 2147483647u

typealias WGPUTextureDimension = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureDimension_Undefined : WGPUTextureDimension = 0u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureDimension_1D : WGPUTextureDimension = 1u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureDimension_2D : WGPUTextureDimension = 2u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureDimension_3D : WGPUTextureDimension = 3u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureDimension_Force32 : WGPUTextureDimension = 2147483647u

typealias WGPUTextureFormat = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_Undefined : WGPUTextureFormat = 0u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_R8Unorm : WGPUTextureFormat = 1u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_R8Snorm : WGPUTextureFormat = 2u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_R8Uint : WGPUTextureFormat = 3u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_R8Sint : WGPUTextureFormat = 4u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_R16Unorm : WGPUTextureFormat = 5u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_R16Snorm : WGPUTextureFormat = 6u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_R16Uint : WGPUTextureFormat = 7u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_R16Sint : WGPUTextureFormat = 8u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_R16Float : WGPUTextureFormat = 9u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RG8Unorm : WGPUTextureFormat = 10u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RG8Snorm : WGPUTextureFormat = 11u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RG8Uint : WGPUTextureFormat = 12u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RG8Sint : WGPUTextureFormat = 13u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_R32Float : WGPUTextureFormat = 14u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_R32Uint : WGPUTextureFormat = 15u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_R32Sint : WGPUTextureFormat = 16u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RG16Unorm : WGPUTextureFormat = 17u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RG16Snorm : WGPUTextureFormat = 18u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RG16Uint : WGPUTextureFormat = 19u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RG16Sint : WGPUTextureFormat = 20u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RG16Float : WGPUTextureFormat = 21u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RGBA8Unorm : WGPUTextureFormat = 22u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RGBA8UnormSrgb : WGPUTextureFormat = 23u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RGBA8Snorm : WGPUTextureFormat = 24u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RGBA8Uint : WGPUTextureFormat = 25u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RGBA8Sint : WGPUTextureFormat = 26u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_BGRA8Unorm : WGPUTextureFormat = 27u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_BGRA8UnormSrgb : WGPUTextureFormat = 28u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RGB10A2Uint : WGPUTextureFormat = 29u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RGB10A2Unorm : WGPUTextureFormat = 30u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RG11B10Ufloat : WGPUTextureFormat = 31u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RGB9E5Ufloat : WGPUTextureFormat = 32u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RG32Float : WGPUTextureFormat = 33u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RG32Uint : WGPUTextureFormat = 34u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RG32Sint : WGPUTextureFormat = 35u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RGBA16Unorm : WGPUTextureFormat = 36u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RGBA16Snorm : WGPUTextureFormat = 37u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RGBA16Uint : WGPUTextureFormat = 38u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RGBA16Sint : WGPUTextureFormat = 39u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RGBA16Float : WGPUTextureFormat = 40u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RGBA32Float : WGPUTextureFormat = 41u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RGBA32Uint : WGPUTextureFormat = 42u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_RGBA32Sint : WGPUTextureFormat = 43u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_Stencil8 : WGPUTextureFormat = 44u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_Depth16Unorm : WGPUTextureFormat = 45u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_Depth24Plus : WGPUTextureFormat = 46u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_Depth24PlusStencil8 : WGPUTextureFormat = 47u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_Depth32Float : WGPUTextureFormat = 48u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_Depth32FloatStencil8 : WGPUTextureFormat = 49u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_BC1RGBAUnorm : WGPUTextureFormat = 50u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_BC1RGBAUnormSrgb : WGPUTextureFormat = 51u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_BC2RGBAUnorm : WGPUTextureFormat = 52u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_BC2RGBAUnormSrgb : WGPUTextureFormat = 53u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_BC3RGBAUnorm : WGPUTextureFormat = 54u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_BC3RGBAUnormSrgb : WGPUTextureFormat = 55u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_BC4RUnorm : WGPUTextureFormat = 56u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_BC4RSnorm : WGPUTextureFormat = 57u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_BC5RGUnorm : WGPUTextureFormat = 58u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_BC5RGSnorm : WGPUTextureFormat = 59u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_BC6HRGBUfloat : WGPUTextureFormat = 60u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_BC6HRGBFloat : WGPUTextureFormat = 61u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_BC7RGBAUnorm : WGPUTextureFormat = 62u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_BC7RGBAUnormSrgb : WGPUTextureFormat = 63u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ETC2RGB8Unorm : WGPUTextureFormat = 64u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ETC2RGB8UnormSrgb : WGPUTextureFormat = 65u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ETC2RGB8A1Unorm : WGPUTextureFormat = 66u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ETC2RGB8A1UnormSrgb : WGPUTextureFormat = 67u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ETC2RGBA8Unorm : WGPUTextureFormat = 68u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ETC2RGBA8UnormSrgb : WGPUTextureFormat = 69u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_EACR11Unorm : WGPUTextureFormat = 70u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_EACR11Snorm : WGPUTextureFormat = 71u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_EACRG11Unorm : WGPUTextureFormat = 72u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_EACRG11Snorm : WGPUTextureFormat = 73u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC4x4Unorm : WGPUTextureFormat = 74u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC4x4UnormSrgb : WGPUTextureFormat = 75u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC5x4Unorm : WGPUTextureFormat = 76u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC5x4UnormSrgb : WGPUTextureFormat = 77u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC5x5Unorm : WGPUTextureFormat = 78u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC5x5UnormSrgb : WGPUTextureFormat = 79u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC6x5Unorm : WGPUTextureFormat = 80u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC6x5UnormSrgb : WGPUTextureFormat = 81u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC6x6Unorm : WGPUTextureFormat = 82u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC6x6UnormSrgb : WGPUTextureFormat = 83u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC8x5Unorm : WGPUTextureFormat = 84u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC8x5UnormSrgb : WGPUTextureFormat = 85u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC8x6Unorm : WGPUTextureFormat = 86u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC8x6UnormSrgb : WGPUTextureFormat = 87u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC8x8Unorm : WGPUTextureFormat = 88u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC8x8UnormSrgb : WGPUTextureFormat = 89u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC10x5Unorm : WGPUTextureFormat = 90u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC10x5UnormSrgb : WGPUTextureFormat = 91u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC10x6Unorm : WGPUTextureFormat = 92u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC10x6UnormSrgb : WGPUTextureFormat = 93u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC10x8Unorm : WGPUTextureFormat = 94u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC10x8UnormSrgb : WGPUTextureFormat = 95u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC10x10Unorm : WGPUTextureFormat = 96u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC10x10UnormSrgb : WGPUTextureFormat = 97u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC12x10Unorm : WGPUTextureFormat = 98u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC12x10UnormSrgb : WGPUTextureFormat = 99u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC12x12Unorm : WGPUTextureFormat = 100u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_ASTC12x12UnormSrgb : WGPUTextureFormat = 101u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureFormat_Force32 : WGPUTextureFormat = 2147483647u

typealias WGPUTextureSampleType = UInt
/**
 * `0`. Indicates that this @ref WGPUTextureBindingLayout member of
 * its parent @ref WGPUBindGroupLayoutEntry is not used.
 * (See also @ref SentinelValues.)
 */
const val WGPUTextureSampleType_BindingNotUsed : WGPUTextureSampleType = 0u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureSampleType_Undefined : WGPUTextureSampleType = 1u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureSampleType_Float : WGPUTextureSampleType = 2u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureSampleType_UnfilterableFloat : WGPUTextureSampleType = 3u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureSampleType_Depth : WGPUTextureSampleType = 4u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureSampleType_Sint : WGPUTextureSampleType = 5u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureSampleType_Uint : WGPUTextureSampleType = 6u
/**
 * `1`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureSampleType_Force32 : WGPUTextureSampleType = 2147483647u

typealias WGPUTextureViewDimension = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureViewDimension_Undefined : WGPUTextureViewDimension = 0u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureViewDimension_1D : WGPUTextureViewDimension = 1u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureViewDimension_2D : WGPUTextureViewDimension = 2u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureViewDimension_2DArray : WGPUTextureViewDimension = 3u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureViewDimension_Cube : WGPUTextureViewDimension = 4u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureViewDimension_CubeArray : WGPUTextureViewDimension = 5u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureViewDimension_3D : WGPUTextureViewDimension = 6u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUTextureViewDimension_Force32 : WGPUTextureViewDimension = 2147483647u

typealias WGPUToneMappingMode = UInt
const val WGPUToneMappingMode_Standard : WGPUToneMappingMode = 1u
const val WGPUToneMappingMode_Extended : WGPUToneMappingMode = 2u
const val WGPUToneMappingMode_Force32 : WGPUToneMappingMode = 2147483647u

typealias WGPUVertexFormat = UInt
const val WGPUVertexFormat_Uint8 : WGPUVertexFormat = 1u
const val WGPUVertexFormat_Uint8x2 : WGPUVertexFormat = 2u
const val WGPUVertexFormat_Uint8x4 : WGPUVertexFormat = 3u
const val WGPUVertexFormat_Sint8 : WGPUVertexFormat = 4u
const val WGPUVertexFormat_Sint8x2 : WGPUVertexFormat = 5u
const val WGPUVertexFormat_Sint8x4 : WGPUVertexFormat = 6u
const val WGPUVertexFormat_Unorm8 : WGPUVertexFormat = 7u
const val WGPUVertexFormat_Unorm8x2 : WGPUVertexFormat = 8u
const val WGPUVertexFormat_Unorm8x4 : WGPUVertexFormat = 9u
const val WGPUVertexFormat_Snorm8 : WGPUVertexFormat = 10u
const val WGPUVertexFormat_Snorm8x2 : WGPUVertexFormat = 11u
const val WGPUVertexFormat_Snorm8x4 : WGPUVertexFormat = 12u
const val WGPUVertexFormat_Uint16 : WGPUVertexFormat = 13u
const val WGPUVertexFormat_Uint16x2 : WGPUVertexFormat = 14u
const val WGPUVertexFormat_Uint16x4 : WGPUVertexFormat = 15u
const val WGPUVertexFormat_Sint16 : WGPUVertexFormat = 16u
const val WGPUVertexFormat_Sint16x2 : WGPUVertexFormat = 17u
const val WGPUVertexFormat_Sint16x4 : WGPUVertexFormat = 18u
const val WGPUVertexFormat_Unorm16 : WGPUVertexFormat = 19u
const val WGPUVertexFormat_Unorm16x2 : WGPUVertexFormat = 20u
const val WGPUVertexFormat_Unorm16x4 : WGPUVertexFormat = 21u
const val WGPUVertexFormat_Snorm16 : WGPUVertexFormat = 22u
const val WGPUVertexFormat_Snorm16x2 : WGPUVertexFormat = 23u
const val WGPUVertexFormat_Snorm16x4 : WGPUVertexFormat = 24u
const val WGPUVertexFormat_Float16 : WGPUVertexFormat = 25u
const val WGPUVertexFormat_Float16x2 : WGPUVertexFormat = 26u
const val WGPUVertexFormat_Float16x4 : WGPUVertexFormat = 27u
const val WGPUVertexFormat_Float32 : WGPUVertexFormat = 28u
const val WGPUVertexFormat_Float32x2 : WGPUVertexFormat = 29u
const val WGPUVertexFormat_Float32x3 : WGPUVertexFormat = 30u
const val WGPUVertexFormat_Float32x4 : WGPUVertexFormat = 31u
const val WGPUVertexFormat_Uint32 : WGPUVertexFormat = 32u
const val WGPUVertexFormat_Uint32x2 : WGPUVertexFormat = 33u
const val WGPUVertexFormat_Uint32x3 : WGPUVertexFormat = 34u
const val WGPUVertexFormat_Uint32x4 : WGPUVertexFormat = 35u
const val WGPUVertexFormat_Sint32 : WGPUVertexFormat = 36u
const val WGPUVertexFormat_Sint32x2 : WGPUVertexFormat = 37u
const val WGPUVertexFormat_Sint32x3 : WGPUVertexFormat = 38u
const val WGPUVertexFormat_Sint32x4 : WGPUVertexFormat = 39u
const val WGPUVertexFormat_Unorm10_10_10_2 : WGPUVertexFormat = 40u
const val WGPUVertexFormat_Unorm8x4BGRA : WGPUVertexFormat = 41u
const val WGPUVertexFormat_Snorm10_10_10_2 : WGPUVertexFormat = 42u
const val WGPUVertexFormat_Force32 : WGPUVertexFormat = 2147483647u

typealias WGPUVertexStepMode = UInt
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUVertexStepMode_Undefined : WGPUVertexStepMode = 0u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUVertexStepMode_Vertex : WGPUVertexStepMode = 1u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUVertexStepMode_Instance : WGPUVertexStepMode = 2u
/**
 * `0`. Indicates no value is passed for this argument. See @ref SentinelValues.
 */
const val WGPUVertexStepMode_Force32 : WGPUVertexStepMode = 2147483647u

typealias WGPUWaitStatus = UInt
/**
 * At least one WGPUFuture completed successfully.
 */
const val WGPUWaitStatus_Success : WGPUWaitStatus = 1u
/**
 * The wait operation succeeded, but no WGPUFutures completed within the timeout.
 */
const val WGPUWaitStatus_TimedOut : WGPUWaitStatus = 2u
/**
 * The call was invalid for some reason (see @ref Wait-Any).
 * Should produce @ref ImplementationDefinedLogging containing details.
 */
const val WGPUWaitStatus_Error : WGPUWaitStatus = 3u
/**
 * The call was invalid for some reason (see @ref Wait-Any).
 * Should produce @ref ImplementationDefinedLogging containing details.
 */
const val WGPUWaitStatus_Force32 : WGPUWaitStatus = 2147483647u

typealias WGPUWGSLLanguageFeatureName = UInt
const val WGPUWGSLLanguageFeatureName_ReadonlyAndReadwriteStorageTextures : WGPUWGSLLanguageFeatureName = 1u
const val WGPUWGSLLanguageFeatureName_Packed4x8IntegerDotProduct : WGPUWGSLLanguageFeatureName = 2u
const val WGPUWGSLLanguageFeatureName_UnrestrictedPointerParameters : WGPUWGSLLanguageFeatureName = 3u
const val WGPUWGSLLanguageFeatureName_PointerCompositeAccess : WGPUWGSLLanguageFeatureName = 4u
const val WGPUWGSLLanguageFeatureName_UniformBufferStandardLayout : WGPUWGSLLanguageFeatureName = 5u
const val WGPUWGSLLanguageFeatureName_SubgroupId : WGPUWGSLLanguageFeatureName = 6u
const val WGPUWGSLLanguageFeatureName_TextureAndSamplerLet : WGPUWGSLLanguageFeatureName = 7u
const val WGPUWGSLLanguageFeatureName_SubgroupUniformity : WGPUWGSLLanguageFeatureName = 8u
const val WGPUWGSLLanguageFeatureName_TextureFormatsTier1 : WGPUWGSLLanguageFeatureName = 9u
const val WGPUWGSLLanguageFeatureName_LinearIndexing : WGPUWGSLLanguageFeatureName = 10u
const val WGPUWGSLLanguageFeatureName_ImmediateAddressSpace : WGPUWGSLLanguageFeatureName = 11u
const val WGPUWGSLLanguageFeatureName_BufferView : WGPUWGSLLanguageFeatureName = 12u
const val WGPUWGSLLanguageFeatureName_SwizzleAssignment : WGPUWGSLLanguageFeatureName = 13u
const val WGPUWGSLLanguageFeatureName_FragmentDepth : WGPUWGSLLanguageFeatureName = 14u
const val WGPUWGSLLanguageFeatureName_Force32 : WGPUWGSLLanguageFeatureName = 2147483647u

expect interface WGPUChainedStruct {
    var next: WGPUChainedStruct?
    var sType: WGPUSType
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUChainedStruct
        fun allocate(allocator: MemoryAllocator): WGPUChainedStruct
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUChainedStruct) -> Unit): ArrayHolder<WGPUChainedStruct>
    }
}

expect interface WGPUBufferMapCallbackInfo {
    var nextInChain: WGPUChainedStruct?
    var mode: WGPUCallbackMode
    var callback: NativeAddress?
    var userdata1: NativeAddress?
    var userdata2: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUBufferMapCallbackInfo
        fun allocate(allocator: MemoryAllocator): WGPUBufferMapCallbackInfo
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUBufferMapCallbackInfo) -> Unit): ArrayHolder<WGPUBufferMapCallbackInfo>
    }
}

expect interface WGPUCompilationInfoCallbackInfo {
    var nextInChain: WGPUChainedStruct?
    var mode: WGPUCallbackMode
    var callback: NativeAddress?
    var userdata1: NativeAddress?
    var userdata2: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUCompilationInfoCallbackInfo
        fun allocate(allocator: MemoryAllocator): WGPUCompilationInfoCallbackInfo
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUCompilationInfoCallbackInfo) -> Unit): ArrayHolder<WGPUCompilationInfoCallbackInfo>
    }
}

expect interface WGPUCreateComputePipelineAsyncCallbackInfo {
    var nextInChain: WGPUChainedStruct?
    var mode: WGPUCallbackMode
    var callback: NativeAddress?
    var userdata1: NativeAddress?
    var userdata2: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUCreateComputePipelineAsyncCallbackInfo
        fun allocate(allocator: MemoryAllocator): WGPUCreateComputePipelineAsyncCallbackInfo
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUCreateComputePipelineAsyncCallbackInfo) -> Unit): ArrayHolder<WGPUCreateComputePipelineAsyncCallbackInfo>
    }
}

expect interface WGPUCreateRenderPipelineAsyncCallbackInfo {
    var nextInChain: WGPUChainedStruct?
    var mode: WGPUCallbackMode
    var callback: NativeAddress?
    var userdata1: NativeAddress?
    var userdata2: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUCreateRenderPipelineAsyncCallbackInfo
        fun allocate(allocator: MemoryAllocator): WGPUCreateRenderPipelineAsyncCallbackInfo
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUCreateRenderPipelineAsyncCallbackInfo) -> Unit): ArrayHolder<WGPUCreateRenderPipelineAsyncCallbackInfo>
    }
}

expect interface WGPUDeviceLostCallbackInfo {
    var nextInChain: WGPUChainedStruct?
    var mode: WGPUCallbackMode
    var callback: NativeAddress?
    var userdata1: NativeAddress?
    var userdata2: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUDeviceLostCallbackInfo
        fun allocate(allocator: MemoryAllocator): WGPUDeviceLostCallbackInfo
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUDeviceLostCallbackInfo) -> Unit): ArrayHolder<WGPUDeviceLostCallbackInfo>
    }
}

expect interface WGPUPopErrorScopeCallbackInfo {
    var nextInChain: WGPUChainedStruct?
    var mode: WGPUCallbackMode
    var callback: NativeAddress?
    var userdata1: NativeAddress?
    var userdata2: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUPopErrorScopeCallbackInfo
        fun allocate(allocator: MemoryAllocator): WGPUPopErrorScopeCallbackInfo
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUPopErrorScopeCallbackInfo) -> Unit): ArrayHolder<WGPUPopErrorScopeCallbackInfo>
    }
}

expect interface WGPUQueueWorkDoneCallbackInfo {
    var nextInChain: WGPUChainedStruct?
    var mode: WGPUCallbackMode
    var callback: NativeAddress?
    var userdata1: NativeAddress?
    var userdata2: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUQueueWorkDoneCallbackInfo
        fun allocate(allocator: MemoryAllocator): WGPUQueueWorkDoneCallbackInfo
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUQueueWorkDoneCallbackInfo) -> Unit): ArrayHolder<WGPUQueueWorkDoneCallbackInfo>
    }
}

expect interface WGPURequestAdapterCallbackInfo {
    var nextInChain: WGPUChainedStruct?
    var mode: WGPUCallbackMode
    var callback: NativeAddress?
    var userdata1: NativeAddress?
    var userdata2: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPURequestAdapterCallbackInfo
        fun allocate(allocator: MemoryAllocator): WGPURequestAdapterCallbackInfo
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPURequestAdapterCallbackInfo) -> Unit): ArrayHolder<WGPURequestAdapterCallbackInfo>
    }
}

expect interface WGPURequestDeviceCallbackInfo {
    var nextInChain: WGPUChainedStruct?
    var mode: WGPUCallbackMode
    var callback: NativeAddress?
    var userdata1: NativeAddress?
    var userdata2: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPURequestDeviceCallbackInfo
        fun allocate(allocator: MemoryAllocator): WGPURequestDeviceCallbackInfo
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPURequestDeviceCallbackInfo) -> Unit): ArrayHolder<WGPURequestDeviceCallbackInfo>
    }
}

expect interface WGPUUncapturedErrorCallbackInfo {
    var nextInChain: WGPUChainedStruct?
    var callback: NativeAddress?
    var userdata1: NativeAddress?
    var userdata2: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUUncapturedErrorCallbackInfo
        fun allocate(allocator: MemoryAllocator): WGPUUncapturedErrorCallbackInfo
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUUncapturedErrorCallbackInfo) -> Unit): ArrayHolder<WGPUUncapturedErrorCallbackInfo>
    }
}

expect interface WGPUBlendComponent {
    var operation: WGPUBlendOperation
    var srcFactor: WGPUBlendFactor
    var dstFactor: WGPUBlendFactor
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUBlendComponent
        fun allocate(allocator: MemoryAllocator): WGPUBlendComponent
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUBlendComponent) -> Unit): ArrayHolder<WGPUBlendComponent>
    }
}

expect interface WGPUBufferBindingLayout {
    var nextInChain: WGPUChainedStruct?
    var type: WGPUBufferBindingType
    var hasDynamicOffset: UInt
    var minBindingSize: ULong
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUBufferBindingLayout
        fun allocate(allocator: MemoryAllocator): WGPUBufferBindingLayout
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUBufferBindingLayout) -> Unit): ArrayHolder<WGPUBufferBindingLayout>
    }
}

expect interface WGPUColor {
    var r: Double
    var g: Double
    var b: Double
    var a: Double
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUColor
        fun allocate(allocator: MemoryAllocator): WGPUColor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUColor) -> Unit): ArrayHolder<WGPUColor>
    }
}

expect interface WGPUCommandBufferDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUCommandBufferDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUCommandBufferDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUCommandBufferDescriptor) -> Unit): ArrayHolder<WGPUCommandBufferDescriptor>
    }
}

expect interface WGPUCompatibilityModeLimits {
    var chain: WGPUChainedStruct
    var maxStorageBuffersInVertexStage: UInt
    var maxStorageTexturesInVertexStage: UInt
    var maxStorageBuffersInFragmentStage: UInt
    var maxStorageTexturesInFragmentStage: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUCompatibilityModeLimits
        fun allocate(allocator: MemoryAllocator): WGPUCompatibilityModeLimits
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUCompatibilityModeLimits) -> Unit): ArrayHolder<WGPUCompatibilityModeLimits>
    }
}

expect interface WGPUConstantEntry {
    var nextInChain: WGPUChainedStruct?
    var key: WGPUStringView
    var value: Double
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUConstantEntry
        fun allocate(allocator: MemoryAllocator): WGPUConstantEntry
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUConstantEntry) -> Unit): ArrayHolder<WGPUConstantEntry>
    }
}

expect interface WGPUExtent3D {
    var width: UInt
    var height: UInt
    var depthOrArrayLayers: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUExtent3D
        fun allocate(allocator: MemoryAllocator): WGPUExtent3D
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUExtent3D) -> Unit): ArrayHolder<WGPUExtent3D>
    }
}

expect interface WGPUExternalTextureBindingEntry {
    var chain: WGPUChainedStruct
    var externalTexture: WGPUExternalTexture?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUExternalTextureBindingEntry
        fun allocate(allocator: MemoryAllocator): WGPUExternalTextureBindingEntry
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUExternalTextureBindingEntry) -> Unit): ArrayHolder<WGPUExternalTextureBindingEntry>
    }
}

expect interface WGPUExternalTextureBindingLayout {
    var chain: WGPUChainedStruct
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUExternalTextureBindingLayout
        fun allocate(allocator: MemoryAllocator): WGPUExternalTextureBindingLayout
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUExternalTextureBindingLayout) -> Unit): ArrayHolder<WGPUExternalTextureBindingLayout>
    }
}

expect interface WGPUFuture {
    var id: ULong
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUFuture
        fun allocate(allocator: MemoryAllocator): WGPUFuture
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUFuture) -> Unit): ArrayHolder<WGPUFuture>
    }
}

expect interface WGPUInstanceLimits {
    var nextInChain: WGPUChainedStruct?
    var timedWaitAnyMaxCount: ULong
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUInstanceLimits
        fun allocate(allocator: MemoryAllocator): WGPUInstanceLimits
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUInstanceLimits) -> Unit): ArrayHolder<WGPUInstanceLimits>
    }
}

expect interface WGPUMultisampleState {
    var nextInChain: WGPUChainedStruct?
    var count: UInt
    var mask: UInt
    var alphaToCoverageEnabled: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUMultisampleState
        fun allocate(allocator: MemoryAllocator): WGPUMultisampleState
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUMultisampleState) -> Unit): ArrayHolder<WGPUMultisampleState>
    }
}

expect interface WGPUOrigin3D {
    var x: UInt
    var y: UInt
    var z: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUOrigin3D
        fun allocate(allocator: MemoryAllocator): WGPUOrigin3D
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUOrigin3D) -> Unit): ArrayHolder<WGPUOrigin3D>
    }
}

expect interface WGPUPassTimestampWrites {
    var nextInChain: WGPUChainedStruct?
    var querySet: WGPUQuerySet?
    var beginningOfPassWriteIndex: UInt
    var endOfPassWriteIndex: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUPassTimestampWrites
        fun allocate(allocator: MemoryAllocator): WGPUPassTimestampWrites
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUPassTimestampWrites) -> Unit): ArrayHolder<WGPUPassTimestampWrites>
    }
}

expect interface WGPUPrimitiveState {
    var nextInChain: WGPUChainedStruct?
    var topology: WGPUPrimitiveTopology
    var stripIndexFormat: WGPUIndexFormat
    var frontFace: WGPUFrontFace
    var cullMode: WGPUCullMode
    var unclippedDepth: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUPrimitiveState
        fun allocate(allocator: MemoryAllocator): WGPUPrimitiveState
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUPrimitiveState) -> Unit): ArrayHolder<WGPUPrimitiveState>
    }
}

expect interface WGPUQuerySetDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    var type: WGPUQueryType
    var count: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUQuerySetDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUQuerySetDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUQuerySetDescriptor) -> Unit): ArrayHolder<WGPUQuerySetDescriptor>
    }
}

expect interface WGPUQueueDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUQueueDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUQueueDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUQueueDescriptor) -> Unit): ArrayHolder<WGPUQueueDescriptor>
    }
}

expect interface WGPURenderBundleDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPURenderBundleDescriptor
        fun allocate(allocator: MemoryAllocator): WGPURenderBundleDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPURenderBundleDescriptor) -> Unit): ArrayHolder<WGPURenderBundleDescriptor>
    }
}

expect interface WGPURenderPassDepthStencilAttachment {
    var nextInChain: WGPUChainedStruct?
    var view: WGPUTextureView?
    var depthLoadOp: WGPULoadOp
    var depthStoreOp: WGPUStoreOp
    var depthClearValue: Float
    var depthReadOnly: UInt
    var stencilLoadOp: WGPULoadOp
    var stencilStoreOp: WGPUStoreOp
    var stencilClearValue: UInt
    var stencilReadOnly: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPURenderPassDepthStencilAttachment
        fun allocate(allocator: MemoryAllocator): WGPURenderPassDepthStencilAttachment
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPURenderPassDepthStencilAttachment) -> Unit): ArrayHolder<WGPURenderPassDepthStencilAttachment>
    }
}

expect interface WGPURenderPassMaxDrawCount {
    var chain: WGPUChainedStruct
    var maxDrawCount: ULong
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPURenderPassMaxDrawCount
        fun allocate(allocator: MemoryAllocator): WGPURenderPassMaxDrawCount
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPURenderPassMaxDrawCount) -> Unit): ArrayHolder<WGPURenderPassMaxDrawCount>
    }
}

expect interface WGPURequestAdapterWebXROptions {
    var chain: WGPUChainedStruct
    var xrCompatible: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPURequestAdapterWebXROptions
        fun allocate(allocator: MemoryAllocator): WGPURequestAdapterWebXROptions
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPURequestAdapterWebXROptions) -> Unit): ArrayHolder<WGPURequestAdapterWebXROptions>
    }
}

expect interface WGPUSamplerBindingLayout {
    var nextInChain: WGPUChainedStruct?
    var type: WGPUSamplerBindingType
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSamplerBindingLayout
        fun allocate(allocator: MemoryAllocator): WGPUSamplerBindingLayout
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSamplerBindingLayout) -> Unit): ArrayHolder<WGPUSamplerBindingLayout>
    }
}

expect interface WGPUShaderSourceSPIRV {
    var chain: WGPUChainedStruct
    var codeSize: UInt
    var code: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUShaderSourceSPIRV
        fun allocate(allocator: MemoryAllocator): WGPUShaderSourceSPIRV
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUShaderSourceSPIRV) -> Unit): ArrayHolder<WGPUShaderSourceSPIRV>
    }
}

expect interface WGPUShaderSourceWGSL {
    var chain: WGPUChainedStruct
    var code: WGPUStringView
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUShaderSourceWGSL
        fun allocate(allocator: MemoryAllocator): WGPUShaderSourceWGSL
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUShaderSourceWGSL) -> Unit): ArrayHolder<WGPUShaderSourceWGSL>
    }
}

expect interface WGPUStencilFaceState {
    var compare: WGPUCompareFunction
    var failOp: WGPUStencilOperation
    var depthFailOp: WGPUStencilOperation
    var passOp: WGPUStencilOperation
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUStencilFaceState
        fun allocate(allocator: MemoryAllocator): WGPUStencilFaceState
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUStencilFaceState) -> Unit): ArrayHolder<WGPUStencilFaceState>
    }
}

expect interface WGPUStorageTextureBindingLayout {
    var nextInChain: WGPUChainedStruct?
    var access: WGPUStorageTextureAccess
    var format: WGPUTextureFormat
    var viewDimension: WGPUTextureViewDimension
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUStorageTextureBindingLayout
        fun allocate(allocator: MemoryAllocator): WGPUStorageTextureBindingLayout
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUStorageTextureBindingLayout) -> Unit): ArrayHolder<WGPUStorageTextureBindingLayout>
    }
}

expect interface WGPUSupportedFeatures {
    var featureCount: ULong
    var features: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSupportedFeatures
        fun allocate(allocator: MemoryAllocator): WGPUSupportedFeatures
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSupportedFeatures) -> Unit): ArrayHolder<WGPUSupportedFeatures>
    }
}

expect interface WGPUSupportedInstanceFeatures {
    var featureCount: ULong
    var features: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSupportedInstanceFeatures
        fun allocate(allocator: MemoryAllocator): WGPUSupportedInstanceFeatures
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSupportedInstanceFeatures) -> Unit): ArrayHolder<WGPUSupportedInstanceFeatures>
    }
}

expect interface WGPUSupportedWGSLLanguageFeatures {
    var featureCount: ULong
    var features: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSupportedWGSLLanguageFeatures
        fun allocate(allocator: MemoryAllocator): WGPUSupportedWGSLLanguageFeatures
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSupportedWGSLLanguageFeatures) -> Unit): ArrayHolder<WGPUSupportedWGSLLanguageFeatures>
    }
}

expect interface WGPUSurfaceCapabilities {
    var nextInChain: WGPUChainedStruct?
    var usages: ULong
    var formatCount: ULong
    var formats: NativeAddress?
    var presentModeCount: ULong
    var presentModes: NativeAddress?
    var alphaModeCount: ULong
    var alphaModes: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSurfaceCapabilities
        fun allocate(allocator: MemoryAllocator): WGPUSurfaceCapabilities
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSurfaceCapabilities) -> Unit): ArrayHolder<WGPUSurfaceCapabilities>
    }
}

expect interface WGPUSurfaceColorManagement {
    var chain: WGPUChainedStruct
    var colorSpace: WGPUPredefinedColorSpace
    var toneMappingMode: WGPUToneMappingMode
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSurfaceColorManagement
        fun allocate(allocator: MemoryAllocator): WGPUSurfaceColorManagement
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSurfaceColorManagement) -> Unit): ArrayHolder<WGPUSurfaceColorManagement>
    }
}

expect interface WGPUSurfaceConfiguration {
    var nextInChain: WGPUChainedStruct?
    var device: WGPUDevice?
    var format: WGPUTextureFormat
    var usage: ULong
    var width: UInt
    var height: UInt
    var viewFormatCount: ULong
    var viewFormats: NativeAddress?
    var alphaMode: WGPUCompositeAlphaMode
    var presentMode: WGPUPresentMode
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSurfaceConfiguration
        fun allocate(allocator: MemoryAllocator): WGPUSurfaceConfiguration
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSurfaceConfiguration) -> Unit): ArrayHolder<WGPUSurfaceConfiguration>
    }
}

expect interface WGPUSurfaceSourceAndroidNativeWindow {
    var chain: WGPUChainedStruct
    var window: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSurfaceSourceAndroidNativeWindow
        fun allocate(allocator: MemoryAllocator): WGPUSurfaceSourceAndroidNativeWindow
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSurfaceSourceAndroidNativeWindow) -> Unit): ArrayHolder<WGPUSurfaceSourceAndroidNativeWindow>
    }
}

expect interface WGPUSurfaceSourceMetalLayer {
    var chain: WGPUChainedStruct
    var layer: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSurfaceSourceMetalLayer
        fun allocate(allocator: MemoryAllocator): WGPUSurfaceSourceMetalLayer
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSurfaceSourceMetalLayer) -> Unit): ArrayHolder<WGPUSurfaceSourceMetalLayer>
    }
}

expect interface WGPUSurfaceSourceWaylandSurface {
    var chain: WGPUChainedStruct
    var display: NativeAddress?
    var surface: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSurfaceSourceWaylandSurface
        fun allocate(allocator: MemoryAllocator): WGPUSurfaceSourceWaylandSurface
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSurfaceSourceWaylandSurface) -> Unit): ArrayHolder<WGPUSurfaceSourceWaylandSurface>
    }
}

expect interface WGPUSurfaceSourceWindowsHWND {
    var chain: WGPUChainedStruct
    var hinstance: NativeAddress?
    var hwnd: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSurfaceSourceWindowsHWND
        fun allocate(allocator: MemoryAllocator): WGPUSurfaceSourceWindowsHWND
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSurfaceSourceWindowsHWND) -> Unit): ArrayHolder<WGPUSurfaceSourceWindowsHWND>
    }
}

expect interface WGPUSurfaceSourceXCBWindow {
    var chain: WGPUChainedStruct
    var connection: NativeAddress?
    var window: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSurfaceSourceXCBWindow
        fun allocate(allocator: MemoryAllocator): WGPUSurfaceSourceXCBWindow
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSurfaceSourceXCBWindow) -> Unit): ArrayHolder<WGPUSurfaceSourceXCBWindow>
    }
}

expect interface WGPUSurfaceSourceXlibWindow {
    var chain: WGPUChainedStruct
    var display: NativeAddress?
    var window: ULong
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSurfaceSourceXlibWindow
        fun allocate(allocator: MemoryAllocator): WGPUSurfaceSourceXlibWindow
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSurfaceSourceXlibWindow) -> Unit): ArrayHolder<WGPUSurfaceSourceXlibWindow>
    }
}

expect interface WGPUSurfaceTexture {
    var nextInChain: WGPUChainedStruct?
    var texture: WGPUTexture?
    var status: WGPUSurfaceGetCurrentTextureStatus
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSurfaceTexture
        fun allocate(allocator: MemoryAllocator): WGPUSurfaceTexture
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSurfaceTexture) -> Unit): ArrayHolder<WGPUSurfaceTexture>
    }
}

expect interface WGPUTexelCopyBufferLayout {
    var offset: ULong
    var bytesPerRow: UInt
    var rowsPerImage: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUTexelCopyBufferLayout
        fun allocate(allocator: MemoryAllocator): WGPUTexelCopyBufferLayout
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUTexelCopyBufferLayout) -> Unit): ArrayHolder<WGPUTexelCopyBufferLayout>
    }
}

expect interface WGPUTextureBindingLayout {
    var nextInChain: WGPUChainedStruct?
    var sampleType: WGPUTextureSampleType
    var viewDimension: WGPUTextureViewDimension
    var multisampled: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUTextureBindingLayout
        fun allocate(allocator: MemoryAllocator): WGPUTextureBindingLayout
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUTextureBindingLayout) -> Unit): ArrayHolder<WGPUTextureBindingLayout>
    }
}

expect interface WGPUTextureBindingViewDimension {
    var chain: WGPUChainedStruct
    var textureBindingViewDimension: WGPUTextureViewDimension
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUTextureBindingViewDimension
        fun allocate(allocator: MemoryAllocator): WGPUTextureBindingViewDimension
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUTextureBindingViewDimension) -> Unit): ArrayHolder<WGPUTextureBindingViewDimension>
    }
}

expect interface WGPUTextureComponentSwizzle {
    var r: WGPUComponentSwizzle
    var g: WGPUComponentSwizzle
    var b: WGPUComponentSwizzle
    var a: WGPUComponentSwizzle
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUTextureComponentSwizzle
        fun allocate(allocator: MemoryAllocator): WGPUTextureComponentSwizzle
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUTextureComponentSwizzle) -> Unit): ArrayHolder<WGPUTextureComponentSwizzle>
    }
}

expect interface WGPUVertexAttribute {
    var nextInChain: WGPUChainedStruct?
    var format: WGPUVertexFormat
    var offset: ULong
    var shaderLocation: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUVertexAttribute
        fun allocate(allocator: MemoryAllocator): WGPUVertexAttribute
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUVertexAttribute) -> Unit): ArrayHolder<WGPUVertexAttribute>
    }
}

expect interface WGPUBindGroupEntry {
    var nextInChain: WGPUChainedStruct?
    var binding: UInt
    var buffer: WGPUBuffer?
    var offset: ULong
    var size: ULong
    var sampler: WGPUSampler?
    var textureView: WGPUTextureView?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUBindGroupEntry
        fun allocate(allocator: MemoryAllocator): WGPUBindGroupEntry
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUBindGroupEntry) -> Unit): ArrayHolder<WGPUBindGroupEntry>
    }
}

expect interface WGPUBindGroupLayoutEntry {
    var nextInChain: WGPUChainedStruct?
    var binding: UInt
    var visibility: ULong
    var bindingArraySize: UInt
    var buffer: WGPUBufferBindingLayout
    var sampler: WGPUSamplerBindingLayout
    var texture: WGPUTextureBindingLayout
    var storageTexture: WGPUStorageTextureBindingLayout
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUBindGroupLayoutEntry
        fun allocate(allocator: MemoryAllocator): WGPUBindGroupLayoutEntry
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUBindGroupLayoutEntry) -> Unit): ArrayHolder<WGPUBindGroupLayoutEntry>
    }
}

expect interface WGPUBlendState {
    var color: WGPUBlendComponent
    var alpha: WGPUBlendComponent
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUBlendState
        fun allocate(allocator: MemoryAllocator): WGPUBlendState
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUBlendState) -> Unit): ArrayHolder<WGPUBlendState>
    }
}

expect interface WGPUBufferDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    var usage: ULong
    var size: ULong
    var mappedAtCreation: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUBufferDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUBufferDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUBufferDescriptor) -> Unit): ArrayHolder<WGPUBufferDescriptor>
    }
}

expect interface WGPUCommandEncoderDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUCommandEncoderDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUCommandEncoderDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUCommandEncoderDescriptor) -> Unit): ArrayHolder<WGPUCommandEncoderDescriptor>
    }
}

expect interface WGPUCompilationMessage {
    var nextInChain: WGPUChainedStruct?
    var message: WGPUStringView
    var type: WGPUCompilationMessageType
    var lineNum: ULong
    var linePos: ULong
    var offset: ULong
    var length: ULong
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUCompilationMessage
        fun allocate(allocator: MemoryAllocator): WGPUCompilationMessage
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUCompilationMessage) -> Unit): ArrayHolder<WGPUCompilationMessage>
    }
}

expect interface WGPUComputePassDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    var timestampWrites: WGPUPassTimestampWrites?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUComputePassDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUComputePassDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUComputePassDescriptor) -> Unit): ArrayHolder<WGPUComputePassDescriptor>
    }
}

expect interface WGPUComputeState {
    var nextInChain: WGPUChainedStruct?
    var module: WGPUShaderModule?
    var entryPoint: WGPUStringView
    var constantCount: ULong
    var constants: WGPUConstantEntry?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUComputeState
        fun allocate(allocator: MemoryAllocator): WGPUComputeState
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUComputeState) -> Unit): ArrayHolder<WGPUComputeState>
    }
}

expect interface WGPUDepthStencilState {
    var nextInChain: WGPUChainedStruct?
    var format: WGPUTextureFormat
    var depthWriteEnabled: WGPUOptionalBool
    var depthCompare: WGPUCompareFunction
    var stencilFront: WGPUStencilFaceState
    var stencilBack: WGPUStencilFaceState
    var stencilReadMask: UInt
    var stencilWriteMask: UInt
    var depthBias: Int
    var depthBiasSlopeScale: Float
    var depthBiasClamp: Float
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUDepthStencilState
        fun allocate(allocator: MemoryAllocator): WGPUDepthStencilState
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUDepthStencilState) -> Unit): ArrayHolder<WGPUDepthStencilState>
    }
}

expect interface WGPUFutureWaitInfo {
    var future: WGPUFuture
    var completed: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUFutureWaitInfo
        fun allocate(allocator: MemoryAllocator): WGPUFutureWaitInfo
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUFutureWaitInfo) -> Unit): ArrayHolder<WGPUFutureWaitInfo>
    }
}

expect interface WGPUInstanceDescriptor {
    var nextInChain: WGPUChainedStruct?
    var requiredFeatureCount: ULong
    var requiredFeatures: NativeAddress?
    var requiredLimits: WGPUInstanceLimits?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUInstanceDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUInstanceDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUInstanceDescriptor) -> Unit): ArrayHolder<WGPUInstanceDescriptor>
    }
}

expect interface WGPULimits {
    var nextInChain: WGPUChainedStruct?
    var maxTextureDimension1D: UInt
    var maxTextureDimension2D: UInt
    var maxTextureDimension3D: UInt
    var maxTextureArrayLayers: UInt
    var maxBindGroups: UInt
    var maxBindGroupsPlusVertexBuffers: UInt
    var maxBindingsPerBindGroup: UInt
    var maxDynamicUniformBuffersPerPipelineLayout: UInt
    var maxDynamicStorageBuffersPerPipelineLayout: UInt
    var maxSampledTexturesPerShaderStage: UInt
    var maxSamplersPerShaderStage: UInt
    var maxStorageBuffersPerShaderStage: UInt
    var maxStorageTexturesPerShaderStage: UInt
    var maxUniformBuffersPerShaderStage: UInt
    var maxUniformBufferBindingSize: ULong
    var maxStorageBufferBindingSize: ULong
    var minUniformBufferOffsetAlignment: UInt
    var minStorageBufferOffsetAlignment: UInt
    var maxVertexBuffers: UInt
    var maxBufferSize: ULong
    var maxVertexAttributes: UInt
    var maxVertexBufferArrayStride: UInt
    var maxInterStageShaderVariables: UInt
    var maxColorAttachments: UInt
    var maxColorAttachmentBytesPerSample: UInt
    var maxComputeWorkgroupStorageSize: UInt
    var maxComputeInvocationsPerWorkgroup: UInt
    var maxComputeWorkgroupSizeX: UInt
    var maxComputeWorkgroupSizeY: UInt
    var maxComputeWorkgroupSizeZ: UInt
    var maxComputeWorkgroupsPerDimension: UInt
    var maxImmediateSize: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPULimits
        fun allocate(allocator: MemoryAllocator): WGPULimits
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPULimits) -> Unit): ArrayHolder<WGPULimits>
    }
}

expect interface WGPURenderBundleEncoderDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    var colorFormatCount: ULong
    var colorFormats: NativeAddress?
    var depthStencilFormat: WGPUTextureFormat
    var sampleCount: UInt
    var depthReadOnly: UInt
    var stencilReadOnly: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPURenderBundleEncoderDescriptor
        fun allocate(allocator: MemoryAllocator): WGPURenderBundleEncoderDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPURenderBundleEncoderDescriptor) -> Unit): ArrayHolder<WGPURenderBundleEncoderDescriptor>
    }
}

expect interface WGPURenderPassColorAttachment {
    var nextInChain: WGPUChainedStruct?
    var view: WGPUTextureView?
    var depthSlice: UInt
    var resolveTarget: WGPUTextureView?
    var loadOp: WGPULoadOp
    var storeOp: WGPUStoreOp
    var clearValue: WGPUColor
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPURenderPassColorAttachment
        fun allocate(allocator: MemoryAllocator): WGPURenderPassColorAttachment
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPURenderPassColorAttachment) -> Unit): ArrayHolder<WGPURenderPassColorAttachment>
    }
}

expect interface WGPURequestAdapterOptions {
    var nextInChain: WGPUChainedStruct?
    var featureLevel: WGPUFeatureLevel
    var powerPreference: WGPUPowerPreference
    var forceFallbackAdapter: UInt
    var backendType: WGPUBackendType
    var compatibleSurface: WGPUSurface?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPURequestAdapterOptions
        fun allocate(allocator: MemoryAllocator): WGPURequestAdapterOptions
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPURequestAdapterOptions) -> Unit): ArrayHolder<WGPURequestAdapterOptions>
    }
}

expect interface WGPUSamplerDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    var addressModeU: WGPUAddressMode
    var addressModeV: WGPUAddressMode
    var addressModeW: WGPUAddressMode
    var magFilter: WGPUFilterMode
    var minFilter: WGPUFilterMode
    var mipmapFilter: WGPUMipmapFilterMode
    var lodMinClamp: Float
    var lodMaxClamp: Float
    var compare: WGPUCompareFunction
    var maxAnisotropy: UShort
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSamplerDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUSamplerDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSamplerDescriptor) -> Unit): ArrayHolder<WGPUSamplerDescriptor>
    }
}

expect interface WGPUShaderModuleDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUShaderModuleDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUShaderModuleDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUShaderModuleDescriptor) -> Unit): ArrayHolder<WGPUShaderModuleDescriptor>
    }
}

expect interface WGPUSurfaceDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSurfaceDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUSurfaceDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSurfaceDescriptor) -> Unit): ArrayHolder<WGPUSurfaceDescriptor>
    }
}

expect interface WGPUTexelCopyBufferInfo {
    var layout: WGPUTexelCopyBufferLayout
    var buffer: WGPUBuffer?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUTexelCopyBufferInfo
        fun allocate(allocator: MemoryAllocator): WGPUTexelCopyBufferInfo
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUTexelCopyBufferInfo) -> Unit): ArrayHolder<WGPUTexelCopyBufferInfo>
    }
}

expect interface WGPUTexelCopyTextureInfo {
    var texture: WGPUTexture?
    var mipLevel: UInt
    var origin: WGPUOrigin3D
    var aspect: WGPUTextureAspect
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUTexelCopyTextureInfo
        fun allocate(allocator: MemoryAllocator): WGPUTexelCopyTextureInfo
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUTexelCopyTextureInfo) -> Unit): ArrayHolder<WGPUTexelCopyTextureInfo>
    }
}

expect interface WGPUTextureComponentSwizzleDescriptor {
    var chain: WGPUChainedStruct
    var swizzle: WGPUTextureComponentSwizzle
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUTextureComponentSwizzleDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUTextureComponentSwizzleDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUTextureComponentSwizzleDescriptor) -> Unit): ArrayHolder<WGPUTextureComponentSwizzleDescriptor>
    }
}

expect interface WGPUTextureDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    var usage: ULong
    var dimension: WGPUTextureDimension
    var size: WGPUExtent3D
    var format: WGPUTextureFormat
    var mipLevelCount: UInt
    var sampleCount: UInt
    var viewFormatCount: ULong
    var viewFormats: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUTextureDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUTextureDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUTextureDescriptor) -> Unit): ArrayHolder<WGPUTextureDescriptor>
    }
}

expect interface WGPUVertexBufferLayout {
    var nextInChain: WGPUChainedStruct?
    var stepMode: WGPUVertexStepMode
    var arrayStride: ULong
    var attributeCount: ULong
    var attributes: WGPUVertexAttribute?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUVertexBufferLayout
        fun allocate(allocator: MemoryAllocator): WGPUVertexBufferLayout
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUVertexBufferLayout) -> Unit): ArrayHolder<WGPUVertexBufferLayout>
    }
}

expect interface WGPUAdapterInfo {
    var nextInChain: WGPUChainedStruct?
    var vendor: WGPUStringView
    var architecture: WGPUStringView
    var device: WGPUStringView
    var description: WGPUStringView
    var backendType: WGPUBackendType
    var adapterType: WGPUAdapterType
    var vendorID: UInt
    var deviceID: UInt
    var subgroupMinSize: UInt
    var subgroupMaxSize: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUAdapterInfo
        fun allocate(allocator: MemoryAllocator): WGPUAdapterInfo
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUAdapterInfo) -> Unit): ArrayHolder<WGPUAdapterInfo>
    }
}

expect interface WGPUBindGroupDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    var layout: WGPUBindGroupLayout?
    var entryCount: ULong
    var entries: WGPUBindGroupEntry?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUBindGroupDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUBindGroupDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUBindGroupDescriptor) -> Unit): ArrayHolder<WGPUBindGroupDescriptor>
    }
}

expect interface WGPUBindGroupLayoutDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    var entryCount: ULong
    var entries: WGPUBindGroupLayoutEntry?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUBindGroupLayoutDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUBindGroupLayoutDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUBindGroupLayoutDescriptor) -> Unit): ArrayHolder<WGPUBindGroupLayoutDescriptor>
    }
}

expect interface WGPUColorTargetState {
    var nextInChain: WGPUChainedStruct?
    var format: WGPUTextureFormat
    var blend: WGPUBlendState?
    var writeMask: ULong
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUColorTargetState
        fun allocate(allocator: MemoryAllocator): WGPUColorTargetState
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUColorTargetState) -> Unit): ArrayHolder<WGPUColorTargetState>
    }
}

expect interface WGPUCompilationInfo {
    var nextInChain: WGPUChainedStruct?
    var messageCount: ULong
    var messages: WGPUCompilationMessage?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUCompilationInfo
        fun allocate(allocator: MemoryAllocator): WGPUCompilationInfo
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUCompilationInfo) -> Unit): ArrayHolder<WGPUCompilationInfo>
    }
}

expect interface WGPUComputePipelineDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    var layout: WGPUPipelineLayout?
    var compute: WGPUComputeState
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUComputePipelineDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUComputePipelineDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUComputePipelineDescriptor) -> Unit): ArrayHolder<WGPUComputePipelineDescriptor>
    }
}

expect interface WGPUDeviceDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    var requiredFeatureCount: ULong
    var requiredFeatures: NativeAddress?
    var requiredLimits: WGPULimits?
    var defaultQueue: WGPUQueueDescriptor
    var deviceLostCallbackInfo: WGPUDeviceLostCallbackInfo
    var uncapturedErrorCallbackInfo: WGPUUncapturedErrorCallbackInfo
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUDeviceDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUDeviceDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUDeviceDescriptor) -> Unit): ArrayHolder<WGPUDeviceDescriptor>
    }
}

expect interface WGPUPipelineLayoutDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    var bindGroupLayoutCount: ULong
    var bindGroupLayouts: NativeAddress?
    var immediateSize: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUPipelineLayoutDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUPipelineLayoutDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUPipelineLayoutDescriptor) -> Unit): ArrayHolder<WGPUPipelineLayoutDescriptor>
    }
}

expect interface WGPUTextureViewDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    var format: WGPUTextureFormat
    var dimension: WGPUTextureViewDimension
    var baseMipLevel: UInt
    var mipLevelCount: UInt
    var baseArrayLayer: UInt
    var arrayLayerCount: UInt
    var aspect: WGPUTextureAspect
    var usage: ULong
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUTextureViewDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUTextureViewDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUTextureViewDescriptor) -> Unit): ArrayHolder<WGPUTextureViewDescriptor>
    }
}

expect interface WGPUVertexState {
    var nextInChain: WGPUChainedStruct?
    var module: WGPUShaderModule?
    var entryPoint: WGPUStringView
    var constantCount: ULong
    var constants: WGPUConstantEntry?
    var bufferCount: ULong
    var buffers: WGPUVertexBufferLayout?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUVertexState
        fun allocate(allocator: MemoryAllocator): WGPUVertexState
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUVertexState) -> Unit): ArrayHolder<WGPUVertexState>
    }
}

expect interface WGPUFragmentState {
    var nextInChain: WGPUChainedStruct?
    var module: WGPUShaderModule?
    var entryPoint: WGPUStringView
    var constantCount: ULong
    var constants: WGPUConstantEntry?
    var targetCount: ULong
    var targets: WGPUColorTargetState?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUFragmentState
        fun allocate(allocator: MemoryAllocator): WGPUFragmentState
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUFragmentState) -> Unit): ArrayHolder<WGPUFragmentState>
    }
}

expect interface WGPURenderPassDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    var colorAttachmentCount: ULong
    var colorAttachments: WGPURenderPassColorAttachment?
    var depthStencilAttachment: WGPURenderPassDepthStencilAttachment?
    var occlusionQuerySet: WGPUQuerySet?
    var timestampWrites: WGPUPassTimestampWrites?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPURenderPassDescriptor
        fun allocate(allocator: MemoryAllocator): WGPURenderPassDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPURenderPassDescriptor) -> Unit): ArrayHolder<WGPURenderPassDescriptor>
    }
}

expect interface WGPURenderPipelineDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    var layout: WGPUPipelineLayout?
    var vertex: WGPUVertexState
    var primitive: WGPUPrimitiveState
    var depthStencil: WGPUDepthStencilState?
    var multisample: WGPUMultisampleState
    var fragment: WGPUFragmentState?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPURenderPipelineDescriptor
        fun allocate(allocator: MemoryAllocator): WGPURenderPipelineDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPURenderPipelineDescriptor) -> Unit): ArrayHolder<WGPURenderPipelineDescriptor>
    }
}

expect fun wgpuCreateInstance(descriptor: WGPUInstanceDescriptor?): WGPUInstance?

expect fun wgpuGetInstanceFeatures(features: WGPUSupportedInstanceFeatures?): Unit

expect fun wgpuGetInstanceLimits(limits: WGPUInstanceLimits?): WGPUStatus

expect fun wgpuHasInstanceFeature(feature: WGPUInstanceFeatureName): UInt

expect fun wgpuGetProcAddress(procName: WGPUStringView): NativeAddress?

expect fun wgpuAdapterGetFeatures(adapter: WGPUAdapter?, features: WGPUSupportedFeatures?): Unit

expect fun wgpuAdapterGetInfo(adapter: WGPUAdapter?, info: WGPUAdapterInfo?): WGPUStatus

expect fun wgpuAdapterGetLimits(adapter: WGPUAdapter?, limits: WGPULimits?): WGPUStatus

expect fun wgpuAdapterHasFeature(adapter: WGPUAdapter?, feature: WGPUFeatureName): UInt

expect fun wgpuAdapterRequestDevice(allocator: MemoryAllocator, adapter: WGPUAdapter?, descriptor: WGPUDeviceDescriptor?, callbackInfo: WGPURequestDeviceCallbackInfo): WGPUFuture

expect fun wgpuAdapterAddRef(adapter: WGPUAdapter?): Unit

expect fun wgpuAdapterRelease(adapter: WGPUAdapter?): Unit

expect fun wgpuAdapterInfoFreeMembers(adapterInfo: WGPUAdapterInfo): Unit

expect fun wgpuBindGroupSetLabel(bindGroup: WGPUBindGroup?, label: WGPUStringView): Unit

expect fun wgpuBindGroupAddRef(bindGroup: WGPUBindGroup?): Unit

expect fun wgpuBindGroupRelease(bindGroup: WGPUBindGroup?): Unit

expect fun wgpuBindGroupLayoutSetLabel(bindGroupLayout: WGPUBindGroupLayout?, label: WGPUStringView): Unit

expect fun wgpuBindGroupLayoutAddRef(bindGroupLayout: WGPUBindGroupLayout?): Unit

expect fun wgpuBindGroupLayoutRelease(bindGroupLayout: WGPUBindGroupLayout?): Unit

expect fun wgpuBufferDestroy(buffer: WGPUBuffer?): Unit

expect fun wgpuBufferGetConstMappedRange(buffer: WGPUBuffer?, offset: ULong, size: ULong): NativeAddress?

expect fun wgpuBufferGetMappedRange(buffer: WGPUBuffer?, offset: ULong, size: ULong): NativeAddress?

expect fun wgpuBufferGetMapState(buffer: WGPUBuffer?): WGPUBufferMapState

expect fun wgpuBufferGetSize(buffer: WGPUBuffer?): ULong

expect fun wgpuBufferGetUsage(buffer: WGPUBuffer?): ULong

expect fun wgpuBufferMapAsync(allocator: MemoryAllocator, buffer: WGPUBuffer?, mode: ULong, offset: ULong, size: ULong, callbackInfo: WGPUBufferMapCallbackInfo): WGPUFuture

expect fun wgpuBufferReadMappedRange(buffer: WGPUBuffer?, offset: ULong, data: NativeAddress?, size: ULong): WGPUStatus

expect fun wgpuBufferSetLabel(buffer: WGPUBuffer?, label: WGPUStringView): Unit

expect fun wgpuBufferUnmap(buffer: WGPUBuffer?): Unit

expect fun wgpuBufferWriteMappedRange(buffer: WGPUBuffer?, offset: ULong, data: NativeAddress?, size: ULong): WGPUStatus

expect fun wgpuBufferAddRef(buffer: WGPUBuffer?): Unit

expect fun wgpuBufferRelease(buffer: WGPUBuffer?): Unit

expect fun wgpuCommandBufferSetLabel(commandBuffer: WGPUCommandBuffer?, label: WGPUStringView): Unit

expect fun wgpuCommandBufferAddRef(commandBuffer: WGPUCommandBuffer?): Unit

expect fun wgpuCommandBufferRelease(commandBuffer: WGPUCommandBuffer?): Unit

expect fun wgpuCommandEncoderBeginComputePass(commandEncoder: WGPUCommandEncoder?, descriptor: WGPUComputePassDescriptor?): WGPUComputePassEncoder?

expect fun wgpuCommandEncoderBeginRenderPass(commandEncoder: WGPUCommandEncoder?, descriptor: WGPURenderPassDescriptor?): WGPURenderPassEncoder?

expect fun wgpuCommandEncoderClearBuffer(commandEncoder: WGPUCommandEncoder?, buffer: WGPUBuffer?, offset: ULong, size: ULong): Unit

expect fun wgpuCommandEncoderCopyBufferToBuffer(commandEncoder: WGPUCommandEncoder?, source: WGPUBuffer?, sourceOffset: ULong, destination: WGPUBuffer?, destinationOffset: ULong, size: ULong): Unit

expect fun wgpuCommandEncoderCopyBufferToTexture(commandEncoder: WGPUCommandEncoder?, source: WGPUTexelCopyBufferInfo?, destination: WGPUTexelCopyTextureInfo?, copySize: WGPUExtent3D?): Unit

expect fun wgpuCommandEncoderCopyTextureToBuffer(commandEncoder: WGPUCommandEncoder?, source: WGPUTexelCopyTextureInfo?, destination: WGPUTexelCopyBufferInfo?, copySize: WGPUExtent3D?): Unit

expect fun wgpuCommandEncoderCopyTextureToTexture(commandEncoder: WGPUCommandEncoder?, source: WGPUTexelCopyTextureInfo?, destination: WGPUTexelCopyTextureInfo?, copySize: WGPUExtent3D?): Unit

expect fun wgpuCommandEncoderFinish(commandEncoder: WGPUCommandEncoder?, descriptor: WGPUCommandBufferDescriptor?): WGPUCommandBuffer?

expect fun wgpuCommandEncoderInsertDebugMarker(commandEncoder: WGPUCommandEncoder?, markerLabel: WGPUStringView): Unit

expect fun wgpuCommandEncoderPopDebugGroup(commandEncoder: WGPUCommandEncoder?): Unit

expect fun wgpuCommandEncoderPushDebugGroup(commandEncoder: WGPUCommandEncoder?, groupLabel: WGPUStringView): Unit

expect fun wgpuCommandEncoderResolveQuerySet(commandEncoder: WGPUCommandEncoder?, querySet: WGPUQuerySet?, firstQuery: UInt, queryCount: UInt, destination: WGPUBuffer?, destinationOffset: ULong): Unit

expect fun wgpuCommandEncoderSetLabel(commandEncoder: WGPUCommandEncoder?, label: WGPUStringView): Unit

expect fun wgpuCommandEncoderWriteTimestamp(commandEncoder: WGPUCommandEncoder?, querySet: WGPUQuerySet?, queryIndex: UInt): Unit

expect fun wgpuCommandEncoderAddRef(commandEncoder: WGPUCommandEncoder?): Unit

expect fun wgpuCommandEncoderRelease(commandEncoder: WGPUCommandEncoder?): Unit

expect fun wgpuComputePassEncoderDispatchWorkgroups(computePassEncoder: WGPUComputePassEncoder?, workgroupCountX: UInt, workgroupCountY: UInt, workgroupCountZ: UInt): Unit

expect fun wgpuComputePassEncoderDispatchWorkgroupsIndirect(computePassEncoder: WGPUComputePassEncoder?, indirectBuffer: WGPUBuffer?, indirectOffset: ULong): Unit

expect fun wgpuComputePassEncoderEnd(computePassEncoder: WGPUComputePassEncoder?): Unit

expect fun wgpuComputePassEncoderInsertDebugMarker(computePassEncoder: WGPUComputePassEncoder?, markerLabel: WGPUStringView): Unit

expect fun wgpuComputePassEncoderPopDebugGroup(computePassEncoder: WGPUComputePassEncoder?): Unit

expect fun wgpuComputePassEncoderPushDebugGroup(computePassEncoder: WGPUComputePassEncoder?, groupLabel: WGPUStringView): Unit

expect fun wgpuComputePassEncoderSetBindGroup(computePassEncoder: WGPUComputePassEncoder?, groupIndex: UInt, group: WGPUBindGroup?, dynamicOffsetCount: ULong, dynamicOffsets: NativeAddress?): Unit

expect fun wgpuComputePassEncoderSetImmediates(computePassEncoder: WGPUComputePassEncoder?, offset: UInt, data: NativeAddress?, size: ULong): Unit

expect fun wgpuComputePassEncoderSetLabel(computePassEncoder: WGPUComputePassEncoder?, label: WGPUStringView): Unit

expect fun wgpuComputePassEncoderSetPipeline(computePassEncoder: WGPUComputePassEncoder?, pipeline: WGPUComputePipeline?): Unit

expect fun wgpuComputePassEncoderAddRef(computePassEncoder: WGPUComputePassEncoder?): Unit

expect fun wgpuComputePassEncoderRelease(computePassEncoder: WGPUComputePassEncoder?): Unit

expect fun wgpuComputePipelineGetBindGroupLayout(computePipeline: WGPUComputePipeline?, groupIndex: UInt): WGPUBindGroupLayout?

expect fun wgpuComputePipelineSetLabel(computePipeline: WGPUComputePipeline?, label: WGPUStringView): Unit

expect fun wgpuComputePipelineAddRef(computePipeline: WGPUComputePipeline?): Unit

expect fun wgpuComputePipelineRelease(computePipeline: WGPUComputePipeline?): Unit

expect fun wgpuDeviceCreateBindGroup(device: WGPUDevice?, descriptor: WGPUBindGroupDescriptor?): WGPUBindGroup?

expect fun wgpuDeviceCreateBindGroupLayout(device: WGPUDevice?, descriptor: WGPUBindGroupLayoutDescriptor?): WGPUBindGroupLayout?

expect fun wgpuDeviceCreateBuffer(device: WGPUDevice?, descriptor: WGPUBufferDescriptor?): WGPUBuffer?

expect fun wgpuDeviceCreateCommandEncoder(device: WGPUDevice?, descriptor: WGPUCommandEncoderDescriptor?): WGPUCommandEncoder?

expect fun wgpuDeviceCreateComputePipeline(device: WGPUDevice?, descriptor: WGPUComputePipelineDescriptor?): WGPUComputePipeline?

expect fun wgpuDeviceCreateComputePipelineAsync(allocator: MemoryAllocator, device: WGPUDevice?, descriptor: WGPUComputePipelineDescriptor?, callbackInfo: WGPUCreateComputePipelineAsyncCallbackInfo): WGPUFuture

expect fun wgpuDeviceCreatePipelineLayout(device: WGPUDevice?, descriptor: WGPUPipelineLayoutDescriptor?): WGPUPipelineLayout?

expect fun wgpuDeviceCreateQuerySet(device: WGPUDevice?, descriptor: WGPUQuerySetDescriptor?): WGPUQuerySet?

expect fun wgpuDeviceCreateRenderBundleEncoder(device: WGPUDevice?, descriptor: WGPURenderBundleEncoderDescriptor?): WGPURenderBundleEncoder?

expect fun wgpuDeviceCreateRenderPipeline(device: WGPUDevice?, descriptor: WGPURenderPipelineDescriptor?): WGPURenderPipeline?

expect fun wgpuDeviceCreateRenderPipelineAsync(allocator: MemoryAllocator, device: WGPUDevice?, descriptor: WGPURenderPipelineDescriptor?, callbackInfo: WGPUCreateRenderPipelineAsyncCallbackInfo): WGPUFuture

expect fun wgpuDeviceCreateSampler(device: WGPUDevice?, descriptor: WGPUSamplerDescriptor?): WGPUSampler?

expect fun wgpuDeviceCreateShaderModule(device: WGPUDevice?, descriptor: WGPUShaderModuleDescriptor?): WGPUShaderModule?

expect fun wgpuDeviceCreateTexture(device: WGPUDevice?, descriptor: WGPUTextureDescriptor?): WGPUTexture?

expect fun wgpuDeviceDestroy(device: WGPUDevice?): Unit

expect fun wgpuDeviceGetAdapterInfo(device: WGPUDevice?, adapterInfo: WGPUAdapterInfo?): WGPUStatus

expect fun wgpuDeviceGetFeatures(device: WGPUDevice?, features: WGPUSupportedFeatures?): Unit

expect fun wgpuDeviceGetLimits(device: WGPUDevice?, limits: WGPULimits?): WGPUStatus

expect fun wgpuDeviceGetLostFuture(allocator: MemoryAllocator, device: WGPUDevice?): WGPUFuture

expect fun wgpuDeviceGetQueue(device: WGPUDevice?): WGPUQueue?

expect fun wgpuDeviceHasFeature(device: WGPUDevice?, feature: WGPUFeatureName): UInt

expect fun wgpuDevicePopErrorScope(allocator: MemoryAllocator, device: WGPUDevice?, callbackInfo: WGPUPopErrorScopeCallbackInfo): WGPUFuture

expect fun wgpuDevicePushErrorScope(device: WGPUDevice?, filter: WGPUErrorFilter): Unit

expect fun wgpuDeviceSetLabel(device: WGPUDevice?, label: WGPUStringView): Unit

expect fun wgpuDeviceAddRef(device: WGPUDevice?): Unit

expect fun wgpuDeviceRelease(device: WGPUDevice?): Unit

expect fun wgpuExternalTextureSetLabel(externalTexture: WGPUExternalTexture?, label: WGPUStringView): Unit

expect fun wgpuExternalTextureAddRef(externalTexture: WGPUExternalTexture?): Unit

expect fun wgpuExternalTextureRelease(externalTexture: WGPUExternalTexture?): Unit

expect fun wgpuInstanceCreateSurface(instance: WGPUInstance?, descriptor: WGPUSurfaceDescriptor?): WGPUSurface?

expect fun wgpuInstanceGetWGSLLanguageFeatures(instance: WGPUInstance?, features: WGPUSupportedWGSLLanguageFeatures?): Unit

expect fun wgpuInstanceHasWGSLLanguageFeature(instance: WGPUInstance?, feature: WGPUWGSLLanguageFeatureName): UInt

expect fun wgpuInstanceProcessEvents(instance: WGPUInstance?): Unit

expect fun wgpuInstanceRequestAdapter(allocator: MemoryAllocator, instance: WGPUInstance?, options: WGPURequestAdapterOptions?, callbackInfo: WGPURequestAdapterCallbackInfo): WGPUFuture

expect fun wgpuInstanceWaitAny(instance: WGPUInstance?, futureCount: ULong, futures: WGPUFutureWaitInfo?, timeoutNS: ULong): WGPUWaitStatus

expect fun wgpuInstanceAddRef(instance: WGPUInstance?): Unit

expect fun wgpuInstanceRelease(instance: WGPUInstance?): Unit

expect fun wgpuPipelineLayoutSetLabel(pipelineLayout: WGPUPipelineLayout?, label: WGPUStringView): Unit

expect fun wgpuPipelineLayoutAddRef(pipelineLayout: WGPUPipelineLayout?): Unit

expect fun wgpuPipelineLayoutRelease(pipelineLayout: WGPUPipelineLayout?): Unit

expect fun wgpuQuerySetDestroy(querySet: WGPUQuerySet?): Unit

expect fun wgpuQuerySetGetCount(querySet: WGPUQuerySet?): UInt

expect fun wgpuQuerySetGetType(querySet: WGPUQuerySet?): WGPUQueryType

expect fun wgpuQuerySetSetLabel(querySet: WGPUQuerySet?, label: WGPUStringView): Unit

expect fun wgpuQuerySetAddRef(querySet: WGPUQuerySet?): Unit

expect fun wgpuQuerySetRelease(querySet: WGPUQuerySet?): Unit

expect fun wgpuQueueOnSubmittedWorkDone(allocator: MemoryAllocator, queue: WGPUQueue?, callbackInfo: WGPUQueueWorkDoneCallbackInfo): WGPUFuture

expect fun wgpuQueueSetLabel(queue: WGPUQueue?, label: WGPUStringView): Unit

expect fun wgpuQueueSubmit(queue: WGPUQueue?, commandCount: ULong, commands: NativeAddress?): Unit

expect fun wgpuQueueWriteBuffer(queue: WGPUQueue?, buffer: WGPUBuffer?, bufferOffset: ULong, data: NativeAddress?, size: ULong): Unit

expect fun wgpuQueueWriteTexture(queue: WGPUQueue?, destination: WGPUTexelCopyTextureInfo?, data: NativeAddress?, dataSize: ULong, dataLayout: WGPUTexelCopyBufferLayout?, writeSize: WGPUExtent3D?): Unit

expect fun wgpuQueueAddRef(queue: WGPUQueue?): Unit

expect fun wgpuQueueRelease(queue: WGPUQueue?): Unit

expect fun wgpuRenderBundleSetLabel(renderBundle: WGPURenderBundle?, label: WGPUStringView): Unit

expect fun wgpuRenderBundleAddRef(renderBundle: WGPURenderBundle?): Unit

expect fun wgpuRenderBundleRelease(renderBundle: WGPURenderBundle?): Unit

expect fun wgpuRenderBundleEncoderDraw(renderBundleEncoder: WGPURenderBundleEncoder?, vertexCount: UInt, instanceCount: UInt, firstVertex: UInt, firstInstance: UInt): Unit

expect fun wgpuRenderBundleEncoderDrawIndexed(renderBundleEncoder: WGPURenderBundleEncoder?, indexCount: UInt, instanceCount: UInt, firstIndex: UInt, baseVertex: Int, firstInstance: UInt): Unit

expect fun wgpuRenderBundleEncoderDrawIndexedIndirect(renderBundleEncoder: WGPURenderBundleEncoder?, indirectBuffer: WGPUBuffer?, indirectOffset: ULong): Unit

expect fun wgpuRenderBundleEncoderDrawIndirect(renderBundleEncoder: WGPURenderBundleEncoder?, indirectBuffer: WGPUBuffer?, indirectOffset: ULong): Unit

expect fun wgpuRenderBundleEncoderFinish(renderBundleEncoder: WGPURenderBundleEncoder?, descriptor: WGPURenderBundleDescriptor?): WGPURenderBundle?

expect fun wgpuRenderBundleEncoderInsertDebugMarker(renderBundleEncoder: WGPURenderBundleEncoder?, markerLabel: WGPUStringView): Unit

expect fun wgpuRenderBundleEncoderPopDebugGroup(renderBundleEncoder: WGPURenderBundleEncoder?): Unit

expect fun wgpuRenderBundleEncoderPushDebugGroup(renderBundleEncoder: WGPURenderBundleEncoder?, groupLabel: WGPUStringView): Unit

expect fun wgpuRenderBundleEncoderSetBindGroup(renderBundleEncoder: WGPURenderBundleEncoder?, groupIndex: UInt, group: WGPUBindGroup?, dynamicOffsetCount: ULong, dynamicOffsets: NativeAddress?): Unit

expect fun wgpuRenderBundleEncoderSetImmediates(renderBundleEncoder: WGPURenderBundleEncoder?, offset: UInt, data: NativeAddress?, size: ULong): Unit

expect fun wgpuRenderBundleEncoderSetIndexBuffer(renderBundleEncoder: WGPURenderBundleEncoder?, buffer: WGPUBuffer?, format: WGPUIndexFormat, offset: ULong, size: ULong): Unit

expect fun wgpuRenderBundleEncoderSetLabel(renderBundleEncoder: WGPURenderBundleEncoder?, label: WGPUStringView): Unit

expect fun wgpuRenderBundleEncoderSetPipeline(renderBundleEncoder: WGPURenderBundleEncoder?, pipeline: WGPURenderPipeline?): Unit

expect fun wgpuRenderBundleEncoderSetVertexBuffer(renderBundleEncoder: WGPURenderBundleEncoder?, slot: UInt, buffer: WGPUBuffer?, offset: ULong, size: ULong): Unit

expect fun wgpuRenderBundleEncoderAddRef(renderBundleEncoder: WGPURenderBundleEncoder?): Unit

expect fun wgpuRenderBundleEncoderRelease(renderBundleEncoder: WGPURenderBundleEncoder?): Unit

expect fun wgpuRenderPassEncoderBeginOcclusionQuery(renderPassEncoder: WGPURenderPassEncoder?, queryIndex: UInt): Unit

expect fun wgpuRenderPassEncoderDraw(renderPassEncoder: WGPURenderPassEncoder?, vertexCount: UInt, instanceCount: UInt, firstVertex: UInt, firstInstance: UInt): Unit

expect fun wgpuRenderPassEncoderDrawIndexed(renderPassEncoder: WGPURenderPassEncoder?, indexCount: UInt, instanceCount: UInt, firstIndex: UInt, baseVertex: Int, firstInstance: UInt): Unit

expect fun wgpuRenderPassEncoderDrawIndexedIndirect(renderPassEncoder: WGPURenderPassEncoder?, indirectBuffer: WGPUBuffer?, indirectOffset: ULong): Unit

expect fun wgpuRenderPassEncoderDrawIndirect(renderPassEncoder: WGPURenderPassEncoder?, indirectBuffer: WGPUBuffer?, indirectOffset: ULong): Unit

expect fun wgpuRenderPassEncoderEnd(renderPassEncoder: WGPURenderPassEncoder?): Unit

expect fun wgpuRenderPassEncoderEndOcclusionQuery(renderPassEncoder: WGPURenderPassEncoder?): Unit

expect fun wgpuRenderPassEncoderExecuteBundles(renderPassEncoder: WGPURenderPassEncoder?, bundleCount: ULong, bundles: NativeAddress?): Unit

expect fun wgpuRenderPassEncoderInsertDebugMarker(renderPassEncoder: WGPURenderPassEncoder?, markerLabel: WGPUStringView): Unit

expect fun wgpuRenderPassEncoderPopDebugGroup(renderPassEncoder: WGPURenderPassEncoder?): Unit

expect fun wgpuRenderPassEncoderPushDebugGroup(renderPassEncoder: WGPURenderPassEncoder?, groupLabel: WGPUStringView): Unit

expect fun wgpuRenderPassEncoderSetBindGroup(renderPassEncoder: WGPURenderPassEncoder?, groupIndex: UInt, group: WGPUBindGroup?, dynamicOffsetCount: ULong, dynamicOffsets: NativeAddress?): Unit

expect fun wgpuRenderPassEncoderSetBlendConstant(renderPassEncoder: WGPURenderPassEncoder?, color: WGPUColor?): Unit

expect fun wgpuRenderPassEncoderSetImmediates(renderPassEncoder: WGPURenderPassEncoder?, offset: UInt, data: NativeAddress?, size: ULong): Unit

expect fun wgpuRenderPassEncoderSetIndexBuffer(renderPassEncoder: WGPURenderPassEncoder?, buffer: WGPUBuffer?, format: WGPUIndexFormat, offset: ULong, size: ULong): Unit

expect fun wgpuRenderPassEncoderSetLabel(renderPassEncoder: WGPURenderPassEncoder?, label: WGPUStringView): Unit

expect fun wgpuRenderPassEncoderSetPipeline(renderPassEncoder: WGPURenderPassEncoder?, pipeline: WGPURenderPipeline?): Unit

expect fun wgpuRenderPassEncoderSetScissorRect(renderPassEncoder: WGPURenderPassEncoder?, x: UInt, y: UInt, width: UInt, height: UInt): Unit

expect fun wgpuRenderPassEncoderSetStencilReference(renderPassEncoder: WGPURenderPassEncoder?, reference: UInt): Unit

expect fun wgpuRenderPassEncoderSetVertexBuffer(renderPassEncoder: WGPURenderPassEncoder?, slot: UInt, buffer: WGPUBuffer?, offset: ULong, size: ULong): Unit

expect fun wgpuRenderPassEncoderSetViewport(renderPassEncoder: WGPURenderPassEncoder?, x: Float, y: Float, width: Float, height: Float, minDepth: Float, maxDepth: Float): Unit

expect fun wgpuRenderPassEncoderAddRef(renderPassEncoder: WGPURenderPassEncoder?): Unit

expect fun wgpuRenderPassEncoderRelease(renderPassEncoder: WGPURenderPassEncoder?): Unit

expect fun wgpuRenderPipelineGetBindGroupLayout(renderPipeline: WGPURenderPipeline?, groupIndex: UInt): WGPUBindGroupLayout?

expect fun wgpuRenderPipelineSetLabel(renderPipeline: WGPURenderPipeline?, label: WGPUStringView): Unit

expect fun wgpuRenderPipelineAddRef(renderPipeline: WGPURenderPipeline?): Unit

expect fun wgpuRenderPipelineRelease(renderPipeline: WGPURenderPipeline?): Unit

expect fun wgpuSamplerSetLabel(sampler: WGPUSampler?, label: WGPUStringView): Unit

expect fun wgpuSamplerAddRef(sampler: WGPUSampler?): Unit

expect fun wgpuSamplerRelease(sampler: WGPUSampler?): Unit

expect fun wgpuShaderModuleGetCompilationInfo(allocator: MemoryAllocator, shaderModule: WGPUShaderModule?, callbackInfo: WGPUCompilationInfoCallbackInfo): WGPUFuture

expect fun wgpuShaderModuleSetLabel(shaderModule: WGPUShaderModule?, label: WGPUStringView): Unit

expect fun wgpuShaderModuleAddRef(shaderModule: WGPUShaderModule?): Unit

expect fun wgpuShaderModuleRelease(shaderModule: WGPUShaderModule?): Unit

expect fun wgpuSupportedFeaturesFreeMembers(supportedFeatures: WGPUSupportedFeatures): Unit

expect fun wgpuSupportedInstanceFeaturesFreeMembers(supportedInstanceFeatures: WGPUSupportedInstanceFeatures): Unit

expect fun wgpuSupportedWGSLLanguageFeaturesFreeMembers(supportedWGSLLanguageFeatures: WGPUSupportedWGSLLanguageFeatures): Unit

expect fun wgpuSurfaceConfigure(surface: WGPUSurface?, config: WGPUSurfaceConfiguration?): Unit

expect fun wgpuSurfaceGetCapabilities(surface: WGPUSurface?, adapter: WGPUAdapter?, capabilities: WGPUSurfaceCapabilities?): WGPUStatus

expect fun wgpuSurfaceGetCurrentTexture(surface: WGPUSurface?, surfaceTexture: WGPUSurfaceTexture?): Unit

expect fun wgpuSurfacePresent(surface: WGPUSurface?): WGPUStatus

expect fun wgpuSurfaceSetLabel(surface: WGPUSurface?, label: WGPUStringView): Unit

expect fun wgpuSurfaceUnconfigure(surface: WGPUSurface?): Unit

expect fun wgpuSurfaceAddRef(surface: WGPUSurface?): Unit

expect fun wgpuSurfaceRelease(surface: WGPUSurface?): Unit

expect fun wgpuSurfaceCapabilitiesFreeMembers(surfaceCapabilities: WGPUSurfaceCapabilities): Unit

expect fun wgpuTextureCreateView(texture: WGPUTexture?, descriptor: WGPUTextureViewDescriptor?): WGPUTextureView?

expect fun wgpuTextureDestroy(texture: WGPUTexture?): Unit

expect fun wgpuTextureGetDepthOrArrayLayers(texture: WGPUTexture?): UInt

expect fun wgpuTextureGetDimension(texture: WGPUTexture?): WGPUTextureDimension

expect fun wgpuTextureGetFormat(texture: WGPUTexture?): WGPUTextureFormat

expect fun wgpuTextureGetHeight(texture: WGPUTexture?): UInt

expect fun wgpuTextureGetMipLevelCount(texture: WGPUTexture?): UInt

expect fun wgpuTextureGetSampleCount(texture: WGPUTexture?): UInt

expect fun wgpuTextureGetTextureBindingViewDimension(texture: WGPUTexture?): WGPUTextureViewDimension

expect fun wgpuTextureGetUsage(texture: WGPUTexture?): ULong

expect fun wgpuTextureGetWidth(texture: WGPUTexture?): UInt

expect fun wgpuTextureSetLabel(texture: WGPUTexture?, label: WGPUStringView): Unit

expect fun wgpuTextureAddRef(texture: WGPUTexture?): Unit

expect fun wgpuTextureRelease(texture: WGPUTexture?): Unit

expect fun wgpuTextureViewSetLabel(textureView: WGPUTextureView?, label: WGPUStringView): Unit

expect fun wgpuTextureViewAddRef(textureView: WGPUTextureView?): Unit

expect fun wgpuTextureViewRelease(textureView: WGPUTextureView?): Unit

typealias WGPUNativeSType = UInt
/**
 * Identifies @ref WGPUDeviceExtras.
 */
const val WGPUSType_DeviceExtras : WGPUNativeSType = 196609u
/**
 * Identifies @ref WGPUNativeLimits.
 */
const val WGPUSType_NativeLimits : WGPUNativeSType = 196610u
/**
 * Identifies @ref WGPUShaderSourceGLSL.
 */
const val WGPUSType_ShaderSourceGLSL : WGPUNativeSType = 196611u
/**
 * Identifies @ref WGPUInstanceExtras.
 */
const val WGPUSType_InstanceExtras : WGPUNativeSType = 196612u
/**
 * Identifies @ref WGPUBindGroupEntryExtras.
 */
const val WGPUSType_BindGroupEntryExtras : WGPUNativeSType = 196613u
/**
 * Identifies @ref WGPUBindGroupLayoutEntryExtras.
 */
const val WGPUSType_BindGroupLayoutEntryExtras : WGPUNativeSType = 196614u
/**
 * Identifies @ref WGPUQuerySetDescriptorExtras.
 */
const val WGPUSType_QuerySetDescriptorExtras : WGPUNativeSType = 196615u
/**
 * Identifies @ref WGPUSurfaceConfigurationExtras.
 */
const val WGPUSType_SurfaceConfigurationExtras : WGPUNativeSType = 196616u
/**
 * Identifies @ref WGPUSurfaceSourceSwapChainPanel.
 */
const val WGPUSType_SurfaceSourceSwapChainPanel : WGPUNativeSType = 196617u
/**
 * Identifies @ref WGPUPrimitiveStateExtras.
 */
const val WGPUSType_PrimitiveStateExtras : WGPUNativeSType = 196618u
/**
 * Identifies @ref WGPUSamplerDescriptorExtras.
 */
const val WGPUSType_SamplerDescriptorExtras : WGPUNativeSType = 196619u
/**
 * Identifies @ref WGPURenderPipelineDescriptorExtras.
 */
const val WGPUSType_RenderPipelineDescriptorExtras : WGPUNativeSType = 196620u
/**
 * Identifies @ref WGPURenderPassDescriptorExtras.
 */
const val WGPUSType_RenderPassDescriptorExtras : WGPUNativeSType = 196621u
/**
 * Identifies @ref WGPURenderBundleEncoderDescriptorExtras.
 */
const val WGPUSType_RenderBundleEncoderDescriptorExtras : WGPUNativeSType = 196622u
/**
 * Identifies @ref WGPUExperimentalFeaturesExtras.
 */
const val WGPUSType_ExperimentalFeaturesExtras : WGPUNativeSType = 196623u
/**
 * Identifies @ref WGPUShaderRuntimeChecksDescriptor.
 */
const val WGPUSType_ShaderRuntimeChecksDescriptor : WGPUNativeSType = 196624u
/**
 * Identifies @ref WGPUSurfaceColorManagementExtras.
 */
const val WGPUSType_SurfaceColorManagementExtras : WGPUNativeSType = 196625u
/**
 * Identifies @ref WGPUProgrammableStageDescriptorExtras.
 */
const val WGPUSType_ProgrammableStageDescriptorExtras : WGPUNativeSType = 196626u
/**
 * Identifies @ref WGPUComputePipelineDescriptorExtras.
 */
const val WGPUSType_ComputePipelineDescriptorExtras : WGPUNativeSType = 196627u
/**
 * Identifies the @ref WGPUFormatCapabilities OUT-chain.
 */
const val WGPUSType_FormatCapabilities : WGPUNativeSType = 196628u
/**
 * Identifies @ref WGPURequestAdapterOptionsExtras.
 */
const val WGPUSType_RequestAdapterOptionsExtras : WGPUNativeSType = 196629u
/**
 * Identifies @ref WGPUMemoryHintsExtras.
 */
const val WGPUSType_MemoryHintsExtras : WGPUNativeSType = 196630u
/**
 * Identifies the @ref WGPUSurfaceCapabilitiesColorSpaces OUT-chain.
 */
const val WGPUSType_SurfaceCapabilitiesColorSpaces : WGPUNativeSType = 196631u
/**
 * Identifies @ref WGPUVulkanBackendOptionsExtras.
 */
const val WGPUSType_VulkanBackendOptionsExtras : WGPUNativeSType = 196632u
/**
 * Identifies @ref WGPUDx12BackendOptionsExtras.
 */
const val WGPUSType_Dx12BackendOptionsExtras : WGPUNativeSType = 196633u
/**
 * Identifies @ref WGPUAccelerationStructureBindingLayout.
 */
const val WGPUSType_AccelerationStructureBindingLayout : WGPUNativeSType = 196634u
/**
 * Identifies @ref WGPUAccelerationStructureBindingEntry.
 */
const val WGPUSType_AccelerationStructureBindingEntry : WGPUNativeSType = 196635u
/**
 * Identifies @ref WGPUAccelerationStructureBindingEntry.
 */
const val WGPUNativeSType_Force32 : WGPUNativeSType = 2147483647u

/**
 * Additional surface-get-current-texture status codes defined by wgpu-native.
 *
 * These extend the standard @c WGPUSurfaceGetCurrentTextureStatus values.
 */
typealias WGPUNativeSurfaceGetCurrentTextureStatus = UInt
/**
 * The surface texture was not acquired because the window is occluded
 * (e.g. minimized or fully covered by another window).
 *
 * No texture is returned and the @c texture field of
 * @c WGPUSurfaceTexture will be NULL. The surface and swapchain remain
 * valid -- there is no need to reconfigure or recreate the surface.
 *
 * Applications should skip rendering for the current frame and try
 * again once the window is no longer occluded. If you are using a
 * windowing library such as winit, listen for the window's "occluded"
 * event and request a new redraw when the window becomes visible again.
 *
 * When does this occur?
 *
 * Currently this status is only produced by the Metal backend on macOS.
 * When a window is not visible (checked via the @c NSWindow
 * @c occlusionState property), acquiring the next drawable would block
 * for up to one second waiting for vsync. wgpu-native returns
 * @c Occluded instead to avoid that hang.
 *
 * Other backends (Vulkan, DX12, GL) do not currently report this
 * status; an occluded window on those backends may produce
 * @c WGPUSurfaceGetCurrentTextureStatus_Timeout or simply succeed
 * normally.
 */
const val WGPUSurfaceGetCurrentTextureStatus_Occluded : WGPUNativeSurfaceGetCurrentTextureStatus = 196609u
/**
 * The surface texture was not acquired because the window is occluded
 * (e.g. minimized or fully covered by another window).
 *
 * No texture is returned and the @c texture field of
 * @c WGPUSurfaceTexture will be NULL. The surface and swapchain remain
 * valid -- there is no need to reconfigure or recreate the surface.
 *
 * Applications should skip rendering for the current frame and try
 * again once the window is no longer occluded. If you are using a
 * windowing library such as winit, listen for the window's "occluded"
 * event and request a new redraw when the window becomes visible again.
 *
 * When does this occur?
 *
 * Currently this status is only produced by the Metal backend on macOS.
 * When a window is not visible (checked via the @c NSWindow
 * @c occlusionState property), acquiring the next drawable would block
 * for up to one second waiting for vsync. wgpu-native returns
 * @c Occluded instead to avoid that hang.
 *
 * Other backends (Vulkan, DX12, GL) do not currently report this
 * status; an occluded window on those backends may produce
 * @c WGPUSurfaceGetCurrentTextureStatus_Timeout or simply succeed
 * normally.
 */
const val WGPUNativeSurfaceGetCurrentTextureStatus_Force32 : WGPUNativeSurfaceGetCurrentTextureStatus = 2147483647u

/**
 * Native-only device features.
 *
 * These extend the standard @c WGPUFeatureName values and can be passed to
 * @c WGPUDeviceDescriptor::requiredFeatures to request additional
 * capabilities when creating a device.
 */
typealias WGPUNativeFeature = UInt
/**
 * Allows the use of immediate data: small, fast blocks of memory
 * that can be updated inside a render pass, compute pass, or render
 * bundle encoder.
 *
 * Enables @ref wgpuRenderPassEncoderSetImmediates,
 * @ref wgpuComputePassEncoderSetImmediates,
 * @ref wgpuRenderBundleEncoderSetImmediates,
 * non-zero @c immediateSize in @ref WGPUPipelineLayout,
 * and non-zero @c maxImmediateSize in @ref WGPULimits.
 *
 * A block of immediate data can be declared in WGSL with
 * @c var<immediate>:
 * @code
 * struct Immediates { example: f32, }
 * var<immediate> c: Immediates;
 * @endcode
 *
 * In GLSL, this corresponds to @c layout(immediates) @c uniform @c Name @c {..}.
 *
 * Supported platforms:
 * - DX12
 * - Vulkan
 * - Metal
 * - OpenGL (emulated with uniforms)
 * - WebGPU
 *
 * This is a web and native feature.
 */
const val WGPUNativeFeature_Immediates : WGPUNativeFeature = 196609u
/**
 * Enables device-specific texture format features.
 *
 * By default only texture format properties as defined by the WebGPU
 * specification are allowed. Enabling this feature flag extends the
 * features of each format to the ones supported by the current device.
 * Note that without this flag, read/write storage access is not allowed
 * at all.
 *
 * This extension does not enable additional formats.
 *
 * Supported platforms:
 * - Vulkan
 * - DX12
 * - Metal
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_TextureAdapterSpecificFormatFeatures : WGPUNativeFeature = 196610u
/**
 * Allows the use of a buffer containing the actual number of draw calls.
 *
 * Enables @ref wgpuRenderPassEncoderMultiDrawIndirectCount and
 * @ref wgpuRenderPassEncoderMultiDrawIndexedIndirectCount.
 *
 * This feature being present also implies that all calls to
 * @ref wgpuRenderPassEncoderMultiDrawIndirect and
 * @ref wgpuRenderPassEncoderMultiDrawIndexedIndirect are not being
 * emulated with a series of @c draw_indirect calls.
 *
 * Supported platforms:
 * - DX12
 * - Vulkan 1.2+ (or VK_KHR_draw_indirect_count)
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_MultiDrawIndirectCount : WGPUNativeFeature = 196612u
/**
 * Enables bindings of writable storage buffers and textures visible
 * to vertex shaders.
 *
 * Note: some (tiled-based) platforms do not support vertex shaders
 * with any side-effects.
 *
 * Supported platforms:
 * - All
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_VertexWritableStorage : WGPUNativeFeature = 196613u
/**
 * Allows the user to create uniform arrays of textures in shaders:
 *
 * - WGSL: @c var @c textures: @c binding_array<texture_2d<f32>, @c 10>
 * - GLSL: @c uniform @c texture2D @c textures[10]
 *
 * If @ref WGPUNativeFeature_StorageResourceBindingArray is supported
 * as well as this, the user may also create uniform arrays of storage
 * textures.
 *
 * This capability allows them to exist and to be indexed by dynamically
 * uniform values.
 *
 * Supported platforms:
 * - DX12
 * - Metal (with MSL 2.0+ on macOS 10.13+)
 * - Vulkan
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_TextureBindingArray : WGPUNativeFeature = 196614u
/**
 * Allows shaders to index sampled texture and storage buffer resource
 * arrays with dynamically non-uniform values:
 *
 * e.g. @c texture_array[vertex_data]
 *
 * In order to use this capability, the corresponding GLSL extension must
 * be enabled:
 *
 * @c \#extension @c GL_EXT_nonuniform_qualifier @c : @c require
 *
 * and then used either as @c nonuniformEXT qualifier in variable
 * declaration or as @c nonuniformEXT constructor.
 *
 * WGSL and HLSL do not need any extension.
 *
 * Supported platforms:
 * - DX12
 * - Metal (with MSL 2.0+ on macOS 10.13+)
 * - Vulkan 1.2+ (or VK_EXT_descriptor_indexing)
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_SampledTextureAndStorageBufferArrayNonUniformIndexing : WGPUNativeFeature = 196615u
/**
 * Enables use of Pipeline Statistics Queries. These queries report the
 * count of various operations performed between the start and stop call.
 *
 * Use @ref wgpuRenderPassEncoderBeginPipelineStatisticsQuery /
 * @ref wgpuRenderPassEncoderEndPipelineStatisticsQuery (or the compute
 * pass equivalents) to start and stop a query.
 *
 * They must be resolved using @c wgpuCommandEncoderResolveQuerySet into
 * a buffer. See @ref WGPUPipelineStatisticName for the list of available
 * statistics.
 *
 * Supported platforms:
 * - Vulkan
 * - DX12
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_PipelineStatisticsQuery : WGPUNativeFeature = 196616u
/**
 * Allows the user to create uniform arrays of storage buffers or
 * textures in shaders, if @ref WGPUNativeFeature_BufferBindingArray
 * or @ref WGPUNativeFeature_TextureBindingArray (respectively)
 * is also supported.
 *
 * This capability allows them to exist and to be indexed by dynamically
 * uniform values.
 *
 * Supported platforms:
 * - Metal (with MSL 2.2+ on macOS 10.13+)
 * - Vulkan
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_StorageResourceBindingArray : WGPUNativeFeature = 196617u
/**
 * Allows the user to create bind groups containing arrays with fewer
 * bindings than the @c WGPUBindGroupLayout requires.
 *
 * Supported platforms:
 * - Vulkan
 * - DX12
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_PartiallyBoundBindingArray : WGPUNativeFeature = 196618u
/**
 * Enables normalized 16-bit texture formats:
 * @ref WGPUTextureFormat_R16Unorm, @ref WGPUTextureFormat_R16Snorm,
 * @ref WGPUTextureFormat_RG16Unorm, @ref WGPUTextureFormat_RG16Snorm,
 * @ref WGPUTextureFormat_RGBA16Unorm, @ref WGPUTextureFormat_RGBA16Snorm.
 *
 * Supported platforms:
 * - Vulkan
 * - DX12
 * - Metal
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_TextureFormat16bitNorm : WGPUNativeFeature = 196619u
/**
 * Enables ASTC HDR family of compressed textures.
 *
 * Compressed textures sacrifice some quality in exchange for
 * significantly reduced bandwidth usage.
 *
 * Support for this feature guarantees availability of
 * @c COPY_SRC | @c COPY_DST | @c TEXTURE_BINDING for ASTC formats
 * with the HDR channel type.
 * @ref WGPUNativeFeature_TextureAdapterSpecificFormatFeatures may
 * enable additional usages.
 *
 * Supported platforms:
 * - Metal
 * - Vulkan
 * - OpenGL
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_TextureCompressionAstcHdr : WGPUNativeFeature = 196620u
/**
 * Removes the WebGPU restriction that @c MAP_READ and @c MAP_WRITE
 * buffer usages must be paired exclusively with @c COPY_DST and
 * @c COPY_SRC respectively.
 *
 * This is only beneficial on systems that share memory between CPU and
 * GPU. If enabled on a system that doesn't, this can severely hinder
 * performance. Only use if you understand the consequences.
 *
 * Supported platforms:
 * - Vulkan
 * - DX12
 * - Metal
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_MappablePrimaryBuffers : WGPUNativeFeature = 196622u
/**
 * Allows the user to create arrays of buffers in shaders:
 *
 * - WGSL: @c var<uniform> @c buffer_array: @c array<MyBuffer, @c 10>
 * - GLSL: @c uniform @c myBuffer @c { @c ... @c } @c buffer_array[10]
 *
 * This capability allows them to exist and to be indexed by dynamically
 * uniform values.
 *
 * If @ref WGPUNativeFeature_StorageResourceBindingArray is supported as
 * well as this, the user may also create arrays of storage buffers.
 *
 * Supported platforms:
 * - Vulkan
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_BufferBindingArray : WGPUNativeFeature = 196623u
/**
 * Allows shaders to index storage texture resource
 * arrays with dynamically non-uniform values.
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_StorageTextureArrayNonUniformIndexing : WGPUNativeFeature = 196624u
/**
 * Allows shaders to index storage texture resource
 * arrays with dynamically non-uniform values.
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_AddressModeClampToZero : WGPUNativeFeature = 196625u
/**
 * Allows shaders to index storage texture resource
 * arrays with dynamically non-uniform values.
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_AddressModeClampToBorder : WGPUNativeFeature = 196626u
/**
 * Allows the user to set @ref WGPUPolygonMode_Line in
 * @ref WGPUPrimitiveStateExtras::polygonMode.
 *
 * This allows drawing polygons/triangles as lines (wireframe) instead
 * of filled.
 *
 * Supported platforms:
 * - DX12
 * - Vulkan
 * - Metal
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_PolygonModeLine : WGPUNativeFeature = 196627u
/**
 * Allows the user to set @ref WGPUPolygonMode_Point in
 * @ref WGPUPrimitiveStateExtras::polygonMode.
 *
 * This allows only drawing the vertices of polygons/triangles instead
 * of filled.
 *
 * Supported platforms:
 * - Vulkan
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_PolygonModePoint : WGPUNativeFeature = 196628u
/**
 * Allows the user to enable overestimation conservative rasterization
 * via @ref WGPUPrimitiveStateExtras::conservative.
 *
 * Processing of degenerate triangles/lines is hardware specific.
 * Only triangles are supported.
 *
 * Supported platforms:
 * - Vulkan
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_ConservativeRasterization : WGPUNativeFeature = 196629u
/**
 * Enables clear to zero for textures.
 *
 * Supported platforms:
 * - All
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_ClearTexture : WGPUNativeFeature = 196630u
/**
 * Enables multiview render passes and `builtin(view_index)` in vertex/mesh shaders.
 *
 * Supported platforms:
 * - Vulkan
 * - Metal
 * - DX12
 * - OpenGL (web only)
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_Multiview : WGPUNativeFeature = 196632u
/**
 * Enables using 64-bit types for vertex attributes.
 *
 * Requires @ref WGPUNativeFeature_ShaderF64.
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_VertexAttribute64bit : WGPUNativeFeature = 196633u
/**
 * Allows for creation of textures of format
 * @ref WGPUNativeTextureFormat_NV12.
 *
 * Supported platforms:
 * - DX12
 * - Vulkan
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_TextureFormatNv12 : WGPUNativeFeature = 196634u
/**
 * Allows for the creation of ray-tracing queries within shaders.
 *
 * @b EXPERIMENTAL: Features enabled by this may have major bugs and are
 * expected to be subject to breaking changes.
 *
 * Supported platforms:
 * - Vulkan
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_RayQuery : WGPUNativeFeature = 196636u
/**
 * Enables 64-bit floating point types in SPIR-V shaders.
 *
 * Note: even when supported by GPU hardware, 64-bit floating point
 * operations are frequently between 16 and 64 @e times slower than
 * equivalent operations on 32-bit floats.
 *
 * Supported platforms:
 * - Vulkan
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_ShaderF64 : WGPUNativeFeature = 196637u
/**
 * Allows shaders to use i16. Not currently supported in naga, only
 * available through SPIR-V passthrough.
 *
 * Supported platforms:
 * - Vulkan
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_ShaderI16 : WGPUNativeFeature = 196638u
/**
 * Allows shaders to use the @c early_depth_test attribute.
 *
 * The attribute is applied to the fragment shader entry point and can be
 * used in two ways:
 *
 * 1. Force early depth/stencil tests:
 * - WGSL: @c \@early_depth_test(force)
 * - GLSL: @c layout(early_fragment_tests) @c in;
 *
 * 2. Provide a conservative depth specifier that allows an additional
 * early depth test under certain conditions:
 * - WGSL: @c \@early_depth_test(greater_equal/less_equal/unchanged)
 * - GLSL: @c layout(depth_<greater/less/unchanged>) @c out @c float @c gl_FragDepth;
 *
 * Supported platforms:
 * - Vulkan
 * - GLES 3.1+
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_ShaderEarlyDepthTest : WGPUNativeFeature = 196640u
/**
 * Allows compute and fragment shaders to use the subgroup operation
 * built-ins and perform subgroup operations (except barriers).
 *
 * Supported platforms:
 * - Vulkan
 * - DX12
 * - Metal
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_Subgroup : WGPUNativeFeature = 196641u
/**
 * Allows vertex shaders to use the subgroup operation built-ins and
 * perform subgroup operations (except barriers).
 *
 * Supported platforms:
 * - Vulkan
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_SubgroupVertex : WGPUNativeFeature = 196642u
/**
 * Allows compute shaders to use the subgroup barrier.
 *
 * Requires @ref WGPUNativeFeature_Subgroup. Without it, enables nothing.
 *
 * Supported platforms:
 * - Vulkan
 * - Metal
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_SubgroupBarrier : WGPUNativeFeature = 196643u
/**
 * Allows for timestamp queries directly on command encoders.
 *
 * Implies @c WGPUFeatureName_TimestampQuery is supported.
 *
 * Supported platforms:
 * - Vulkan
 * - DX12
 * - Metal
 * - OpenGL (with GL_ARB_timer_query)
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_TimestampQueryInsideEncoders : WGPUNativeFeature = 196644u
/**
 * Allows for timestamp queries inside render and compute passes.
 *
 * Implies @c WGPUFeatureName_TimestampQuery and
 * @ref WGPUNativeFeature_TimestampQueryInsideEncoders are supported.
 *
 * Enables @ref wgpuRenderPassEncoderWriteTimestamp and
 * @ref wgpuComputePassEncoderWriteTimestamp.
 *
 * This is generally not available on tile-based rasterization GPUs.
 *
 * Supported platforms:
 * - Vulkan
 * - DX12
 * - Metal (AMD & Intel, not Apple GPUs)
 * - OpenGL (with GL_ARB_timer_query)
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_TimestampQueryInsidePasses : WGPUNativeFeature = 196645u
/**
 * Allows shaders to use i64 and u64.
 *
 * Supported platforms:
 * - Vulkan
 * - DX12 (DXC only)
 * - Metal (with MSL 2.3+)
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_ShaderInt64 : WGPUNativeFeature = 196646u
/**
 * Allows shaders to use f32 atomic load, store, add, sub, and exchange.
 *
 * Supported platforms:
 * - Metal (with MSL 3.0+ and Apple7+/Mac2)
 * - Vulkan (with [VK_EXT_shader_atomic_float])
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_ShaderFloat32Atomic : WGPUNativeFeature = 196647u
/**
 * Enables image atomic fetch add, and, xor, or, min, and max for R32Uint and R32Sint textures.
 *
 * Supported platforms:
 * - Vulkan
 * - DX12
 * - Metal (with MSL 3.1+)
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_TextureAtomic : WGPUNativeFeature = 196648u
/**
 * Allows for creation of textures of format
 * @ref WGPUNativeTextureFormat_P010.
 *
 * Supported platforms:
 * - DX12
 * - Vulkan
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_TextureFormatP010 : WGPUNativeFeature = 196649u
/**
 * Allows the use of pipeline cache objects
 *
 * Supported platforms:
 * - Vulkan
 *
 * Unimplemented Platforms:
 * - DX12
 * - Metal
 */
const val WGPUNativeFeature_PipelineCache : WGPUNativeFeature = 196651u
/**
 * Allows shaders to use i64 and u64 atomic min and max.
 *
 * Supported platforms:
 * - Vulkan (with VK_KHR_shader_atomic_int64)
 * - DX12 (with SM 6.6+)
 * - Metal (with MSL 2.4+)
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_ShaderInt64AtomicMinMax : WGPUNativeFeature = 196652u
/**
 * Allows shaders to use all i64 and u64 atomic operations.
 *
 * Supported platforms:
 * - Vulkan (with VK_KHR_shader_atomic_int64)
 * - DX12 (with SM 6.6+)
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_ShaderInt64AtomicAllOps : WGPUNativeFeature = 196653u
/**
 * Enables R64Uint image atomic min and max.
 *
 * Supported platforms:
 * - Vulkan (with VK_EXT_shader_image_atomic_int64)
 * - DX12 (with SM 6.6+)
 * - Metal (with MSL 3.1+)
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_TextureInt64Atomic : WGPUNativeFeature = 196656u
/**
 * Enables shader barycentric coordinates.
 *
 * Supported platforms:
 * - Vulkan (with VK_KHR_fragment_shader_barycentric)
 * - DX12 (with SM 6.1+)
 * - Metal (with MSL 2.2+)
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_ShaderBarycentrics : WGPUNativeFeature = 196663u
/**
 * Enables using multiview where not all texture array layers are rendered to in a single render pass/render pipeline. Making
 * use of this feature also requires enabling `Features::MULTIVIEW`.
 *
 * Supported platforms
 * - Vulkan
 * - DX12
 *
 * While metal supports this in theory, the behavior of `view_index` differs from vulkan and dx12 so the feature isn't exposed.
 */
const val WGPUNativeFeature_SelectiveMultiview : WGPUNativeFeature = 196664u
/**
 * Enables using multiview where not all texture array layers are rendered to in a single render pass/render pipeline. Making
 * use of this feature also requires enabling `Features::MULTIVIEW`.
 *
 * Supported platforms
 * - Vulkan
 * - DX12
 *
 * While metal supports this in theory, the behavior of `view_index` differs from vulkan and dx12 so the feature isn't exposed.
 */
const val WGPUNativeFeature_MultisampleArray : WGPUNativeFeature = 196666u
/**
 * Enables cooperative matrix operations (also known as tensor cores on NVIDIA GPUs
 * or simdgroup matrix operations on Apple GPUs).
 *
 * Cooperative matrices allow a workgroup to collectively load, store, and perform
 * matrix multiply-accumulate operations on small tiles of data, enabling
 * hardware-accelerated matrix math.
 *
 * @b EXPERIMENTAL: Features enabled by this may have major bugs and are
 * expected to be subject to breaking changes.
 *
 * **Current limitations:** The implementation currently only supports 8x8 f32 matrices.
 * On Vulkan, support is determined by querying `vkGetPhysicalDeviceCooperativeMatrixPropertiesKHR`
 * for configurations matching 8x8x8 f32. Most Vulkan implementations (NVIDIA, AMD) primarily
 * support f16 inputs at larger sizes (e.g., 16x16), so Vulkan support may be limited.
 *
 * Supported platforms:
 * - Metal (with MSL 2.3+ and Apple7+/Mac2+, using simdgroup matrix operations)
 * - Vulkan (with [VK_KHR_cooperative_matrix](https://registry.khronos.org/vulkan/specs/latest/man/html/VK_KHR_cooperative_matrix.html), if 8x8 f32 is supported)
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_CooperativeMatrix : WGPUNativeFeature = 196667u
/**
 * Enables shader per-vertex attributes.
 *
 * Supported platforms:
 * - Vulkan (with VK_KHR_fragment_shader_barycentric)
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_ShaderPerVertex : WGPUNativeFeature = 196668u
/**
 * Enables shader `draw_index` builtin.
 *
 * Supported platforms:
 * - GLES
 * - Vulkan
 *
 * Potential platforms:
 * - DX12
 * - Metal
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_ShaderDrawIndex : WGPUNativeFeature = 196669u
/**
 * Allows the user to create arrays of acceleration structures in shaders:
 *
 * ex.
 * - `var tlas: binding_array<acceleration_structure, 10>` (WGSL)
 *
 * This capability allows them to exist and to be indexed by dynamically uniform values.
 *
 * Supported platforms:
 * - DX12
 * - Vulkan
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_AccelerationStructureBindingArray : WGPUNativeFeature = 196670u
/**
 * Enables the `@coherent` memory decoration on storage buffer variables.
 *
 * Backend mapping:
 * - Vulkan
 * - DX12
 * - Metal (3.2+)
 * - GLES (ES 3.1+ / GL 4.3+)
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_MemoryDecorationCoherent : WGPUNativeFeature = 196671u
/**
 * Enables the `@volatile` memory decoration on storage buffer variables.
 *
 * Backend mapping:
 * - Vulkan
 * - GLES (ES 3.1+ / GL 4.3+)
 *
 * This is a native only feature.
 */
const val WGPUNativeFeature_MemoryDecorationVolatile : WGPUNativeFeature = 196672u
/**
 * Enables external textures (video frames imported from the platform):
 * wgpuDeviceCreateExternalTexture and the standard binding chains.
 */
const val WGPUNativeFeature_ExternalTexture : WGPUNativeFeature = 196673u
/**
 * Vulkan: VK_GOOGLE_display_timing.
 */
const val WGPUNativeFeature_VulkanGoogleDisplayTiming : WGPUNativeFeature = 196674u
/**
 * Vulkan: VK_KHR_external_memory_win32.
 */
const val WGPUNativeFeature_VulkanExternalMemoryWin32 : WGPUNativeFeature = 196675u
/**
 * Vulkan: VK_KHR_external_memory_fd.
 */
const val WGPUNativeFeature_VulkanExternalMemoryFd : WGPUNativeFeature = 196683u
/**
 * Vulkan: Linux DMA-BUF import.
 */
const val WGPUNativeFeature_VulkanExternalMemoryDmaBuf : WGPUNativeFeature = 196684u
/**
 * Experimental ray-tracing pipelines: acceleration structure bindings,
 * ray-tracing pipelines and their passes.
 */
const val WGPUNativeFeature_RayTracingPipelines : WGPUNativeFeature = 196685u
/**
 * Uniform buffer binding arrays.
 */
const val WGPUNativeFeature_UniformBufferBindingArrays : WGPUNativeFeature = 196676u
/**
 * Experimental mesh shaders.
 */
const val WGPUNativeFeature_MeshShader : WGPUNativeFeature = 196677u
/**
 * Experimental ray-hit vertex return.
 */
const val WGPUNativeFeature_RayHitVertexReturn : WGPUNativeFeature = 196678u
/**
 * Experimental mesh shader multiview.
 */
const val WGPUNativeFeature_MeshShaderMultiview : WGPUNativeFeature = 196679u
/**
 * Extended acceleration-structure vertex formats.
 */
const val WGPUNativeFeature_ExtendedAccelerationStructureVertexFormats : WGPUNativeFeature = 196680u
/**
 * Passthrough shaders (SPIR-V / HLSL / MSL source).
 */
const val WGPUNativeFeature_PassthroughShaders : WGPUNativeFeature = 196681u
/**
 * Experimental mesh shader points.
 */
const val WGPUNativeFeature_MeshShaderPoints : WGPUNativeFeature = 196682u
/**
 * Copy with an arbitrary bytesPerRow (multiple of 4, no block
 * alignment constraint).
 */
const val WGPUNativeFeature_UnrestrictedBytesPerRow : WGPUNativeFeature = 196686u
/**
 * wgpuComputePipelineGetSubgroupSize is meaningful.
 */
const val WGPUNativeFeature_ComputePipelineSubgroupSize : WGPUNativeFeature = 196687u
/**
 * Shaders may use debug printf statements.
 */
const val WGPUNativeFeature_DebugPrintf : WGPUNativeFeature = 196688u
/**
 * Experimental indirect dispatch of ray-tracing pipelines.
 */
const val WGPUNativeFeature_RayTracingPipelinesIndirect : WGPUNativeFeature = 196689u
/**
 * Experimental ray-tracing invocation reorder (shader execution
 * reordering).
 */
const val WGPUNativeFeature_RayTracingInvocationReorder : WGPUNativeFeature = 196690u
/**
 * Experimental ray-tracing invocation reorder (shader execution
 * reordering).
 */
const val WGPUNativeFeature_Force32 : WGPUNativeFeature = 2147483647u

typealias WGPULogLevel = UInt
const val WGPULogLevel_Off : WGPULogLevel = 0u
/**
 * Only error messages.
 */
const val WGPULogLevel_Error : WGPULogLevel = 1u
/**
 * Errors and warnings.
 */
const val WGPULogLevel_Warn : WGPULogLevel = 2u
/**
 * Errors, warnings, and informational messages.
 */
const val WGPULogLevel_Info : WGPULogLevel = 3u
/**
 * Errors, warnings, informational, and debug messages.
 */
const val WGPULogLevel_Debug : WGPULogLevel = 4u
/**
 * All messages, including very verbose trace-level output.
 */
const val WGPULogLevel_Trace : WGPULogLevel = 5u
/**
 * All messages, including very verbose trace-level output.
 */
const val WGPULogLevel_Force32 : WGPULogLevel = 2147483647u

typealias WGPUDx12Compiler = UInt
const val WGPUDx12Compiler_Undefined : WGPUDx12Compiler = 0u
/**
 * Use the FXC (D3DCompile) shader compiler.
 *
 * The FXC compiler is old, slow, and unmaintained. However, it doesn't
 * require any additional DLLs to be shipped with the application.
 */
const val WGPUDx12Compiler_Fxc : WGPUDx12Compiler = 1u
/**
 * Use the DXC (DirectX Shader Compiler).
 *
 * The DXC compiler is new, fast, and maintained. However, it requires
 * @c dxcompiler.dll to be available. The path to this DLL can be
 * specified via @ref WGPUInstanceExtras::dxcPath.
 *
 * Minimum supported version: v1.8.2502.
 * Requires WDDM 2.1 (Windows 10 version 1607).
 */
const val WGPUDx12Compiler_Dxc : WGPUDx12Compiler = 2u
/**
 * Use the DXC (DirectX Shader Compiler).
 *
 * The DXC compiler is new, fast, and maintained. However, it requires
 * @c dxcompiler.dll to be available. The path to this DLL can be
 * specified via @ref WGPUInstanceExtras::dxcPath.
 *
 * Minimum supported version: v1.8.2502.
 * Requires WDDM 2.1 (Windows 10 version 1607).
 */
const val WGPUDx12Compiler_Force32 : WGPUDx12Compiler = 2147483647u

typealias WGPUGles3MinorVersion = UInt
const val WGPUGles3MinorVersion_Automatic : WGPUGles3MinorVersion = 0u
/**
 * Request an ES 3.0 context.
 */
const val WGPUGles3MinorVersion_Version0 : WGPUGles3MinorVersion = 1u
/**
 * Request an ES 3.1 context.
 */
const val WGPUGles3MinorVersion_Version1 : WGPUGles3MinorVersion = 2u
/**
 * Request an ES 3.2 context.
 */
const val WGPUGles3MinorVersion_Version2 : WGPUGles3MinorVersion = 3u
/**
 * Request an ES 3.2 context.
 */
const val WGPUGles3MinorVersion_Force32 : WGPUGles3MinorVersion = 2147483647u

typealias WGPUPipelineStatisticName = UInt
const val WGPUPipelineStatisticName_VertexShaderInvocations : WGPUPipelineStatisticName = 0u
/**
 * Number of times the clipper is invoked. This is also the number of
 * triangles output by the vertex shader.
 */
const val WGPUPipelineStatisticName_ClipperInvocations : WGPUPipelineStatisticName = 1u
/**
 * Number of primitives that are not culled by the clipper. This is the
 * number of triangles that are actually on screen and will be rasterized
 * and rendered.
 */
const val WGPUPipelineStatisticName_ClipperPrimitivesOut : WGPUPipelineStatisticName = 2u
/**
 * Number of times the fragment shader is invoked. Accounts for fragment
 * shaders running in 2x2 blocks in order to get derivatives.
 */
const val WGPUPipelineStatisticName_FragmentShaderInvocations : WGPUPipelineStatisticName = 3u
/**
 * Number of times a compute shader is invoked. This will be equivalent
 * to the dispatch count times the workgroup size.
 */
const val WGPUPipelineStatisticName_ComputeShaderInvocations : WGPUPipelineStatisticName = 4u
/**
 * Number of times a compute shader is invoked. This will be equivalent
 * to the dispatch count times the workgroup size.
 */
const val WGPUPipelineStatisticName_Force32 : WGPUPipelineStatisticName = 2147483647u

typealias WGPUNativeQueryType = UInt
const val WGPUNativeQueryType_PipelineStatistics : WGPUNativeQueryType = 196608u
const val WGPUNativeQueryType_Force32 : WGPUNativeQueryType = 2147483647u

/**
 * Maximum shader model version that DXC should target (instance extras'
 * dxcMaxShaderModel). A value forces a ceiling: the DX12 adapter then only
 * exposes the features that shader model supports. WGPUDxcMaxShaderModel_V6_0
 * (zero) and any value outside the enumerators leave the choice to wgpu: the
 * maximum of the DXC compiler in use. An instance extras zero-initialized is
 * therefore not capped.
 */
typealias WGPUDxcMaxShaderModel = UInt
/**
 * No ceiling: the compiler's own maximum.
 */
const val WGPUDxcMaxShaderModel_V6_0 : WGPUDxcMaxShaderModel = 0u
/**
 * Shader Model 6.1
 */
const val WGPUDxcMaxShaderModel_V6_1 : WGPUDxcMaxShaderModel = 1u
/**
 * Shader Model 6.2
 */
const val WGPUDxcMaxShaderModel_V6_2 : WGPUDxcMaxShaderModel = 2u
/**
 * Shader Model 6.3
 */
const val WGPUDxcMaxShaderModel_V6_3 : WGPUDxcMaxShaderModel = 3u
/**
 * Shader Model 6.4
 */
const val WGPUDxcMaxShaderModel_V6_4 : WGPUDxcMaxShaderModel = 4u
/**
 * Shader Model 6.5
 */
const val WGPUDxcMaxShaderModel_V6_5 : WGPUDxcMaxShaderModel = 5u
/**
 * Shader Model 6.6
 */
const val WGPUDxcMaxShaderModel_V6_6 : WGPUDxcMaxShaderModel = 6u
/**
 * Shader Model 6.7
 */
const val WGPUDxcMaxShaderModel_V6_7 : WGPUDxcMaxShaderModel = 7u
/**
 * Shader Model 6.8
 */
const val WGPUDxcMaxShaderModel_V6_8 : WGPUDxcMaxShaderModel = 8u
/**
 * Shader Model 6.9
 */
const val WGPUDxcMaxShaderModel_V6_9 : WGPUDxcMaxShaderModel = 9u
/**
 * Shader Model 6.9
 */
const val WGPUDxcMaxShaderModel_Force32 : WGPUDxcMaxShaderModel = 2147483647u

typealias WGPUGLFenceBehaviour = UInt
const val WGPUGLFenceBehaviour_Normal : WGPUGLFenceBehaviour = 0u
/**
 * Fences are short-circuited to always report completion immediately.
 *
 * This solves a specific issue that arose due to a bug in wgpu-core that
 * made many WebGL programs work when they shouldn't have. If you have
 * code that calls @ref wgpuDevicePoll with @c wait=true on WebGL, you
 * may need to enable this option for "wait" to behave how you expect.
 *
 * When this is set, @c wgpuQueueOnCompletedWorkDone callbacks will fire
 * the next time the device is polled, not when work is actually done on
 * the GPU.
 */
const val WGPUGLFenceBehaviour_AutoFinish : WGPUGLFenceBehaviour = 1u
/**
 * Fences are short-circuited to always report completion immediately.
 *
 * This solves a specific issue that arose due to a bug in wgpu-core that
 * made many WebGL programs work when they shouldn't have. If you have
 * code that calls @ref wgpuDevicePoll with @c wait=true on WebGL, you
 * may need to enable this option for "wait" to behave how you expect.
 *
 * When this is set, @c wgpuQueueOnCompletedWorkDone callbacks will fire
 * the next time the device is polled, not when work is actually done on
 * the GPU.
 */
const val WGPUGLFenceBehaviour_Force32 : WGPUGLFenceBehaviour = 2147483647u

typealias WGPUDx12SwapchainKind = UInt
const val WGPUDx12SwapchainKind_Undefined : WGPUDx12SwapchainKind = 0u
/**
 * Use a DXGI swapchain created directly from the window's HWND.
 *
 * This does not support transparency but has better support from
 * developer tooling such as RenderDoc.
 */
const val WGPUDx12SwapchainKind_DxgiFromHwnd : WGPUDx12SwapchainKind = 1u
/**
 * Use a DXGI swapchain created from a DirectComposition visual made
 * automatically from the window's HWND.
 *
 * This creates a single @c IDCompositionVisual over the entire window.
 * Supports transparency. If you want to manage the composition tree
 * yourself, create your own device and composition and pass the relevant
 * visual via the surface target.
 */
const val WGPUDx12SwapchainKind_DxgiFromVisual : WGPUDx12SwapchainKind = 2u
/**
 * Use a DXGI swapchain created from a DirectComposition visual made
 * automatically from the window's HWND.
 *
 * This creates a single @c IDCompositionVisual over the entire window.
 * Supports transparency. If you want to manage the composition tree
 * yourself, create your own device and composition and pass the relevant
 * visual via the surface target.
 */
const val WGPUDx12SwapchainKind_Force32 : WGPUDx12SwapchainKind = 2147483647u

/**
 * Discriminant for @ref WGPUNativeDisplayHandle.
 *
 * Identifies which platform's display connection is stored in the tagged union.
 * Use @ref WGPUNativeDisplayHandleType_None (the default when zero-initialized) when
 * no display handle is needed. Platforms with no display connection data (Windows,
 * macOS, iOS, Android) should use @ref WGPUNativeDisplayHandleType_None.
 */
typealias WGPUNativeDisplayHandleType = UInt
/**
 * No display handle provided.
 */
const val WGPUNativeDisplayHandleType_None : WGPUNativeDisplayHandleType = 0u
/**
 * X11 display connection via Xlib. See @ref WGPUXlibDisplayHandle.
 */
const val WGPUNativeDisplayHandleType_Xlib : WGPUNativeDisplayHandleType = 1u
/**
 * X11 display connection via XCB. See @ref WGPUXcbDisplayHandle.
 */
const val WGPUNativeDisplayHandleType_Xcb : WGPUNativeDisplayHandleType = 2u
/**
 * Wayland display connection. See @ref WGPUWaylandDisplayHandle.
 */
const val WGPUNativeDisplayHandleType_Wayland : WGPUNativeDisplayHandleType = 3u
/**
 * Wayland display connection. See @ref WGPUWaylandDisplayHandle.
 */
const val WGPUNativeDisplayHandleType_Force32 : WGPUNativeDisplayHandleType = 2147483647u

/**
 * Xlib display connection data for @ref WGPUNativeDisplayHandle.
 */
expect interface WGPUXlibDisplayHandle {
    /**
     * Pointer to the X11 @c Display (i.e. @c Display*). Must not be NULL.
     */
    var display: NativeAddress?
    /**
     * X11 screen number.
     */
    var screen: Int
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUXlibDisplayHandle
        fun allocate(allocator: MemoryAllocator): WGPUXlibDisplayHandle
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUXlibDisplayHandle) -> Unit): ArrayHolder<WGPUXlibDisplayHandle>
    }
}

/**
 * XCB display connection data for @ref WGPUNativeDisplayHandle.
 */
expect interface WGPUXcbDisplayHandle {
    /**
     * Pointer to the XCB connection (i.e. @c xcb_connection_t*). Must not be NULL.
     */
    var connection: NativeAddress?
    /**
     * X11 screen number.
     */
    var screen: Int
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUXcbDisplayHandle
        fun allocate(allocator: MemoryAllocator): WGPUXcbDisplayHandle
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUXcbDisplayHandle) -> Unit): ArrayHolder<WGPUXcbDisplayHandle>
    }
}

/**
 * Wayland display connection data for @ref WGPUNativeDisplayHandle.
 */
expect interface WGPUWaylandDisplayHandle {
    /**
     * Pointer to the Wayland display (i.e. @c wl_display*). Must not be NULL.
     */
    var display: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUWaylandDisplayHandle
        fun allocate(allocator: MemoryAllocator): WGPUWaylandDisplayHandle
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUWaylandDisplayHandle) -> Unit): ArrayHolder<WGPUWaylandDisplayHandle>
    }
}

/**
 * Platform display connection, passed as a field of @ref WGPUInstanceExtras.
 *
 * This is a tagged union. Set @c type to indicate which variant is active, then
 * populate the corresponding field in @c data. Zero-initialization yields
 * @ref WGPUNativeDisplayHandleType_None, meaning no display handle is provided.
 *
 * Currently required by the GLES backend when presenting on Wayland. Other
 * backends ignore this field. If the instance is created with a display handle,
 * all surfaces created from it must use the same display connection.
 */
expect interface WGPUNativeDisplayHandle {
    var type: WGPUNativeDisplayHandleType
    val xlib: WGPUXlibDisplayHandle?
    fun setXlib(value: WGPUXlibDisplayHandle)
    val xcb: WGPUXcbDisplayHandle?
    fun setXcb(value: WGPUXcbDisplayHandle)
    val wayland: WGPUWaylandDisplayHandle?
    fun setWayland(value: WGPUWaylandDisplayHandle)
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUNativeDisplayHandle
        fun allocate(allocator: MemoryAllocator): WGPUNativeDisplayHandle
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUNativeDisplayHandle) -> Unit): ArrayHolder<WGPUNativeDisplayHandle>
    }
}

expect interface WGPUInstanceExtras {
    var chain: WGPUChainedStruct
    /**
     * Which backends to enable.
     * Zero (@ref WGPUInstanceBackend_All) enables all backends.
     */
    var backends: ULong
    /**
     * Flags controlling debug/validation behavior.
     * See @ref WGPUInstanceFlag for available flags.
     */
    var flags: ULong
    /**
     * Which DX12 shader compiler to use.
     * See @ref WGPUDx12Compiler. Ignored on non-DX12 backends.
     */
    var dx12ShaderCompiler: WGPUDx12Compiler
    /**
     * Which OpenGL ES 3 minor version to request.
     * See @ref WGPUGles3MinorVersion. Ignored on non-GL backends.
     */
    var gles3MinorVersion: WGPUGles3MinorVersion
    /**
     * Controls OpenGL fence synchronization behavior.
     * See @ref WGPUGLFenceBehaviour. Ignored on non-GL backends.
     */
    var glFenceBehaviour: WGPUGLFenceBehaviour
    /**
     * File system path to @c dxcompiler.dll for dynamic DXC loading.
     * Only used when @c dx12ShaderCompiler is @ref WGPUDx12Compiler_Dxc.
     * An empty/undefined string view means the DLL will be searched for
     * on the system PATH.
     */
    var dxcPath: WGPUStringView
    /**
     * Maximum HLSL shader model version that DXC should target.
     * See @ref WGPUDxcMaxShaderModel. Only used with the DXC compiler.
     */
    var dxcMaxShaderModel: WGPUDxcMaxShaderModel
    /**
     * Which DX12 presentation system (swapchain kind) to use.
     * See @ref WGPUDx12SwapchainKind. Ignored on non-DX12 backends.
     */
    var dx12PresentationSystem: WGPUDx12SwapchainKind
    var budgetForDeviceCreation: NativeAddress?
    var budgetForDeviceLoss: NativeAddress?
    /**
     * Platform display connection to associate with this instance.
     * Zero-initialized yields @ref WGPUNativeDisplayHandleType_None (no handle).
     */
    var displayHandle: WGPUNativeDisplayHandle
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUInstanceExtras
        fun allocate(allocator: MemoryAllocator): WGPUInstanceExtras
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUInstanceExtras) -> Unit): ArrayHolder<WGPUInstanceExtras>
    }
}

/**
 * Chained in @ref WGPUInstanceDescriptor: the Vulkan backend options
 * (wgpu-types' VulkanBackendOptions). Read whether or not a
 * @ref WGPUInstanceExtras is chained.
 */
typealias WGPUVulkanSwapchainKind = UInt
/**
 * A native Vulkan swapchain (VK_KHR_swapchain).
 */
const val WGPUVulkanSwapchainKind_Native : WGPUVulkanSwapchainKind = 0u
/**
 * A DXGI swapchain presenting directly to a HWND (Windows).
 */
const val WGPUVulkanSwapchainKind_DxgiFromHwnd : WGPUVulkanSwapchainKind = 1u
/**
 * A DXGI swapchain presenting to a DirectComposition visual (Windows).
 */
const val WGPUVulkanSwapchainKind_DxgiFromVisual : WGPUVulkanSwapchainKind = 2u
/**
 * A DXGI swapchain presenting to a DirectComposition visual (Windows).
 */
const val WGPUVulkanSwapchainKind_Force32 : WGPUVulkanSwapchainKind = 2147483647u

/**
 * What wgpu does when the D3D12 Agility SDK fails to load.
 */
typealias WGPUDx12AgilitySdkLoadFailure = UInt
/**
 * Fall back to the system-installed D3D12 runtime.
 */
const val WGPUDx12AgilitySdkLoadFailure_Fallback : WGPUDx12AgilitySdkLoadFailure = 0u
/**
 * Do not initialize the DX12 backend at all when the SDK fails to
 * load: no DX12 adapter is enumerated (the instance is still created).
 */
const val WGPUDx12AgilitySdkLoadFailure_Error : WGPUDx12AgilitySdkLoadFailure = 1u
/**
 * Do not initialize the DX12 backend at all when the SDK fails to
 * load: no DX12 adapter is enumerated (the instance is still created).
 */
const val WGPUDx12AgilitySdkLoadFailure_Force32 : WGPUDx12AgilitySdkLoadFailure = 2147483647u

/**
 * The D3D12 Agility SDK to load: for the DX12 backend, and for the interop
 * D3D12 device backing a DXGI Vulkan swapchain.
 */
expect interface WGPUDx12AgilitySdk {
    /**
     * The SDK version number (614 for 1.614.0): it must match the
     * D3D12Core.dll exactly.
     */
    var sdkVersion: UInt
    /**
     * The directory containing D3D12Core.dll.
     */
    var sdkPath: WGPUStringView
    var onLoadFailure: WGPUDx12AgilitySdkLoadFailure
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUDx12AgilitySdk
        fun allocate(allocator: MemoryAllocator): WGPUDx12AgilitySdk
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUDx12AgilitySdk) -> Unit): ArrayHolder<WGPUDx12AgilitySdk>
    }
}

expect interface WGPUVulkanBackendOptionsExtras {
    var chain: WGPUChainedStruct
    /**
     * Which swapchain to use on Windows.
     */
    var swapchainKind: WGPUVulkanSwapchainKind
    /**
     * The Agility SDK of the interop D3D12 device of a DXGI swapchain
     * kind (NULL = none; ignored for a native swapchain).
     */
    var agilitySdk: WGPUDx12AgilitySdk?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUVulkanBackendOptionsExtras
        fun allocate(allocator: MemoryAllocator): WGPUVulkanBackendOptionsExtras
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUVulkanBackendOptionsExtras) -> Unit): ArrayHolder<WGPUVulkanBackendOptionsExtras>
    }
}

expect interface WGPUDx12BackendOptionsExtras {
    var chain: WGPUChainedStruct
    /**
     * The Agility SDK to load for the DX12 backend (NULL = none).
     */
    var agilitySdk: WGPUDx12AgilitySdk?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUDx12BackendOptionsExtras
        fun allocate(allocator: MemoryAllocator): WGPUDx12BackendOptionsExtras
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUDx12BackendOptionsExtras) -> Unit): ArrayHolder<WGPUDx12BackendOptionsExtras>
    }
}

expect interface WGPUDeviceExtras {
    var chain: WGPUChainedStruct
    /**
     * File system path for API trace output.
     *
     * When set to a non-empty path, wgpu will record all API calls to
     * the given directory, which can later be replayed for debugging.
     * An empty/undefined string view disables tracing.
     */
    var tracePath: WGPUStringView
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUDeviceExtras
        fun allocate(allocator: MemoryAllocator): WGPUDeviceExtras
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUDeviceExtras) -> Unit): ArrayHolder<WGPUDeviceExtras>
    }
}

expect interface WGPUNativeLimits {
    /**
     * This struct chain is used as mutable in some places and immutable in others.
     */
    var chain: WGPUChainedStruct
    /**
     * Maximum number of live non-sampler bindings.
     *
     * Default is 1,000,000. Only meaningful on D3D12.
     *
     * @b Warning: On integrated GPUs, large values can cause significant
     * system RAM consumption.
     */
    var maxNonSamplerBindings: UInt
    /**
     * Maximum number of individual resources within binding arrays that can be accessed
     * in a single shader stage. Applies to all types of bindings except samplers.
     */
    var maxBindingArrayElementsPerShaderStage: UInt
    /**
     * Maximum number of individual samplers within binding arrays that
     * can be accessed in a single shader stage.
     */
    var maxBindingArraySamplerElementsPerShaderStage: UInt
    /**
     * The maximum number of views that can be used in multiview rendering.
     */
    var maxMultiviewViewCount: UInt
    /**
     * Mesh-shader limits (wgpu-types; all default to 0 — request
     * explicitly). Undefined (0xFFFFFFFF) means "adapter default".
     */
    var maxTaskWorkgroupTotalCount: UInt
    var maxTaskWorkgroupsPerDimension: UInt
    var maxMeshWorkgroupTotalCount: UInt
    var maxMeshWorkgroupsPerDimension: UInt
    var maxTaskInvocationsPerWorkgroup: UInt
    var maxTaskInvocationsPerDimension: UInt
    var maxMeshInvocationsPerWorkgroup: UInt
    var maxMeshInvocationsPerDimension: UInt
    var maxTaskPayloadSize: UInt
    var maxMeshOutputVertices: UInt
    var maxMeshOutputPrimitives: UInt
    var maxMeshOutputLayers: UInt
    var maxMeshMultiviewViewCount: UInt
    /**
     * Ray-tracing limits (wgpu-types; default 0 — request explicitly).
     */
    var maxBlasPrimitiveCount: UInt
    var maxBlasGeometryCount: UInt
    var maxTlasInstanceCount: UInt
    var maxAccelerationStructuresPerShaderStage: UInt
    var maxBuffersAndAccelerationStructuresPerShaderStage: UInt
    var maxRayDispatchCount: UInt
    var maxRayRecursionDepth: UInt
    /**
     * Maximum number of acceleration structures within binding arrays
     * that can be accessed in a single shader stage.
     */
    var maxBindingArrayAccelerationStructureElementsPerShaderStage: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUNativeLimits
        fun allocate(allocator: MemoryAllocator): WGPUNativeLimits
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUNativeLimits) -> Unit): ArrayHolder<WGPUNativeLimits>
    }
}

expect interface WGPUShaderDefine {
    var name: WGPUStringView
    /**
     * The value of the preprocessor macro (e.g. @c "1").
     */
    var value: WGPUStringView
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUShaderDefine
        fun allocate(allocator: MemoryAllocator): WGPUShaderDefine
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUShaderDefine) -> Unit): ArrayHolder<WGPUShaderDefine>
    }
}

expect interface WGPUShaderSourceGLSL {
    var chain: WGPUChainedStruct
    /**
     * The shader stage this GLSL source targets.
     */
    var stage: ULong
    /**
     * GLSL source code.
     */
    var code: WGPUStringView
    /**
     * Number of entries in @c defines.
     */
    var defineCount: UInt
    var defines: WGPUShaderDefine?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUShaderSourceGLSL
        fun allocate(allocator: MemoryAllocator): WGPUShaderSourceGLSL
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUShaderSourceGLSL) -> Unit): ArrayHolder<WGPUShaderSourceGLSL>
    }
}

expect interface WGPUShaderModuleDescriptorSpirV {
    var label: WGPUStringView
    /**
     * Number of 32-bit words in @c source.
     */
    var sourceSize: UInt
    var source: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUShaderModuleDescriptorSpirV
        fun allocate(allocator: MemoryAllocator): WGPUShaderModuleDescriptorSpirV
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUShaderModuleDescriptorSpirV) -> Unit): ArrayHolder<WGPUShaderModuleDescriptorSpirV>
    }
}

expect interface WGPURegistryReport {
    var numAllocated: ULong
    var numKeptFromUser: ULong
    var numReleasedFromUser: ULong
    var elementSize: ULong
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPURegistryReport
        fun allocate(allocator: MemoryAllocator): WGPURegistryReport
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPURegistryReport) -> Unit): ArrayHolder<WGPURegistryReport>
    }
}

expect interface WGPUHubReport {
    var adapters: WGPURegistryReport
    var devices: WGPURegistryReport
    var queues: WGPURegistryReport
    var pipelineLayouts: WGPURegistryReport
    var shaderModules: WGPURegistryReport
    var bindGroupLayouts: WGPURegistryReport
    var bindGroups: WGPURegistryReport
    var commandBuffers: WGPURegistryReport
    var renderBundles: WGPURegistryReport
    var renderPipelines: WGPURegistryReport
    var computePipelines: WGPURegistryReport
    var pipelineCaches: WGPURegistryReport
    var querySets: WGPURegistryReport
    var buffers: WGPURegistryReport
    var textures: WGPURegistryReport
    var textureViews: WGPURegistryReport
    var samplers: WGPURegistryReport
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUHubReport
        fun allocate(allocator: MemoryAllocator): WGPUHubReport
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUHubReport) -> Unit): ArrayHolder<WGPUHubReport>
    }
}

expect interface WGPUGlobalReport {
    var surfaces: WGPURegistryReport
    /**
     * Statistics for all other resource types, grouped by backend hub.
     */
    var hub: WGPUHubReport
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUGlobalReport
        fun allocate(allocator: MemoryAllocator): WGPUGlobalReport
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUGlobalReport) -> Unit): ArrayHolder<WGPUGlobalReport>
    }
}

expect interface WGPUInstanceEnumerateAdapterOptions {
    var nextInChain: WGPUChainedStruct?
    var backends: ULong
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUInstanceEnumerateAdapterOptions
        fun allocate(allocator: MemoryAllocator): WGPUInstanceEnumerateAdapterOptions
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUInstanceEnumerateAdapterOptions) -> Unit): ArrayHolder<WGPUInstanceEnumerateAdapterOptions>
    }
}

expect interface WGPUBindGroupEntryExtras {
    var chain: WGPUChainedStruct
    var buffers: NativeAddress?
    var bufferCount: ULong
    var samplers: NativeAddress?
    var samplerCount: ULong
    var textureViews: NativeAddress?
    var textureViewCount: ULong
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUBindGroupEntryExtras
        fun allocate(allocator: MemoryAllocator): WGPUBindGroupEntryExtras
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUBindGroupEntryExtras) -> Unit): ArrayHolder<WGPUBindGroupEntryExtras>
    }
}

expect interface WGPUBindGroupLayoutEntryExtras {
    var chain: WGPUChainedStruct
    /**
     * Number of resources in this binding array slot. Corresponds to the
     * array size in the shader (e.g. @c binding_array<T, @c N>).
     */
    var count: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUBindGroupLayoutEntryExtras
        fun allocate(allocator: MemoryAllocator): WGPUBindGroupLayoutEntryExtras
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUBindGroupLayoutEntryExtras) -> Unit): ArrayHolder<WGPUBindGroupLayoutEntryExtras>
    }
}

expect interface WGPUQuerySetDescriptorExtras {
    var chain: WGPUChainedStruct
    var pipelineStatistics: NativeAddress?
    var pipelineStatisticCount: ULong
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUQuerySetDescriptorExtras
        fun allocate(allocator: MemoryAllocator): WGPUQuerySetDescriptorExtras
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUQuerySetDescriptorExtras) -> Unit): ArrayHolder<WGPUQuerySetDescriptorExtras>
    }
}

expect interface WGPUSurfaceConfigurationExtras {
    var chain: WGPUChainedStruct
    /**
     * Desired maximum number of frames in flight (i.e. the number of monitor
     * refreshes between @c wgpuSurfaceGetCurrentTexture and presentation).
     *
     * - 1: Minimize latency (CPU and GPU cannot run in parallel).
     * - 2: Balance between latency and throughput (the default).
     * - 3+: Maximize throughput.
     */
    var desiredMaximumFrameLatency: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSurfaceConfigurationExtras
        fun allocate(allocator: MemoryAllocator): WGPUSurfaceConfigurationExtras
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSurfaceConfigurationExtras) -> Unit): ArrayHolder<WGPUSurfaceConfigurationExtras>
    }
}

/**
 * Chained in @ref WGPUSurfaceDescriptor to make a @ref WGPUSurface wrapping a WinUI [`SwapChainPanel`](https://learn.microsoft.com/en-us/windows/windows-app-sdk/api/winrt/microsoft.ui.xaml.controls.swapchainpanel).
 */
expect interface WGPUSurfaceSourceSwapChainPanel {
    var chain: WGPUChainedStruct
    /**
     * A pointer to the [`ISwapChainPanelNative`](https://learn.microsoft.com/en-us/windows/windows-app-sdk/api/win32/microsoft.ui.xaml.media.dxinterop/nn-microsoft-ui-xaml-media-dxinterop-iswapchainpanelnative)
     * interface of the SwapChainPanel that will be wrapped by the @ref WGPUSurface.
     */
    var panelNative: NativeAddress?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSurfaceSourceSwapChainPanel
        fun allocate(allocator: MemoryAllocator): WGPUSurfaceSourceSwapChainPanel
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSurfaceSourceSwapChainPanel) -> Unit): ArrayHolder<WGPUSurfaceSourceSwapChainPanel>
    }
}

typealias WGPUPolygonMode = UInt
const val WGPUPolygonMode_Fill : WGPUPolygonMode = 0u
/**
 * Polygons are drawn as line segments (wireframe).
 * Requires @ref WGPUNativeFeature_PolygonModeLine.
 */
const val WGPUPolygonMode_Line : WGPUPolygonMode = 1u
/**
 * Polygons are drawn as points (vertices only).
 * Requires @ref WGPUNativeFeature_PolygonModePoint.
 */
const val WGPUPolygonMode_Point : WGPUPolygonMode = 2u

expect interface WGPUPrimitiveStateExtras {
    var chain: WGPUChainedStruct
    /**
     * Controls the way each polygon is rasterized.
     * See @ref WGPUPolygonMode. Defaults to @ref WGPUPolygonMode_Fill.
     */
    var polygonMode: WGPUPolygonMode
    /**
     * If set to true, the primitives are rendered with conservative
     * overestimation. Only valid when @c polygonMode is
     * @ref WGPUPolygonMode_Fill.
     * Requires @ref WGPUNativeFeature_ConservativeRasterization.
     */
    var conservative: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUPrimitiveStateExtras
        fun allocate(allocator: MemoryAllocator): WGPUPrimitiveStateExtras
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUPrimitiveStateExtras) -> Unit): ArrayHolder<WGPUPrimitiveStateExtras>
    }
}

typealias WGPUNativeTextureFormat = UInt
/**
 * YUV 4:2:0 chroma subsampled format (NV12).
 * Plane 0 contains R8Unorm luminance (Y), Plane 1 contains Rg8Unorm
 * chrominance (UV) at half width and half height.
 * Requires @ref WGPUNativeFeature_TextureFormatNv12.
 */
const val WGPUNativeTextureFormat_NV12 : WGPUNativeTextureFormat = 196615u
/**
 * YUV 4:2:0 with 10 bits used from 16-bit channels (P010).
 * Plane 0 contains R16Unorm luminance (Y), Plane 1 contains Rg16Unorm
 * chrominance (UV) at half width and half height.
 */
const val WGPUNativeTextureFormat_P010 : WGPUNativeTextureFormat = 196616u

expect interface WGPUImageSubresourceRange {
    var aspect: WGPUTextureAspect
    var baseMipLevel: UInt
    var mipLevelCount: UInt
    var baseArrayLayer: UInt
    var arrayLayerCount: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUImageSubresourceRange
        fun allocate(allocator: MemoryAllocator): WGPUImageSubresourceRange
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUImageSubresourceRange) -> Unit): ArrayHolder<WGPUImageSubresourceRange>
    }
}

typealias WGPUNativeAddressMode = UInt
const val WGPUNativeAddressMode_ClampToBorder : WGPUNativeAddressMode = 4u
const val WGPUNativeAddressMode_Force32 : WGPUNativeAddressMode = 2147483647u

typealias WGPUSamplerBorderColor = UInt
const val WGPUSamplerBorderColor_Undefined : WGPUSamplerBorderColor = 0u
const val WGPUSamplerBorderColor_TransparentBlack : WGPUSamplerBorderColor = 1u
const val WGPUSamplerBorderColor_OpaqueBlack : WGPUSamplerBorderColor = 2u
const val WGPUSamplerBorderColor_OpaqueWhite : WGPUSamplerBorderColor = 3u
const val WGPUSamplerBorderColor_Zero : WGPUSamplerBorderColor = 4u
const val WGPUSamplerBorderColor_Force32 : WGPUSamplerBorderColor = 2147483647u

expect interface WGPUSamplerDescriptorExtras {
    var chain: WGPUChainedStruct
    var samplerBorderColor: WGPUSamplerBorderColor
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSamplerDescriptorExtras
        fun allocate(allocator: MemoryAllocator): WGPUSamplerDescriptorExtras
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSamplerDescriptorExtras) -> Unit): ArrayHolder<WGPUSamplerDescriptorExtras>
    }
}

expect fun wgpuGenerateReport(instance: WGPUInstance?, report: WGPUGlobalReport?): Unit

expect fun wgpuDeviceGetAdapter(device: WGPUDevice?): WGPUAdapter?

/**
 * Capabilities struct of wgpuAdapterGetFormatCapabilities: chain a
 * WGPUFormatCapabilities in nextInChain to receive the format's allowed
 * usages and feature flags.
 */
expect interface WGPUDawnFormatCapabilities {
    var nextInChain: WGPUChainedStruct?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUDawnFormatCapabilities
        fun allocate(allocator: MemoryAllocator): WGPUDawnFormatCapabilities
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUDawnFormatCapabilities) -> Unit): ArrayHolder<WGPUDawnFormatCapabilities>
    }
}

expect fun wgpuAdapterGetFormatCapabilities(adapter: WGPUAdapter?, format: WGPUTextureFormat, capabilities: WGPUDawnFormatCapabilities?): WGPUStatus

expect fun wgpuAdapterGetInstance(adapter: WGPUAdapter?): WGPUInstance?

/**
 * Enumerates the adapters of the instance, in two calls: first with
 * `adapters == NULL`, which returns their count; then with an array of
 * that size, which is filled and returns the number written. The two
 * calls are served by one enumeration: whatever happens to the machine
 * in between (a plugged GPU, a restarted driver), the second call never
 * writes more adapters than the first announced. Every adapter returned
 * must be released with wgpuAdapterRelease. A filling call that did not
 * follow a counting call on the same thread enumerates live, and the
 * size of the array is then the caller's own contract.
 */
expect fun wgpuInstanceEnumerateAdapters(instance: WGPUInstance?, options: WGPUInstanceEnumerateAdapterOptions?, adapters: NativeAddress?): ULong

expect fun wgpuQueueSubmitForIndex(queue: WGPUQueue?, commandCount: ULong, commands: NativeAddress?): ULong

expect fun wgpuQueueGetTimestampPeriod(queue: WGPUQueue?): Float

expect fun wgpuDevicePoll(device: WGPUDevice?, wait: UInt, submissionIndex: NativeAddress?): UInt

expect fun wgpuDeviceCreateShaderModuleSpirV(device: WGPUDevice?, descriptor: WGPUShaderModuleDescriptorSpirV?): WGPUShaderModule?

expect fun wgpuSetLogCallback(callback: NativeAddress?, userdata: NativeAddress?): Unit

expect fun wgpuSetLogLevel(level: WGPULogLevel): Unit

expect fun wgpuGetVersion(): UInt

/**
 * Returns the backend-native `id<MTLDevice>` as an opaque pointer.
 *
 * The returned pointer is borrowed and remains valid only while `device` is alive.
 * Ownership is retained by wgpu-native; callers must not release or destroy it.
 * Returns NULL when the active backend is not Metal or when the handle is unavailable.
 */
expect fun wgpuDeviceGetNativeMetalDevice(device: WGPUDevice?): NativeAddress?

/**
 * Returns the backend-native `id<MTLCommandQueue>` as an opaque pointer.
 *
 * The returned pointer is borrowed and remains valid only while `queue` is alive.
 * Ownership is retained by wgpu-native; callers must not release or destroy it.
 * Returns NULL when the active backend is not Metal or when the handle is unavailable.
 */
expect fun wgpuQueueGetNativeMetalCommandQueue(queue: WGPUQueue?): NativeAddress?

/**
 * Returns the backend-native `id<MTLTexture>` as an opaque pointer.
 *
 * The returned pointer is borrowed and remains valid only while `texture` is alive.
 * Ownership is retained by wgpu-native; callers must not release or destroy it.
 * Returns NULL when the active backend is not Metal or when the handle is unavailable.
 */
expect fun wgpuTextureGetNativeMetalTexture(texture: WGPUTexture?): NativeAddress?

expect fun wgpuRenderPassEncoderMultiDrawIndirect(encoder: WGPURenderPassEncoder?, buffer: WGPUBuffer?, offset: ULong, count: UInt): Unit

expect fun wgpuRenderPassEncoderMultiDrawIndexedIndirect(encoder: WGPURenderPassEncoder?, buffer: WGPUBuffer?, offset: ULong, count: UInt): Unit

expect fun wgpuRenderPassEncoderMultiDrawIndirectCount(encoder: WGPURenderPassEncoder?, buffer: WGPUBuffer?, offset: ULong, count_buffer: WGPUBuffer?, count_buffer_offset: ULong, max_count: UInt): Unit

expect fun wgpuRenderPassEncoderMultiDrawIndexedIndirectCount(encoder: WGPURenderPassEncoder?, buffer: WGPUBuffer?, offset: ULong, count_buffer: WGPUBuffer?, count_buffer_offset: ULong, max_count: UInt): Unit

expect fun wgpuComputePassEncoderBeginPipelineStatisticsQuery(computePassEncoder: WGPUComputePassEncoder?, querySet: WGPUQuerySet?, queryIndex: UInt): Unit

expect fun wgpuComputePassEncoderEndPipelineStatisticsQuery(computePassEncoder: WGPUComputePassEncoder?): Unit

expect fun wgpuRenderPassEncoderBeginPipelineStatisticsQuery(renderPassEncoder: WGPURenderPassEncoder?, querySet: WGPUQuerySet?, queryIndex: UInt): Unit

expect fun wgpuRenderPassEncoderEndPipelineStatisticsQuery(renderPassEncoder: WGPURenderPassEncoder?): Unit

expect fun wgpuComputePassEncoderWriteTimestamp(computePassEncoder: WGPUComputePassEncoder?, querySet: WGPUQuerySet?, queryIndex: UInt): Unit

expect fun wgpuRenderPassEncoderWriteTimestamp(renderPassEncoder: WGPURenderPassEncoder?, querySet: WGPUQuerySet?, queryIndex: UInt): Unit

expect fun wgpuDeviceStartGraphicsDebuggerCapture(device: WGPUDevice?): UInt

expect fun wgpuDeviceStopGraphicsDebuggerCapture(device: WGPUDevice?): Unit

expect fun wgpuCommandEncoderClearTexture(commandEncoder: WGPUCommandEncoder?, texture: WGPUTexture?, range: WGPUImageSubresourceRange?): Unit

expect fun wgpuDeviceCreateShaderModuleTrusted(device: WGPUDevice?, descriptor: WGPUShaderModuleDescriptor?, runtimeChecks: ULong): WGPUShaderModule?

/**
 * Native present modes (@ref WGPUPresentMode has no Auto* values): let the
 * backend pick vsync, like the browser does. Values live in the packer's
 * native range (0x30000+).
 */
typealias WGPUNativePresentMode = UInt
const val WGPUNativePresentMode_AutoVsync : WGPUNativePresentMode = 196617u
const val WGPUNativePresentMode_AutoNoVsync : WGPUNativePresentMode = 196618u
const val WGPUNativePresentMode_Force32 : WGPUNativePresentMode = 2147483647u

/**
 * The full @ref wgt::SurfaceColorSpace set: @ref WGPUPredefinedColorSpace
 * (standard) covers only SRGB and DisplayP3. Chained through
 * @ref WGPUSurfaceColorManagementExtras, which takes precedence over the
 * standard color-management chain.
 */
typealias WGPUNativeSurfaceColorSpace = UInt
const val WGPUNativeSurfaceColorSpace_Auto : WGPUNativeSurfaceColorSpace = 0u
const val WGPUNativeSurfaceColorSpace_Srgb : WGPUNativeSurfaceColorSpace = 1u
const val WGPUNativeSurfaceColorSpace_ExtendedSrgbLinear : WGPUNativeSurfaceColorSpace = 2u
const val WGPUNativeSurfaceColorSpace_DisplayP3 : WGPUNativeSurfaceColorSpace = 3u
const val WGPUNativeSurfaceColorSpace_Bt2100Pq : WGPUNativeSurfaceColorSpace = 4u
const val WGPUNativeSurfaceColorSpace_Bt2100Hlg : WGPUNativeSurfaceColorSpace = 5u
const val WGPUNativeSurfaceColorSpace_ExtendedSrgb : WGPUNativeSurfaceColorSpace = 6u
/**
 * Extended-range Display-P3 (encoded): HDR counterpart of
 * @ref WGPUNativeSurfaceColorSpace_DisplayP3 (Metal).
 */
const val WGPUNativeSurfaceColorSpace_ExtendedDisplayP3 : WGPUNativeSurfaceColorSpace = 7u
/**
 * Presentation without a predefined color space: the application
 * matches the window system's encoding itself.
 */
const val WGPUNativeSurfaceColorSpace_PassThrough : WGPUNativeSurfaceColorSpace = 8u
/**
 * Presentation without a predefined color space: the application
 * matches the window system's encoding itself.
 */
const val WGPUNativeSurfaceColorSpace_Force32 : WGPUNativeSurfaceColorSpace = 2147483647u

/**
 * Chained in @ref WGPUSurfaceConfiguration: the full color space set,
 * overriding the standard @ref WGPUSurfaceColorManagement chain when
 * present. PQ/HLG HDR presentation requires this chain.
 * /
 * / **
 * Native texture aspects (@ref WGPUTextureAspect has no plane values):
 * selecting a plane of a multi-planar (NV12/P010) texture.
 */
typealias WGPUNativeTextureAspect = UInt
const val WGPUNativeTextureAspect_Plane0 : WGPUNativeTextureAspect = 196619u
const val WGPUNativeTextureAspect_Plane1 : WGPUNativeTextureAspect = 196620u
const val WGPUNativeTextureAspect_Plane2 : WGPUNativeTextureAspect = 196621u
const val WGPUNativeTextureAspect_Force32 : WGPUNativeTextureAspect = 2147483647u

/**
 * Internal buffer uses, wgpu-types' BufferUses bit for bit (u16). Only
 * meaningful to wgpuCommandEncoderTransitionResources.
 */
typealias WGPUBufferUses = UInt
const val WGPUBufferUses_MapRead : WGPUBufferUses = 1u
const val WGPUBufferUses_MapWrite : WGPUBufferUses = 2u
const val WGPUBufferUses_CopySrc : WGPUBufferUses = 4u
const val WGPUBufferUses_CopyDst : WGPUBufferUses = 8u
const val WGPUBufferUses_Index : WGPUBufferUses = 16u
const val WGPUBufferUses_Vertex : WGPUBufferUses = 32u
const val WGPUBufferUses_Uniform : WGPUBufferUses = 64u
const val WGPUBufferUses_StorageReadOnly : WGPUBufferUses = 128u
const val WGPUBufferUses_StorageReadWrite : WGPUBufferUses = 256u
const val WGPUBufferUses_Indirect : WGPUBufferUses = 512u
const val WGPUBufferUses_QueryResolve : WGPUBufferUses = 1024u
const val WGPUBufferUses_AccelerationStructureScratch : WGPUBufferUses = 2048u
const val WGPUBufferUses_BottomLevelAccelerationStructureInput : WGPUBufferUses = 4096u
const val WGPUBufferUses_TopLevelAccelerationStructureInput : WGPUBufferUses = 8192u
const val WGPUBufferUses_AccelerationStructureQuery : WGPUBufferUses = 16384u
const val WGPUBufferUses_Force32 : WGPUBufferUses = 2147483647u

/**
 * Internal texture uses: the names of wgpu-types' TextureUses, for
 * wgpuCommandEncoderTransitionResources. Each bit is mapped by name (the
 * numeric values differ from wgpu-types'). @ref WGPUNativeTextureUses_DepthStencilRead
 * and @ref WGPUNativeTextureUses_DepthStencilWrite combine the depth and
 * stencil aspects; the depth-only and stencil-only bits select one.
 */
typealias WGPUNativeTextureUses = UInt
const val WGPUNativeTextureUses_Uninitialized : WGPUNativeTextureUses = 1u
const val WGPUNativeTextureUses_Present : WGPUNativeTextureUses = 2u
const val WGPUNativeTextureUses_CopySrc : WGPUNativeTextureUses = 4u
const val WGPUNativeTextureUses_CopyDst : WGPUNativeTextureUses = 8u
const val WGPUNativeTextureUses_Resource : WGPUNativeTextureUses = 16u
const val WGPUNativeTextureUses_ColorTarget : WGPUNativeTextureUses = 32u
const val WGPUNativeTextureUses_DepthStencilRead : WGPUNativeTextureUses = 64u
const val WGPUNativeTextureUses_DepthStencilWrite : WGPUNativeTextureUses = 128u
const val WGPUNativeTextureUses_StorageReadOnly : WGPUNativeTextureUses = 256u
const val WGPUNativeTextureUses_StorageWriteOnly : WGPUNativeTextureUses = 512u
const val WGPUNativeTextureUses_StorageReadWrite : WGPUNativeTextureUses = 1024u
const val WGPUNativeTextureUses_StorageAtomic : WGPUNativeTextureUses = 2048u
const val WGPUNativeTextureUses_DepthRead : WGPUNativeTextureUses = 4096u
const val WGPUNativeTextureUses_DepthWrite : WGPUNativeTextureUses = 8192u
const val WGPUNativeTextureUses_StencilRead : WGPUNativeTextureUses = 16384u
const val WGPUNativeTextureUses_StencilWrite : WGPUNativeTextureUses = 32768u
const val WGPUNativeTextureUses_Force32 : WGPUNativeTextureUses = 2147483647u

/**
 * A buffer state transition for wgpuCommandEncoderTransitionResources.
 */
expect interface WGPUBufferTransition {
    var buffer: WGPUBuffer?
    var state: WGPUBufferUses
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUBufferTransition
        fun allocate(allocator: MemoryAllocator): WGPUBufferTransition
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUBufferTransition) -> Unit): ArrayHolder<WGPUBufferTransition>
    }
}

/**
 * A texture state transition for wgpuCommandEncoderTransitionResources.
 */
expect interface WGPUNativeTextureTransition {
    var texture: WGPUTexture?
    /**
     * NULL = the whole texture.
     */
    var selector: WGPUImageSubresourceRange?
    var state: WGPUNativeTextureUses
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUNativeTextureTransition
        fun allocate(allocator: MemoryAllocator): WGPUNativeTextureTransition
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUNativeTextureTransition) -> Unit): ArrayHolder<WGPUNativeTextureTransition>
    }
}

/**
 * A texture view state transition for wgpuComputePassEncoderTransitionResources.
 */
expect interface WGPUNativeTextureViewTransition {
    var textureView: WGPUTextureView?
    /**
     * NULL = the whole view.
     */
    var selector: WGPUImageSubresourceRange?
    var state: WGPUNativeTextureUses
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUNativeTextureViewTransition
        fun allocate(allocator: MemoryAllocator): WGPUNativeTextureViewTransition
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUNativeTextureViewTransition) -> Unit): ArrayHolder<WGPUNativeTextureViewTransition>
    }
}

/**
 * Transitions buffers and texture views to the given states inside a
 * compute pass (same states as @ref wgpuCommandEncoderTransitionResources).
 * Validation errors go to the device error handler.
 */
expect fun wgpuComputePassEncoderTransitionResources(computePassEncoder: WGPUComputePassEncoder?, bufferTransitions: WGPUBufferTransition?, bufferTransitionCount: ULong, textureTransitions: WGPUNativeTextureViewTransition?, textureTransitionCount: ULong): Unit

/**
 * The subgroup size a compute pipeline runs with. 0 when unknown: the
 * ComputePipelineSubgroupSize feature was not enabled on the device, or
 * the pipeline is invalid.
 */
expect fun wgpuComputePipelineGetSubgroupSize(pipeline: WGPUComputePipeline?): UInt

/**
 * The MTLBuffer behind a buffer (Apple platforms, Metal backend).
 * Ownership is retained by the packer: callers must not release or destroy it.
 * Returns NULL when the active backend is not Metal or when the handle is unavailable.
 */
expect fun wgpuBufferGetNativeMetalBuffer(buffer: WGPUBuffer?): NativeAddress?

/**
 * Chained in @ref WGPUProgrammableStageDescriptor: whether workgroup
 * memory in WGSL is zero-initialized (WebGPU-conformant default is false
 * in wgpu; true costs a memset).
 */
expect interface WGPUProgrammableStageDescriptorExtras {
    var chain: WGPUChainedStruct
    var zeroInitializeWorkgroupMemory: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUProgrammableStageDescriptorExtras
        fun allocate(allocator: MemoryAllocator): WGPUProgrammableStageDescriptorExtras
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUProgrammableStageDescriptorExtras) -> Unit): ArrayHolder<WGPUProgrammableStageDescriptorExtras>
    }
}

expect interface WGPUSurfaceColorManagementExtras {
    var chain: WGPUChainedStruct
    var colorSpace: WGPUNativeSurfaceColorSpace
    var toneMappingMode: WGPUToneMappingMode
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSurfaceColorManagementExtras
        fun allocate(allocator: MemoryAllocator): WGPUSurfaceColorManagementExtras
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSurfaceColorManagementExtras) -> Unit): ArrayHolder<WGPUSurfaceColorManagementExtras>
    }
}

/**
 * The color spaces one surface format can be presented in.
 */
expect interface WGPUSurfaceFormatCapabilities {
    var format: WGPUTextureFormat
    var colorSpaces: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSurfaceFormatCapabilities
        fun allocate(allocator: MemoryAllocator): WGPUSurfaceFormatCapabilities
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSurfaceFormatCapabilities) -> Unit): ArrayHolder<WGPUSurfaceFormatCapabilities>
    }
}

/**
 * OUT-chain of @ref WGPUSurfaceCapabilities: the color spaces of each
 * format the surface supports. Consumers chain it in their
 * WGPUSurfaceCapabilities.nextInChain before @ref wgpuSurfaceGetCapabilities,
 * with @ref chain.sType set to @ref WGPUSType_SurfaceCapabilitiesColorSpaces.
 * The formatCapabilities array is owned by the caller: free it with
 * @ref wgpuSurfaceCapabilitiesColorSpacesFreeMembers (the node then keeps a
 * dangling pointer: re-initialize it before asking again).
 */
expect interface WGPUSurfaceCapabilitiesColorSpaces {
    var chain: WGPUChainedStruct
    var formatCapabilityCount: ULong
    var formatCapabilities: WGPUSurfaceFormatCapabilities?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUSurfaceCapabilitiesColorSpaces
        fun allocate(allocator: MemoryAllocator): WGPUSurfaceCapabilitiesColorSpaces
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUSurfaceCapabilitiesColorSpaces) -> Unit): ArrayHolder<WGPUSurfaceCapabilitiesColorSpaces>
    }
}

expect fun wgpuSurfaceCapabilitiesColorSpacesFreeMembers(capabilities: WGPUSurfaceCapabilitiesColorSpaces): Unit

/**
 * A rectangle, in pixels of the surface.
 */
expect interface WGPUNativeRect {
    var x: UInt
    var y: UInt
    var w: UInt
    var h: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUNativeRect
        fun allocate(allocator: MemoryAllocator): WGPUNativeRect
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUNativeRect) -> Unit): ArrayHolder<WGPUNativeRect>
    }
}

/**
 * Like @ref wgpuSurfacePresent, declaring the rectangles that changed since
 * the previous present: the rest may keep its previous content. No
 * rectangle is a full present.
 */
expect fun wgpuSurfacePresentWithDamage(surface: WGPUSurface?, damageRects: WGPUNativeRect?, damageRectCount: ULong): WGPUStatus

/**
 * Chained in @ref WGPURenderPipelineDescriptor: the multiview mask
 * (wgpu-core RenderPipelineDescriptor::multiview_mask). 0 = all views
 * (the previous behaviour). Requires the MULTIVIEW / SELECTIVE_MULTIVIEW
 * feature as applicable.
 * /
 * / ** Opaque pipeline cache handle (wgpu-core pipeline::PipelineCache).
 */
expect value class WGPUPipelineCache(val handler: NativeAddress)

expect interface WGPURenderPipelineDescriptorExtras {
    var chain: WGPUChainedStruct
    var multiviewMask: UInt
    /**
     * Optional pipeline cache (wgpuDeviceCreatePipelineCache).
     */
    var cache: WGPUPipelineCache?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPURenderPipelineDescriptorExtras
        fun allocate(allocator: MemoryAllocator): WGPURenderPipelineDescriptorExtras
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPURenderPipelineDescriptorExtras) -> Unit): ArrayHolder<WGPURenderPipelineDescriptorExtras>
    }
}

/**
 * Chained in @ref WGPUComputePipelineDescriptor: the optional pipeline
 * cache, same field as the render pipeline extras.
 */
expect interface WGPUComputePipelineDescriptorExtras {
    var chain: WGPUChainedStruct
    var cache: WGPUPipelineCache?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUComputePipelineDescriptorExtras
        fun allocate(allocator: MemoryAllocator): WGPUComputePipelineDescriptorExtras
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUComputePipelineDescriptorExtras) -> Unit): ArrayHolder<WGPUComputePipelineDescriptorExtras>
    }
}

/**
 * Creation descriptor: optional seed data from a previous GetData call.
 */
expect interface WGPUPipelineCacheDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    /**
     * Previously saved cache data (wgpuPipelineCacheGetData).
     */
    var data: NativeAddress?
    var dataSize: ULong
    /**
     * Fail loudly instead of ignoring unusable seed data.
     */
    var fallback: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUPipelineCacheDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUPipelineCacheDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUPipelineCacheDescriptor) -> Unit): ArrayHolder<WGPUPipelineCacheDescriptor>
    }
}

/**
 * Chained in @ref WGPURenderPassDescriptor: the multiview mask
 * (wgpu-core RenderPassDescriptor::multiview_mask). 0 = all views.
 */
expect interface WGPURenderPassDescriptorExtras {
    var chain: WGPUChainedStruct
    var multiviewMask: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPURenderPassDescriptorExtras
        fun allocate(allocator: MemoryAllocator): WGPURenderPassDescriptorExtras
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPURenderPassDescriptorExtras) -> Unit): ArrayHolder<WGPURenderPassDescriptorExtras>
    }
}

/**
 * Chained in @ref WGPURenderBundleEncoderDescriptor: the view count
 * (wgpu-core RenderBundleEncoderDescriptor::multiview). 0 = none.
 */
expect interface WGPURenderBundleEncoderDescriptorExtras {
    var chain: WGPUChainedStruct
    var multiview: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPURenderBundleEncoderDescriptorExtras
        fun allocate(allocator: MemoryAllocator): WGPURenderBundleEncoderDescriptorExtras
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPURenderBundleEncoderDescriptorExtras) -> Unit): ArrayHolder<WGPURenderBundleEncoderDescriptorExtras>
    }
}

/**
 * Chained in @ref WGPUDeviceDescriptor: the unsafe opt-in to wgpu's
 * EXPERIMENTAL_* features (mesh shaders, ray tracing, cooperative
 * matrix). By giving access to still work-in-progress APIs, the consumer
 * acknowledges there may be UB-containing bugs in those APIs — the same
 * contract as wgpu-types' ExperimentalFeatures::enabled().
 */
expect interface WGPUExperimentalFeaturesExtras {
    var chain: WGPUChainedStruct
    var enabled: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUExperimentalFeaturesExtras
        fun allocate(allocator: MemoryAllocator): WGPUExperimentalFeaturesExtras
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUExperimentalFeaturesExtras) -> Unit): ArrayHolder<WGPUExperimentalFeaturesExtras>
    }
}

/**
 * Chained in @ref WGPUShaderModuleDescriptor (the standard creation
 * path): the runtime checks the compiled shaders must respect. Without
 * this chain the packer applies wgpu-types' safe defaults. The same
 * control exists as an explicit parameter of
 * wgpuDeviceCreateShaderModuleTrusted.
 */
expect interface WGPUShaderRuntimeChecksDescriptor {
    var chain: WGPUChainedStruct
    var checks: ULong
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUShaderRuntimeChecksDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUShaderRuntimeChecksDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUShaderRuntimeChecksDescriptor) -> Unit): ArrayHolder<WGPUShaderRuntimeChecksDescriptor>
    }
}

/**
 * Creates a pipeline cache. Validation problems go to the device error
 * sink; the returned handle must be released with
 * wgpuPipelineCacheRelease. Requires the PipelineCache feature to be
 * effective; backends without support create an inert cache.
 */
expect fun wgpuDeviceCreatePipelineCache(device: WGPUDevice?, descriptor: WGPUPipelineCacheDescriptor?): WGPUPipelineCache?

/**
 * Two-call pattern: with a NULL buffer, returns the data size; otherwise
 * copies at most bufferSize bytes and returns the copied size. Returns 0
 * when the cache holds no data yet.
 */
expect fun wgpuPipelineCacheGetData(pipelineCache: WGPUPipelineCache?, buffer: NativeAddress?, bufferSize: ULong): ULong

expect fun wgpuPipelineCacheAddRef(pipelineCache: WGPUPipelineCache?): Unit

expect fun wgpuPipelineCacheRelease(pipelineCache: WGPUPipelineCache?): Unit

/**
 * Aliasing/explicit barrier transitions (tile-memory workflows). States
 * are internal wgpu uses, not @ref WGPUBufferUsage flags.
 */
expect fun wgpuCommandEncoderTransitionResources(commandEncoder: WGPUCommandEncoder?, bufferTransitions: WGPUBufferTransition?, bufferTransitionCount: ULong, textureTransitions: WGPUNativeTextureTransition?, textureTransitionCount: ULong): Unit

/**
 * wgpu-types' TextureFormatFeatureFlags, bit for bit: what a format
 * supports beyond its allowed usages.
 */
@kotlin.jvm.JvmInline
value class WGPUNativeFormatFeatureFlags(val rawValue: Long) {
    companion object {
        val WGPUNativeFormatFeatureFlags_Filterable = WGPUNativeFormatFeatureFlags(1L)
        val WGPUNativeFormatFeatureFlags_MultisampleX2 = WGPUNativeFormatFeatureFlags(2L)
        val WGPUNativeFormatFeatureFlags_MultisampleX4 = WGPUNativeFormatFeatureFlags(4L)
        val WGPUNativeFormatFeatureFlags_MultisampleX8 = WGPUNativeFormatFeatureFlags(8L)
        val WGPUNativeFormatFeatureFlags_MultisampleX16 = WGPUNativeFormatFeatureFlags(16L)
        val WGPUNativeFormatFeatureFlags_MultisampleResolve = WGPUNativeFormatFeatureFlags(32L)
        val WGPUNativeFormatFeatureFlags_StorageReadOnly = WGPUNativeFormatFeatureFlags(64L)
        val WGPUNativeFormatFeatureFlags_StorageWriteOnly = WGPUNativeFormatFeatureFlags(128L)
        val WGPUNativeFormatFeatureFlags_Force32 = WGPUNativeFormatFeatureFlags(2147483647L)
    }
    
    operator fun plus(o: WGPUNativeFormatFeatureFlags) = WGPUNativeFormatFeatureFlags(rawValue or o.rawValue)
    operator fun contains(o: WGPUNativeFormatFeatureFlags) = (rawValue and o.rawValue) != 0L
}

/**
 * OUT-chain of @ref WGPUDawnFormatCapabilities: the real per-format
 * capabilities (allowed usages + feature flags). Consumers chain it in
 * their WGPUDawnFormatCapabilities.nextInChain before the call, with
 * @ref chain.sType set to @ref WGPUSType_FormatCapabilities.
 */
expect interface WGPUFormatCapabilities {
    var chain: WGPUChainedStruct
    var allowedUsages: ULong
    var flags: WGPUNativeFormatFeatureFlags
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUFormatCapabilities
        fun allocate(allocator: MemoryAllocator): WGPUFormatCapabilities
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUFormatCapabilities) -> Unit): ArrayHolder<WGPUFormatCapabilities>
    }
}

/**
 * Element types of a cooperative-matrix configuration.
 */
typealias WGPUNativeCooperativeScalarType = UInt
const val WGPUNativeCooperativeScalarType_F32 : WGPUNativeCooperativeScalarType = 0u
const val WGPUNativeCooperativeScalarType_F16 : WGPUNativeCooperativeScalarType = 1u
const val WGPUNativeCooperativeScalarType_I32 : WGPUNativeCooperativeScalarType = 2u
const val WGPUNativeCooperativeScalarType_U32 : WGPUNativeCooperativeScalarType = 3u
const val WGPUNativeCooperativeScalarType_Force32 : WGPUNativeCooperativeScalarType = 2147483647u

/**
 * One supported cooperative-matrix (MxNxK, types) configuration.
 */
expect interface WGPUCooperativeMatrixProperties {
    var nextInChain: WGPUChainedStruct?
    var mSize: UInt
    var nSize: UInt
    var kSize: UInt
    var abType: WGPUNativeCooperativeScalarType
    var crType: WGPUNativeCooperativeScalarType
    var saturatingAccumulation: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUCooperativeMatrixProperties
        fun allocate(allocator: MemoryAllocator): WGPUCooperativeMatrixProperties
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUCooperativeMatrixProperties) -> Unit): ArrayHolder<WGPUCooperativeMatrixProperties>
    }
}

/**
 * Two-call query: with a NULL out, writes the total to *count; otherwise
 * fills at most *count entries and writes the filled count.
 */
expect fun wgpuAdapterGetCooperativeMatrixProperties(adapter: WGPUAdapter?, count: NativeAddress?, properties: WGPUCooperativeMatrixProperties?): WGPUStatus

/**
 * CSS color-gamut bucket of a display.
 */
typealias WGPUNativeDisplayGamut = UInt
const val WGPUNativeDisplayGamut_Srgb : WGPUNativeDisplayGamut = 0u
const val WGPUNativeDisplayGamut_DisplayP3 : WGPUNativeDisplayGamut = 1u
const val WGPUNativeDisplayGamut_Rec2020 : WGPUNativeDisplayGamut = 2u
const val WGPUNativeDisplayGamut_Force32 : WGPUNativeDisplayGamut = 2147483647u

/**
 * Coarse dynamic-range + gamut bucket. -1 = unknown.
 */
expect interface WGPUDisplayCoarseRange {
    /**
     * 1 = HDR-capable, 0 = definitively SDR, -1 = unknown.
     */
    var highDynamicRange: Int
    /**
     * Gamut bucket, or -1 = unknown.
     */
    var gamut: Int
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUDisplayCoarseRange
        fun allocate(allocator: MemoryAllocator): WGPUDisplayCoarseRange
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUDisplayCoarseRange) -> Unit): ArrayHolder<WGPUDisplayCoarseRange>
    }
}

/**
 * Absolute nits (cd/m^2). NAN = unreported (Windows/DXGI only).
 */
expect interface WGPUDisplayLuminance {
    var maxNits: Float
    var maxFullFrameNits: Float
    var minNits: Float
    var sdrWhiteNits: Float
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUDisplayLuminance
        fun allocate(allocator: MemoryAllocator): WGPUDisplayLuminance
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUDisplayLuminance) -> Unit): ArrayHolder<WGPUDisplayLuminance>
    }
}

/**
 * Relative EDR multipliers. NAN = unreported (Apple only).
 */
expect interface WGPUDisplayHeadroom {
    var current: Float
    var potential: Float
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUDisplayHeadroom
        fun allocate(allocator: MemoryAllocator): WGPUDisplayHeadroom
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUDisplayHeadroom) -> Unit): ArrayHolder<WGPUDisplayHeadroom>
    }
}

/**
 * CIE 1931 xy chromaticities. NAN = unreported.
 */
expect interface WGPUDisplayChromaticity {
    var red: NativeAddress
    var green: NativeAddress
    var blue: NativeAddress
    var white: NativeAddress
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUDisplayChromaticity
        fun allocate(allocator: MemoryAllocator): WGPUDisplayChromaticity
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUDisplayChromaticity) -> Unit): ArrayHolder<WGPUDisplayChromaticity>
    }
}

/**
 * HDR metadata of a surface's display. Absent platform values are NAN
 * (or -1 for the integer buckets); bitsPerColor 0 = unreported.
 */
expect interface WGPUDisplayHdrInfo {
    var nextInChain: WGPUChainedStruct?
    var luminance: WGPUDisplayLuminance
    var headroom: WGPUDisplayHeadroom
    var chromaticity: WGPUDisplayChromaticity
    var coarse: WGPUDisplayCoarseRange
    var bitsPerColor: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUDisplayHdrInfo
        fun allocate(allocator: MemoryAllocator): WGPUDisplayHdrInfo
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUDisplayHdrInfo) -> Unit): ArrayHolder<WGPUDisplayHdrInfo>
    }
}

expect fun wgpuSurfaceGetDisplayHdrInfo(adapter: WGPUAdapter?, surface: WGPUSurface?, info: WGPUDisplayHdrInfo?): WGPUStatus

/**
 * One entry point of a passthrough shader (workgroup sizes: Metal).
 */
expect interface WGPUPassthroughShaderEntryPoint {
    var name: WGPUStringView
    var workgroupSizeX: UInt
    var workgroupSizeY: UInt
    var workgroupSizeZ: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUPassthroughShaderEntryPoint
        fun allocate(allocator: MemoryAllocator): WGPUPassthroughShaderEntryPoint
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUPassthroughShaderEntryPoint) -> Unit): ArrayHolder<WGPUPassthroughShaderEntryPoint>
    }
}

/**
 * Precompiled shader sources passed through to the backend. Set the
 * source(s) your target backends consume; at least one must be non-empty
 * (wgpu-core panics otherwise - the packer validates first). Bindings
 * only work for SPIR-V. Requires the PassthroughShaders feature.
 */
expect interface WGPUShaderModuleDescriptorPassthrough {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    var entryPoints: WGPUPassthroughShaderEntryPoint?
    var entryPointCount: ULong
    /**
     * SPIR-V words.
     */
    var spirv: NativeAddress?
    var spirvWordCount: ULong
    var dxil: NativeAddress?
    var dxilSize: ULong
    var hlsl: WGPUStringView
    var metallib: NativeAddress?
    var metallibSize: ULong
    var msl: WGPUStringView
    var glsl: WGPUStringView
    var wgsl: WGPUStringView
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUShaderModuleDescriptorPassthrough
        fun allocate(allocator: MemoryAllocator): WGPUShaderModuleDescriptorPassthrough
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUShaderModuleDescriptorPassthrough) -> Unit): ArrayHolder<WGPUShaderModuleDescriptorPassthrough>
    }
}

expect fun wgpuDeviceCreateShaderModulePassthrough(device: WGPUDevice?, descriptor: WGPUShaderModuleDescriptorPassthrough?): WGPUShaderModule?

/**
 * A mesh-shading pipeline: task (optional) + mesh + fragment stages, no
 * vertex stage. Requires the experimental opt-in
 * (WGPUExperimentalFeaturesExtras) and the MeshShader feature(s).
 */
expect interface WGPUMeshPipelineDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    var layout: WGPUPipelineLayout?
    /**
     * Optional task (amplification) stage.
     */
    var task: WGPUComputeState?
    var mesh: WGPUComputeState?
    var primitive: WGPUPrimitiveState
    var depthStencil: WGPUDepthStencilState?
    var multisample: WGPUMultisampleState
    var fragment: WGPUFragmentState?
    /**
     * 0 = all views.
     */
    var multiview: UInt
    var cache: WGPUPipelineCache?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUMeshPipelineDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUMeshPipelineDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUMeshPipelineDescriptor) -> Unit): ArrayHolder<WGPUMeshPipelineDescriptor>
    }
}

expect fun wgpuDeviceCreateMeshPipeline(device: WGPUDevice?, descriptor: WGPUMeshPipelineDescriptor?): WGPURenderPipeline?

expect fun wgpuRenderPassEncoderDrawMeshTasks(encoder: WGPURenderPassEncoder?, groupCountX: UInt, groupCountY: UInt, groupCountZ: UInt): Unit

expect fun wgpuRenderPassEncoderDrawMeshTasksIndirect(encoder: WGPURenderPassEncoder?, indirectBuffer: WGPUBuffer?, indirectOffset: ULong): Unit

expect fun wgpuRenderPassEncoderMultiDrawMeshTasksIndirect(encoder: WGPURenderPassEncoder?, indirectBuffer: WGPUBuffer?, indirectOffset: ULong, maxCount: UInt): Unit

expect fun wgpuRenderPassEncoderMultiDrawMeshTasksIndirectCount(encoder: WGPURenderPassEncoder?, indirectBuffer: WGPUBuffer?, indirectOffset: ULong, countBuffer: WGPUBuffer?, countBufferOffset: ULong, maxCount: UInt): Unit

/**
 * Opaque bottom-level acceleration structure handle.
 */
expect value class WGPUBlas(val handler: NativeAddress)

/**
 * Opaque top-level acceleration structure handle.
 */
expect value class WGPUTlas(val handler: NativeAddress)

/**
 * Chained in @ref WGPUBindGroupLayoutEntry: an acceleration structure
 * binding (a TLAS bound to a shader stage). Requires the experimental
 * opt-in and the RayQuery or RayTracingPipelines feature on the device. An
 * array of TLAS is declared with the entry's bindingArraySize (it also
 * needs the AccelerationStructureBindingArray feature and the
 * maxBindingArrayAccelerationStructureElementsPerShaderStage limit).
 */
expect interface WGPUAccelerationStructureBindingLayout {
    var chain: WGPUChainedStruct
    /**
     * The bound TLAS must be created with
     * @ref WGPUNativeAsFlags_AllowRayHitVertexReturn.
     */
    var vertexReturn: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUAccelerationStructureBindingLayout
        fun allocate(allocator: MemoryAllocator): WGPUAccelerationStructureBindingLayout
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUAccelerationStructureBindingLayout) -> Unit): ArrayHolder<WGPUAccelerationStructureBindingLayout>
    }
}

/**
 * Chained in @ref WGPUBindGroupEntry: the TLAS bound to an acceleration
 * structure binding. A TLAS array when tlasCount is not 0, else the single
 * @ref tlas.
 */
expect interface WGPUAccelerationStructureBindingEntry {
    var chain: WGPUChainedStruct
    var tlas: WGPUTlas?
    var tlases: NativeAddress?
    var tlasCount: ULong
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUAccelerationStructureBindingEntry
        fun allocate(allocator: MemoryAllocator): WGPUAccelerationStructureBindingEntry
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUAccelerationStructureBindingEntry) -> Unit): ArrayHolder<WGPUAccelerationStructureBindingEntry>
    }
}

/**
 * Whether the adapter can reorder ray-tracing shader invocations (better
 * ray coherence). The query needs no feature; reordering is only used with
 * @ref WGPUNativeFeature_RayTracingInvocationReorder on the device.
 */
typealias WGPURayTracingInvocationReorderMode = UInt
const val WGPURayTracingInvocationReorderMode_None : WGPURayTracingInvocationReorderMode = 0u
const val WGPURayTracingInvocationReorderMode_Reorder : WGPURayTracingInvocationReorderMode = 1u
const val WGPURayTracingInvocationReorderMode_Force32 : WGPURayTracingInvocationReorderMode = 2147483647u

expect fun wgpuAdapterGetRayTracingInvocationReorderMode(adapter: WGPUAdapter?): WGPURayTracingInvocationReorderMode

/**
 * Compacts a built BLAS into a new, smaller one. The source BLAS must have
 * been created with @ref WGPUNativeAsFlags_AllowCompaction and built, and
 * its compacted size known (@ref wgpuBlasPrepareCompactAsync). NULL when
 * the compaction failed: the cause goes to the device error handler.
 */
expect fun wgpuQueueCompactBlas(queue: WGPUQueue?, blas: WGPUBlas?): WGPUBlas?

/**
 * Opaque ray-tracing pipeline handle.
 */
expect value class WGPURayTracingPipeline(val handler: NativeAddress)

/**
 * Opaque ray-tracing pass encoder handle.
 */
expect value class WGPURayTracingPassEncoder(val handler: NativeAddress)

/**
 * The shader groups of an intersection of a ray-tracing pipeline
 * (triangles): the closest-hit group, and an optional any-hit group.
 */
expect interface WGPURayTracingIntersectionDescriptor {
    var closestHit: WGPUComputeState
    var anyHit: WGPUComputeState?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPURayTracingIntersectionDescriptor
        fun allocate(allocator: MemoryAllocator): WGPURayTracingIntersectionDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPURayTracingIntersectionDescriptor) -> Unit): ArrayHolder<WGPURayTracingIntersectionDescriptor>
    }
}

/**
 * A ray-tracing pipeline: one ray-generation group, one miss group and one
 * intersection group per geometry. Requires the experimental opt-in and the
 * RayTracingPipelines feature on the device.
 */
expect interface WGPURayTracingPipelineDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    var layout: WGPUPipelineLayout?
    /**
     * The ray-generation shader group.
     */
    var rayGeneration: WGPUComputeState
    /**
     * The miss shader group.
     */
    var miss: WGPUComputeState
    var intersections: WGPURayTracingIntersectionDescriptor?
    var intersectionCount: ULong
    /**
     * The recursion limit: the sum of the ray generation, miss and
     * closest-hit groups a ray can go through (device limit
     * maxRayRecursionDepth).
     */
    var maxRecursionDepth: UInt
    var cache: WGPUPipelineCache?
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPURayTracingPipelineDescriptor
        fun allocate(allocator: MemoryAllocator): WGPURayTracingPipelineDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPURayTracingPipelineDescriptor) -> Unit): ArrayHolder<WGPURayTracingPipelineDescriptor>
    }
}

expect interface WGPURayTracingPassDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPURayTracingPassDescriptor
        fun allocate(allocator: MemoryAllocator): WGPURayTracingPassDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPURayTracingPassDescriptor) -> Unit): ArrayHolder<WGPURayTracingPassDescriptor>
    }
}

/**
 * Creates a ray-tracing pipeline. NULL when the creation failed: the cause
 * goes to the device error handler.
 */
expect fun wgpuDeviceCreateRayTracingPipeline(device: WGPUDevice?, descriptor: WGPURayTracingPipelineDescriptor?): WGPURayTracingPipeline?

/**
 * An out-of-range index is reported to the device error handler.
 */
expect fun wgpuRayTracingPipelineGetBindGroupLayout(pipeline: WGPURayTracingPipeline?, groupIndex: UInt): WGPUBindGroupLayout?

expect fun wgpuRayTracingPipelineAddRef(pipeline: WGPURayTracingPipeline?): Unit

expect fun wgpuRayTracingPipelineRelease(pipeline: WGPURayTracingPipeline?): Unit

/**
 * Begins a ray-tracing pass. The pass must be ended with
 * @ref wgpuRayTracingPassEncoderEnd before the encoder finishes; the
 * validation errors go to the device error handler.
 */
expect fun wgpuCommandEncoderBeginRayTracingPass(commandEncoder: WGPUCommandEncoder?, descriptor: WGPURayTracingPassDescriptor?): WGPURayTracingPassEncoder?

expect fun wgpuRayTracingPassEncoderSetPipeline(encoder: WGPURayTracingPassEncoder?, pipeline: WGPURayTracingPipeline?): Unit

expect fun wgpuRayTracingPassEncoderSetBindGroup(encoder: WGPURayTracingPassEncoder?, groupIndex: UInt, group: WGPUBindGroup?, dynamicOffsetCount: ULong, dynamicOffsets: NativeAddress?): Unit

expect fun wgpuRayTracingPassEncoderSetImmediates(encoder: WGPURayTracingPassEncoder?, offset: UInt, data: NativeAddress?, size: ULong): Unit

/**
 * Traces rays over width x height x depth dispatches of the ray-generation group.
 */
expect fun wgpuRayTracingPassEncoderTraceRays(encoder: WGPURayTracingPassEncoder?, width: UInt, height: UInt, depth: UInt): Unit

/**
 * Traces rays with the dispatch dimensions read from an indirect buffer (three uint32 at the offset).
 * Requires the RayTracingPipelinesIndirect feature.
 */
expect fun wgpuRayTracingPassEncoderTraceRaysIndirect(encoder: WGPURayTracingPassEncoder?, indirectBuffer: WGPUBuffer?, indirectOffset: ULong): Unit

expect fun wgpuRayTracingPassEncoderPushDebugGroup(encoder: WGPURayTracingPassEncoder?, groupLabel: WGPUStringView): Unit

expect fun wgpuRayTracingPassEncoderPopDebugGroup(encoder: WGPURayTracingPassEncoder?): Unit

expect fun wgpuRayTracingPassEncoderInsertDebugMarker(encoder: WGPURayTracingPassEncoder?, markerLabel: WGPUStringView): Unit

expect fun wgpuRayTracingPassEncoderEnd(encoder: WGPURayTracingPassEncoder?): Unit

expect fun wgpuRayTracingPassEncoderAddRef(encoder: WGPURayTracingPassEncoder?): Unit

expect fun wgpuRayTracingPassEncoderRelease(encoder: WGPURayTracingPassEncoder?): Unit

/**
 * Whether the adapter can present to the surface.
 */
expect fun wgpuAdapterIsSurfaceSupported(adapter: WGPUAdapter?, surface: WGPUSurface?): UInt

/**
 * Whether the adapter of the device can present to the surface.
 */
expect fun wgpuDeviceIsSurfaceSupported(device: WGPUDevice?, surface: WGPUSurface?): UInt

/**
 * Marks the whole texture as already initialized: wgpu will not clear it on
 * first use. The caller guarantees that the entire content is initialized
 * (otherwise the shaders read uninitialized memory).
 */
expect fun wgpuTextureMarkExternallyInitialized(texture: WGPUTexture?): Unit

/**
 * Validates a device descriptor against the adapter without creating the
 * device: the checks of wgpuAdapterRequestDevice. NULL is the default
 * descriptor. The cause of a refusal is logged.
 */
expect fun wgpuAdapterValidateDeviceDescriptor(adapter: WGPUAdapter?, descriptor: WGPUDeviceDescriptor?): WGPUStatus

/**
 * Validates a texture descriptor against the device without creating the
 * texture: the checks of wgpuDeviceCreateTexture. The cause of a refusal is
 * logged.
 */
expect fun wgpuDeviceValidateTextureDescriptor(device: WGPUDevice?, descriptor: WGPUTextureDescriptor?): WGPUStatus

/**
 * wgpu-types' AccelerationStructureFlags, bit for bit.
 */
@kotlin.jvm.JvmInline
value class WGPUNativeAsFlags(val rawValue: Long) {
    companion object {
        val WGPUNativeAsFlags_AllowUpdate = WGPUNativeAsFlags(1L)
        val WGPUNativeAsFlags_AllowCompaction = WGPUNativeAsFlags(2L)
        val WGPUNativeAsFlags_PreferFastTrace = WGPUNativeAsFlags(4L)
        val WGPUNativeAsFlags_PreferFastBuild = WGPUNativeAsFlags(8L)
        val WGPUNativeAsFlags_LowMemory = WGPUNativeAsFlags(16L)
        /**
         * Build the BLAS with the triangle geometries' transform buffers
         * (BLAS creation only: refused on a TLAS).
         */
        val WGPUNativeAsFlags_UseTransform = WGPUNativeAsFlags(32L)
        /**
         * Ray-hit shaders may return a vertex position (requires the
         * RayHitVertexReturn feature).
         */
        val WGPUNativeAsFlags_AllowRayHitVertexReturn = WGPUNativeAsFlags(64L)
        /**
         * Ray-hit shaders may return a vertex position (requires the
         * RayHitVertexReturn feature).
         */
        val WGPUNativeAsFlags_Force32 = WGPUNativeAsFlags(2147483647L)
    }
    
    operator fun plus(o: WGPUNativeAsFlags) = WGPUNativeAsFlags(rawValue or o.rawValue)
    operator fun contains(o: WGPUNativeAsFlags) = (rawValue and o.rawValue) != 0L
}

/**
 * wgpu-types' AccelerationStructureInstanceFlags, bit for bit.
 */
@kotlin.jvm.JvmInline
value class WGPUNativeAsInstanceFlags(val rawValue: Long) {
    companion object {
        val WGPUNativeAsInstanceFlags_None = WGPUNativeAsInstanceFlags(0L)
        /**
         * The instance's triangles wind counter-clockwise as front faces.
         */
        val WGPUNativeAsInstanceFlags_FrontFaceCCW = WGPUNativeAsInstanceFlags(1L)
        /**
         * The instance is always treated as opaque.
         */
        val WGPUNativeAsInstanceFlags_ForceOpaque = WGPUNativeAsInstanceFlags(2L)
        /**
         * The instance is always treated as non-opaque.
         */
        val WGPUNativeAsInstanceFlags_ForceNoOpaque = WGPUNativeAsInstanceFlags(4L)
        /**
         * The instance is always treated as non-opaque.
         */
        val WGPUNativeAsInstanceFlags_Force32 = WGPUNativeAsInstanceFlags(2147483647L)
    }
    
    operator fun plus(o: WGPUNativeAsInstanceFlags) = WGPUNativeAsInstanceFlags(rawValue or o.rawValue)
    operator fun contains(o: WGPUNativeAsInstanceFlags) = (rawValue and o.rawValue) != 0L
}

/**
 * wgpu-types' AccelerationStructureGeometryFlags, bit for bit.
 */
@kotlin.jvm.JvmInline
value class WGPUNativeAsGeometryFlags(val rawValue: Long) {
    companion object {
        val WGPUNativeAsGeometryFlags_Opaque = WGPUNativeAsGeometryFlags(1L)
        val WGPUNativeAsGeometryFlags_NoDuplicateAnyHitInvocation = WGPUNativeAsGeometryFlags(2L)
        val WGPUNativeAsGeometryFlags_Force32 = WGPUNativeAsGeometryFlags(2147483647L)
    }
    
    operator fun plus(o: WGPUNativeAsGeometryFlags) = WGPUNativeAsGeometryFlags(rawValue or o.rawValue)
    operator fun contains(o: WGPUNativeAsGeometryFlags) = (rawValue and o.rawValue) != 0L
}

/**
 * Build or (when the flags allow it) prefer an incremental update.
 */
typealias WGPUNativeAsUpdateMode = UInt
const val WGPUNativeAsUpdateMode_Build : WGPUNativeAsUpdateMode = 0u
const val WGPUNativeAsUpdateMode_PreferUpdate : WGPUNativeAsUpdateMode = 1u
const val WGPUNativeAsUpdateMode_Force32 : WGPUNativeAsUpdateMode = 2147483647u

expect interface WGPUBlasDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    var flags: WGPUNativeAsFlags
    var updateMode: WGPUNativeAsUpdateMode
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUBlasDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUBlasDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUBlasDescriptor) -> Unit): ArrayHolder<WGPUBlasDescriptor>
    }
}

expect interface WGPUTlasDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    var flags: WGPUNativeAsFlags
    var updateMode: WGPUNativeAsUpdateMode
    var maxInstances: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUTlasDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUTlasDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUTlasDescriptor) -> Unit): ArrayHolder<WGPUTlasDescriptor>
    }
}

/**
 * Size of one triangle geometry of a BLAS (creation time).
 */
expect interface WGPUBlasTriangleGeometrySize {
    var vertexFormat: WGPUVertexFormat
    var vertexCount: UInt
    /**
     * WGPUIndexFormat_Undefined = not indexed.
     */
    var indexFormat: WGPUIndexFormat
    /**
     * 0xFFFFFFFF = not indexed.
     */
    var indexCount: UInt
    var flags: WGPUNativeAsGeometryFlags
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUBlasTriangleGeometrySize
        fun allocate(allocator: MemoryAllocator): WGPUBlasTriangleGeometrySize
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUBlasTriangleGeometrySize) -> Unit): ArrayHolder<WGPUBlasTriangleGeometrySize>
    }
}

/**
 * Size of one AABB geometry of a BLAS (creation time).
 */
expect interface WGPUBlasAabbGeometrySize {
    var primitiveCount: UInt
    var flags: WGPUNativeAsGeometryFlags
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUBlasAabbGeometrySize
        fun allocate(allocator: MemoryAllocator): WGPUBlasAabbGeometrySize
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUBlasAabbGeometrySize) -> Unit): ArrayHolder<WGPUBlasAabbGeometrySize>
    }
}

/**
 * All geometry sizes of a BLAS: one kind at a time.
 */
expect interface WGPUBlasGeometrySizeDescriptors {
    var nextInChain: WGPUChainedStruct?
    /**
     * 0 = triangles, 1 = AABBs.
     */
    var type: UInt
    var triangleGeometries: WGPUBlasTriangleGeometrySize?
    var triangleGeometryCount: ULong
    var aabbGeometries: WGPUBlasAabbGeometrySize?
    var aabbGeometryCount: ULong
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUBlasGeometrySizeDescriptors
        fun allocate(allocator: MemoryAllocator): WGPUBlasGeometrySizeDescriptors
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUBlasGeometrySizeDescriptors) -> Unit): ArrayHolder<WGPUBlasGeometrySizeDescriptors>
    }
}

/**
 * One triangle geometry to build into a BLAS.
 */
expect interface WGPUBlasTriangleBuildGeometry {
    var size: WGPUBlasTriangleGeometrySize
    var vertexBuffer: WGPUBuffer?
    /**
     * NULL = no index buffer.
     */
    var indexBuffer: WGPUBuffer?
    /**
     * NULL = identity transform.
     */
    var transformBuffer: WGPUBuffer?
    var firstVertex: UInt
    var vertexStride: ULong
    /**
     * 0xFFFFFFFF = none.
     */
    var firstIndex: UInt
    /**
     * UINT64_MAX = none.
     */
    var transformBufferOffset: ULong
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUBlasTriangleBuildGeometry
        fun allocate(allocator: MemoryAllocator): WGPUBlasTriangleBuildGeometry
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUBlasTriangleBuildGeometry) -> Unit): ArrayHolder<WGPUBlasTriangleBuildGeometry>
    }
}

/**
 * One AABB geometry to build into a BLAS.
 */
expect interface WGPUBlasAabbBuildGeometry {
    var size: WGPUBlasAabbGeometrySize
    var stride: ULong
    var aabbBuffer: WGPUBuffer?
    var primitiveOffset: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUBlasAabbBuildGeometry
        fun allocate(allocator: MemoryAllocator): WGPUBlasAabbBuildGeometry
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUBlasAabbBuildGeometry) -> Unit): ArrayHolder<WGPUBlasAabbBuildGeometry>
    }
}

/**
 * One BLAS build entry: geometries of one kind.
 */
expect interface WGPUBlasBuildEntry {
    var blas: WGPUBlas?
    /**
     * 0 = triangles, 1 = AABBs.
     */
    var type: UInt
    var triangleGeometries: WGPUBlasTriangleBuildGeometry?
    var triangleGeometryCount: ULong
    var aabbGeometries: WGPUBlasAabbBuildGeometry?
    var aabbGeometryCount: ULong
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUBlasBuildEntry
        fun allocate(allocator: MemoryAllocator): WGPUBlasBuildEntry
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUBlasBuildEntry) -> Unit): ArrayHolder<WGPUBlasBuildEntry>
    }
}

/**
 * One TLAS instance. A NULL blas means "leave untouched".
 * intersectionIndex selects the intersection shader group for procedural
 * geometries (0 for triangles); flags are the wgpu-types instance flags.
 */
expect interface WGPUTlasInstance {
    var blas: WGPUBlas?
    var transform: NativeAddress
    var customData: UInt
    var mask: UByte
    var intersectionIndex: UInt
    var flags: WGPUNativeAsInstanceFlags
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUTlasInstance
        fun allocate(allocator: MemoryAllocator): WGPUTlasInstance
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUTlasInstance) -> Unit): ArrayHolder<WGPUTlasInstance>
    }
}

/**
 * One TLAS build package.
 */
expect interface WGPUTlasPackage {
    var tlas: WGPUTlas?
    var instances: WGPUTlasInstance?
    var instanceCount: ULong
    var lowestUnmodified: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUTlasPackage
        fun allocate(allocator: MemoryAllocator): WGPUTlasPackage
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUTlasPackage) -> Unit): ArrayHolder<WGPUTlasPackage>
    }
}

expect fun wgpuDeviceCreateBlas(device: WGPUDevice?, descriptor: WGPUBlasDescriptor?, sizes: WGPUBlasGeometrySizeDescriptors?): WGPUBlas?

expect fun wgpuDeviceCreateTlas(device: WGPUDevice?, descriptor: WGPUTlasDescriptor?): WGPUTlas?

expect fun wgpuBlasAddRef(blas: WGPUBlas?): Unit

expect fun wgpuBlasRelease(blas: WGPUBlas?): Unit

expect fun wgpuTlasAddRef(tlas: WGPUTlas?): Unit

expect fun wgpuTlasRelease(tlas: WGPUTlas?): Unit

expect fun wgpuCommandEncoderBuildAccelerationStructures(commandEncoder: WGPUCommandEncoder?, blasEntries: WGPUBlasBuildEntry?, blasEntryCount: ULong, tlasPackages: WGPUTlasPackage?, tlasPackageCount: ULong): Unit

/**
 * Records nothing, and is kept for the C ABI only. wgpu tracks the builds
 * of @ref wgpuCommandEncoderBuildAccelerationStructures itself. The mark
 * only serves builds encoded through the raw HAL encoder, which this packer
 * does not expose; forwarded, it would make wgpu panic on an encoder that
 * received any regular command. A warning says so once.
 */
expect fun wgpuCommandEncoderMarkAccelerationStructuresBuilt(commandEncoder: WGPUCommandEncoder?, blas: NativeAddress?, blasCount: ULong, tlas: NativeAddress?, tlasCount: ULong): Unit

/**
 * Asks the driver for the compacted size of a built BLAS that allows
 * compaction (@ref WGPUNativeAsFlags_AllowCompaction). The callback fires
 * once the size is known, with ok = 1; the BLAS is then ready for
 * compaction (@ref wgpuBlasReadyForCompaction). The return value is the
 * submission the query waits for: 0 also when the build is already complete
 * ("no wait is necessary"), so the callback — not the return value — tells
 * acceptance from a refusal. A refused query (BLAS not built, compaction
 * not allowed, already asked...) returns 0, calls the callback with ok = 0
 * and reports its cause to the device error handler exactly once.
 */
expect fun wgpuBlasPrepareCompactAsync(blas: WGPUBlas?, callback: NativeAddress?, userdata1: NativeAddress?, userdata2: NativeAddress?): ULong

/**
 * Whether the compacted size is known. 0 when it is not, or when the BLAS is no longer valid (the cause goes to the device error handler).
 */
expect fun wgpuBlasReadyForCompaction(blas: WGPUBlas?): UInt

/**
 * wgpu-types' DownlevelFlags, bit for bit (28 bits): what the adapter
 * lacks compared to full WebGPU.
 */
@kotlin.jvm.JvmInline
value class WGPUNativeDownlevelFlags(val rawValue: Long) {
    companion object {
        val WGPUNativeDownlevelFlags_Computeshaders = WGPUNativeDownlevelFlags(1L)
        val WGPUNativeDownlevelFlags_Fragmentwritablestorage = WGPUNativeDownlevelFlags(2L)
        val WGPUNativeDownlevelFlags_Indirectexecution = WGPUNativeDownlevelFlags(4L)
        val WGPUNativeDownlevelFlags_Basevertex = WGPUNativeDownlevelFlags(8L)
        val WGPUNativeDownlevelFlags_Readonlydepthstencil = WGPUNativeDownlevelFlags(16L)
        val WGPUNativeDownlevelFlags_Nonpoweroftwomipmappedtextures = WGPUNativeDownlevelFlags(32L)
        val WGPUNativeDownlevelFlags_Cubearraytextures = WGPUNativeDownlevelFlags(64L)
        val WGPUNativeDownlevelFlags_Comparisonsamplers = WGPUNativeDownlevelFlags(128L)
        val WGPUNativeDownlevelFlags_Independentblend = WGPUNativeDownlevelFlags(256L)
        val WGPUNativeDownlevelFlags_Vertexstorage = WGPUNativeDownlevelFlags(512L)
        val WGPUNativeDownlevelFlags_Anisotropicfiltering = WGPUNativeDownlevelFlags(1024L)
        val WGPUNativeDownlevelFlags_Fragmentstorage = WGPUNativeDownlevelFlags(2048L)
        val WGPUNativeDownlevelFlags_Multisampledshading = WGPUNativeDownlevelFlags(4096L)
        val WGPUNativeDownlevelFlags_Depthtextureandbuffercopies = WGPUNativeDownlevelFlags(8192L)
        val WGPUNativeDownlevelFlags_Webgputextureformatsupport = WGPUNativeDownlevelFlags(16384L)
        val WGPUNativeDownlevelFlags_Bufferbindingsnot16Bytealigned = WGPUNativeDownlevelFlags(32768L)
        val WGPUNativeDownlevelFlags_Unrestrictedindexbuffer = WGPUNativeDownlevelFlags(65536L)
        val WGPUNativeDownlevelFlags_Fulldrawindexuint32 = WGPUNativeDownlevelFlags(131072L)
        val WGPUNativeDownlevelFlags_Depthbiasclamp = WGPUNativeDownlevelFlags(262144L)
        val WGPUNativeDownlevelFlags_Viewformats = WGPUNativeDownlevelFlags(524288L)
        val WGPUNativeDownlevelFlags_Unrestrictedexternaltexturecopies = WGPUNativeDownlevelFlags(1048576L)
        val WGPUNativeDownlevelFlags_Surfaceviewformats = WGPUNativeDownlevelFlags(2097152L)
        val WGPUNativeDownlevelFlags_Nonblockingqueryresolve = WGPUNativeDownlevelFlags(4194304L)
        val WGPUNativeDownlevelFlags_Shaderf16Inf32 = WGPUNativeDownlevelFlags(8388608L)
        val WGPUNativeDownlevelFlags_Msl21 = WGPUNativeDownlevelFlags(16777216L)
        val WGPUNativeDownlevelFlags_Texturecompression = WGPUNativeDownlevelFlags(33554432L)
        val WGPUNativeDownlevelFlags_LinearInterpolation = WGPUNativeDownlevelFlags(67108864L)
        val WGPUNativeDownlevelFlags_ArbitraryBindingViewDimensions = WGPUNativeDownlevelFlags(134217728L)
        val WGPUNativeDownlevelFlags_Force32 = WGPUNativeDownlevelFlags(2147483647L)
    }
    
    operator fun plus(o: WGPUNativeDownlevelFlags) = WGPUNativeDownlevelFlags(rawValue or o.rawValue)
    operator fun contains(o: WGPUNativeDownlevelFlags) = (rawValue and o.rawValue) != 0L
}

/**
 * Shader model families, in D3D terms.
 */
typealias WGPUNativeShaderModel = UInt
const val WGPUNativeShaderModel_WebGPU : WGPUNativeShaderModel = 0u
const val WGPUNativeShaderModel_Sm2 : WGPUNativeShaderModel = 1u
const val WGPUNativeShaderModel_Sm4 : WGPUNativeShaderModel = 2u
const val WGPUNativeShaderModel_Sm5 : WGPUNativeShaderModel = 3u
const val WGPUNativeShaderModel_Force32 : WGPUNativeShaderModel = 2147483647u

expect interface WGPUDownlevelCapabilities {
    var nextInChain: WGPUChainedStruct?
    var flags: WGPUNativeDownlevelFlags
    var shaderModel: WGPUNativeShaderModel
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUDownlevelCapabilities
        fun allocate(allocator: MemoryAllocator): WGPUDownlevelCapabilities
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUDownlevelCapabilities) -> Unit): ArrayHolder<WGPUDownlevelCapabilities>
    }
}

expect fun wgpuAdapterGetDownlevelCapabilities(adapter: WGPUAdapter?, capabilities: WGPUDownlevelCapabilities?): Unit

/**
 * Nanoseconds, 0 = invalid/unsupported.
 */
expect fun wgpuAdapterGetPresentationTimestamp(adapter: WGPUAdapter?): ULong

/**
 * Live resource counters (requires nothing; enabled at build time).
 */
expect interface WGPUInternalCounters {
    var Buffers: Long
    var Textures: Long
    var TextureViews: Long
    var BindGroups: Long
    var BindGroupLayouts: Long
    var RenderPipelines: Long
    var ComputePipelines: Long
    var RayTracingPipelines: Long
    var PipelineLayouts: Long
    var Samplers: Long
    var CommandEncoders: Long
    var ShaderModules: Long
    var QuerySets: Long
    var Fences: Long
    var BufferMemory: Long
    var TextureMemory: Long
    var AccelerationStructureMemory: Long
    var MemoryAllocations: Long
    var IndirectCommandBufferMemory: Long
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUInternalCounters
        fun allocate(allocator: MemoryAllocator): WGPUInternalCounters
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUInternalCounters) -> Unit): ArrayHolder<WGPUInternalCounters>
    }
}

expect fun wgpuDeviceGetInternalCounters(device: WGPUDevice?, counters: WGPUInternalCounters?): Unit

/**
 * Allocator totals; per-allocation details are a documented follow-up.
 */
expect interface WGPUAllocatorReport {
    var nextInChain: WGPUChainedStruct?
    var totalAllocatedBytes: ULong
    var totalReservedBytes: ULong
    var allocationCount: ULong
    var blockCount: ULong
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUAllocatorReport
        fun allocate(allocator: MemoryAllocator): WGPUAllocatorReport
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUAllocatorReport) -> Unit): ArrayHolder<WGPUAllocatorReport>
    }
}

/**
 * WGPUStatus_Success with zeroed totals when the backend allocates directly.
 */
expect fun wgpuDeviceGetAllocatorReport(device: WGPUDevice?, report: WGPUAllocatorReport?): WGPUStatus

/**
 * Chained in @ref WGPURequestAdapterOptions: map the reported limits to a
 * pre-defined bucket, mitigating fingerprinting of untrusted content.
 */
expect interface WGPURequestAdapterOptionsExtras {
    var chain: WGPUChainedStruct
    var applyLimitBuckets: UInt
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPURequestAdapterOptionsExtras
        fun allocate(allocator: MemoryAllocator): WGPURequestAdapterOptionsExtras
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPURequestAdapterOptionsExtras) -> Unit): ArrayHolder<WGPURequestAdapterOptionsExtras>
    }
}

/**
 * Plane composition of an external texture.
 */
typealias WGPUNativeExternalTextureFormat = UInt
/**
 * Single Rgba8Unorm/Bgra8Unorm plane.
 */
const val WGPUNativeExternalTextureFormat_Rgba : WGPUNativeExternalTextureFormat = 0u
/**
 * R8Unorm Y plane + Rg8Unorm interleaved CbCr plane.
 */
const val WGPUNativeExternalTextureFormat_Nv12 : WGPUNativeExternalTextureFormat = 1u
/**
 * Separate R8Unorm Y, Cb and Cr planes.
 */
const val WGPUNativeExternalTextureFormat_Yu12 : WGPUNativeExternalTextureFormat = 2u
/**
 * Separate R8Unorm Y, Cb and Cr planes.
 */
const val WGPUNativeExternalTextureFormat_Force32 : WGPUNativeExternalTextureFormat = 2147483647u

/**
 * Parametric gamma transfer function tf: {k*linear | linear < b},
 * {a*pow(linear, 1/g) - (a-1) | linear >= b}. All 1.0 = identity.
 */
expect interface WGPUExternalTextureTransferFunction {
    var a: Float
    var b: Float
    var g: Float
    var k: Float
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUExternalTextureTransferFunction
        fun allocate(allocator: MemoryAllocator): WGPUExternalTextureTransferFunction
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUExternalTextureTransferFunction) -> Unit): ArrayHolder<WGPUExternalTextureTransferFunction>
    }
}

/**
 * Native video path: an external texture bundles 1 (RGBA), 2 (NV12) or
 * 3 (Yu12) plane TEXTURE VIEWS with the YUV/gamut conversion matrices the
 * shader must apply. Bind it through the standard
 * WGPUExternalTextureBindingEntry / BindingLayout chains. Requires the
 * ExternalTextures feature. (The web-only copy_external_image_to_texture
 * has no native equivalent: its sources are web_sys types.)
 */
expect interface WGPUExternalTextureDescriptor {
    var nextInChain: WGPUChainedStruct?
    var label: WGPUStringView
    var width: UInt
    var height: UInt
    var format: WGPUNativeExternalTextureFormat
    /**
     * Column-major 4x4, YCbCr -> RGBA. Ignored for Rgba.
     */
    var yuvConversionMatrix: NativeAddress
    /**
     * Column-major 3x3 linear-RGB source -> destination gamut.
     */
    var gamutConversionMatrix: NativeAddress
    var srcTransferFunction: WGPUExternalTextureTransferFunction
    var dstTransferFunction: WGPUExternalTextureTransferFunction
    /**
     * Column-major 3x2 affine transform for ImageSample coordinates.
     */
    var sampleTransform: NativeAddress
    /**
     * Column-major 3x2 affine transform for ImageLoad coordinates.
     */
    var loadTransform: NativeAddress
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUExternalTextureDescriptor
        fun allocate(allocator: MemoryAllocator): WGPUExternalTextureDescriptor
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUExternalTextureDescriptor) -> Unit): ArrayHolder<WGPUExternalTextureDescriptor>
    }
}

expect fun wgpuDeviceCreateExternalTexture(device: WGPUDevice?, descriptor: WGPUExternalTextureDescriptor?, planes: NativeAddress?, planeCount: ULong): WGPUExternalTexture?

expect fun wgpuExternalTextureDestroy(externalTexture: WGPUExternalTexture?): Unit

/**
 * wgpu-types' MemoryHints: how the allocator trades performance vs memory.
 */
typealias WGPUNativeMemoryHintsMode = UInt
const val WGPUNativeMemoryHintsMode_Performance : WGPUNativeMemoryHintsMode = 0u
const val WGPUNativeMemoryHintsMode_MemoryUsage : WGPUNativeMemoryHintsMode = 1u
const val WGPUNativeMemoryHintsMode_Manual : WGPUNativeMemoryHintsMode = 2u
const val WGPUNativeMemoryHintsMode_Force32 : WGPUNativeMemoryHintsMode = 2147483647u

/**
 * Chained in @ref WGPUDeviceDescriptor: the allocator strategy. Manual
 * caps the sub-allocated device memory block growth to
 * [blockSizeMin, blockSizeMax] bytes.
 */
expect interface WGPUMemoryHintsExtras {
    var chain: WGPUChainedStruct
    var mode: WGPUNativeMemoryHintsMode
    var blockSizeMin: ULong
    var blockSizeMax: ULong
    val handler: NativeAddress
    companion object {
        operator fun invoke(address: NativeAddress): WGPUMemoryHintsExtras
        fun allocate(allocator: MemoryAllocator): WGPUMemoryHintsExtras
        fun allocateArray(allocator: MemoryAllocator, size: UInt, provider: (UInt, WGPUMemoryHintsExtras) -> Unit): ArrayHolder<WGPUMemoryHintsExtras>
    }
}

expect fun wgpuDebugTriggerPanic(): UInt

fun interface WGPUProc : Callback {
    fun invoke()
    companion object
}

@CallbackRuntimeApi
internal val WGPUProcType: CallbackType<WGPUProc> = CallbackType(
    canonicalId = "typedef:WGPUProc",
    hasRoutingUserdata = false,
)

expect fun WGPUProc.Companion.register(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPUProc,
): CallbackRegistration<WGPUProc>

@CallbackRuntimeApi
internal expect fun WGPUProc.Companion.prepare(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPUProc,
): PreparedCallbackRegistration<WGPUProc>

@UnsafeCallbackRearmApi
expect fun WGPUProc.Companion.rearmAfterNativeQuiescence(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPUProc,
): CallbackRegistration<WGPUProc>

fun interface WGPUBufferMapCallback : Callback {
    fun invoke(
        status: WGPUMapAsyncStatus,
        message: WGPUStringView,
        userdata1: NativeAddress?,
    )

    companion object
}

@CallbackRuntimeApi
internal val WGPUBufferMapCallbackType: CallbackType<WGPUBufferMapCallback> = CallbackType(
    canonicalId = "typedef:WGPUBufferMapCallback",
    hasRoutingUserdata = true,
)

expect fun WGPUBufferMapCallback.Companion.register(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPUBufferMapCallback,
): CallbackRegistration<WGPUBufferMapCallback>

@CallbackRuntimeApi
internal expect fun WGPUBufferMapCallback.Companion.prepare(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPUBufferMapCallback,
): PreparedCallbackRegistration<WGPUBufferMapCallback>

fun interface WGPUCompilationInfoCallback : Callback {
    fun invoke(
        status: WGPUCompilationInfoRequestStatus,
        compilationInfo: NativeAddress?,
        userdata1: NativeAddress?,
    )

    companion object
}

@CallbackRuntimeApi
internal val WGPUCompilationInfoCallbackType: CallbackType<WGPUCompilationInfoCallback> = CallbackType(
    canonicalId = "typedef:WGPUCompilationInfoCallback",
    hasRoutingUserdata = true,
)

expect fun WGPUCompilationInfoCallback.Companion.register(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPUCompilationInfoCallback,
): CallbackRegistration<WGPUCompilationInfoCallback>

@CallbackRuntimeApi
internal expect fun WGPUCompilationInfoCallback.Companion.prepare(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPUCompilationInfoCallback,
): PreparedCallbackRegistration<WGPUCompilationInfoCallback>

fun interface WGPUCreateComputePipelineAsyncCallback : Callback {
    fun invoke(
        status: WGPUCreatePipelineAsyncStatus,
        pipeline: WGPUComputePipeline?,
        message: WGPUStringView,
        userdata1: NativeAddress?,
    )

    companion object
}

@CallbackRuntimeApi
internal val WGPUCreateComputePipelineAsyncCallbackType: CallbackType<WGPUCreateComputePipelineAsyncCallback> = CallbackType(
    canonicalId = "typedef:WGPUCreateComputePipelineAsyncCallback",
    hasRoutingUserdata = true,
)

expect fun WGPUCreateComputePipelineAsyncCallback.Companion.register(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPUCreateComputePipelineAsyncCallback,
): CallbackRegistration<WGPUCreateComputePipelineAsyncCallback>

@CallbackRuntimeApi
internal expect fun WGPUCreateComputePipelineAsyncCallback.Companion.prepare(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPUCreateComputePipelineAsyncCallback,
): PreparedCallbackRegistration<WGPUCreateComputePipelineAsyncCallback>

fun interface WGPUCreateRenderPipelineAsyncCallback : Callback {
    fun invoke(
        status: WGPUCreatePipelineAsyncStatus,
        pipeline: WGPURenderPipeline?,
        message: WGPUStringView,
        userdata1: NativeAddress?,
    )

    companion object
}

@CallbackRuntimeApi
internal val WGPUCreateRenderPipelineAsyncCallbackType: CallbackType<WGPUCreateRenderPipelineAsyncCallback> = CallbackType(
    canonicalId = "typedef:WGPUCreateRenderPipelineAsyncCallback",
    hasRoutingUserdata = true,
)

expect fun WGPUCreateRenderPipelineAsyncCallback.Companion.register(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPUCreateRenderPipelineAsyncCallback,
): CallbackRegistration<WGPUCreateRenderPipelineAsyncCallback>

@CallbackRuntimeApi
internal expect fun WGPUCreateRenderPipelineAsyncCallback.Companion.prepare(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPUCreateRenderPipelineAsyncCallback,
): PreparedCallbackRegistration<WGPUCreateRenderPipelineAsyncCallback>

fun interface WGPUDeviceLostCallback : Callback {
    fun invoke(
        device: NativeAddress?,
        reason: WGPUDeviceLostReason,
        message: WGPUStringView,
        userdata1: NativeAddress?,
    )

    companion object
}

@CallbackRuntimeApi
internal val WGPUDeviceLostCallbackType: CallbackType<WGPUDeviceLostCallback> = CallbackType(
    canonicalId = "typedef:WGPUDeviceLostCallback",
    hasRoutingUserdata = true,
)

expect fun WGPUDeviceLostCallback.Companion.register(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPUDeviceLostCallback,
): CallbackRegistration<WGPUDeviceLostCallback>

@CallbackRuntimeApi
internal expect fun WGPUDeviceLostCallback.Companion.prepare(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPUDeviceLostCallback,
): PreparedCallbackRegistration<WGPUDeviceLostCallback>

fun interface WGPUPopErrorScopeCallback : Callback {
    fun invoke(
        status: WGPUPopErrorScopeStatus,
        type: WGPUErrorType,
        message: WGPUStringView,
        userdata1: NativeAddress?,
    )

    companion object
}

@CallbackRuntimeApi
internal val WGPUPopErrorScopeCallbackType: CallbackType<WGPUPopErrorScopeCallback> = CallbackType(
    canonicalId = "typedef:WGPUPopErrorScopeCallback",
    hasRoutingUserdata = true,
)

expect fun WGPUPopErrorScopeCallback.Companion.register(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPUPopErrorScopeCallback,
): CallbackRegistration<WGPUPopErrorScopeCallback>

@CallbackRuntimeApi
internal expect fun WGPUPopErrorScopeCallback.Companion.prepare(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPUPopErrorScopeCallback,
): PreparedCallbackRegistration<WGPUPopErrorScopeCallback>

fun interface WGPUQueueWorkDoneCallback : Callback {
    fun invoke(
        status: WGPUQueueWorkDoneStatus,
        message: WGPUStringView,
        userdata1: NativeAddress?,
    )

    companion object
}

@CallbackRuntimeApi
internal val WGPUQueueWorkDoneCallbackType: CallbackType<WGPUQueueWorkDoneCallback> = CallbackType(
    canonicalId = "typedef:WGPUQueueWorkDoneCallback",
    hasRoutingUserdata = true,
)

expect fun WGPUQueueWorkDoneCallback.Companion.register(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPUQueueWorkDoneCallback,
): CallbackRegistration<WGPUQueueWorkDoneCallback>

@CallbackRuntimeApi
internal expect fun WGPUQueueWorkDoneCallback.Companion.prepare(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPUQueueWorkDoneCallback,
): PreparedCallbackRegistration<WGPUQueueWorkDoneCallback>

fun interface WGPURequestAdapterCallback : Callback {
    fun invoke(
        status: WGPURequestAdapterStatus,
        adapter: WGPUAdapter?,
        message: WGPUStringView,
        userdata1: NativeAddress?,
    )

    companion object
}

@CallbackRuntimeApi
internal val WGPURequestAdapterCallbackType: CallbackType<WGPURequestAdapterCallback> = CallbackType(
    canonicalId = "typedef:WGPURequestAdapterCallback",
    hasRoutingUserdata = true,
)

expect fun WGPURequestAdapterCallback.Companion.register(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPURequestAdapterCallback,
): CallbackRegistration<WGPURequestAdapterCallback>

@CallbackRuntimeApi
internal expect fun WGPURequestAdapterCallback.Companion.prepare(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPURequestAdapterCallback,
): PreparedCallbackRegistration<WGPURequestAdapterCallback>

fun interface WGPURequestDeviceCallback : Callback {
    fun invoke(
        status: WGPURequestDeviceStatus,
        device: WGPUDevice?,
        message: WGPUStringView,
        userdata1: NativeAddress?,
    )

    companion object
}

@CallbackRuntimeApi
internal val WGPURequestDeviceCallbackType: CallbackType<WGPURequestDeviceCallback> = CallbackType(
    canonicalId = "typedef:WGPURequestDeviceCallback",
    hasRoutingUserdata = true,
)

expect fun WGPURequestDeviceCallback.Companion.register(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPURequestDeviceCallback,
): CallbackRegistration<WGPURequestDeviceCallback>

@CallbackRuntimeApi
internal expect fun WGPURequestDeviceCallback.Companion.prepare(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPURequestDeviceCallback,
): PreparedCallbackRegistration<WGPURequestDeviceCallback>

fun interface WGPUUncapturedErrorCallback : Callback {
    fun invoke(
        device: NativeAddress?,
        type: WGPUErrorType,
        message: WGPUStringView,
        userdata1: NativeAddress?,
    )

    companion object
}

@CallbackRuntimeApi
internal val WGPUUncapturedErrorCallbackType: CallbackType<WGPUUncapturedErrorCallback> = CallbackType(
    canonicalId = "typedef:WGPUUncapturedErrorCallback",
    hasRoutingUserdata = true,
)

expect fun WGPUUncapturedErrorCallback.Companion.register(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPUUncapturedErrorCallback,
): CallbackRegistration<WGPUUncapturedErrorCallback>

@CallbackRuntimeApi
internal expect fun WGPUUncapturedErrorCallback.Companion.prepare(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPUUncapturedErrorCallback,
): PreparedCallbackRegistration<WGPUUncapturedErrorCallback>

fun interface WGPULogCallback : Callback {
    fun invoke(level: WGPULogLevel, message: WGPUStringView)
    companion object
}

@CallbackRuntimeApi
internal val WGPULogCallbackType: CallbackType<WGPULogCallback> = CallbackType(
    canonicalId = "typedef:WGPULogCallback",
    hasRoutingUserdata = true,
)

expect fun WGPULogCallback.Companion.register(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPULogCallback,
): CallbackRegistration<WGPULogCallback>

@CallbackRuntimeApi
internal expect fun WGPULogCallback.Companion.prepare(
    policy: CallbackPolicy,
    onError: CallbackExceptionHandler = CallbackExceptionHandler.Default,
    callback: WGPULogCallback,
): PreparedCallbackRegistration<WGPULogCallback>

/**
 * CONSUMED_DURING_CALL: the owning native call copies the callback-info value or containing descriptor, so the allocator scope may close after the call while the registration remains live.
 *
 * This factory does not own [registration].
 */
fun WGPUBufferMapCallbackInfo.Companion.allocate(
    allocator: MemoryAllocator,
    mode: WGPUCallbackMode,
    registration: CallbackRegistration<WGPUBufferMapCallback>,
    userdata1: NativeAddress? = null,
): WGPUBufferMapCallbackInfo {
    require(
        mode == WGPUCallbackMode_WaitAnyOnly ||
            mode == WGPUCallbackMode_AllowProcessEvents ||
            mode == WGPUCallbackMode_AllowSpontaneous,
    )
    val info = allocate(allocator)
    info.mode = mode
    info.callback = registration.callback
    info.userdata2 = registration.userdata
    info.userdata1 = userdata1
    return info
}

/**
 * CONSUMED_DURING_CALL: the owning native call copies the callback-info value or containing descriptor, so the allocator scope may close after the call while the registration remains live.
 *
 * This factory does not own [registration].
 */
fun WGPURequestAdapterCallbackInfo.Companion.allocate(
    allocator: MemoryAllocator,
    mode: WGPUCallbackMode,
    registration: CallbackRegistration<WGPURequestAdapterCallback>,
    userdata1: NativeAddress? = null,
): WGPURequestAdapterCallbackInfo {
    require(
        mode == WGPUCallbackMode_WaitAnyOnly ||
            mode == WGPUCallbackMode_AllowProcessEvents ||
            mode == WGPUCallbackMode_AllowSpontaneous,
    )
    val info = allocate(allocator)
    info.mode = mode
    info.callback = registration.callback
    info.userdata2 = registration.userdata
    info.userdata1 = userdata1
    return info
}

/**
 * CONSUMED_DURING_CALL: the owning native call copies the callback-info value or containing descriptor, so the allocator scope may close after the call while the registration remains live.
 *
 * This factory does not own [registration].
 */
fun WGPURequestDeviceCallbackInfo.Companion.allocate(
    allocator: MemoryAllocator,
    mode: WGPUCallbackMode,
    registration: CallbackRegistration<WGPURequestDeviceCallback>,
    userdata1: NativeAddress? = null,
): WGPURequestDeviceCallbackInfo {
    require(
        mode == WGPUCallbackMode_WaitAnyOnly ||
            mode == WGPUCallbackMode_AllowProcessEvents ||
            mode == WGPUCallbackMode_AllowSpontaneous,
    )
    val info = allocate(allocator)
    info.mode = mode
    info.callback = registration.callback
    info.userdata2 = registration.userdata
    info.userdata1 = userdata1
    return info
}

/**
 * CONSUMED_DURING_CALL: the owning native call copies the callback-info value or containing descriptor, so the allocator scope may close after the call while the registration remains live.
 *
 * This factory does not own [registration].
 */
fun WGPUCompilationInfoCallbackInfo.Companion.allocate(
    allocator: MemoryAllocator,
    mode: WGPUCallbackMode,
    registration: CallbackRegistration<WGPUCompilationInfoCallback>,
    userdata1: NativeAddress? = null,
): WGPUCompilationInfoCallbackInfo {
    require(
        mode == WGPUCallbackMode_WaitAnyOnly ||
            mode == WGPUCallbackMode_AllowProcessEvents ||
            mode == WGPUCallbackMode_AllowSpontaneous,
    )
    val info = allocate(allocator)
    info.mode = mode
    info.callback = registration.callback
    info.userdata2 = registration.userdata
    info.userdata1 = userdata1
    return info
}

/**
 * CONSUMED_DURING_CALL: the owning native call copies the callback-info value or containing descriptor, so the allocator scope may close after the call while the registration remains live.
 *
 * This factory does not own [registration].
 */
fun WGPUCreateComputePipelineAsyncCallbackInfo.Companion.allocate(
    allocator: MemoryAllocator,
    mode: WGPUCallbackMode,
    registration: CallbackRegistration<WGPUCreateComputePipelineAsyncCallback>,
    userdata1: NativeAddress? = null,
): WGPUCreateComputePipelineAsyncCallbackInfo {
    require(
        mode == WGPUCallbackMode_WaitAnyOnly ||
            mode == WGPUCallbackMode_AllowProcessEvents ||
            mode == WGPUCallbackMode_AllowSpontaneous,
    )
    val info = allocate(allocator)
    info.mode = mode
    info.callback = registration.callback
    info.userdata2 = registration.userdata
    info.userdata1 = userdata1
    return info
}

/**
 * CONSUMED_DURING_CALL: the owning native call copies the callback-info value or containing descriptor, so the allocator scope may close after the call while the registration remains live.
 *
 * This factory does not own [registration].
 */
fun WGPUCreateRenderPipelineAsyncCallbackInfo.Companion.allocate(
    allocator: MemoryAllocator,
    mode: WGPUCallbackMode,
    registration: CallbackRegistration<WGPUCreateRenderPipelineAsyncCallback>,
    userdata1: NativeAddress? = null,
): WGPUCreateRenderPipelineAsyncCallbackInfo {
    require(
        mode == WGPUCallbackMode_WaitAnyOnly ||
            mode == WGPUCallbackMode_AllowProcessEvents ||
            mode == WGPUCallbackMode_AllowSpontaneous,
    )
    val info = allocate(allocator)
    info.mode = mode
    info.callback = registration.callback
    info.userdata2 = registration.userdata
    info.userdata1 = userdata1
    return info
}

/**
 * CONSUMED_DURING_CALL: the owning native call copies the callback-info value or containing descriptor, so the allocator scope may close after the call while the registration remains live.
 *
 * This factory does not own [registration].
 */
fun WGPUQueueWorkDoneCallbackInfo.Companion.allocate(
    allocator: MemoryAllocator,
    mode: WGPUCallbackMode,
    registration: CallbackRegistration<WGPUQueueWorkDoneCallback>,
    userdata1: NativeAddress? = null,
): WGPUQueueWorkDoneCallbackInfo {
    require(
        mode == WGPUCallbackMode_WaitAnyOnly ||
            mode == WGPUCallbackMode_AllowProcessEvents ||
            mode == WGPUCallbackMode_AllowSpontaneous,
    )
    val info = allocate(allocator)
    info.mode = mode
    info.callback = registration.callback
    info.userdata2 = registration.userdata
    info.userdata1 = userdata1
    return info
}

/**
 * CONSUMED_DURING_CALL: the owning native call copies the callback-info value or containing descriptor, so the allocator scope may close after the call while the registration remains live.
 *
 * This factory does not own [registration].
 */
fun WGPUPopErrorScopeCallbackInfo.Companion.allocate(
    allocator: MemoryAllocator,
    mode: WGPUCallbackMode,
    registration: CallbackRegistration<WGPUPopErrorScopeCallback>,
    userdata1: NativeAddress? = null,
): WGPUPopErrorScopeCallbackInfo {
    require(
        mode == WGPUCallbackMode_WaitAnyOnly ||
            mode == WGPUCallbackMode_AllowProcessEvents ||
            mode == WGPUCallbackMode_AllowSpontaneous,
    )
    val info = allocate(allocator)
    info.mode = mode
    info.callback = registration.callback
    info.userdata2 = registration.userdata
    info.userdata1 = userdata1
    return info
}

/**
 * CONSUMED_DURING_CALL: the owning native call copies the callback-info value or containing descriptor, so the allocator scope may close after the call while the registration remains live.
 *
 * This factory does not own [registration].
 */
fun WGPUDeviceLostCallbackInfo.Companion.allocate(
    allocator: MemoryAllocator,
    mode: WGPUCallbackMode,
    registration: CallbackRegistration<WGPUDeviceLostCallback>,
    userdata1: NativeAddress? = null,
): WGPUDeviceLostCallbackInfo {
    require(
        mode == WGPUCallbackMode_WaitAnyOnly ||
            mode == WGPUCallbackMode_AllowProcessEvents ||
            mode == WGPUCallbackMode_AllowSpontaneous,
    )
    val info = allocate(allocator)
    info.mode = mode
    info.callback = registration.callback
    info.userdata2 = registration.userdata
    info.userdata1 = userdata1
    return info
}

/**
 * CONSUMED_DURING_CALL: the owning native call copies the callback-info value or containing descriptor, so the allocator scope may close after the call while the registration remains live.
 *
 * This factory does not own [registration].
 */
fun WGPUUncapturedErrorCallbackInfo.Companion.allocate(
    allocator: MemoryAllocator,
    registration: CallbackRegistration<WGPUUncapturedErrorCallback>,
    userdata1: NativeAddress? = null,
): WGPUUncapturedErrorCallbackInfo {
    val info = allocate(allocator)
    info.callback = registration.callback
    info.userdata2 = registration.userdata
    info.userdata1 = userdata1
    return info
}


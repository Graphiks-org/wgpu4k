package org.graphiks.dawn4k.native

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

typealias WGPUTextureUsage = ULong
const val WGPUTextureUsage_None : WGPUTextureUsage = 0uL
const val WGPUTextureUsage_CopySrc : WGPUTextureUsage = 1uL
const val WGPUTextureUsage_CopyDst : WGPUTextureUsage = 2uL
const val WGPUTextureUsage_TextureBinding : WGPUTextureUsage = 4uL
const val WGPUTextureUsage_StorageBinding : WGPUTextureUsage = 8uL
const val WGPUTextureUsage_RenderAttachment : WGPUTextureUsage = 16uL
const val WGPUTextureUsage_TransientAttachment : WGPUTextureUsage = 32uL
const val WGPUTextureUsage_StorageAttachment : WGPUTextureUsage = 64uL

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


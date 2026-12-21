package org.graphiks.wgpu.mapper

import org.graphiks.wgpu.native.WGPUCompatibilityModeLimits
import org.graphiks.wgpu.native.WGPUDeviceDescriptor
import org.graphiks.wgpu.native.WGPUSType_CompatibilityModeLimits
import org.graphiks.kffi.memoryScope
import org.graphiks.webgpu.descriptors.DeviceDescriptor
import org.graphiks.webgpu.descriptors.RequiredLimits
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class RequiredLimitsTest {
    @Test
    fun absentRequirementsUseWidthSpecificSentinelsRatherThanZero() = memoryScope { allocator ->
        val native = allocator.allocateRequiredLimits(RequiredLimits())
        assertEquals(UInt.MAX_VALUE, native.maxTextureDimension1D)
        assertEquals(UInt.MAX_VALUE, native.minUniformBufferOffsetAlignment)
        assertEquals(UInt.MAX_VALUE, native.maxComputeWorkgroupsPerDimension)
        assertEquals(UInt.MAX_VALUE, native.maxImmediateSize)
        assertEquals(ULong.MAX_VALUE, native.maxUniformBufferBindingSize)
        assertEquals(ULong.MAX_VALUE, native.maxStorageBufferBindingSize)
        assertEquals(ULong.MAX_VALUE, native.maxBufferSize)
        assertNull(native.nextInChain)
    }

    @Test
    fun partialRequirementsPreserveExplicitZeroAndDoNotConstrainOtherFields() = memoryScope { allocator ->
        val native = allocator.allocateRequiredLimits(
            RequiredLimits(maxBindGroups = 0u, maxBufferSize = 0uL),
        )
        assertEquals(0u, native.maxBindGroups)
        assertEquals(0uL, native.maxBufferSize)
        assertNull(native.nextInChain)
        assertEquals(UInt.MAX_VALUE, native.maxVertexBuffers)
        assertEquals(ULong.MAX_VALUE, native.maxStorageBufferBindingSize)
    }

    @Test
    fun aRequestedStoragePerStageLimitLinksTheCompatibilityChain() = memoryScope { allocator ->
        // wgpu-packer 31.0.1.0 maps the chain in both directions: 30 aborted the
        // whole request when it was present, so these requirements were refused.
        val buffers = allocator.allocateRequiredLimits(RequiredLimits(maxStorageBuffersInFragmentStage = 2u))
        val buffersChain = WGPUCompatibilityModeLimits(assertNotNull(buffers.nextInChain).handler)
        assertEquals(WGPUSType_CompatibilityModeLimits, buffersChain.chain.sType)
        assertEquals(2u, buffersChain.maxStorageBuffersInFragmentStage)
        assertEquals(WGPU_LIMIT_U32_UNDEFINED, buffersChain.maxStorageBuffersInVertexStage)
        assertEquals(WGPU_LIMIT_U32_UNDEFINED, buffersChain.maxStorageTexturesInVertexStage)
        assertEquals(WGPU_LIMIT_U32_UNDEFINED, buffersChain.maxStorageTexturesInFragmentStage)
        assertNull(buffersChain.chain.next)

        val textures = allocator.allocateRequiredLimits(RequiredLimits(maxStorageTexturesInVertexStage = 2u))
        val texturesChain = WGPUCompatibilityModeLimits(assertNotNull(textures.nextInChain).handler)
        assertEquals(WGPUSType_CompatibilityModeLimits, texturesChain.chain.sType)
        assertEquals(2u, texturesChain.maxStorageTexturesInVertexStage)
        assertEquals(WGPU_LIMIT_U32_UNDEFINED, texturesChain.maxStorageBuffersInVertexStage)
    }

    @Test
    fun nullLimitsKeepANullNativeRequestPointer() = memoryScope { allocator ->
        val native = WGPUDeviceDescriptor.allocate(allocator)
        native.applyDeviceDescriptor(DeviceDescriptor(), allocator)
        assertNull(native.requiredLimits)
    }
}

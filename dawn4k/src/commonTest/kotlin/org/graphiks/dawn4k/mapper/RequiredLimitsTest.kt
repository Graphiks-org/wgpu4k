package org.graphiks.dawn4k.mapper

import org.graphiks.dawn4k.native.WGPUDeviceDescriptor
import org.graphiks.kffi.memoryScope
import org.graphiks.webgpu.descriptors.DeviceDescriptor
import org.graphiks.webgpu.descriptors.RequiredLimits
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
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
    fun storagePerStageRequirementsAreRefusedInsteadOfChainedOrDropped() = memoryScope { allocator ->
        val buffers = assertFailsWith<IllegalStateException> {
            allocator.allocateRequiredLimits(RequiredLimits(maxStorageBuffersInFragmentStage = 2u))
        }
        val textures = assertFailsWith<IllegalStateException> {
            allocator.allocateRequiredLimits(RequiredLimits(maxStorageTexturesInVertexStage = 2u))
        }
        assertEquals(buffers.message, textures.message)
    }

    @Test
    fun nullLimitsKeepANullNativeRequestPointer() = memoryScope { allocator ->
        val native = WGPUDeviceDescriptor.allocate(allocator)
        native.applyDeviceDescriptor(DeviceDescriptor(), allocator)
        assertNull(native.requiredLimits)
    }
}

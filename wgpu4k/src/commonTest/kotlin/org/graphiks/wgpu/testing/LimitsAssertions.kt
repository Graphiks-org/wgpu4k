package org.graphiks.wgpu.testing

import org.graphiks.webgpu.GPUSupportedLimits
import kotlin.test.assertEquals

/**
 * The published [GPUSupportedLimits] has no data class: compares two snapshots field by field.
 */
internal fun assertSameLimits(expected: GPUSupportedLimits, observed: GPUSupportedLimits) {
    assertEquals(expected.maxTextureDimension1D, observed.maxTextureDimension1D, "maxTextureDimension1D")
    assertEquals(expected.maxTextureDimension2D, observed.maxTextureDimension2D, "maxTextureDimension2D")
    assertEquals(expected.maxTextureDimension3D, observed.maxTextureDimension3D, "maxTextureDimension3D")
    assertEquals(expected.maxTextureArrayLayers, observed.maxTextureArrayLayers, "maxTextureArrayLayers")
    assertEquals(expected.maxBindGroups, observed.maxBindGroups, "maxBindGroups")
    assertEquals(expected.maxBindGroupsPlusVertexBuffers, observed.maxBindGroupsPlusVertexBuffers, "maxBindGroupsPlusVertexBuffers")
    assertEquals(expected.maxImmediateSize, observed.maxImmediateSize, "maxImmediateSize")
    assertEquals(expected.maxBindingsPerBindGroup, observed.maxBindingsPerBindGroup, "maxBindingsPerBindGroup")
    assertEquals(expected.maxDynamicUniformBuffersPerPipelineLayout, observed.maxDynamicUniformBuffersPerPipelineLayout, "maxDynamicUniformBuffersPerPipelineLayout")
    assertEquals(expected.maxDynamicStorageBuffersPerPipelineLayout, observed.maxDynamicStorageBuffersPerPipelineLayout, "maxDynamicStorageBuffersPerPipelineLayout")
    assertEquals(expected.maxSampledTexturesPerShaderStage, observed.maxSampledTexturesPerShaderStage, "maxSampledTexturesPerShaderStage")
    assertEquals(expected.maxSamplersPerShaderStage, observed.maxSamplersPerShaderStage, "maxSamplersPerShaderStage")
    assertEquals(expected.maxStorageBuffersPerShaderStage, observed.maxStorageBuffersPerShaderStage, "maxStorageBuffersPerShaderStage")
    assertEquals(expected.maxStorageBuffersInVertexStage, observed.maxStorageBuffersInVertexStage, "maxStorageBuffersInVertexStage")
    assertEquals(expected.maxStorageBuffersInFragmentStage, observed.maxStorageBuffersInFragmentStage, "maxStorageBuffersInFragmentStage")
    assertEquals(expected.maxStorageTexturesPerShaderStage, observed.maxStorageTexturesPerShaderStage, "maxStorageTexturesPerShaderStage")
    assertEquals(expected.maxStorageTexturesInVertexStage, observed.maxStorageTexturesInVertexStage, "maxStorageTexturesInVertexStage")
    assertEquals(expected.maxStorageTexturesInFragmentStage, observed.maxStorageTexturesInFragmentStage, "maxStorageTexturesInFragmentStage")
    assertEquals(expected.maxUniformBuffersPerShaderStage, observed.maxUniformBuffersPerShaderStage, "maxUniformBuffersPerShaderStage")
    assertEquals(expected.maxUniformBufferBindingSize, observed.maxUniformBufferBindingSize, "maxUniformBufferBindingSize")
    assertEquals(expected.maxStorageBufferBindingSize, observed.maxStorageBufferBindingSize, "maxStorageBufferBindingSize")
    assertEquals(expected.minUniformBufferOffsetAlignment, observed.minUniformBufferOffsetAlignment, "minUniformBufferOffsetAlignment")
    assertEquals(expected.minStorageBufferOffsetAlignment, observed.minStorageBufferOffsetAlignment, "minStorageBufferOffsetAlignment")
    assertEquals(expected.maxVertexBuffers, observed.maxVertexBuffers, "maxVertexBuffers")
    assertEquals(expected.maxBufferSize, observed.maxBufferSize, "maxBufferSize")
    assertEquals(expected.maxVertexAttributes, observed.maxVertexAttributes, "maxVertexAttributes")
    assertEquals(expected.maxVertexBufferArrayStride, observed.maxVertexBufferArrayStride, "maxVertexBufferArrayStride")
    assertEquals(expected.maxInterStageShaderVariables, observed.maxInterStageShaderVariables, "maxInterStageShaderVariables")
    assertEquals(expected.maxColorAttachments, observed.maxColorAttachments, "maxColorAttachments")
    assertEquals(expected.maxColorAttachmentBytesPerSample, observed.maxColorAttachmentBytesPerSample, "maxColorAttachmentBytesPerSample")
    assertEquals(expected.maxComputeWorkgroupStorageSize, observed.maxComputeWorkgroupStorageSize, "maxComputeWorkgroupStorageSize")
    assertEquals(expected.maxComputeInvocationsPerWorkgroup, observed.maxComputeInvocationsPerWorkgroup, "maxComputeInvocationsPerWorkgroup")
    assertEquals(expected.maxComputeWorkgroupSizeX, observed.maxComputeWorkgroupSizeX, "maxComputeWorkgroupSizeX")
    assertEquals(expected.maxComputeWorkgroupSizeY, observed.maxComputeWorkgroupSizeY, "maxComputeWorkgroupSizeY")
    assertEquals(expected.maxComputeWorkgroupSizeZ, observed.maxComputeWorkgroupSizeZ, "maxComputeWorkgroupSizeZ")
    assertEquals(expected.maxComputeWorkgroupsPerDimension, observed.maxComputeWorkgroupsPerDimension, "maxComputeWorkgroupsPerDimension")
}

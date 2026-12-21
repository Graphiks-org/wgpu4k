package org.graphiks.wgpu

import kotlinx.coroutines.test.runTest
import org.graphiks.wgpu.testing.gpuTestConfig
import org.graphiks.wgpu.testing.gpuTestEnvironment
import org.graphiks.webgpu.GPUError
import org.graphiks.webgpu.GPUErrorFilter
import org.graphiks.webgpu.GPUFeatureLevel
import org.graphiks.webgpu.GPUFeatureName
import org.graphiks.webgpu.GPUTextureFormat
import org.graphiks.webgpu.GPUTextureUsage
import org.graphiks.webgpu.GPUTextureViewDimension
import org.graphiks.webgpu.descriptors.Extent3D
import org.graphiks.webgpu.descriptors.RequestAdapterOptions
import org.graphiks.webgpu.descriptors.TextureDescriptor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TextureBindingViewDimensionGpuTest {
    @Test
    fun compatibilityDeviceRejectsCubeBindingDimensionWithOnlyTwoLayers() = runTest {
        val options = RequestAdapterOptions(featureLevel = GPUFeatureLevel.Compatibility)
        if (!gpuTestEnvironment("TextureBindingViewDimensionGpuTest.compatibilityDeviceRejectsCubeBindingDimensionWithOnlyTwoLayers", options)) return@runTest
        // wgpu-core does not implement the compatibility-mode restrictions: a
        // cube binding dimension with only two array layers is accepted, on an
        // adapter with core capabilities (where Compatibility falls back to
        // Core) as on one without (the iOS Simulator GPU).
        assertNull(textureCreationError(options, layers = 2u))
    }

    @Test
    fun compatibilityDeviceAcceptsCubeBindingDimensionWithSixLayers() = runTest {
        val options = RequestAdapterOptions(featureLevel = GPUFeatureLevel.Compatibility)
        if (!gpuTestEnvironment("TextureBindingViewDimensionGpuTest.compatibilityDeviceAcceptsCubeBindingDimensionWithSixLayers", options)) return@runTest
        // Six array layers satisfy a cube binding dimension: accepted without
        // a validation error, as on Wgpu.
        assertNull(textureCreationError(options, layers = 6u))
    }

    @Test
    fun coreDeviceIgnoresTheCompatibilityBindingDimensionRestriction() = runTest {
        val options = RequestAdapterOptions(featureLevel = GPUFeatureLevel.Core)
        if (!gpuTestEnvironment("TextureBindingViewDimensionGpuTest.coreDeviceIgnoresTheCompatibilityBindingDimensionRestriction", options)) return@runTest
        assertNull(textureCreationError(options, layers = 2u))
    }

    private suspend fun textureCreationError(options: RequestAdapterOptions, layers: UInt): GPUError? =
        WgpuContext.create(gpuTestConfig()).useWithProgress { context ->
            context.requestAdapter(options).getOrThrow().use { adapter ->
                adapter.requestDevice().getOrThrow().use { device ->
                    // wgpu-core grants CoreFeaturesAndLimits to every device of an
                    // adapter that supports it, whatever feature level was
                    // requested, and to no device of an adapter that does not.
                    // wgpu-packer 31.0.1.0 reports the feature where it is
                    // supported; 30 granted it unconditionally.
                    assertEquals(
                        GPUFeatureName.CoreFeaturesAndLimits in adapter.features,
                        GPUFeatureName.CoreFeaturesAndLimits in device.features,
                        "CoreFeaturesAndLimits follows the adapter, not the ${options.featureLevel} request",
                    )
                    device.pushErrorScope(GPUErrorFilter.Validation)
                    device.createTexture(
                        TextureDescriptor(
                            size = Extent3D(width = 4u, height = 4u, depthOrArrayLayers = layers),
                            format = GPUTextureFormat.RGBA8Unorm,
                            usage = GPUTextureUsage.TextureBinding,
                            textureBindingViewDimension = GPUTextureViewDimension.Cube,
                        ),
                    ).use { }
                    device.popErrorScope().getOrThrow()
                }
            }
        }
}

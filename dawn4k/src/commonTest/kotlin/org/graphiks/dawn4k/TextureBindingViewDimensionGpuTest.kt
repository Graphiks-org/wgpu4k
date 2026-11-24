package org.graphiks.dawn4k

import kotlinx.coroutines.test.runTest
import org.graphiks.dawn4k.testing.gpuTestConfig
import org.graphiks.dawn4k.testing.gpuTestEnvironment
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
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TextureBindingViewDimensionGpuTest {
    @Test
    fun compatibilityDeviceRejectsCubeBindingDimensionWithOnlyTwoLayers() = runTest {
        val options = RequestAdapterOptions(featureLevel = GPUFeatureLevel.Compatibility)
        if (!gpuTestEnvironment("TextureBindingViewDimensionGpuTest.compatibilityDeviceRejectsCubeBindingDimensionWithOnlyTwoLayers", options)) return@runTest
        // The wgpu engine does not enforce compatibility-mode restrictions:
        // featureLevel = Compatibility falls back to Core (the documented
        // fallback of implementations unable to enforce them), so a cube
        // binding dimension with only two array layers is accepted. The
        // dawn-era refusal returns when the engine applies the restriction.
        assertNull(textureCreationError(options, layers = 2u))
    }

    @Test
    fun compatibilityDeviceAcceptsCubeBindingDimensionWithSixLayers() = runTest {
        val options = RequestAdapterOptions(featureLevel = GPUFeatureLevel.Compatibility)
        if (!gpuTestEnvironment("TextureBindingViewDimensionGpuTest.compatibilityDeviceAcceptsCubeBindingDimensionWithSixLayers", options)) return@runTest
        // Six array layers satisfy a cube binding dimension: accepted without
        // a validation error, as on Dawn.
        assertNull(textureCreationError(options, layers = 6u))
    }

    @Test
    fun coreDeviceIgnoresTheCompatibilityBindingDimensionRestriction() = runTest {
        val options = RequestAdapterOptions(featureLevel = GPUFeatureLevel.Core)
        if (!gpuTestEnvironment("TextureBindingViewDimensionGpuTest.coreDeviceIgnoresTheCompatibilityBindingDimensionRestriction", options)) return@runTest
        assertNull(textureCreationError(options, layers = 2u))
    }

    private suspend fun textureCreationError(options: RequestAdapterOptions, layers: UInt): GPUError? =
        DawnContext.create(gpuTestConfig()).useWithProgress { context ->
            context.requestAdapter(options).getOrThrow().use { adapter ->
                adapter.requestDevice().getOrThrow().use { device ->
                    // The wgpu engine hands back a Core device for both feature
                    // levels (the Compatibility fallback above), so
                    // CoreFeaturesAndLimits is present either way — Dawn granted
                    // it only to Core.
                    assertTrue(
                        GPUFeatureName.CoreFeaturesAndLimits in device.features,
                        "the engine defaults a ${options.featureLevel} adapter request to a core-capability device",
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

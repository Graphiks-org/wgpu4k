package org.graphiks.wgpu.toolkit.surface

import org.graphiks.wgpu.native.WGPUSurfaceGetCurrentTextureStatus_Error
import org.graphiks.wgpu.native.WGPUSurfaceGetCurrentTextureStatus_Lost
import org.graphiks.wgpu.native.WGPUSurfaceGetCurrentTextureStatus_Occluded
import org.graphiks.wgpu.native.WGPUSurfaceGetCurrentTextureStatus_Outdated
import org.graphiks.wgpu.native.WGPUSurfaceGetCurrentTextureStatus_Timeout
import org.graphiks.wgpu.toolkit.surface.internal.SurfaceAcquisition
import org.graphiks.wgpu.toolkit.surface.internal.surfaceAcquisitionFor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The failed-acquisition status mapping. The wgpu-native engine extends the
 * standard `webgpu.h` status enum in its forked `ffi/wgpu.h` with `Occluded`,
 * exposed by the generated bindings as `WGPUSurfaceGetCurrentTextureStatus_Occluded`.
 */
class SurfaceAcquisitionMappingTest {
    @Test
    fun standardStatusesMapToTheirAcquisitions() {
        assertEquals(SurfaceAcquisition.Timeout, surfaceAcquisitionFor(WGPUSurfaceGetCurrentTextureStatus_Timeout))
        assertEquals(SurfaceAcquisition.Outdated, surfaceAcquisitionFor(WGPUSurfaceGetCurrentTextureStatus_Outdated))
        assertEquals(SurfaceAcquisition.Lost, surfaceAcquisitionFor(WGPUSurfaceGetCurrentTextureStatus_Lost))
        assertTrue(surfaceAcquisitionFor(WGPUSurfaceGetCurrentTextureStatus_Error) is SurfaceAcquisition.Error)
    }

    @Test
    fun occludedIsAFrameSkipNotAFailure() {
        // Emitted by the Metal backend when the owning window is minimized or
        // fully occluded (macOS). The surface stays configured and usable:
        // skip the frame like a timeout instead of failing the session.
        assertEquals(SurfaceAcquisition.Timeout, surfaceAcquisitionFor(WGPUSurfaceGetCurrentTextureStatus_Occluded))
    }

    @Test
    fun trulyUnknownStatusesStillFailLoudly() {
        assertTrue(surfaceAcquisitionFor(0xC0FFEEu) is SurfaceAcquisition.Error)
    }
}

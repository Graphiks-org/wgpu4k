package org.graphiks.wgpu.native

import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * The wgpu.h-only surface must resolve against the shipped engine: a zero-arg
 * native-only function proves the generated bootstrap loads `libwgpu_packer` and
 * finds a symbol `webgpu.h` alone does not declare.
 */
class WgpuHeaderSurfaceJvmTest {
    @Test
    fun engineVersionResolvesFromTheWgpuHeaderSurface() {
        // wgpuGetVersion returns the packed engine version (nonzero by construction).
        assertTrue(wgpuGetVersion() != 0u, "wgpuGetVersion() must return the packed engine version")
    }
}

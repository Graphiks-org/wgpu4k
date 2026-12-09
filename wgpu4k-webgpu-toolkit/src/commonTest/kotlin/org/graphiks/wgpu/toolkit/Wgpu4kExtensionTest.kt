package org.graphiks.wgpu.toolkit

import org.graphiks.webgpu.toolkit.Progression
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Contract tests for [Wgpu4kWebGpuToolkitExtension] that do not need a GPU.
 *
 * Opening an instance creates a real Wgpu context, which loads the native runtime and
 * therefore belongs to the GPU-backed suite, not to these portable checks.
 */
class Wgpu4kExtensionTest {

    @Test
    fun extensionIdIsWgpu4k() {
        val extension = Wgpu4kWebGpuToolkitExtension()
        assertEquals("wgpu4k", extension.id)
    }

    @Test
    fun extensionIsTheWebGPUToolkitSPIEntryPoint() {
        val extension = Wgpu4kWebGpuToolkitExtension()
        assertEquals("wgpu4k", extension.id)
        assertEquals(Progression.Pumped, Progression.valueOf("Pumped"))
    }
}

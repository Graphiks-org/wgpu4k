package org.graphiks.wgpu.toolkit

import kotlinx.coroutines.runBlocking
import org.graphiks.wgpu.toolkit.testing.*
import org.graphiks.webgpu.GPUTextureFormat
import kotlin.test.*

class HeadlessGpuTest {
    @Test fun headlessComputeReturnsExpectedValues() = runBlocking {
        val extension = ToolkitGpuEnvironment.extension()
        ToolkitGpuEnvironment.withGpuSession(extension) { session ->
            ToolkitGpuEnvironment.report(extension, session)
            assertComputeDoublesInput(extension, session)
        }
    }
}

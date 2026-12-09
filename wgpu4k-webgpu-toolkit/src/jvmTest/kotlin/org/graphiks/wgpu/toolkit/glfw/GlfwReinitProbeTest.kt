package org.graphiks.wgpu.toolkit.glfw

import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import kotlin.test.Test

/** Throwaway probe: two real GLFW init/terminate cycles in one JVM (macOS Cocoa re-init). */
class GlfwReinitProbeTest {
    @Test fun cycle1() = runBlocking {
        assumeTrue(System.getenv("WGPU_DESKTOP_TESTS") == "1")
        val loop = WgpuMainThreadLoop.createForServing(null)
        val lease = loop.runtime.acquire(WgpuGlfwRuntimeOwnership.Owned)
        lease.retire()
    }

    @Test fun cycle2() = runBlocking {
        assumeTrue(System.getenv("WGPU_DESKTOP_TESTS") == "1")
        val loop = WgpuMainThreadLoop.createForServing(null)
        val lease = loop.runtime.acquire(WgpuGlfwRuntimeOwnership.Owned)
        lease.retire()
    }
}

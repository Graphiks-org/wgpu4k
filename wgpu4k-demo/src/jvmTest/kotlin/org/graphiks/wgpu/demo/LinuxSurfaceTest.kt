package org.graphiks.wgpu.demo

import kotlin.time.Duration.Companion.seconds

import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.graphiks.wgpu.NativeBridge
import org.graphiks.wgpu.WgpuAdapter
import org.graphiks.wgpu.WgpuBackend
import org.graphiks.wgpu.WgpuConfig
import org.graphiks.wgpu.WgpuContext
import org.graphiks.wgpu.WgpuDevice
import java.lang.foreign.Arena
import java.lang.foreign.FunctionDescriptor
import java.lang.foreign.Linker
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout.ADDRESS
import java.lang.foreign.ValueLayout.JAVA_INT
import java.lang.foreign.ValueLayout.JAVA_LONG
import kotlinx.coroutines.*
import org.graphiks.wgpu.toolkit.*
import org.graphiks.wgpu.toolkit.surface.*

class LinuxSurfaceTest {
    @Test fun rejectsNullDisplayOrWindowBeforeCallingNativeCode() {
        val owner = org.graphiks.wgpu.toolkit.surface.WgpuPlatformOwners.awt()
        val states = kotlinx.coroutines.flow.MutableStateFlow(org.graphiks.wgpu.toolkit.surface.WgpuTargetState(1,
            org.graphiks.wgpu.toolkit.surface.PixelExtent(16, 16), true))
        assertFailsWith<IllegalArgumentException> { org.graphiks.wgpu.toolkit.surface.WgpuSurfaceTargets.x11(0L, 1uL, owner, states, CountingTargetRetention()) }
        assertFailsWith<IllegalArgumentException> { org.graphiks.wgpu.toolkit.surface.WgpuSurfaceTargets.x11(1L, 0uL, owner, states, CountingTargetRetention()) }
    }

    @Test fun linuxNegotiatesAndPresentsOnAnXlibSurface() = runBlocking {
        if (!System.getProperty("os.name").contains("Linux") || System.getenv("WGPU_DESKTOP_TESTS") != "1") return@runBlocking
        assertTrue(!System.getenv("DISPLAY").isNullOrEmpty(), "desktop tests require DISPLAY")
        Arena.ofConfined().use { arena ->
            val linker = Linker.nativeLinker()
            val library = SymbolLookup.libraryLookup("libX11.so.6", arena)
            fun function(name: String, descriptor: FunctionDescriptor) =
                linker.downcallHandle(library.find(name).orElseThrow(), descriptor)
            val init = function("XInitThreads", FunctionDescriptor.of(JAVA_INT))
            assertTrue(init.invokeWithArguments() as Int != 0)
            val open = function("XOpenDisplay", FunctionDescriptor.of(ADDRESS, ADDRESS))
            val display = open.invokeWithArguments(MemorySegment.NULL) as MemorySegment
            assertTrue(display != MemorySegment.NULL)
            val close = function("XCloseDisplay", FunctionDescriptor.of(JAVA_INT, ADDRESS))
            val root = function("XDefaultRootWindow", FunctionDescriptor.of(JAVA_LONG, ADDRESS))
                .invokeWithArguments(display) as Long
            val create = function("XCreateSimpleWindow", FunctionDescriptor.of(JAVA_LONG,
                ADDRESS, JAVA_LONG, JAVA_INT, JAVA_INT, JAVA_INT, JAVA_INT, JAVA_INT, JAVA_LONG, JAVA_LONG))
            val window = create.invokeWithArguments(display, root, 0, 0, 128, 96, 0, 0L, 0L) as Long
            val destroy = function("XDestroyWindow", FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_LONG))
            try {
                function("XMapWindow", FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_LONG))
                    .invokeWithArguments(display, window)
                function("XSync", FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT))
                    .invokeWithArguments(display, 0)
                java.util.concurrent.Executors.newSingleThreadExecutor().asCoroutineDispatcher().use { dispatcher ->
                    val states = kotlinx.coroutines.flow.MutableStateFlow(WgpuTargetState(1,
                        org.graphiks.wgpu.toolkit.surface.PixelExtent(128, 96), true))
                    val retention = CountingTargetRetention()
                    val target = WgpuSurfaceTargets.x11(display.address(), window.toULong(),
                        WgpuPlatformOwner.fromDispatcher(dispatcher), states, retention)
                    try {
                        withWgpuSurface(target, WgpuSessionOptions(config = WgpuConfig(WgpuBackend.Vulkan), startupTimeout = 60.seconds)) { gpu, presentation ->
                            assertEquals(states.value.extent, presentation.configuration.value?.extent)
                            assertTrue(presentDemoTestFrame(gpu, presentation))
                        }
                    } finally { withContext(NonCancellable) { retention.awaitRetirement() } }
                }
            } finally {
                destroy.invokeWithArguments(display, window)
                close.invokeWithArguments(display)
            }
        }
    }
}

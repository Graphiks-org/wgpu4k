package org.graphiks.wgpu.toolkit.glfw

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.lwjgl.glfw.GLFW
import org.junit.Assume.assumeTrue
import org.graphiks.wgpu.WgpuCommandEncoder
import org.graphiks.wgpu.WgpuBackend
import org.graphiks.wgpu.WgpuConfig
import org.graphiks.wgpu.toolkit.*
import org.graphiks.wgpu.toolkit.surface.*
import org.graphiks.webgpu.*
import org.graphiks.webgpu.descriptors.*
import kotlin.test.*
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class WgpuWindowTest {
    @Test fun retryAfterPartialAllocationDoesNotDestroyWindowTwice() {
        var attempts = 0
        val backend = RecordingBackend().apply {
            extentFailure = IllegalArgumentException("extent query failed")
            beforeTermination = { if (++attempts == 1) throw IllegalStateException("termination interrupted") }
        }
        assertFailsWith<IllegalArgumentException> {
            WgpuMainThreadLoop.run(backend) { main ->
                openWgpuWindow(WgpuWindowOptions(), WgpuSessionOptions(), WgpuPresentationOptions(), main) { _, _, _ ->
                    error("must not reach GPU bootstrap")
                }
            }
        }
        assertEquals(1, backend.destroys)
        assertEquals(1, backend.terminations)
    }

    @Test fun interruptedPartialRetirementKeepsTheWindowUntilRetry() {
        val gate = CompletableDeferred<Unit>()
        val retry = CompletableDeferred<Unit>()
        var attempts = 0
        val backend = RecordingBackend().apply {
            beforeRetirement = {
                if (++attempts == 1) throw CancellationException("platform retirement interrupted")
                retry.complete(Unit)
                gate.await()
            }
        }
        WgpuMainThreadLoop.run(backend) { main ->
            assertFailsWith<IllegalArgumentException> {
                openWgpuWindow(WgpuWindowOptions(), WgpuSessionOptions(), WgpuPresentationOptions(), main) { _, _, _ ->
                    throw IllegalArgumentException("startup failed")
                }
            }
            try {
                withTimeout(2_000) { retry.await() }
                assertEquals(0, backend.destroys)
                assertTrue(backend.initialized)
            } finally { gate.complete(Unit) }
        }
        assertEquals(1, backend.destroys)
        assertEquals(1, backend.terminations)
    }

    @Test fun failedStartupReturnsWhileNativeRetirementIsStillPending() {
        val gate = CompletableDeferred<Unit>()
        val entered = CompletableDeferred<Unit>()
        val backend = RecordingBackend().apply {
            beforeRetirement = { entered.complete(Unit); gate.await() }
        }
        WgpuMainThreadLoop.run(backend) { main ->
            val opening = async {
                runCatching {
                    openWgpuWindow(WgpuWindowOptions(), WgpuSessionOptions(), WgpuPresentationOptions(), main) { _, _, _ ->
                        throw IllegalArgumentException("startup failed")
                    }
                }
            }
            try {
                entered.await()
                delay(50)
                assertTrue(opening.isCompleted, "startup error must not wait for native retirement")
                assertEquals(0, backend.destroys)
                assertTrue(backend.initialized)
                assertIs<IllegalArgumentException>(opening.await().exceptionOrNull())
            } finally { gate.complete(Unit); opening.await() }
        }
        assertEquals(1, backend.destroys)
        assertEquals(1, backend.terminations)
    }

    @Test fun liveShutdownCompletesWhileGpuWorkRunsOnTheOwner() {
        assumeTrue(System.getenv("WGPU_DESKTOP_TESTS") == "1")
        WgpuMainThreadLoop.run { main ->
            val window = openWgpuWindow(WgpuWindowOptions(width = 32, height = 32),
                WgpuSessionOptions(shutdownTimeout = 5.seconds), mainThread = main)
            val entered = CompletableDeferred<Unit>()
            val finish = CompletableDeferred<Unit>()
            val application = launch(Dispatchers.Default) { window.session.run { entered.complete(Unit); finish.await() } }
            // The app block suspends ON the context owner; the EventLoop pump keeps draining
            // there, so a later shutdown completes instead of timing out.
            entered.await()
            main.owner.onOwner { assertEquals(GLFW.GLFW_TRUE, GLFW.glfwGetWindowAttrib(window.nativeHandle, GLFW.GLFW_VISIBLE)) }
            finish.complete(Unit)
            application.join()
            window.shutdown()
            window.shutdown()
        }
    }

    @Test fun liveSecondWindowSurvivesFirstCloseAndReportsResize() {
        assumeTrue(System.getenv("WGPU_DESKTOP_TESTS") == "1")
        WgpuMainThreadLoop.run { main ->
            val first = openWgpuWindow(WgpuWindowOptions(width = 64, height = 64), mainThread = main)
            val second = openWgpuWindow(WgpuWindowOptions(width = 64, height = 64), mainThread = main)
            try {
                first.shutdown()
                val original = second.extent.value
                assertFailsWith<IllegalArgumentException> { second.resize(0, 80) }
                second.resize(96, 80)
                withTimeout(3_000) { second.extent.first { it != original && it.isPositive } }
                assertTrue(second.presentation.withFrame { it.present() })
                second.requestClose()
                withTimeout(3_000) { second.events.first { it == WgpuWindowEvent.CloseRequested } }
            } finally { first.shutdown(); second.shutdown() }
            assertFailsWith<IllegalStateException> { second.resize(32, 32) }
        }
    }

    @Test fun liveBorrowedRuntimeRemainsInitialized() {
        assumeTrue(System.getenv("WGPU_DESKTOP_TESTS") == "1")
        WgpuMainThreadLoop.run { main ->
            assertTrue(GLFW.glfwInit())
            try {
                val window = openWgpuWindow(WgpuWindowOptions(width = 32, height = 32,
                    runtimeOwnership = WgpuGlfwRuntimeOwnership.Borrowed), mainThread = main)
                window.shutdown()
                assertNotEquals(0, GLFW.glfwGetPlatform())
            } finally { GLFW.glfwTerminate() }
        }
    }

    @Test fun pixelExtentFailureDestroysTheNewWindow() {
        val backend = RecordingBackend().apply { extentFailure = IllegalArgumentException("extent query failed") }
        assertFailsWith<IllegalArgumentException> {
            WgpuMainThreadLoop.run(backend) { main ->
                openWgpuWindow(WgpuWindowOptions(), WgpuSessionOptions(), WgpuPresentationOptions(), main) { _, _, _ ->
                    error("surface opener must not be reached")
                }
            }
        }
        assertEquals(1, backend.destroys)
    }
    @Test fun partialWindowStartupDestroysWindow() {
        val backend = RecordingBackend()
        assertFailsWith<IllegalArgumentException> {
            WgpuMainThreadLoop.run(backend) { main ->
                openWgpuWindow(WgpuWindowOptions(), WgpuSessionOptions(), WgpuPresentationOptions(), main) { _, _, _ ->
                    throw IllegalArgumentException("surface startup failed")
                }
            }
        }
        assertEquals(1, backend.creates)
        assertEquals(1, backend.destroys)
        assertEquals(1, backend.terminations)
    }
    @Test fun nonMainCallerFailsBeforeAllocation() = runBlocking {
        val backend = RecordingBackend()
        withContext(Dispatchers.Default) {
            assertFailsWith<IllegalStateException> { WgpuMainThreadLoop.run(backend) { } }
        }
        assertEquals(0, backend.creates)
        assertEquals(0, backend.initializations)
    }
    @Test fun liveWindowRendersAndCloses() {
        assumeTrue(System.getenv("WGPU_DESKTOP_TESTS") == "1")
        val backend = WgpuBackend.valueOf(System.getenv("WGPU_TEST_BACKEND") ?: when {
            System.getProperty("os.name").startsWith("Mac") -> "Metal"
            System.getProperty("os.name").startsWith("Windows") -> "D3D12"
            else -> "Vulkan"
        })
        var captured: WgpuWindow? = null
        runBlocking {
            withWgpuWindow(WgpuWindowOptions(width = 64, height = 64), WgpuSessionOptions(config = WgpuConfig(backend))) { gpu, window, presentation ->
                captured = window
                // The window reports zero until the platform lays it out; wait for the first layout.
                withTimeout(5_000) { window.extent.first { it.isPositive } }
                assertTrue(window.extent.value.isPositive)
                assertTrue(presentation.withFrame { frame ->
                    (gpu.device.createCommandEncoder() as WgpuCommandEncoder).use { encoder ->
                        encoder.beginRenderPass(RenderPassDescriptor(colorAttachments = listOf(
                            RenderPassColorAttachment(frame.view, loadOp = GPULoadOp.Clear, storeOp = GPUStoreOp.Store,
                                clearValue = Color(0.0, 0.0, 1.0, 1.0)),
                        ))).use { it.end() }
                        encoder.finish().use { gpu.queue.submit(listOf(it)) }
                    }
                    gpu.queue.onSubmittedWorkDone().getOrThrow()
                    frame.present()
                })
                println("TOOLKIT_GLFW backend=$backend required=${System.getenv("WGPU_REQUIRE_ADAPTER") ?: "1"}")
                val kind = when (GLFW.glfwGetPlatform()) {
                    GLFW.GLFW_PLATFORM_COCOA -> "metal"
                    GLFW.GLFW_PLATFORM_WIN32 -> "win32"
                    GLFW.GLFW_PLATFORM_X11 -> "x11"
                    GLFW.GLFW_PLATFORM_WAYLAND -> "wayland"
                    else -> error("No active desktop presentation platform")
                }
                println("TOOLKIT_PRESENTATION kind=$kind")
                window.requestClose()
            }
            val closed = assertNotNull(captured)
            closed.shutdown()
            closed.shutdown()
        }
    }
}

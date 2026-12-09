package org.graphiks.wgpu.toolkit

import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.graphiks.wgpu.toolkit.internal.Wgpu4kToolkitInstance
import org.graphiks.webgpu.GPUDevice
import org.graphiks.webgpu.GPUTextureFormat
import org.graphiks.webgpu.toolkit.Session
import org.graphiks.webgpu.toolkit.SessionConfig
import org.graphiks.webgpu.toolkit.SessionState
import org.graphiks.webgpu.toolkit.ManualProgression
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

/**
 * The per-session wgpu accessors: a session opened through [openWgpuSession] resolves its own
 * wgpu instance — never another session's — and a session that skipped it fails fast.
 */
class WgpuSessionAccessTest {

    @Test fun accessorsFailFastForUnknownSession() {
        val extension = Wgpu4kWebGpuToolkitExtension()
        val session = sessionStub()
        val probes = listOf<(Wgpu4kWebGpuToolkitExtension, Session) -> Any?>(
            { extension, session -> extension.wgpuContext(session) },
            { extension, session -> extension.wgpuAdapter(session) },
            { extension, session -> extension.wgpuDevice(session) },
            { extension, session -> extension.wgpuQueue(session) },
        )
        for (probe in probes) {
            val failure = assertFailsWith<IllegalStateException> { probe(extension, session) }
            assertTrue(failure.message!!.contains("openWgpuSession"), failure.message)
        }
    }

    @Test fun attachThenResolveReturnsTheBoundInstance() {
        val extension = Wgpu4kWebGpuToolkitExtension()
        val instance = extension.open(SessionConfig()) as Wgpu4kToolkitInstance
        try {
            val session = sessionStub()
            extension.attach(session, instance)
            assertSame(instance.wgpuContext, extension.wgpuContext(session))
            val noAdapter = assertFailsWith<IllegalStateException> { extension.wgpuAdapter(session) }
            assertTrue(noAdapter.message!!.contains("adapter"), noAdapter.message)
        } finally {
            instance.close()
        }
    }

    @Test fun detachReleasesTheSessionBinding() {
        val extension = Wgpu4kWebGpuToolkitExtension()
        val instance = extension.open(SessionConfig()) as Wgpu4kToolkitInstance
        try {
            val session = sessionStub()
            extension.attach(session, instance)
            assertSame(instance.wgpuContext, extension.wgpuContext(session))
            extension.detach(session)
            assertFailsWith<IllegalStateException> { extension.wgpuContext(session) }
        } finally {
            instance.close()
        }
    }

    @Test fun createRenderTextureRejectsZeroDimensions() {
        val extension = Wgpu4kWebGpuToolkitExtension()
        val session = sessionStub()
        val rejected = assertFailsWith<IllegalArgumentException> {
            extension.createRenderTexture(session, width = 0u, height = 16u, format = GPUTextureFormat.RGBA8Unorm)
        }
        assertTrue(rejected.message!!.contains("positive"), rejected.message)
    }

    @Test fun openWgpuSessionSerializesStartup() = runBlocking {
        val extension = Wgpu4kWebGpuToolkitExtension()
        val first = async { openWgpuSession(extension, SessionConfig(startupTimeout = 60.seconds)) }
        val second = async { openWgpuSession(extension, SessionConfig(startupTimeout = 60.seconds)) }
        val sessionA = first.await()
        val sessionB = second.await()
        try {
            assertNotEquals(extension.wgpuContext(sessionA), extension.wgpuContext(sessionB))
        } finally {
            sessionA.manualProgress?.stop(); sessionA.shutdown()
            sessionB.manualProgress?.stop(); sessionB.shutdown()
        }
    }

    /** A session whose device is never reached: the accessors resolve through the extension. */
    private fun sessionStub(): Session {
        val device = java.lang.reflect.Proxy.newProxyInstance(
            GPUDevice::class.java.classLoader,
            arrayOf(GPUDevice::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "getLabel" -> ""
                "hashCode" -> System.identityHashCode(method)
                "toString" -> "device-stub"
                else -> throw AssertionError("the device must not be touched: ${method.name}")
            }
        } as GPUDevice

        return object : Session {
            override val device: GPUDevice = device
            override val queue: org.graphiks.webgpu.GPUQueue
                get() = throw AssertionError("the queue must not be touched")
            override val state: kotlinx.coroutines.flow.StateFlow<SessionState> =
                kotlinx.coroutines.flow.MutableStateFlow(SessionState.Ready)
            override val manualProgress: ManualProgression? = null
            override suspend fun awaitLost(): org.graphiks.webgpu.GPUDeviceLostInfo =
                throw AssertionError("awaitLost must not be called")
            override suspend fun <R> run(block: suspend (Session) -> R): R =
                throw AssertionError("run must not be called")
            override suspend fun shutdown() = throw AssertionError("shutdown must not be called")
        }
    }
}

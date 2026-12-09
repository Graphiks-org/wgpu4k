package org.graphiks.wgpu.toolkit.testing

import kotlinx.coroutines.withContext
import org.graphiks.wgpu.*
import org.graphiks.wgpu.toolkit.Wgpu4kWebGpuToolkitExtension
import org.graphiks.wgpu.toolkit.WgpuSessionOptions
import org.graphiks.wgpu.toolkit.openWgpuSession
import org.graphiks.webgpu.toolkit.Session
import org.graphiks.webgpu.toolkit.SessionConfig

internal expect fun toolkitGpuEnv(name: String): String?
internal expect val toolkitGpuTarget: String
internal expect val toolkitGpuBackend: WgpuBackend

/** Acceptance checks never swallow adapter, device, or test-body failures. */
internal object ToolkitGpuEnvironment {
    val backend: WgpuBackend get() = toolkitGpuEnv("WGPU_TEST_BACKEND")?.let(WgpuBackend::valueOf) ?: toolkitGpuBackend
    val options: WgpuSessionOptions get() = WgpuSessionOptions(config = WgpuConfig(backend))
    val config: SessionConfig get() = SessionConfig(
        startupTimeout = options.startupTimeout,
        shutdownTimeout = options.shutdownTimeout,
        deviceDescriptor = options.deviceDescriptor,
    )

    /** The extension every GPU test opens, configured with the backend under test. */
    fun extension() = Wgpu4kWebGpuToolkitExtension(WgpuConfig(backend))

    /**
     * Runs [block] on a session opened with [extension], stopping manual progress before the
     * session shuts down.
     *
     * A wgpu4k session is `EventLoop` through this extension: it drives its own pump, so no
     * caller-side driver runs, but the stop is kept for a progression that hands one over.
     */
    suspend fun <T> withGpuSession(
        extension: Wgpu4kWebGpuToolkitExtension = extension(),
        block: suspend (Session) -> T,
    ): T {
        val opened = openWgpuSession(extension, config)
        try {
            return block(opened)
        } finally {
            opened.manualProgress?.stop()
            opened.shutdown()
        }
    }

    /** Admits [block] as the session's GPU work, on the thread that owns the Wgpu context. */
    suspend fun <T> Wgpu4kWebGpuToolkitExtension.runGpu(session: Session, block: () -> T): T = session.run {
        withContext(checkNotNull(session.executionOwner) { "the session pins no execution owner" }) { block() }
    }

    fun report(extension: Wgpu4kWebGpuToolkitExtension, session: Session) {
        val required = toolkitGpuEnv("WGPU_REQUIRE_ADAPTER") ?: "1"
        require(required == "0" || required == "1") { "WGPU_REQUIRE_ADAPTER must be 0 or 1" }
        val info = extension.wgpuAdapter(session).info
        println("TOOLKIT_GPU target=${toolkitGpuEnv("WGPU_TOOLKIT_TARGET") ?: toolkitGpuTarget} backend=$backend required=$required vendor=${info.vendor} device=${info.device} description=${info.description}")
    }
}

/** Admits [block] as the session's GPU work, on the thread that owns the Wgpu context. */
internal suspend fun <T> Wgpu4kWebGpuToolkitExtension.runGpu(session: Session, block: suspend () -> T): T = session.run {
    withContext(checkNotNull(session.executionOwner) { "the session pins no execution owner" }) { block() }
}

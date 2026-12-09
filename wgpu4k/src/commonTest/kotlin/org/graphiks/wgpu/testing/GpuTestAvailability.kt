package org.graphiks.wgpu.testing

import org.graphiks.wgpu.internal.WgpuRequestAdapterException
import org.graphiks.wgpu.WgpuBackend
import org.graphiks.wgpu.WgpuConfig
import org.graphiks.wgpu.WgpuContext
import org.graphiks.wgpu.useWithProgress
import org.graphiks.wgpu.native.WGPURequestAdapterStatus_Unavailable
import org.graphiks.webgpu.GPURequestAdapterOptions

internal fun isUnavailable(failure: Throwable): Boolean =
    failure is WgpuRequestAdapterException && failure.status == WGPURequestAdapterStatus_Unavailable

internal data class GpuTestSettings(val backend: WgpuBackend?, val requireAdapter: Boolean) {
    companion object {
        fun parse(backend: String?, requireAdapter: String?): GpuTestSettings = GpuTestSettings(
            backend = backend?.let { WgpuBackend.valueOf(it) },
            requireAdapter = when (requireAdapter) {
                null, "0" -> false
                "1" -> true
                else -> throw IllegalArgumentException("WGPU_REQUIRE_ADAPTER must be 0 or 1")
            },
        )
    }
}

internal suspend fun checkGpuTestEnvironment(
    name: String,
    requireAdapter: Boolean,
    probe: suspend () -> Result<Unit>,
    report: (String) -> Unit,
): Boolean {
    val result = probe()
    val failure = result.exceptionOrNull()
    if (failure != null) {
        if (requireAdapter || !isUnavailable(failure)) throw failure
        report("WARNING: GPU_TEST_NOT_EXECUTED $name: ${failure.message}")
        return false
    }
    return true
}

private fun gpuTestSettings(): GpuTestSettings = GpuTestSettings.parse(
    gpuTestEnv("WGPU_TEST_BACKEND"), gpuTestEnv("WGPU_REQUIRE_ADAPTER"),
)

internal fun gpuTestConfig(): WgpuConfig = WgpuConfig(gpuTestSettings().backend)

/** Only adapter Unavailable permits not executing a GPU test; no device/body error is swallowed. */
internal suspend fun gpuTestEnvironment(name: String, options: GPURequestAdapterOptions? = null): Boolean {
    val settings = gpuTestSettings()
    return checkGpuTestEnvironment(name, settings.requireAdapter, probe = {
        WgpuContext.create(WgpuConfig(settings.backend)).useWithProgress { context ->
            val result = context.requestAdapter(options)
            val failure = result.exceptionOrNull()
            if (failure != null) {
                Result.failure(failure)
            } else {
                result.getOrThrow().use { adapter ->
                    println("GPU_TEST_ADAPTER $name: backend=${settings.backend ?: "default"}, vendor=${adapter.info.vendor}")
                }
                Result.success(Unit)
            }
        }
    }, report = { warning ->
        println(warning)
        gpuTestNotExecuted(warning)
    })
}

internal expect fun gpuTestEnv(name: String): String?

/** JVM reports an assumption violation; Native returns so the caller can leave the test body. */
internal expect fun gpuTestNotExecuted(warning: String)

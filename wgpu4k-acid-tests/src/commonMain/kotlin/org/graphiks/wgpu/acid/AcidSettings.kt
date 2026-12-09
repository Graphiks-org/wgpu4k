package org.graphiks.wgpu.acid

import org.graphiks.wgpu.WgpuBackend

internal data class AcidSettings(val backend: WgpuBackend?, val requireAdapter: Boolean) {
    companion object {
        fun parse(backend: String?, requireAdapter: String?) = AcidSettings(
            backend?.let(WgpuBackend::valueOf),
            when (requireAdapter) {
                null, "0" -> false
                "1" -> true
                else -> throw IllegalArgumentException("WGPU_REQUIRE_ADAPTER must be 0 or 1")
            },
        )
    }
}

package org.graphiks.dawn4k

/**
 * Runtime creation options.
 *
 * A null [backend] requests the default adapter; a requested backend is carried
 * into the native adapter request options.
 */
data class DawnConfig(
    val backend: DawnBackend? = null,
    /** Opt into Dawn's native synchronization for concurrent non-encoding calls. The wgpu engine does not advertise this Dawn-only feature, so opting in fails the device request. */
    val implicitDeviceSynchronization: Boolean = false,
)

/** The native backends Dawn can be asked for explicitly. */
enum class DawnBackend { Metal, Vulkan, D3D12 }

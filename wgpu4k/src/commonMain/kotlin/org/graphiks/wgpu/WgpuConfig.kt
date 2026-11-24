package org.graphiks.wgpu

/**
 * Runtime creation options.
 *
 * A null [backend] requests the default adapter; a requested backend is carried
 * into the native adapter request options.
 */
data class WgpuConfig(
    val backend: WgpuBackend? = null,
    /** Opt into Wgpu's native synchronization for concurrent non-encoding calls. The wgpu engine does not advertise such a feature, so opting in fails the device request. */
    val implicitDeviceSynchronization: Boolean = false,
)

/** The native backends Wgpu can be asked for explicitly. */
enum class WgpuBackend { Metal, Vulkan, D3D12 }

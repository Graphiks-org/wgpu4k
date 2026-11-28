package org.graphiks.wgpu.toolkit

import org.graphiks.wgpu.WgpuConfig
import org.graphiks.webgpu.GPUDeviceDescriptor
import org.graphiks.webgpu.GPURequestAdapterOptions
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/** How Wgpu events progress once a session runs. */
sealed interface WgpuExecutionMode {
    /** Drives event progression for the session; `null` (only [Managed]) makes the session create a dedicated owner. */
    val owner: WgpuExecutionOwner?

    /** The toolkit pumps Wgpu events on [owner]: borrowed when supplied, a session-owned dedicated dispatcher otherwise. */
    data class Managed(override val owner: WgpuExecutionOwner? = null) : WgpuExecutionMode

    /** The application pumps Wgpu events itself through [WgpuSession.manualProgress], from one driver on [owner]. */
    data class Manual(override val owner: WgpuExecutionOwner) : WgpuExecutionMode
}

/**
 * Options for opening a session. Every timeout bounds one attempt, not the whole
 * operation: a timed-out shutdown keeps its handles for a retry, and a failed
 * startup may additionally wait up to [shutdownTimeout] for rollback.
 */
data class WgpuSessionOptions(
    /** Backend configuration used to create the session's Wgpu context. */
    val config: WgpuConfig = WgpuConfig(),
    /** Optional WebGPU options applied when requesting the session's adapter. */
    val adapterOptions: GPURequestAdapterOptions? = null,
    /** Optional descriptor applied when requesting the session's device. */
    val deviceDescriptor: GPUDeviceDescriptor? = null,
    /** Event progression policy; see [WgpuExecutionMode]. */
    val execution: WgpuExecutionMode = WgpuExecutionMode.Managed(),
    /** Deadline for one startup attempt: context, adapter, device and target attachment. */
    val startupTimeout: Duration = 10.seconds,
    /** Deadline for one shutdown attempt; a timeout leaves handles alive and retryable. */
    val shutdownTimeout: Duration = 10.seconds,
    /** Delay between event pumps in managed progression and in shutdown drains. */
    val progressInterval: Duration = 1.milliseconds,
) {
    init {
        require(startupTimeout.isFinite() && startupTimeout > Duration.ZERO) { "startupTimeout must be positive and finite" }
        require(shutdownTimeout.isFinite() && shutdownTimeout > Duration.ZERO) { "shutdownTimeout must be positive and finite" }
        require(progressInterval.isFinite() && progressInterval > Duration.ZERO) { "progressInterval must be positive and finite" }
    }
}

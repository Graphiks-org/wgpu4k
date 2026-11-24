package org.graphiks.wgpu.toolkit

/** Live handles and their execution owner remain available for a later shutdown attempt. */
class WgpuShutdownTimeoutException(cause: Throwable) : IllegalStateException(
    "Wgpu shutdown timed out; stop remaining resource users and retry shutdown", cause,
)

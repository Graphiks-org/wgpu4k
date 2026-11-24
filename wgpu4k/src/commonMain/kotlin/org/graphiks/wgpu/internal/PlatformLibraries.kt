package org.graphiks.wgpu.internal

/** Loads platform runtime dependencies before Wgpu discovers its adapters. */
internal expect fun preparePlatformLibraries()

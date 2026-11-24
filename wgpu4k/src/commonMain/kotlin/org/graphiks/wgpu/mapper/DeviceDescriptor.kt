package org.graphiks.wgpu.mapper

import org.graphiks.wgpu.native.WGPUDeviceDescriptor
import org.graphiks.kffi.MemoryAllocator
import org.graphiks.webgpu.GPUDeviceDescriptor

/**
 * Applies the public device-request capabilities onto the runtime-initialized
 * `WGPUDeviceDescriptor` (its `WGPU_DEVICE_DESCRIPTOR_INIT` equivalent, with
 * the callback infos installed, has already run):
 *
 * - [GPUDeviceDescriptor.requiredFeatures] becomes the native feature array
 *   (empty stays the C default: count 0, `NULL`);
 * - [GPUDeviceDescriptor.requiredLimits] becomes a standalone `WGPULimits`
 *   with no chain: explicit values are copied verbatim, absent values keep
 *   their width-specific undefined sentinels. The storage-per-stage
 *   compatibility limits are refused before allocation — the engine aborts
 *   any device request that carries the `WGPUCompatibilityModeLimits` chain,
 *   leaving no callback to settle — so the chain is never linked here;
 * - the labels stay Kotlin-side metadata: the C label views keep their
 *   defaults, matching the wrappers of this backend.
 *
 * The allocations live in [allocator]'s arena, consumed by the native request
 * call.
 */
internal fun WGPUDeviceDescriptor.applyDeviceDescriptor(
    descriptor: GPUDeviceDescriptor?,
    allocator: MemoryAllocator,
) {
    val features = descriptor?.requiredFeatures.orEmpty()
    requiredFeatureCount = features.size.toULong()
    requiredFeatures = allocator.allocateRequiredFeatures(features)
    requiredLimits = descriptor?.requiredLimits?.let { allocator.allocateRequiredLimits(it) }
}

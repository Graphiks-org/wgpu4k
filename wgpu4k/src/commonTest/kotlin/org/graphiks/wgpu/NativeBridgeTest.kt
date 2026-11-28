package org.graphiks.wgpu

import org.graphiks.wgpu.testing.gpuTestEnvironment
import org.graphiks.wgpu.testing.gpuTestConfig

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class NativeBridgeTest {

    @Test
    fun nativeBridgeExposesTheInstanceHandleUntilContextClose() = runTest {
        val context = WgpuContext.create()
        try {
            val bridge = context.nativeBridge()
            // instanceHandle() is a non-zero native pointer while the context is open.
            val handle = bridge.instanceHandle()
            assertNotEquals(0L, handle, "the instance handle must be non-zero while open")
        } finally {
            context.close()
        }
        // After close, the instance handle reads as zero.
        assertEquals(0L, context.nativeBridge().instanceHandle())
    }

    @Test
    fun deviceAndAdapterExposeTheirNativeHandles() = runTest {
        if (!gpuTestEnvironment("NativeBridgeTest.deviceAndAdapterExposeTheirNativeHandles")) return@runTest
        val context = WgpuContext.create(gpuTestConfig())
        val events = context.startTestProgress(this)
        try {
            context.requestAdapter().getOrThrow().use { adapter ->
                val wgpuAdapter = adapter as WgpuAdapter
                assertNotEquals(0L, wgpuAdapter.nativeHandle())
                adapter.requestDevice().getOrThrow().use { device ->
                    val wgpuDevice = device as WgpuDevice
                    assertNotEquals(0L, wgpuDevice.nativeHandle())
                }
            }
        } finally {
            events.cancel()
            context.settleTestEvents()
            context.close()
        }
    }
}

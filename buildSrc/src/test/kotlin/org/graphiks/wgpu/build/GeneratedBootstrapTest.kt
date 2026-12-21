package org.graphiks.wgpu.build

import org.gradle.api.GradleException
import kotlin.test.*

class GeneratedBootstrapTest {
    private companion object {
        val ONES = "1".repeat(64)
        val TWOS = "2".repeat(64)
        val THREES = "3".repeat(64)
    }

    // The bundles kextract writes at the top of the generated webgpu_hJvm.kt: one per JVM
    // platform, keyed by the library checksum, naming the resources the jar must serve.
    private val bootstrap = """
        private object KextractNativeBootstrap {
            private data class Resource(val path: kotlin.String, val sha256: kotlin.String)
            private val bundles: kotlin.collections.Map<kotlin.String, Bundle> = kotlin.collections.mapOf(
                "darwin-aarch64" to Bundle(
                    key = "$ONES",
                    resources = kotlin.collections.listOf(
                        Resource("libwgpu_packer.dylib", "$ONES"),
                    ),
                    libraryPaths = kotlin.collections.mapOf(
                        "wgpu_packer" to "libwgpu_packer.dylib",
                    ),
                ),
                "linux-x86-64" to Bundle(
                    key = "$TWOS",
                    resources = kotlin.collections.listOf(
                        Resource("libwgpu_packer.so", "$TWOS"),
                    ),
                    libraryPaths = kotlin.collections.mapOf(
                        "wgpu_packer" to "libwgpu_packer.so",
                    ),
                ),
            )

            private fun currentPlatform(): kotlin.String = "darwin-aarch64"
        }
    """.trimIndent()

    @Test fun `reads the library each platform's bundle expects`() {
        assertEquals(
            mapOf(
                "darwin-aarch64" to mapOf("libwgpu_packer.dylib" to ONES),
                "linux-x86-64" to mapOf("libwgpu_packer.so" to TWOS),
            ),
            GeneratedBootstrap.expectedLibraries(bootstrap),
        )
    }

    @Test fun `accepts the staged libraries the bundles expect`() {
        GeneratedBootstrap.verify(
            bootstrap,
            mapOf(
                "darwin-aarch64" to mapOf("libwgpu_packer.dylib" to ONES),
                "linux-x86-64" to mapOf("libwgpu_packer.so" to TWOS),
            ),
        )
    }

    @Test fun `refuses a staged library the bundle does not expect`() {
        val message = assertFailsWith<GradleException> {
            GeneratedBootstrap.verify(bootstrap, mapOf("darwin-aarch64" to mapOf("libwgpu_packer.dylib" to THREES)))
        }.message!!

        assertTrue("darwin-aarch64/libwgpu_packer.dylib" in message, message)
        assertTrue(THREES in message, message)
        assertTrue(ONES in message, message)
        assertTrue("scripts/generate-wgpu-bindings.sh" in message, message)
    }

    @Test fun `refuses a platform the bootstrap bundles no library for`() {
        val message = assertFailsWith<GradleException> {
            GeneratedBootstrap.verify(bootstrap, mapOf("linux-aarch64" to mapOf("libwgpu_packer.so" to THREES)))
        }.message!!

        assertTrue("linux-aarch64" in message, message)
    }

    @Test fun `refuses a staged library the bootstrap does not bundle`() {
        val message = assertFailsWith<GradleException> {
            GeneratedBootstrap.verify(
                bootstrap,
                mapOf("linux-x86-64" to mapOf("libwgpu_packer.so" to TWOS, "libvcruntime140.so" to THREES)),
            )
        }.message!!

        assertTrue("linux-x86-64/libvcruntime140.so" in message, message)
    }
}

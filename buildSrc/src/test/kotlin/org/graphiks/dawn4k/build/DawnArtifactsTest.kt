package org.graphiks.dawn4k.build

import kotlin.test.*

class DawnArtifactsTest {
    private val lock = DawnArtifacts.parseLock(
        """
        {"release":"v30.0.2.0","crates":"30.0.2","headersRevision":"2023-11-01",
         "archives":[{"target":"macosArm64","linkage":"static","name":"wgpu-30.0.2.0-macosArm64-static.tar.gz",
                      "sha256":"a5f525f57bf75af173f2b5da317326ea63f31a6e35ab744fe3971d91abb45a45"}]}
        """.trimIndent(),
    )

    @Test fun `parses wgpu schema`() {
        assertEquals("v30.0.2.0", lock.release)
        assertEquals("30.0.2", lock.crates)
        assertEquals("2023-11-01", lock.headersRevision)
    }

    @Test fun `rejects unknown target`() {
        assertFailsWith<IllegalArgumentException> { lock.selectArchives(setOf("tvosArm64")) }
    }

    @Test fun `urls target wgpu-packer release`() {
        val archive = lock.archives.single()
        assertEquals(
            "https://github.com/Graphiks-org/wgpu-packer/releases/download/v30.0.2.0/wgpu-30.0.2.0-macosArm64-static.tar.gz",
            DawnArtifacts.archiveUrl(lock, archive),
        )
        assertEquals(
            "https://github.com/Graphiks-org/wgpu-packer/releases/download/v30.0.2.0/SHA256SUMS",
            DawnArtifacts.checksumsUrl(lock),
        )
    }
}

package org.graphiks.dawn4k.native

import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import kotlin.test.*

class WindowsRuntimeDependenciesTest {
    // The build-generated manifest is the single source for the dependency set and its
    // PE import order; the expectations here derive from it instead of a copied list.
    // The wgpu engine ships no VC runtime DLLs, so the shipped manifest is empty today;
    // the loader mechanics are exercised against a synthetic dependency set.
    private val manifest = WindowsRuntimeDependencies.readManifest(
        checkNotNull(WindowsRuntimeDependencies::class.java.getResourceAsStream("/dawn4k/windows-runtime.properties")) {
            "Dawn Windows runtime dependency manifest is missing"
        }
    )
    private val syntheticNames = listOf("alpha-runtime.dll", "beta-runtime.dll")
    private val syntheticResources = syntheticNames.associateWith { "verified-$it".toByteArray() }
    private val syntheticChecksums = syntheticResources.mapValues { (_, bytes) -> sha256(bytes) }

    private fun sha256(bytes: ByteArray) = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it.toInt() and 255) }

    private fun directory(block: (Path) -> Unit) {
        val root = Files.createTempDirectory("dawn-windows-test-")
        try { block(root) }
        finally { Files.walk(root).use { paths -> paths.sorted(Comparator.reverseOrder()).forEach(Files::delete) } }
    }

    @Test fun shippedManifestEntriesAreWellFormed() {
        assertTrue(manifest.keys.all { it.endsWith(".dll") && it.matches(Regex("[A-Za-z0-9_.-]+")) })
        assertTrue(manifest.values.all { it.matches(Regex("[a-f0-9]{64}")) })
    }

    @Test fun shippedManifestLoadsExactlyItsEnumeratedDependencies() = directory { root ->
        val loaded = mutableListOf<String>()
        WindowsRuntimeDependencies.prepare(root, manifest, { name ->
            throw AssertionError("no staged resource lookup expected outside the enumerated set: $name")
        }) { path -> loaded += path.fileName.toString() }
        assertEquals(manifest.keys.toList(), loaded)
    }

    @Test fun verifiesAndLoadsAllDependenciesInImportOrder() = directory { root ->
        val loaded = mutableListOf<String>()
        WindowsRuntimeDependencies.prepare(root, syntheticChecksums, syntheticResources::getValue) { path ->
            assertEquals(root.toAbsolutePath(), path.parent)
            assertContentEquals(syntheticResources.getValue(path.fileName.toString()), Files.readAllBytes(path))
            loaded += path.fileName.toString()
        }
        assertEquals(syntheticNames, loaded)
    }

    @Test fun modifiedCacheIsReplacedByVerifiedResourceBeforeNativeLoading() = directory { root ->
        WindowsRuntimeDependencies.prepare(root, syntheticChecksums, syntheticResources::getValue) {}
        Files.writeString(root.resolve(syntheticNames.first()), "modified")
        WindowsRuntimeDependencies.prepare(root, syntheticChecksums, syntheticResources::getValue) { path ->
            assertContentEquals(syntheticResources.getValue(path.fileName.toString()), Files.readAllBytes(path))
        }
    }

    @Test fun badLastResourcePreventsEveryNativeLoad() = directory { root ->
        var calls = 0
        assertFailsWith<IllegalStateException> {
            WindowsRuntimeDependencies.prepare(root, syntheticChecksums, { name ->
                if (name == syntheticNames.last()) byteArrayOf(0) else syntheticResources.getValue(name)
            }) { calls++ }
        }
        assertEquals(0, calls)
    }

    @Test fun manifestMissingANameEnumeratesExactlyTheRemainingStagedSet() = directory { root ->
        val missing = syntheticNames.last()
        val partial = syntheticChecksums - missing
        val partialResources = partial.keys.associateWith(syntheticResources::getValue)
        val loaded = mutableListOf<String>()
        WindowsRuntimeDependencies.prepare(root, partial, partialResources::getValue) { path ->
            loaded += path.fileName.toString()
        }
        assertEquals(partial.keys.toList(), loaded)
        assertTrue(missing !in loaded)
    }

    @Test fun manifestKeyWithoutStagedResourceSurfacesMismatchBeforeAnyNativeLoad() = directory { root ->
        val unstaged = "missing-from-staged.dll"
        val extra = syntheticChecksums + (unstaged to sha256("unavailable".toByteArray()))
        var calls = 0
        val error = assertFailsWith<IllegalStateException> {
            WindowsRuntimeDependencies.prepare(root, extra, { name ->
                checkNotNull(syntheticResources[name]) { "Dawn Windows runtime dependency is missing: $name" }
            }) { calls++ }
        }
        assertEquals("Dawn Windows runtime dependency is missing: $unstaged", error.message)
        assertEquals(0, calls)
    }
}

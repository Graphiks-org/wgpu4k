package org.graphiks.wgpu.build

import org.gradle.api.GradleException

/**
 * The engine libraries the generated JVM bootstrap expects, read from its source.
 *
 * The bootstrap kextract writes at the top of `webgpu_hJvm.kt` serves one bundle per JVM
 * platform, and only extracts a library whose SHA-256 matches the one written in the
 * bundle. A bundle left on the checksums of a previous release therefore never loads the
 * libraries the lock stages: on a warm cache it keeps serving the previous release's
 * library, silently. [verify] refuses that mismatch before anything is packaged.
 */
object GeneratedBootstrap {

    private val bundleHeader = Regex("""^\s*"([a-z0-9-]+)" to Bundle\($""")
    private val resource = Regex("""Resource\("([^"]+)", "([0-9a-f]{64})"\)""")

    /** The libraries each platform's bundle expects: platform → library name → SHA-256. */
    fun expectedLibraries(source: String): Map<String, Map<String, String>> {
        val expected = linkedMapOf<String, MutableMap<String, String>>()
        var platform: String? = null
        for (line in source.lineSequence()) {
            bundleHeader.find(line)?.let { platform = it.groupValues[1] }
            val owner = platform ?: continue
            resource.findAll(line).forEach { match ->
                expected.getOrPut(owner) { linkedMapOf() }[match.groupValues[1]] = match.groupValues[2]
            }
        }
        return expected
    }

    /**
     * Refuse staged libraries the bootstrap does not expect, given per platform as
     * library name → SHA-256. A platform left out of [staged] is not checked.
     */
    fun verify(source: String, staged: Map<String, Map<String, String>>) {
        val expected = expectedLibraries(source)
        val problems = staged.flatMap { (platform, libraries) ->
            val bundle = expected[platform]
            if (bundle == null) {
                listOf("$platform: the bootstrap bundles no library for this platform")
            } else {
                libraries.mapNotNull { (name, sha256) ->
                    val wanted = bundle[name]
                    when (wanted) {
                        null -> "$platform/$name: the bootstrap does not bundle it"
                        sha256 -> null
                        else -> "$platform/$name: the lock stages sha256=$sha256 but the bootstrap expects $wanted"
                    }
                }
            }
        }
        if (problems.isNotEmpty()) {
            throw GradleException(
                "The generated JVM bootstrap does not match the staged engine libraries:\n  " +
                    problems.joinToString("\n  ") +
                    "\nRun scripts/generate-wgpu-bindings.sh and promote its output into wgpu4k-native/generated/src.",
            )
        }
    }
}

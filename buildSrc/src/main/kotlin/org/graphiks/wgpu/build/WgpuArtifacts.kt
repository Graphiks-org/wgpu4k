package org.graphiks.wgpu.build

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.nio.file.Path

/** One pinned wgpu archive: a (target, linkage) pair with its expected archive checksum. */
data class WgpuArchive(
    val target: String,
    val linkage: String,
    val name: String,
    val sha256: String,
)

/** Immutable identity of the wgpu release consumed by this build. */
data class WgpuLock(
    val release: String,
    val crates: String,
    val headersRevision: String,
    val archives: List<WgpuArchive>,
) {
    /**
     * Select every archive for the requested targets. A target may ship a single linkage
     * (for example iOS, which is only consumed as a static library); macOS and Linux
     * ship both static and shared. An unknown target is rejected by name.
     */
    fun selectArchives(targets: Set<String>): List<WgpuArchive> {
        require(targets.isNotEmpty()) { "No wgpu.targets requested" }
        val known = archives.map { it.target }.toSet()
        val unknown = targets - known
        require(unknown.isEmpty()) { "Unknown wgpu target(s): ${unknown.sorted().joinToString(", ")}" }
        return targets.sorted().flatMap { target ->
            val targetArchives = archives.filter { it.target == target }
            require(targetArchives.isNotEmpty()) { "Target $target has no archive" }
            targetArchives.sortedBy { it.linkage }
        }
    }
}

object WgpuArtifacts {
    const val RELEASE_BASE_URL = "https://github.com/Graphiks-org/wgpu-packer/releases/download"

    fun parseLock(json: String): WgpuLock {
        val root = Json.parseToJsonElement(json).jsonObject
        val archives = root.getValue("archives").jsonArray.map { element ->
            val entry = element.jsonObject
            WgpuArchive(
                target = entry.getValue("target").jsonPrimitive.content,
                linkage = entry.getValue("linkage").jsonPrimitive.content,
                name = entry.getValue("name").jsonPrimitive.content,
                sha256 = entry.getValue("sha256").jsonPrimitive.content,
            )
        }
        return WgpuLock(
            release = root.getValue("release").jsonPrimitive.content,
            crates = root.getValue("crates").jsonPrimitive.content,
            headersRevision = root.getValue("headersRevision").jsonPrimitive.content,
            archives = archives,
        )
    }

    fun archiveUrl(lock: WgpuLock, archive: WgpuArchive): String =
        "$RELEASE_BASE_URL/${lock.release}/${archive.name}"

    fun checksumsUrl(lock: WgpuLock): String = "$RELEASE_BASE_URL/${lock.release}/SHA256SUMS"
}

/**
 * Resolve a tar entry name under [root], refusing absolute paths and `..` traversal.
 * Raises [IllegalArgumentException] for either.
 */
fun safeArchivePath(root: Path, entry: String): Path {
    require(entry.isNotBlank()) { "Empty archive entry" }
    require(!Path.of(entry).isAbsolute) { "Absolute archive entry: $entry" }
    val normalizedRoot = root.normalize()
    val destination = normalizedRoot.resolve(entry).normalize()
    require(destination.startsWith(normalizedRoot)) { "Archive traversal: $entry" }
    return destination
}

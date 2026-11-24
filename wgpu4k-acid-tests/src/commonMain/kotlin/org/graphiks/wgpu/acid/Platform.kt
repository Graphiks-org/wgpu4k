package org.graphiks.wgpu.acid

internal expect fun environment(name: String): String?
internal expect fun targetName(): String
internal expect fun writeReportFile(path: String, json: String)

internal fun writeReport(json: String) {
    val path = requireNotNull(environment("WGPU_ACID_REPORT_PATH")) { "Missing WGPU_ACID_REPORT_PATH" }
    writeReportFile(path, json)
}

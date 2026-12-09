package org.graphiks.wgpu.internal

internal actual fun writeStandardError(message: String) {
    System.err.print(message)
}

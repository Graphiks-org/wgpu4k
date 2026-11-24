package org.graphiks.wgpu.toolkit.glfw

enum class WgpuGlfwRuntimeOwnership { Owned, Borrowed }

data class WgpuWindowOptions(
    val title: String = "Wgpu4k",
    val width: Int = 1280,
    val height: Int = 720,
    val visible: Boolean = true,
    val resizable: Boolean = true,
    val runtimeOwnership: WgpuGlfwRuntimeOwnership = WgpuGlfwRuntimeOwnership.Owned,
) {
    init { require(width > 0 && height > 0) { "initial window dimensions must be positive" } }
}

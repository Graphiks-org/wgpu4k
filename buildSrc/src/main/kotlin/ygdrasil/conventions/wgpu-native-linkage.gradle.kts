package ygdrasil.conventions

import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins { id("org.jetbrains.kotlin.multiplatform") }

val wgpuNativeProject = project(":wgpu4k-native")
kotlin {
    // Resolve the C types referenced by raw bindings. Wgpu is embedded once in
    // that dependency's cinterop, including portable linker metadata.
    targets.withType<KotlinNativeTarget>().configureEach {
        val targetName = name
        compilations.getByName("main").cinterops.create("wgpu") {
            defFile(wgpuNativeProject.file("src/nativeInterop/cinterop/wgpu-headers.def"))
            val linkage = if (targetName == "linuxX64") "shared" else "static"
            includeDirs(wgpuNativeProject.layout.buildDirectory.dir("native/$targetName/$linkage/include"))
        }
    }
}
tasks.matching { it.name.startsWith("cinteropWgpu") }.configureEach {
    dependsOn(":wgpu4k-native:prepareWgpu")
}

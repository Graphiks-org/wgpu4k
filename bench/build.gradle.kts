// Scratch benchmark harness: never published, never shipped. Measures
// stacked-layers versus shared-texture compositing costs on one device.
// Library code is untouched; this module only consumes the public API.
plugins {
    kotlin("jvm")
    id("ygdrasil.conventions.wgpu-jvm-runtime")
}

kotlin {
    jvmToolchain(25)
    compilerOptions { optIn.add("kotlin.ExperimentalUnsignedTypes") }
}

dependencies {
    implementation(project(":wgpu4k"))
    implementation(libs.webgpu.descriptors)
    implementation(libs.kotlinx.coroutines.core)
}

// ./gradlew :bench:run  (or -PmainArgs=... for flags)
val mainArgs = providers.gradleProperty("mainArgs").orElse("").get()
tasks.register<JavaExec>("run") {
    group = "bench"
    mainClass.set("org.graphiks.bench.LayersBenchKt")
    classpath = sourceSets["main"].runtimeClasspath
    if (mainArgs.isNotBlank()) args(mainArgs.split(" "))
}

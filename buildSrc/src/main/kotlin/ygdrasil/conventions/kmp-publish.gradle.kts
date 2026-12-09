package ygdrasil.conventions

plugins {
    id("com.vanniktech.maven.publish")
}

group = rootProject.group.toString()
version = (project.findProperty("releaseVersion") as? String)
    ?.takeIf { it.isNotBlank() }
    ?: "1.0.0-SNAPSHOT"

val libraryDescription = when (project.name) {
    "wgpu4k" -> "wgpu-native (WebGPU) Kotlin Multiplatform backend"
    "wgpu4k-native" -> "Generated wgpu-native (WebGPU) native bindings for Kotlin Multiplatform"
    "wgpu4k-webgpu-toolkit" -> "WebGPU toolkit extension module for wgpu4k"
    else -> "Graphiks wgpu4k for Kotlin Multiplatform"
}

val isPublishing = project.findProperty("signingInMemoryKey")?.toString()?.isNotBlank() == true
    || project.findProperty("signing.keyId")?.toString()?.isNotBlank() == true

mavenPublishing {
    if (isPublishing) {
        publishToMavenCentral()
        signAllPublications()
    }
    coordinates(group.toString(), project.name, version.toString())

    pom {
        name.set(project.name)
        description.set(libraryDescription)
        url.set("https://github.com/Graphiks-org/wgpu4k")
        inceptionYear.set("2026")

        licenses {
            license {
                name.set("MIT")
                url.set("https://opensource.org/license/MIT")
            }
        }

        developers {
            developer {
                id.set("amommers")
                name.set("Alexandre Mommers")
            }
        }

        scm {
            connection.set("scm:git:https://github.com/Graphiks-org/wgpu4k.git")
            developerConnection.set("scm:git:ssh://github.com/Graphiks-org/wgpu4k.git")
            url.set("https://github.com/Graphiks-org/wgpu4k")
        }
    }
}

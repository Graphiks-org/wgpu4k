pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            // Only Android artifacts live here. Without this filter Gradle also asks Google for
            // every other group, and a DNS failure on dl.google.com disables the repository for
            // all of them, including the Graphiks snapshots.
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        maven {
            name = "GraphiksSnapshots"
            url = uri("https://central.sonatype.com/repository/maven-snapshots/")
            content {
                includeModuleByRegex("org\\.graphiks\\.webgpu", ".*")
            }
        }
    }
}

rootProject.name = "wgpu4k"
include(":wgpu4k-demo-androidApp")
project(":wgpu4k-demo-androidApp").projectDir = file("wgpu4k-demo/androidApp")
include(":wgpu4k")
include(":wgpu4k-acid-tests")
include(":wgpu4k-demo")
include(":wgpu4k-native")
include(":docs")

include(":wgpu4k-toolkit-examples")
include(":wgpu4k-webgpu-toolkit")

include(":wgpu4k-toolkit-examples-androidApp")
project(":wgpu4k-toolkit-examples-androidApp").projectDir = file("wgpu4k-toolkit-examples/androidApp")

include(":bench")

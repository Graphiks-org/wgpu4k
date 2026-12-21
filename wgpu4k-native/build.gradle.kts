import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryExtension
import com.android.build.api.variant.KotlinMultiplatformAndroidComponentsExtension
import org.graphiks.wgpu.build.DownloadWgpuTask
import org.graphiks.wgpu.build.DumpGeneratedAbiTask
import org.graphiks.wgpu.build.GeneratedBootstrap
import org.graphiks.wgpu.build.GenerateWgpuBindingsTask
import org.gradle.api.tasks.Sync
import org.gradle.api.tasks.testing.Test
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.security.MessageDigest

plugins {
    id("ygdrasil.conventions.kmp-library")
    id("ygdrasil.conventions.wgpu-jvm-runtime")
    id("ygdrasil.conventions.kmp-publish")
    id("ygdrasil.conventions.kmp-dokka")
    alias(libs.plugins.dokka.mkdocs)
}

dokka {
    // Document the portable binding API rather than backend-specific generated storage helpers.
    dokkaSourceSets.configureEach {
        if (name != "commonMain") suppress.set(true)
    }
}

extensions.configure<KotlinMultiplatformAndroidComponentsExtension> {
    finalizeDsl(
        org.gradle.api.Action<KotlinMultiplatformAndroidLibraryExtension> {
            namespace = "org.graphiks.wgpu.bindings"
            optimization.consumerKeepRules.apply {
                publish = true
                file("consumer-rules.pro")
            }
        },
    )
}

val wgpuTargets: List<String> =
    (project.findProperty("wgpu.targets") as? String)
        ?.split(',')
        ?.map { it.trim() }
        ?.filter { it.isNotEmpty() }
        ?: listOf(
            "mingwX64",
            "macosArm64",
            "linuxX64",
            "linuxArm64",
            "iosArm64",
            "iosSimulatorArm64",
            "androidNativeArm64",
            "androidNativeX64",
        )

val nativeDir = layout.buildDirectory.dir("native")
val wgpuLockFile = rootProject.layout.projectDirectory.file("bindings/wgpu.lock.json")

fun includeDir(target: String) = layout.buildDirectory.dir("native/$target/static/include")
fun libDir(target: String) = layout.buildDirectory.dir("native/$target/static/lib")

val prepareWgpu = tasks.register<DownloadWgpuTask>("prepareWgpu") {
    group = "wgpu"
    description = "Download, verify and extract the pinned wgpu prebuilt archives."
    lockFile.set(wgpuLockFile)
    targets.set(wgpuTargets)
    outputDir.set(nativeDir)
}

val prepareLinuxWgpuCarrier = tasks.register<Exec>("prepareLinuxWgpuCarrier") {
    group = "wgpu"
    description = "Build or verify the relocatable Linux wgpu cinterop carrier."
    dependsOn(prepareWgpu)
    val script = rootProject.file("scripts/build-wgpu-linux-bundle.py")
    val prepared = layout.buildDirectory.dir("native/linuxX64/shared")
    val output = layout.buildDirectory.dir("wgpuCarrier/linuxX64")
    val bundle = providers.gradleProperty("wgpu.nativeBundle.linuxX64")
    inputs.file(script)
    inputs.file(wgpuLockFile)
    inputs.dir(prepared)
    bundle.orNull?.let { inputs.dir(it) }
    outputs.dir(output)
    doFirst {
        commandLine(buildList {
            addAll(listOf("python3", script.absolutePath, "--prepared", prepared.get().asFile.absolutePath,
                "--lock", wgpuLockFile.asFile.absolutePath, "--output", output.get().asFile.absolutePath))
            bundle.orNull?.let { addAll(listOf("--bundle", file(it).absolutePath)) }
        })
    }
}

/**
 * Stage the verified shared libraries under the platform directories the generated
 * JVM bootstrap expects (`darwin-aarch64`, `linux-x86-64`), using their original names.
 */
val stageJvmNativeResources = tasks.register<Sync>("stageJvmNativeResources") {
    group = "wgpu"
    description = "Stage the verified wgpu shared libraries for the generated JVM bootstrap."
    dependsOn(prepareWgpu)
    into(layout.buildDirectory.dir("generated/nativeResources"))
    from(layout.buildDirectory.dir("native/macosArm64/shared/lib")) {
        include("libwgpu_packer.dylib")
        into("darwin-aarch64")
    }
    from(layout.buildDirectory.dir("native/linuxX64/shared/lib")) {
        include("libwgpu_packer.so")
        into("linux-x86-64")
    }
    from(layout.buildDirectory.dir("native/linuxArm64/shared/lib")) {
        include("libwgpu_packer.so")
        into("linux-aarch64")
    }
    from(layout.buildDirectory.dir("native/mingwX64/shared/lib")) {
        include("*.dll")
        into("win32-x86-64")
    }
    doLast {
        val windows = destinationDir.resolve("win32-x86-64")
        if (windows.isDirectory) {
            // wgpu-packer ships no VC runtime DLLs, so this list is empty today; the loader
            // and the tests enumerate the manifest keys in file order.
            val runtimeDependencies = emptyList<String>()
            val manifest = destinationDir.resolve("wgpu4k/windows-runtime.properties")
            manifest.parentFile.mkdirs()
            manifest.writeText(runtimeDependencies.joinToString("\n", postfix = "\n") { name ->
                val digest = MessageDigest.getInstance("SHA-256").digest(windows.resolve(name).readBytes())
                    .joinToString("") { "%02x".format(it.toInt() and 255) }
                "$name=$digest"
            })
            // wgpu_packer.dll shares the staged directory for the generated JVM bootstrap; it
            // is the engine library itself, not a runtime dependency entry. Any other staged DLL
            // missing from the list above now fails the build instead of failing only at
            // runtime, only on Windows.
            val keys = manifest.readLines().filter { it.isNotEmpty() }.map { it.substringBefore('=') }
            val staged = windows.listFiles { file -> file.isFile && file.name.endsWith(".dll") }.orEmpty().map { it.name }
            check(keys.size == keys.distinct().size && keys.toSet() == (staged - "wgpu_packer.dll").toSet()) {
                "wgpu Windows runtime dependency manifest does not match the staged DLLs: manifest=$keys staged=$staged"
            }
        }
    }
}

/**
 * Stage the verified androidNative shared libraries under the Android ABI directory names
 * the AAR merge expects (`arm64-v8a`, `x86_64`), so the published binding AAR carries the
 * GPU runtime the toolkit instrumentation suites load. The destination is a generated
 * source directory (gitignored); every staged copy is re-verified against the per-artifact
 * hashes of the extracted manifest, exactly as `stageJvmNativeResources` treats the JVM
 * runtimes.
 */
val stageAndroidJniLibs = tasks.register<Sync>("stageAndroidJniLibs") {
    group = "wgpu"
    description = "Stage the verified wgpu Android shared libraries into the AAR jniLibs."
    dependsOn(prepareWgpu)
    into(project.file("src/androidMain/jniLibs"))
    from(layout.buildDirectory.dir("native/androidNativeArm64/shared/lib")) {
        include("libwgpu_packer.so")
        into("arm64-v8a")
    }
    from(layout.buildDirectory.dir("native/androidNativeX64/shared/lib")) {
        include("libwgpu_packer.so")
        into("x86_64")
    }
    doLast {
        val abiByTarget = mapOf(
            "androidNativeArm64" to "arm64-v8a",
            "androidNativeX64" to "x86_64",
        )
        for ((target, abi) in abiByTarget) {
            val staged = destinationDir.resolve("$abi/libwgpu_packer.so")
            check(staged.isFile) { "Staged Android $abi GPU runtime is missing: $staged" }
            val manifest = Json.parseToJsonElement(
                layout.buildDirectory.file("native/$target/shared/manifest.json").get().asFile.readText(),
            ).jsonObject
            val expected = manifest.getValue("artifacts").jsonArray
                .map { it.jsonObject }
                .single { it.getValue("path").jsonPrimitive.content == "lib/libwgpu_packer.so" }
                .getValue("sha256").jsonPrimitive.content
            val actual = MessageDigest.getInstance("SHA-256").digest(staged.readBytes())
                .joinToString("") { "%02x".format(it.toInt() and 255) }
            check(actual == expected) { "Staged Android $abi GPU runtime sha256=$actual, manifest=$expected" }
        }
    }
}

/**
 * Regenerate the raw wgpu bindings into `build/regenerated/src`. This is deliberately
 * independent from ordinary compilation: review the diff, then promote the output into
 * the versioned `generated/src`.
 */
val generateBindingsFromHeader = tasks.register<GenerateWgpuBindingsTask>("generateBindingsFromHeader") {
    group = "wgpu"
    description = "Regenerate raw wgpu bindings with the pinned kextract tool into build/regenerated/src."
    dependsOn(prepareWgpu, stageJvmNativeResources)
    kextractHome.set(layout.buildDirectory.dir("tooling/kextract/checkout/build/kextract"))
    headerFile.set(layout.buildDirectory.file("native/macosArm64/shared/include/webgpu.h"))
    includeDir.set(layout.buildDirectory.dir("native/macosArm64/shared/include"))
    callbackBindings.set(rootProject.layout.projectDirectory.file("bindings/callback-bindings.yml"))
    kextractVersion.set(rootProject.layout.projectDirectory.file("bindings/kextract.version"))
    jvmNativeResourcesDir.set(layout.buildDirectory.dir("generated/nativeResources"))
    targetPackage.set("org.graphiks.wgpu.native")
    libraryName.set("wgpu_packer")
    outputDir.set(layout.buildDirectory.dir("regenerated/src"))
}

val generatedJvmFile =
    layout.projectDirectory.file("generated/src/jvmMain/kotlin/org/graphiks/wgpu/native/webgpu_hJvm.kt")

fun sha256(file: File): String =
    MessageDigest.getInstance("SHA-256").digest(file.readBytes()).joinToString("") { "%02x".format(it.toInt() and 255) }

/**
 * The versioned bootstrap only extracts a library whose checksum it names: a staged library
 * it does not name is never loaded, and a warm cache keeps serving the previous release's
 * one, silently. Refuse the mismatch before the jar is assembled. Ordinary compilation only:
 * `generateBindingsFromHeader` must stay runnable with a bootstrap the new lock no longer
 * matches, since producing its replacement is exactly its job.
 */
val verifyGeneratedBootstrap = tasks.register("verifyGeneratedBootstrap") {
    group = "verification"
    description = "Refuse engine libraries the generated JVM bootstrap does not expect."
    dependsOn(stageJvmNativeResources)
    val resources = layout.buildDirectory.dir("generated/nativeResources")
    val platforms = setOf("darwin-aarch64", "linux-x86-64", "linux-aarch64", "win32-x86-64")
    inputs.dir(resources)
    inputs.file(generatedJvmFile)
    doLast {
        val staged = resources.get().asFile.listFiles { file -> file.name in platforms }.orEmpty()
            .associate { directory ->
                directory.name to directory.listFiles { file -> file.isFile }.orEmpty()
                    .associate { it.name to sha256(it) }
            }
        GeneratedBootstrap.verify(generatedJvmFile.asFile.readText(), staged)
    }
}

val abiHost: String = run {
    val os = System.getProperty("os.name").lowercase()
    val arch = System.getProperty("os.arch").lowercase()
    val osName = when {
        os.contains("mac") -> "macos"
        os.contains("linux") -> "linux"
        else -> os.replace(Regex("[^a-z0-9]+"), "-")
    }
    val archName = when (arch) {
        "aarch64", "arm64" -> "aarch64"
        "x86_64", "amd64" -> "x86-64"
        else -> arch
    }
    "$osName-$archName"
}

val dumpGeneratedAbi = tasks.register<DumpGeneratedAbiTask>("dumpGeneratedAbi") {
    group = "verification"
    description = "Emit the layout baked into the generated JVM bindings as JSON."
    generatedJvmSource.set(generatedJvmFile)
    hostName.set(abiHost)
    report.set(layout.buildDirectory.file("reports/abi/generated.json"))
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
    sourceSets.getByName("commonMain").dependencies {
        api(libs.kffi)
    }
    sourceSets.getByName("commonMain").kotlin.srcDir("generated/src/commonMain/kotlin")
    sourceSets.getByName("nativeMain").kotlin.srcDir("generated/src/nativeMain/kotlin")
    sourceSets.getByName("jvmMain").kotlin.srcDir("generated/src/jvmMain/kotlin")
    sourceSets.getByName("androidMain").kotlin.srcDir("generated/src/androidMain/kotlin")
    // The generated JVM bootstrap loads `darwin-aarch64/libwgpu_packer.dylib` and
    // `linux-x86-64/libwgpu_packer.so` from the classpath; stage them into the jar.
    sourceSets.getByName("jvmMain").resources.srcDir(layout.buildDirectory.dir("generated/nativeResources"))

    listOf(
        "macosArm64", "iosArm64", "iosSimulatorArm64",
    ).forEach { appleTarget ->
        (targets.getByName(appleTarget) as KotlinNativeTarget).apply {
            compilations.getByName("main").cinterops.create("wgpu") {
                defFile(project.file("src/nativeInterop/cinterop/wgpu.def"))
                includeDirs(includeDir(appleTarget), project.file("src/nativeInterop/cinterop"))
                extraOpts("-libraryPath", libDir(appleTarget).get().asFile.absolutePath)
            }.also { interop ->
                tasks.named(interop.interopProcessingTaskName) {
                    inputs.file(libDir(appleTarget).map { it.file("libwgpu_packer.a") })
                        .withPropertyName("embeddedWgpuArchive").withPathSensitivity(PathSensitivity.RELATIVE)
                }
            }
        }
    }

    if (ygdrasil.conventions.linuxX64TargetEnabled(providers)) linuxX64 {
        compilations.getByName("main").cinterops.create("wgpu") {
            defFile(project.file("src/nativeInterop/cinterop/wgpu.def"))
            includeDirs(layout.buildDirectory.dir("native/linuxX64/shared/include"), project.file("src/nativeInterop/cinterop"))
            extraOpts("-libraryPath", layout.buildDirectory.dir("wgpuCarrier/linuxX64").get().asFile.absolutePath)
        }
    }
}

tasks.matching { it.name.startsWith("cinteropWgpu") }.configureEach {
    dependsOn(prepareWgpu)
}
tasks.matching { it.name == "cinteropWgpuLinuxX64" }.configureEach {
    dependsOn(prepareLinuxWgpuCarrier)
    inputs.dir(prepareLinuxWgpuCarrier.map { layout.buildDirectory.dir("wgpuCarrier/linuxX64").get() })
        .withPropertyName("embeddedWgpuCarrier").withPathSensitivity(PathSensitivity.RELATIVE)
}

tasks.named("jvmProcessResources") {
    dependsOn(stageJvmNativeResources, verifyGeneratedBootstrap)
}

// The AAR merge and bundle tasks are the consumers of the staged Android GPU runtime;
// the toolkit's device-test APKs pick the library up transitively through the AAR.
tasks.matching { it.name in setOf("mergeAndroidMainJniLibFolders", "bundleAndroidMainAar") }
    .configureEach { dependsOn(stageAndroidJniLibs) }

tasks.withType<Test>().configureEach {
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}

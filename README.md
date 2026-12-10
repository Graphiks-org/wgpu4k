# wgpu4k — wgpu-native (WebGPU) Kotlin Multiplatform bindings

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.20-purple?logo=kotlin)](https://kotlinlang.org)
[![Gradle](https://img.shields.io/badge/Gradle-9.8.0-blue?logo=gradle)](https://gradle.org)
[![wgpu-native](https://img.shields.io/badge/wgpu--native-30.0.2-orange)](https://github.com/Graphiks-org/wgpu-packer)
[![Java](https://img.shields.io/badge/Java-25-red?logo=openjdk)](https://openjdk.org)
[![CI/CD](https://img.shields.io/badge/CI%2FCD-GitHub%20Actions-blue?logo=github-actions)](https://github.com/features/actions)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Contributing](https://img.shields.io/badge/Contributing-guide-purple)](CONTRIBUTING.md)
[![Projet: Planning](https://img.shields.io/badge/Statut-Planning-blue)](https://github.com)
[![Projet: Incubating](https://img.shields.io/badge/Statut-Incubating-orange)](https://github.com)
[![Projet: Stable](https://img.shields.io/badge/Statut-Stable-green)](https://github.com)
[![Projet: Deprecated](https://img.shields.io/badge/Statut-Deprecated-red)](https://github.com)
[![Projet: Archived](https://img.shields.io/badge/Statut-Archived-lightgrey)](https://github.com)

---

This project is **wgpu4k**: a Kotlin Multiplatform binding to the **wgpu-native** C API (WebGPU) for **JVM, macOS ARM64, Linux x64/ARM64, iOS (device + simulator), Windows JVM and Android**. The engine is served by the pinned [`Graphiks-org/wgpu-packer`](https://github.com/Graphiks-org/wgpu-packer) prebuilds (v30.0.2.2, `webgpu.h`), checksum- and manifest-verified at build time; Android carries the GPU `.so` from the packer's `androidNative-*-shared` archives (ARM64/X64) and is qualified by the toolkit instrumentation suite. The binding exposes the raw `webgpu.h` surface produced by kextract, built on kffi, a WebGPU backend, and optional toolkit modules for managed sessions and presentation.

---

<!-- ==========================================
     BADGES DE STATUT DE PROJET PERSONNALISABLES
     Décommentez/copiez simplement le badge correspondant au statut actuel de votre projet.
     ========================================== -->

<!-- STATUT : EN PLANIFICATION (PLANNING) -->
<!-- [![Projet: Planning](https://img.shields.io/badge/Statut-Planning-blue)](https://github.com) -->

<!-- STATUT : INCUBATION / EN DÉVELOPPEMENT (INCUBATING) -->
<!-- [![Projet: Incubating](https://img.shields.io/badge/Statut-Incubating-orange)](https://github.com) -->

<!-- STATUT : STABLE / PRÊT PRODUCTION (STABLE) -->
<!-- [![Projet: Stable](https://img.shields.io/badge/Statut-Stable-green)](https://github.com) -->

<!-- STATUT : DEPRÉCIÉ (DEPRECATED) -->
<!-- [![Projet: Deprecated](https://img.shields.io/badge/Statut-Deprecated-red)](https://github.com) -->

<!-- STATUT : ARCHIVÉ (ARCHIVED) -->
<!-- [![Projet: Archived](https://img.shields.io/badge/Statut-Archived-lightgrey)](https://github.com) -->

## 🤝 Contribuer / Contributing

Les contributions sont les bienvenues ! Consultez :

Contributions are welcome! See:

- [🇬🇧 Contributing Guide](CONTRIBUTING.md)
- [🇬🇧 Code of Conduct](CODE_OF_CONDUCT.md) / [🇫🇷 Code de Conduite](CODE_OF_CONDUCT.fr.md)
- [🇬🇧 Security Policy](SECURITY.md) / [🇫🇷 Politique de Sécurité](SECURITY.fr.md)
- [🇬🇧 Support](SUPPORT.md) / [🇫🇷 Assistance](SUPPORT.fr.md)
- [Changelog](CHANGELOG.md)

---

## 🏗️ Project Architecture

- **`:wgpu4k-native`** — generated low-level wgpu-native (WebGPU) bindings for JVM, macOS ARM64, Linux x64/ARM64, iOS device + simulator and Windows JVM (the `mingwX64` DLL rides the JVM runtime), the C ABI oracle and the cinterop/linkage configuration. Depends only on kffi. The prebuilt engine archives are pinned in `bindings/wgpu.lock.json` and verified against the packer release's `SHA256SUMS` and per-archive manifests.
- **`:wgpu4k`** — WebGPU wrappers with caller-owned threading and resource lifetimes. Close each acquired resource before its device; device teardown does not release forgotten resource references. No worker or implicit event pump: call `WgpuContext.processEvents()`, drain teardown before context close. The engine refuses a device request carrying `WgpuConfig(implicitDeviceSynchronization = true)` and never invents limits it does not expose (undefined snapshot fields are refused, not defaulted). See the [usage guide](docs/docs/getting-started.md) ([FR](docs/docs/getting-started.fr.md)).
- **`:wgpu4k-webgpu-toolkit`** (`org.graphiks.webgpu:wgpu4k-webgpu-toolkit`) — WebGPU extension module for the Graphiks toolkit: managed GPU sessions, native presentation targets and desktop GLFW window hosting. The extension lives here, next to the binding it fronts, so the toolkit repository never depends on wgpu4k.
- **`:wgpu4k-toolkit-examples`** — unpublished common compute/triangle code with JVM/Native launchers and Android/iOS sample hosts. See the [toolkit guide](docs/docs/toolkit.md) ([FR](docs/docs/toolkit.fr.md)) for lifetimes, target matrix and actual validation coverage.
- **`:wgpu4k-acid-tests`** — unpublished desktop validation module consuming the complete published Graphiks acid registry. The suite dependency, runner, event progression and reports stay outside the binding.

The generated sources live in `wgpu4k-native/generated/src` and are produced by the pinned kextract; ordinary compilation never runs the generator. See [Native wgpu binding](docs/docs/native-binding.md).

---

## ⚡ CI/CD Workflow

The GitHub Actions pipeline ([ci.yml](file:///.github/workflows/ci.yml)) implements a dual-speed system optimized for bandwidth and compute time:

- **Fast-Track (Feature branches)**: Compiles and tests the JVM targets (`./gradlew jvmTest`), including adapter-dependent tests.
- **Deep-Testing (Branches / Pull Requests to `master`)**: Runs root project checks (`./gradlew check`), including host-supported tests and Android/lint checks. Apple simulators are booted on macOS only.
- **Platform matrix**: Both strategies run on macOS 26 (Metal), Ubuntu 24.04 (Vulkan via Mesa lavapipe) and Windows 2025 (D3D12, JVM tests only). Adapter availability is mandatory on every runner; a missing driver/adapter fails the tests. Reports are uploaded even on failure, and the required `build-and-test` check succeeds only when the entire matrix passes.
- **Toolkit qualification**: A reusable workflow additionally requires JVM GPU execution with native Linux X11 and Wayland presentation, Native macOS and Linux GPU execution, ARM64 iOS simulator execution and Apple device-target compilation, and coordinate-only Maven consumers including minified Android. The Android instrumentation job is gated `if: false` until the packer ships `androidNative-*-shared` archives. Missing/skipped acceptance suites fail the existing `build-and-test` gate.

---

## Toolkit examples

```bash
./gradlew :wgpu4k-toolkit-examples:runCompute
./gradlew :wgpu4k-toolkit-examples:runTriangle
```

Use `openWgpuSession` for compute/offscreen work, `withWgpuSurface` for an existing
window or view, and `withWgpuWindow` for a desktop window owned by the toolkit.
For the toolkit-agnostic window contract, serve a `GlfwWindowHost` on the process
main thread and use the canonical `withWindow(extension, host, ...)`. GPU work runs
under `session.run`, and the wgpu-typed handles of a session come from its
extension: `extension.wgpuContext(session)`, `wgpuAdapter`, `wgpuDevice`, `wgpuQueue`.
Application-created resources stay application-owned. The toolkit and sample
hosts live in this repository.

## 🛠️ Useful Development Commands

### Run local tests (JVM Fast-Track)
```bash
./gradlew :wgpu4k-native:jvmTest
```

### Run all tests (All targets)
On macOS, GPU tests need booted iOS simulators with access to Metal services.
The helper selects available devices dynamically; Gradle runs them without
`simctl --standalone` (which makes Metal return a null device).

```bash
python3 scripts/boot-apple-simulators.py
set -a
source build/apple-simulators.env
set +a
./gradlew allTests
```

### Adapter-dependent tests

GPU tests use the standard Gradle test tasks. Backend selection (`WGPU_TEST_BACKEND`)
and strict adapter requirements (`WGPU_REQUIRE_ADAPTER`) are documented in
[adapter configuration and non-execution policy](docs/docs/acid-tests-verification.md#adapter-configuration).

### Published acid suite

`:wgpu4k-acid-tests` runs the published Graphiks registry unchanged, independently
of the binding. See [Acid-suite validation](docs/docs/acid-tests-verification.md)
([Français](docs/docs/acid-tests-verification.fr.md)) for commands, coverage,
reports and limitations.

### Generate Gradle Wrapper
```bash
gradle wrapper
```

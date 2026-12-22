# Native wgpu binding

`wgpu4k-native` is the low-level binding to [wgpu-native](https://github.com/Graphiks-org/wgpu-packer),
the WebGPU implementation served by the Graphiks wgpu-packer prebuilds. It exposes the raw C API
(`wgpu.h` — the packer's single consumer header: `webgpu.h` plus everything the packer adds
natively — logging hooks, device poll, native Metal interop, ray tracing, mesh pipelines,
immediates, external textures, internal counters and the native extras structs) in the package
`org.graphiks.wgpu.native` and depends only on
[kffi](https://central.sonatype.com/artifact/org.graphiks.kffi/kffi); it does **not**
depend on the higher-level `webgpu-api` module.

## Layers

| Layer | Location | Role |
| --- | --- | --- |
| Raw C API | `wgpu4k-native/generated/src` | kextract output; never edited by hand |
| JVM bootstrap | generated `KextractNativeBootstrap` | extracts and loads the bundled shared library |
| Kotlin/Native cinterop | `wgpu4k-native/src/nativeInterop/cinterop/wgpu.def` | internal `webgpu.native` package bound from `wgpu.h`, linked against the static library |

The generated sources are versioned. Ordinary compilation consumes them and never
runs kextract.

## Generation

Inputs are pinned:

- `bindings/wgpu.lock.json` — the wgpu-packer release `v31.0.1.1` (wgpu crates
  `31.0.1`, `webgpu.h` headers revision `2023-11-01`) and the SHA-256 of each archive.
- `bindings/kextract.version` — the kextract commit used to generate.
- `bindings/callback-bindings.yml` — the validated callback contracts.

Reproduce the generated sources with:

```bash
bash scripts/generate-wgpu-bindings.sh
```

The script builds the pinned kextract in a dedicated, git-ignored checkout, then
regenerates into `wgpu4k-native/build/regenerated/src`. Review that diff and promote
it into `wgpu4k-native/generated/src`. `:wgpu4k-native:generateBindingsFromHeader`
is never part of the ordinary compile graph.

## Native libraries

`./gradlew :wgpu4k-native:prepareWgpu` downloads, verifies and extracts the packer
archives under `wgpu4k-native/build/native/<target>/<linkage>/`. Verification is
two-layered: the release `SHA256SUMS` must match the lock's per-archive hashes,
and each extracted archive must carry a `manifest.json` whose wgpu crates version,
headers revision, Kotlin target, linkage and per-artifact hashes agree with the
lock. Extraction refuses absolute
paths, traversal, non file/directory entries, checksum drift and manifest
inconsistency.

- **JVM** links the shared library at runtime. The verified bundles ship in the JAR:
  `darwin-aarch64/libwgpu_packer.dylib`, `linux-x86-64/libwgpu_packer.so`,
  `linux-aarch64/libwgpu_packer.so` and `win32-x86-64/wgpu_packer.dll`. The
  generated bootstrap verifies their SHA-256 and extracts them to a cache directory.
  Run with `--enable-native-access=ALL-UNNAMED`.
- **Kotlin/Native** links the static library (`libwgpu_packer.a`) plus the platform
  system libraries: the Apple frameworks (`Metal`, `Foundation`, `CoreGraphics`,
  `QuartzCore`, `IOKit`, `IOSurface`) for macOS and iOS (device + ARM64 simulator),
  or Linux `-lpthread -ldl -lm`. On Linux x64 the shared ELF is packaged into a
  relocatable cinterop carrier instead of a checkout path.
- **Linux carrier** — `prepareLinuxWgpuCarrier` builds (or verifies, with
  `-Pwgpu.nativeBundle.linuxX64`) the relocatable Linux wgpu cinterop carrier; the
  embedded runtime requires glibc 2.38 and libstdc++ with `GLIBCXX_3.4.32`.
- **Android** — since wgpu-packer v30.0.2.2 the `androidNativeArm64`/`androidNativeX64`
  shared archives ship in the `wgpu4k-native-android` AAR (one `.so` per ABI); the
  toolkit coverage gate requires both.

Not yet available (the packer serves no archives for these targets):

- **tvOS and `iosX64`** — the binding declares no such Kotlin targets anymore.

## Generated layout report

```bash
./gradlew :wgpu4k-native:dumpGeneratedAbi
```

writes sizes, alignments and field offsets from the generated JVM sources to
`wgpu4k-native/build/reports/abi/generated.json`. This report does not independently
verify the layouts against the native C header.

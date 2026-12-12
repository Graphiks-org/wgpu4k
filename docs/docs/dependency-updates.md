# Dependency updates

How to move `:wgpu4k` when the WebGPU contract snapshot or the wgpu-native
release evolves. Two pinned input sides must stay coherent: the Kotlin WebGPU
contract (`webgpu-api` / `webgpu-descriptors`) and the generated wgpu bindings
(`:wgpu4k-native`).

## Pinned inputs

| Input | Pins |
| --- | --- |
| `bindings/wgpu.lock.json` | the wgpu-packer release (`v30.0.2.2`, wgpu crates `30.0.2`, `webgpu.h` headers revision, per-archive SHA-256) served to both kextract and the prebuilt libraries |
| `bindings/kextract.version` | the kextract commit that generated `org.graphiks.wgpu.native` |
| `bindings/callback-bindings.yml` | the validated callback contracts kextract emits |
| Gradle | `org.graphiks:webgpu-api:0.1.0-SNAPSHOT`, `org.graphiks:webgpu-descriptors:0.1.0-SNAPSHOT` (the contract), `org.graphiks:suite-acid-tests:0.1.0-SNAPSHOT` (test scope) |

The resolved snapshot is what the backend compiles against — the sources jars
in the Gradle cache, not a master clone.

## Coordinating a snapshot evolution

When the contract artifacts or the generated bindings move:

```bash
./gradlew --refresh-dependencies :wgpu4k:compileKotlinJvm :wgpu4k:jvmTest
WGPU_REQUIRE_ADAPTER=1 ./gradlew :wgpu4k:jvmTest
```

The first command re-resolves the snapshots and runs unit and adapter-dependent
tests. The second requires an adapter: GPU tests must execute rather than report
unavailability. Finish with the other targets:

```bash
WGPU_REQUIRE_ADAPTER=1 ./gradlew :wgpu4k:macosArm64Test
./gradlew :wgpu4k:compileKotlinLinuxX64
```

(The Linux test binaries link only on a Linux host; `compileKotlinLinuxX64` is
the achievable Linux gate elsewhere — see `wgpu4k/build.gradle.kts`.)

## When a symbol gap appears

A resolved snapshot can name a member the pinned wgpu-native release does not serve —
or the generated bindings can expose a native symbol the contract does not
model. **A symbol gap is an upstream increment, never a local stub:**

1. open the increment upstream — the WebGPU contract snapshot (webgpu-api /
   webgpu-descriptors) and/or the wgpu prebuild (`wgpu.lock.json`,
   `kextract.version` through the wgpu-packer pipeline);
2. regenerate the bindings and consume the new snapshot/release;
3. re-run the gates above.

No mandatory method of the resolved contract may be postponed as
"unsupported" to keep a report green: the backend implements every member the
snapshot defines, and a member that cannot be served is a coordination bug to
fix upstream, not a local decision. The accepted-and-ignored fields (documented
in the mappers, e.g. the spec-deprecated `xrCompatible` hint or the
compilation hints with no engine counterpart) are exactly that — documented
consumption decisions, not postponed methods.

# Stacked layers vs one shared texture — measurement report

## Question

For multi-view GPU compositing (presenting N GPU-backed views every frame), what does each strategy cost per frame on a real host?

- **A — stacked layers:** N independent view textures; the whole scene is rendered into each one every frame (N render passes).
- **B1 — shared texture + compose:** the scene renders once into a shared texture; each view then gets a fullscreen compose *draw* pass sampling the shared texture (N+1 render passes).
- **B2 — shared texture + copy:** the scene renders once; each view gets a `copyTextureToTexture` blit (N+1 passes + N blits).

This measures the per-frame cost of *producing* N view textures. It does **not** model present/swapchain/compositor costs (see caveats).

## Environment

| | |
|---|---|
| Host | macOS 27.2.1, Apple M2 Max (real Metal) |
| Binding | wgpu4k @ `e5cba8e` (wgpu-native 30 rewrite), JVM target (macosArm64) |
| Adapter | `device=Apple M2 Max`, fallback=false (native-reported vendor/architecture fields empty) |
| Harness | `bench/` Gradle module (this directory), public `org.graphiks.wgpu` API only |

## Harness design

One device, one queue, one command encoder per frame, one submit per frame.

- **Scene:** 400 instanced textured quads over an 800×600 RGBA8Unorm target. Each quad has its own center, size, rotation phase and RGBA tint; a per-frame time uniform (one `queue.writeBuffer` on a 64-deep ring) rotates all quads. Alpha blending enabled. Fragment samples a 64×64 alpha-varying checker texture so blending does real work. Identical scene for all approaches.
- **A:** one render pass per layer texture (clear + `draw(6, 400)` instanced).
- **B1:** one scene pass into the shared texture, then one compose pass per layer (fullscreen triangle sampling the shared texture, src-over blend, `loadOp=Load`).
- **B2:** one scene pass, then `encoder.copyTextureToTexture(shared, layer, 800×600)` per layer.
- Layer textures persist across frames (the real design acquires per frame; acquire/present is out of scope).
- Event pump: a dedicated thread drives `WgpuContext.processEvents()` (the binding is caller-progressed); the measured thread never pumps.

### Protocol

Per config (approach × N ∈ {2, 4, 8}):

- **sync mode:** submit then wait `queue.onSubmittedWorkDone()` every frame — per-frame round trip.
- **pipelined mode:** submit and keep going; a full drain every 32 frames outside the timed window — throughput frame time (encode + submit).
- **gpu mode:** render-pass timestamp pairs over 60 frames, resolved once, read back once.

Warmup 60 frames, measured 300 frames, 3 repeats; the summary pools all repeats (900 samples per row). Per-repeat medians were stable (typically within ±0.02 ms; raw log in `raw-run-2026-12-09.log`).

## Numbers

Wall clock per frame (pooled 900 frames per row, milliseconds):

| approach | N | sync median | sync p95 | pipelined median | pipelined p95 |
|---|---|---|---|---|---|
| A layers | 2 | 0.624 | 1.094 | 0.068 | 0.118 |
| A layers | 4 | 0.748 | 1.241 | 0.092 | 0.161 |
| A layers | 8 | 0.899 | 1.477 | 0.151 | 0.233 |
| B1 shared+compose | 2 | 0.492 | 0.596 | 0.068 | 0.103 |
| B1 shared+compose | 4 | 0.592 | 0.839 | 0.098 | 0.143 |
| B1 shared+compose | 8 | 0.818 | 1.025 | 0.156 | 0.226 |
| B2 shared+copy | 2 | 0.410 | 0.594 | 0.052 | 0.082 |
| B2 shared+copy | 4 | 0.408 | 0.572 | 0.054 | 0.080 |
| B2 shared+copy | 8 | 0.407 | 0.806 | 0.064 | 0.092 |

GPU time from render-pass timestamps (60 frames per config, µs per frame; copies carry no timestamps):

| approach | N | scene pass | per-view passes | total |
|---|---|---|---|---|
| A layers | 2 | 43.3 ×2 | — | **76.6** |
| A layers | 4 | 27.8 ×4 | — | **101.6** |
| A layers | 8 | 20.4 ×8 | — | **192.4** |
| B1 shared+compose | 2 | 37.6 | compose 29.7 ×2 | **97.0** |
| B1 shared+compose | 4 | 30.5 | compose 27.1 ×4 | **139.1** |
| B1 shared+compose | 8 | 35.2 | compose 26.5 ×8 | **247.1** |
| B2 shared+copy | 2 | 27.4 | blits unmeasured | (27.4) |
| B2 shared+copy | 4 | 26.2 | blits unmeasured | (26.2) |
| B2 shared+copy | 8 | 29.7 | blits unmeasured | (29.7) |

Note the per-pass scene time in A *falls* as N grows (43 µs → 20 µs): the GPU overlaps passes across the frame; the per-frame total still grows linearly.

## What the numbers suggest for the "single producer + fence" shared-context design

1. **Only B2 is flat in N.** Sync median stays at ~0.41 ms for N = 2, 4, 8; pipelined grows 0.052 → 0.064 ms. An 800×600 RGBA8 blit (~1.9 MB) is microseconds on this GPU — additional views are effectively free GPU-side. A single producer that renders once and fans out fenced blits per view scales with the *number of views* only through trivial encode work.
2. **A grows linearly, and the slope is real.** Pipelined (pure encode+submit) grows 0.068 → 0.151 ms from N=2 to 8; GPU frame time 77 → 192 µs. Each extra stacked layer re-renders the whole scene.
3. **Compose draw passes (B1) do not beat re-rendering.** A fullscreen textured, blended pass costs about the same as the scene pass itself (26–30 µs vs 20–43 µs), so B1 pays N+1 fullscreen passes where A pays N, and its GPU time is the *worst* of the three at every N. Sharing via draw-compose only saves the per-view draw-call encode, which the numbers show is negligible at 400 quads. Draw-compose becomes attractive only when the per-view output must differ (scale/crop/tint per view) or when the scene is far more expensive than a fullscreen pass.
4. **The queue round trip dominates.** Even at N=2, the sync floor (~0.41–0.49 ms) is larger than all measured GPU work combined (≤ 0.25 ms). That floor is the binding's caller-driven completion mechanics (`onSubmittedWorkDone` settled by `processEvents` polling), i.e. the fence mechanics themselves — not GPU work. A single-producer design should avoid one queue round trip per frame and pace by present/swap semantics instead; against a 120 Hz frame budget (8.3 ms) even the 0.4 ms round trip is only ~5%.
5. **Practical read:** present N views by rendering the scene once into a shared texture and blitting per view (`copyTextureToTexture`), with per-view scaling/cropping done by blit regions where possible. Reserve draw-compose for views that genuinely need per-view transformations the blit cannot express.

## Caveats — what this harness does NOT model

- **Present/swapchain costs.** No `CAMetalLayer`, no surface acquire/present, no WindowServer composition. The real "stacked layers" design pays a present per layer per frame; the real shared design pays present per layer too, on top of these numbers. This bench isolates the produce-N-textures cost only.
- **Multiple windows vs one window.** All N "views" are textures on one device in one process-wide frame submission. Multi-window present pacing, per-window vsync and cross-window scheduling are unmodeled.
- **Display refresh / back-pressure.** Pipelined mode only drains every 32 frames; there is no vsync-like pacing, so pipelined numbers are throughput, not present-paced frame time.
- **Round-trip latency floor.** Sync mode waits on `onSubmittedWorkDone`, settled by a 50 µs polling event pump; that adds ~0.1–0.4 ms of detection latency and is visible as the N-independent floor. It is a latency upper bound for the fence mechanics, not a present-paced reality.
- **GPU time coverage.** Timestamps capture in-pass time only (gaps between passes excluded), over 60 frames in a single run (not 3 repeats), and `copyTextureToTexture` cannot carry timestamps — B2's blit cost is evidenced by the flat sync/pipelined wall clock, not by timestamps.
- **Scene weight.** 400 quads over 800×600 is a light scene for an M2 Max; absolute numbers are tens of microseconds of GPU time. The scaling shape (linear vs flat) transfers better than the absolutes. Heavier scenes shift the A/B crossover toward B.
- **JVM noise.** G1 GC and JIT can add p95 jitter (visible in sync p95s); medians are clean and repeatable.
- **Uniform animation** uses a time uniform with static instance data; per-frame CPU upload cost (one 16-byte `writeBuffer`) is identical across approaches.

## Reproducing

```bash
./gradlew :bench:run            # full protocol (defaults: 800x600, 400 quads, N=2,4,8, 60/300x3)
./gradlew :bench:run --offline  # when network is unavailable; artifacts resolve from local caches
```

Env knobs: `WGPU_BENCH_BACKEND` (Metal|Vulkan), `WGPU_BENCH_SIZES` ("2,4,8"), `WGPU_BENCH_QUADS`, `WGPU_BENCH_WIDTH`, `WGPU_BENCH_HEIGHT`, `WGPU_BENCH_WARMUP`, `WGPU_BENCH_MEASURED`, `WGPU_BENCH_REPEATS`.

Harness: `bench/src/main/kotlin/org/graphiks/bench/LayersBench.kt` (self-contained; library code untouched).

Raw output of the run this report cites: `bench/raw-run-2026-12-09.log`.

*Build note: the run was executed from a byte-identical rsync copy of this worktree (checksum-verified) on the boot volume, because `/Volumes/Cache` was at 100% capacity and could not hold Gradle build state. Sources measured are exactly the sources committed here.*

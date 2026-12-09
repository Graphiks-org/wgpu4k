# wgpu4k demo

A Compose Multiplatform demo rendering the `suite-demos` particle scene through the
`:wgpu4k` backend (wgpu-native: Metal on macOS, D3D12 on Windows, Vulkan on Linux),
with shared Pause/Resume, Reset and particle-count controls.

## Desktop launch

Use JDK 25 and run from the repository root:

```bash
./gradlew :wgpu4k-demo:run
```

## Android

Install Android SDK 37 and NDK 28.2.13676358; set `ANDROID_HOME` to the SDK directory.
Build the app and install it on a running emulator or device:

```bash
./gradlew :wgpu4k-demo-androidApp:assembleDebug
adb install -r wgpu4k-demo/androidApp/build/outputs/apk/debug/androidApp-debug.apk
adb shell am start -n org.graphiks.wgpu.demo.app/.MainActivity
```

The application id/namespace is `org.graphiks.wgpu.demo.app`. The app uses a
Vulkan native surface and the shared Compose controls.

## iOS

On macOS with Xcode installed, open
`wgpu4k-demo/iosApp/Wgpu4kDemo.xcodeproj`, select the `Wgpu4kDemo` scheme and an
ARM64 iOS simulator, then run. The build phase assembles the Kotlin framework.
Device builds require configuring code signing; simulator builds do not.

The app uses a Metal layer and the shared Compose controls. The checked-in
Xcode project can be regenerated with XcodeGen from `iosApp/project.yml`.

## Linux display selection

A nonblank `WAYLAND_DISPLAY` or inherited `WAYLAND_SOCKET` selects native
Wayland. Otherwise `DISPLAY` selects X11. An unusable Wayland connection
is an error; there is no silent fallback to X11.

Linux bridge builds require a C compiler, `pkg-config`, Wayland development
headers, `wayland-scanner`, the stable xdg-shell protocol XML and xkbcommon
development headers. Runtime requires Wayland/xkbcommon libraries, Vulkan
and an appropriate driver. The Gradle build packages the host bridge.

For Linux ARM64 to x64 cross-compilation, install `x86_64-linux-gnu-gcc`,
set `WGPU_WAYLAND_X64_SYSROOT` to a compatible Linux sysroot, and select
`-Pwayland.targets=linuxArm64,linuxX64`.

## Tests

```bash
./gradlew :wgpu4k-demo:test
```

On Linux, run native bridge tests with `:wgpu4k-demo:testWaylandBridge`.
Set `WGPU_DESKTOP_TESTS=1` for live X11 tests or `WGPU_WAYLAND_TESTS=1`
for live Wayland tests in the corresponding graphical session. Without
these opt-ins, live desktop tests do not create native windows.

Known issue: `:wgpu4k-demo:jvmTest` currently hangs at suite teardown — a
pending `onSubmittedWorkDone` never settles on wgpu 30 (pending
packer/wrapper chantier; the wedged stack is archived in the migration
records). CI excludes this suite from root `check`/`jvmTest` runs until
that chantier lands; run individual test classes instead of the whole
suite.

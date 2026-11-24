# Demo: ParticleScene in a desktop window

The `:wgpu4k-demo` module is a macOS and Windows x64 desktop application that opens a real
window and renders the `ParticleScene` from
[`suite-demos`](https://github.com/Graphiks-org/WebGPU/tree/master/suite-demos)
through the `:wgpu4k` backend (wgpu/Metal on macOS, wgpu/D3D12 on Windows).

## Linux X11 native prerequisites

The Linux X11 surface host uses the published `kffi-x11` bindings. Their current
loader requires `libX11.so.6`, `libXext.so.6` and `libXcomposite.so.1`, even though
the demo does not call Composite APIs. On Debian/Ubuntu, install them with
`sudo apt-get install libx11-6 libxext6 libxcomposite1`. A graphical X11/XWayland
session with `DISPLAY` set and a Vulkan-capable driver are also required.
These libraries are not loaded on macOS or Windows paths.

## Run

The demo owns its event-progression coroutine, on its consumer dispatcher.
It starts before adapter/device discovery and stays alive through idle/pause,
surface replacement, readback and `NonCancellable` GPU-awaiting cleanup.
It is joined before synchronous device/adapter closure; pending results are
drained first, then the resulting teardown is explicitly progressed before
context close. The wgpu engine has no implicit device synchronization, and
wgpu4k itself creates no worker or scheduling job: shared-device callers
synchronize externally. See [the usage guide](getting-started.md).

```bash
./gradlew :wgpu4k-demo:run
```

On Windows, use PowerShell with JDK 25 configured in `JAVA_HOME`:

```powershell
.\gradlew.bat :wgpu4k-demo:run
```

Gradle downloads and verifies the pinned wgpu `mingwX64` archive and configures
the external DLL search path for `wgpu_packer.dll`. A graphical session and a
D3D12-compatible GPU are required. Windows' `System32/d3dcompiler_47.dll` is
preloaded before adapter discovery.

A window opens with animated particles.

The floating Compose panel provides **Pause/Resume**, **Reset** and particle
count choices (256, 1024, 4096, 16384, 65536, limited by the GPU). Reset restores
the initial positions and velocities, even while paused. Changing the count
recreates only the scene, not the device or surface. Pause freezes the simulation
but keeps rendering so window resizing still works.

On Windows, Compose controls sit to the left of an opaque Win32 presentation
area. The window uses its standard system title bar and borders.

On macOS, Compose draws transparently above Metal. Its native transparency API requires an
undecorated window: drag the title strip to move it, resize from the edges and use
**Close** to close it. Controls are disabled until initialization completes or
after a fatal error; the diagnostic remains visible in the panel.

## How it works

1. **Window**: Compose Desktop creates the window. Its public `windowHandle`
   provides the `NSWindow` pointer; `kffi-objc` retrieves its content `NSView`.
2. **Metal layer**: a dedicated `CAMetalLayer` is installed below transparent
   Compose children without replacing their backing layer. AppKit work uses a common-mode
   run-loop source so dragging and live resize do not stall rendering. The
   Objective-C bridge uses JVM FFM, with no JNA or native compilation.
3. **Surface**: a wgpu `WGPUSurface` is created over the `CAMetalLayer`
   (`WGPUSurfaceSourceMetalLayer`), configured for `BGRA8Unorm` / `Fifo` and
   resized to the window's physical pixel dimensions, including Retina scaling.
4. **Render loop**: each frame acquires the surface texture, encodes the
   `ParticleScene` (compute pass + render pass), submits, and presents.

On Windows, `windowHandle` provides the parent HWND. The demo owns a separate
Win32 child HWND created on the AWT EDT, and creates a wgpu surface using
`WGPUSurfaceSourceWindowsHWND` and the process HINSTANCE. Compose layout and
`GetClientRect` provide physical pixel dimensions. A Swing timer drains the
child's Win32 message queue on the EDT, including during GPU initialization and
waits. Win32 calls use JVM FFM;
the wgpu render loop and acquired-texture lifecycle are shared with macOS.

To build a standalone distribution with its Windows DLLs and launcher:

```powershell
.\gradlew.bat :wgpu4k-demo:installDist
.\wgpu4k-demo\build\install\wgpu4k-demo\bin\wgpu4k-demo.bat
```

The surface lives entirely inside the demo module: `:wgpu4k` only exposes
three minimal "platform integrator" accessors (`WgpuContext.nativeBridge()`,
`WgpuDevice.nativeHandle()`, `WgpuAdapter.nativeHandle()`) — no public
`GPUSurface` API.

## Tests

```bash
./gradlew :wgpu4k-demo:test
```

On Windows: `.\gradlew.bat :wgpu4k-demo:test`. The integration test opens a real
window and checks presentation, pause/resume, reset, count changes and resizing.
A separate host test checks posted-message processing without a GPU render loop.

On macOS, the tests verify layer preservation, AppKit dispatch during mouse
tracking, resizing and resource cleanup. An integration test opens a real
Compose window and checks successful frame presentation, physical pixel sizes
and early-close cancellation, plus live pause/reset/count changes; these tests require a graphical session. Visible
particles and uninterrupted animation during dragging are also checked manually.

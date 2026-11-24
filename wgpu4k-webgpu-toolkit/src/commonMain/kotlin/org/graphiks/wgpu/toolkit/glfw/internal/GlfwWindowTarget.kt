package org.graphiks.wgpu.toolkit.glfw.internal

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import org.graphiks.wgpu.toolkit.glfw.WgpuWindowEvent
import org.graphiks.wgpu.toolkit.surface.WgpuTargetRetention
import org.graphiks.wgpu.toolkit.surface.WgpuTargetState
import org.graphiks.wgpu.toolkit.surface.PixelExtent

/**
 * Window-target machinery shared by every GLFW backend: target states, reference counting,
 * the event sink and one callback-application helper per GLFW callback. Platform backends
 * subclass this and add only their platform surface-target construction.
 *
 * The [onRetain]/[onRetire] hooks run inside [retention] around each reference-count change;
 * the JVM Cocoa target passes its CFRetain/CFRelease msgSend pair through them, the native
 * targets pass none (their platform layer applies its own references).
 */
internal open class GlfwWindowTarget(
    extent: PixelExtent,
    private val onRetain: suspend () -> Unit = {},
    private val onRetire: suspend () -> Unit = {},
) {
    val states = MutableStateFlow(WgpuTargetState.fresh(extent, true))
    private val references = MutableStateFlow(0)
    var sink: (WgpuWindowEvent) -> Unit = {}

    fun event(event: WgpuWindowEvent) = sink(event)
    fun resize(extent: PixelExtent) { states.value = states.value.copy(extent = extent) }
    fun invalidate() { states.value = states.value.copy(available = false) }
    suspend fun awaitRetirement() { invalidate(); references.first { it == 0 } }

    val retention: WgpuTargetRetention = object : WgpuTargetRetention {
        override suspend fun retain() { onRetain(); references.value++ }
        override suspend fun retire() {
            check(references.value > 0)
            onRetire()
            references.value--
        }
    }

    /** Framebuffer-size callback: the extent change reaches both the target states and the sink. */
    fun onResized(width: Int, height: Int) {
        val extent = PixelExtent(width.coerceAtLeast(0), height.coerceAtLeast(0))
        resize(extent)
        event(WgpuWindowEvent.Resized(extent))
    }

    /** Window-close button callback: the one backend path that emits the terminal [WgpuWindowEvent.CloseRequested]. */
    fun onClose() { invalidate(); event(WgpuWindowEvent.CloseRequested) }

    fun onKey(key: Int, scanCode: Int, action: Int, modifiers: Int) =
        event(WgpuWindowEvent.Key(key, scanCode, action, modifiers))

    /** Character input for the key that produced it; the platform reports it after the key press. */
    fun onChar(text: String) =
        event(WgpuWindowEvent.Key(key = 0, scanCode = 0, action = 1, modifiers = 0, text = text))

    fun onPointerMoved(x: Double, y: Double) = event(WgpuWindowEvent.PointerMoved(x, y))
    fun onPointerEntered(x: Double, y: Double) = event(WgpuWindowEvent.PointerMoved(x, y))
    fun onPointerExited() = event(WgpuWindowEvent.PointerExited)
    fun onPointerButton(button: Int, action: Int, modifiers: Int) =
        event(WgpuWindowEvent.PointerButton(button, action, modifiers))

    fun onScroll(x: Double, y: Double) = event(WgpuWindowEvent.Scroll(x, y))
    fun onFocus(focused: Boolean) = event(WgpuWindowEvent.FocusChanged(focused))
}

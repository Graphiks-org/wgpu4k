# JNI names in android_window.c must survive consumer R8 shrinking/obfuscation.
-keep,allowoptimization class org.graphiks.wgpu.toolkit.surface.AndroidNativeWindow {
    native <methods>;
}

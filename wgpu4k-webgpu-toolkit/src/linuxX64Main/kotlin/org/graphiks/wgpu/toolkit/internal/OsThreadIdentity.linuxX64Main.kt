package org.graphiks.wgpu.toolkit.internal

import platform.posix.pthread_self

internal actual fun currentOsThreadId(): ULong = pthread_self()

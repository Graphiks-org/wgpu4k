package org.graphiks.wgpu.toolkit.examples.triangle

import org.graphiks.wgpu.toolkit.examples.launchTriangleExample

fun main(args: Array<String>) { launchTriangleExample(args.firstOrNull()?.toInt() ?: 0) }

package org.graphiks.wgpu.toolkit.surface

import kotlinx.coroutines.CoroutineDispatcher
import org.graphiks.wgpu.toolkit.WgpuExecutionOwner

/** A caller-owned, runnable platform thread. Retention may suspend while awaiting platform acknowledgement. */
interface WgpuPlatformOwner {
    suspend fun <T> onOwner(block: suspend () -> T): T

    companion object {
        fun fromExecutionOwner(owner: WgpuExecutionOwner): WgpuPlatformOwner = object : WgpuPlatformOwner {
            override suspend fun <T> onOwner(block: suspend () -> T): T = owner.run { block() }
        }
        /** The dispatcher must stay pinned to one OS thread throughout its lifetime. */
        fun fromDispatcher(dispatcher: CoroutineDispatcher): WgpuPlatformOwner =
            fromExecutionOwner(WgpuExecutionOwner.borrow(dispatcher))
    }
}

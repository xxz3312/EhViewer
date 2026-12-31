package com.hippo.ehviewer.util

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first

/**
 * A bounded, cancellation-safe gate with live priorities. Existing holders
 * finish normally; only waiting work is reordered. Equal priorities are FIFO.
 */
internal class ReaderPriorityGate(private val permits: Int) {
    private class Waiter(val priority: () -> Int)

    private val lock = Any()
    private val waiting = mutableListOf<Waiter>()
    private val revision = MutableStateFlow(0L)
    private var running = 0

    init {
        require(permits > 0)
    }

    fun prioritiesChanged() = synchronized(lock) {
        revision.value++
    }

    suspend fun <T> withPermit(priority: () -> Int, block: suspend () -> T): T {
        val waiter = Waiter(priority)
        var acquired = false
        synchronized(lock) {
            waiting.add(waiter)
            revision.value++
        }
        try {
            while (!acquired) {
                currentCoroutineContext().ensureActive()
                val observed = synchronized(lock) {
                    if (running < permits && waiting.minByOrNull { it.priority() } === waiter) {
                        waiting.remove(waiter)
                        running++
                        acquired = true
                        revision.value++
                    }
                    revision.value
                }
                if (!acquired) revision.first { it != observed }
            }
            currentCoroutineContext().ensureActive()
            return block()
        } finally {
            synchronized(lock) {
                if (acquired) {
                    running--
                } else {
                    waiting.remove(waiter)
                }
                revision.value++
            }
        }
    }
}

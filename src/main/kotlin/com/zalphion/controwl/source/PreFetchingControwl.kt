package com.zalphion.controwl.source

import com.zalphion.controwl.Controwl
import com.zalphion.controwl.dto.ApplicationDto
import com.zalphion.controwl.lib.asResultOr
import com.zalphion.controwl.lib.catching
import org.slf4j.LoggerFactory
import java.time.Duration
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

class PreFetchingControwl @JvmOverloads constructor(
    private val inner: Controwl,
    refreshInterval: Duration = Duration.ofSeconds(10),
    private val retryInterval: Duration = Duration.ofSeconds(1),
    private val scheduler: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor { runnable ->
        val thread = Executors.defaultThreadFactory().newThread(runnable)
        thread.setDaemon(true) // ensure executor doesn't keep the application alive
        thread
    }
): Controwl {
    private val cache = AtomicReference<ApplicationDto?>()
    private val logger = LoggerFactory.getLogger(javaClass)

    init {
        scheduler.scheduleWithFixedDelay(::fetchNow,
            0, refreshInterval.toMillis(),
            TimeUnit.MILLISECONDS
        )
    }

    override fun getBundle() = catching {
        cache.get().asResultOr { IllegalStateException("A bundle has not yet been successfully fetched") }
    }

    fun shutdown() = scheduler.shutdown()

    private fun fetchNow() {
        if (scheduler.isShutdown) return

        try {
            inner.getBundle().peek { value ->
                val previous = cache.getAndSet(value)
                if (previous == null) {
                    logger.debug("Ready")
                } else {
                    logger.trace("Refreshed")
                }
                if (logger.isTraceEnabled) {
                    logger.trace(value.toString())
                }
            }.peekFailure { error ->
                logger.warn("Error refreshing SDK Bundle", error)
                if (cache.get() == null && !scheduler.isShutdown) {
                    scheduler.schedule(::fetchNow, retryInterval.toMillis(), TimeUnit.MILLISECONDS)
                }
            }
        } catch (e: Exception) {
            logger.warn("Error refreshing SDK Bundle", e)
        }
    }
}
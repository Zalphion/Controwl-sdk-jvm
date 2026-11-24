package com.zalphion.featurecontrol.source;

import com.zalphion.featurecontrol.dto.ApplicationDto;
import com.zalphion.featurecontrol.lib.Result;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public class PreFetchingApplicationSource extends ApplicationSource {
    private final @NonNull ApplicationSource inner;
    private final @NonNull Duration retryInterval;
    private final @NonNull ScheduledExecutorService scheduler;

    private final AtomicReference<ApplicationDto> cache = new AtomicReference<>();
    private final Logger logger = LoggerFactory.getLogger(getClass());

    public PreFetchingApplicationSource(@NonNull ApplicationSource inner) {
        this(inner, Duration.ofSeconds(10), Duration.ofSeconds(1), Executors.newSingleThreadScheduledExecutor(runnable -> {
            var thread = Executors.defaultThreadFactory().newThread(runnable);
            thread.setDaemon(true); // ensure executor doesn't keep the application alive
            return thread;
        }));
    }

    public PreFetchingApplicationSource(
            @NonNull ApplicationSource inner,
            @NonNull Duration refreshInterval,
            @NonNull Duration retryInterval,
            @NonNull ScheduledExecutorService scheduler
    ) {
        this.inner = inner;
        this.retryInterval = retryInterval;
        this.scheduler = scheduler;

        scheduler.scheduleWithFixedDelay(this::fetchNow, 0, refreshInterval.toMillis(), TimeUnit.MILLISECONDS);
    }

    @Override
    protected @NonNull Result<ApplicationDto> getInternal() {
        return Result.successOr(cache.get(), () -> "A bundle has not yet been successfully fetched");
    }

    @Override
    public void shutdown() {
        scheduler.shutdown();
        inner.shutdown();
    }

    private void fetchNow() {
        if (scheduler.isShutdown()) return;

        try {
            inner.get().peek(value -> {
                var previous = cache.getAndSet(value);
                if (previous == null) {
                    logger.debug("Ready");
                } else {
                    logger.trace("Refreshed");
                }
            }).peekFailure(message -> {
                logger.warn(message);
                    if (cache.get() == null && !scheduler.isShutdown()) {
                        scheduler.schedule(this::fetchNow, retryInterval.toMillis(), TimeUnit.MILLISECONDS);
                    }
            });
        } catch (RuntimeException e) {
            logger.warn("Error refreshing SDK Bundle", e);
        }
    }
}
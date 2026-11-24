package com.zalphion.featurecontrol.source;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.*;

class SimpleScheduleTask<T> implements ScheduledFuture<T> {
    private final @NonNull Instant clock;
    private final @NonNull Callable<T> callable;
    private final @Nullable Duration period;
    private final @NonNull Instant timeToRun;

    public SimpleScheduleTask(@NonNull Instant clock, @NonNull Callable<T> callable, @Nullable Duration period, @NonNull Instant timeToRun) {
        this.clock = clock;
        this.callable = callable;
        this.period = period;
        this.timeToRun = timeToRun;
    }

    private boolean isCancelled = false, isDone = false;
    private T result = null;
    private Throwable error = null;

    public SimpleScheduleTask(
            @NonNull Instant clock,
            @NonNull Callable<T> callable,
            @NonNull Instant timeToRun,
            @Nullable Duration period
    ) {
        this.clock = clock;
        this.callable = callable;
        this.period = period;
        this.timeToRun = timeToRun;

        if (period != null && period.compareTo(Duration.ZERO) <= 0) {
            throw new IllegalArgumentException("period/rate must be > 0");
        }
    }

    public boolean isPeriodic() {
        return period != null;
    }

    public @NonNull Instant getTimeToRun() {
        return timeToRun;
    }

    public long getDelay(@NonNull TimeUnit unit) {
        return unit.convert(timeToRun.toEpochMilli() - clock.toEpochMilli(), TimeUnit.MILLISECONDS);
    }

    @Override
    public boolean isCancelled() {
        return isCancelled;
    }

    @Override
    public boolean isDone() {
        return isDone;
    }

    @Override
    public int compareTo(@NonNull Delayed o) {
        throw new UnsupportedOperationException("james didn't write");
    }

    @Override
    public boolean cancel(boolean mayInterruptIfRunning) {
        if (isDone) {
            return false;
        }
        isCancelled = true;
        return true;
    }

    @Override
    public T get() throws ExecutionException {
        if (isCancelled) throw new CancellationException("get() on cancelled task");
        if (error != null) throw new ExecutionException(error);
        if (isDone) return result;
        throw new UnsupportedOperationException("task not scheduled to run for another " + Duration.between(timeToRun, clock));
    }

    @Override
    public T get(long timeout, @NonNull TimeUnit unit) throws ExecutionException {
        return get();
    }

    public boolean execute() {
        try {
            if (!isCancelled) {
                result = callable.call();
            }
            return true;
        } catch (Exception e) {
            error = e;
            return false;
        } finally {
            isDone = true;
        }
    }

    public SimpleScheduleTask<T> atNextExecutionTimeAfter(@NonNull Instant clock) {
        Objects.requireNonNull(period);
        return new SimpleScheduleTask<>(clock, callable, period, clock.plus(period));
    }
}
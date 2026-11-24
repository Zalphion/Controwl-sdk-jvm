package com.zalphion.featurecontrol.source;

import com.zalphion.featurecontrol.FeatureFlag;
import com.zalphion.featurecontrol.dto.ApplicationDto;
import com.zalphion.featurecontrol.lib.Result;
import com.zalphion.featurecontrol.ApplicationProperty;
import org.jspecify.annotations.NonNull;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.ScheduledExecutorService;
import java.util.function.Function;
import java.util.function.Supplier;

public abstract class ApplicationSource {

    abstract void shutdown();

    protected abstract @NonNull Result<ApplicationDto> getInternal() throws Exception;

    public @NonNull Result<ApplicationDto> get() {
        try {
            return getInternal();
        } catch (Exception e) {
            return Result.failure(Optional.ofNullable(e.getMessage()).orElse("Unknown error"));
        }
    }

    /*
     * Properties
     */

    public <T> @NonNull ApplicationProperty<T> property(
            @NonNull String name,
            @NonNull Function<@NonNull String, @NonNull T> parseValue,
            @NonNull Supplier<@NonNull T> defaultValue
    ) {
        var logger = LoggerFactory.getLogger(ApplicationSource.class);
        return () -> get()
                .flatMap(source -> Result.successOr(source.properties().get(name), () -> "Property '" + name + "' not found in source"))
                .map(parseValue)
                .peekFailure(logger::trace)
                .recover(err -> defaultValue.get());
    }

    public <T> @NonNull ApplicationProperty<T> property(
            @NonNull String name,
            @NonNull Function<@NonNull String, @NonNull T> parseValue,
            @NonNull T defaultValue
    ) {
        return property(name, parseValue, (Supplier<T>) () -> defaultValue);
    }

    public @NonNull ApplicationProperty<String> property(
            @NonNull String name,
            @NonNull Supplier<String> defaultValue
    ) {
        return property(name, Function.identity(), defaultValue);
    }

    public @NonNull ApplicationProperty<String> property(
            @NonNull String name,
            @NonNull String defaultValue
    ) {
        return property(name, () -> defaultValue);
    }

    /*
     * Flags
     */

    public @NonNull FeatureFlag flag(
            @NonNull String name,
            @NonNull String defaultVariant
    ) {
        return flag(name, subject -> defaultVariant);
    }

    public @NonNull FeatureFlag flag(
            @NonNull String name,
            @NonNull Function<@NonNull String, @NonNull String> getDefaultVariant
    ) {
        var logger = LoggerFactory.getLogger(ApplicationSource.class);
        return subject -> get()
                .flatMap(source -> Result.successOr(source.flags().get(name), () -> "Flag '" + name + "' not found in source"))
                .flatMap(def -> FlagEvaluator.evaluate(def, subject))
                .peekFailure(logger::trace)
                .recover(getDefaultVariant);
    }

    /*
     * Pre-fetching
     */

    public @NonNull PreFetchingApplicationSource preFetching() {
        return new PreFetchingApplicationSource(this);
    }

    public @NonNull PreFetchingApplicationSource preFetching(
            @NonNull Duration refreshInterval,
            @NonNull Duration retryInterval,
            @NonNull ScheduledExecutorService scheduler
    ) {
        return new PreFetchingApplicationSource(this, refreshInterval, retryInterval, scheduler);
    }
}
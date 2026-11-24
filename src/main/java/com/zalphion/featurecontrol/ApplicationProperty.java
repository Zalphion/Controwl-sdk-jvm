package com.zalphion.featurecontrol;

import org.jspecify.annotations.NonNull;

import java.util.function.Supplier;

@FunctionalInterface
public interface ApplicationProperty<T> {
    @NonNull T getValue();

    static @NonNull <T> ApplicationProperty<T> create(@NonNull T value) {
        return () -> value;
    }

    static @NonNull <T> ApplicationProperty<T> create(
            @NonNull Supplier<@NonNull T> supplier
    ) {
        return supplier::get;
    }

    // TODO subscribe
}

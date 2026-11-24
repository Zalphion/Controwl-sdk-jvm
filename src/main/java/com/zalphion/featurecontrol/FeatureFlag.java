package com.zalphion.featurecontrol;

import org.jspecify.annotations.NonNull;

import java.util.Optional;
import java.util.function.Function;

public interface FeatureFlag {
    @NonNull String getVariant(@NonNull Subject subject);

    default @NonNull String getVariant(@NonNull String subjectId) {
        return getVariant(Subject.of(subjectId));
    }

    static @NonNull FeatureFlag create(@NonNull String variant) {
        return create(s -> variant);
    }

    static @NonNull FeatureFlag create(
            @NonNull Function<@NonNull Subject, String> getVariantOrNull,
            @NonNull String defaultVariant
    ) {
        return subject -> Optional.ofNullable(getVariantOrNull.apply(subject)).orElse(defaultVariant);
    }

    static @NonNull FeatureFlag create(
            @NonNull Function<@NonNull Subject, @NonNull String> getVariant
    ) {
        return getVariant::apply;
    }
}

package com.zalphion.featurecontrol;

import org.jspecify.annotations.NonNull;

import java.util.Optional;
import java.util.function.Function;

public interface FeatureFlag {
    @NonNull String getVariant(@NonNull Subject subject);

    default @NonNull String getVariant(@NonNull @lombok.NonNull String subjectId) {
        return getVariant(Subject.of(subjectId));
    }

    static @NonNull FeatureFlag create(@NonNull @lombok.NonNull String variant) {
        return create(s -> variant);
    }

    static @NonNull FeatureFlag create(
            @NonNull @lombok.NonNull Function<@NonNull @lombok.NonNull Subject, String> getVariantOrNull,
            @NonNull @lombok.NonNull String defaultVariant
    ) {
        return subject -> Optional.ofNullable(getVariantOrNull.apply(subject)).orElse(defaultVariant);
    }

    static @NonNull FeatureFlag create(
            @NonNull @lombok.NonNull Function<@NonNull @lombok.NonNull Subject, @NonNull @lombok.NonNull String> getVariant
    ) {
        return getVariant::apply;
    }
}

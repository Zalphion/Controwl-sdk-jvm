package com.zalphion.featurecontrol.dto.audience;

import org.jspecify.annotations.NonNull;

public record BucketDto(
        @NonNull @lombok.NonNull String variantName,
        int threshold
) {
}

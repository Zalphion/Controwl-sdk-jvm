package com.zalphion.featurecontrol.dto;

import com.zalphion.featurecontrol.dto.audience.AudienceDto;
import org.jspecify.annotations.NonNull;

import java.util.*;

public record FlagDto(
    @NonNull Map<@NonNull String, @NonNull String> overrides,
    @NonNull List<@NonNull AudienceDto> audiences,
    @NonNull String saltBase64
) {
    public static Builder builder(String saltBase64) {
        return new Builder(saltBase64);
    }

    public static class Builder {
        private final Map<String, String> overrides = new HashMap<>();
        private final List<AudienceDto> audiences = new ArrayList<>();
        private final String saltBase64;

        private Builder(@NonNull String saltBase64) {
            this.saltBase64 = saltBase64;
        }

        public Builder override(@NonNull String subjectId, @NonNull String variantName) {
            overrides.put(subjectId, variantName);
            return this;
        }

        public Builder overrides(@NonNull Map<@NonNull String, @NonNull String> overrides) {
            this.overrides.putAll(overrides);
            return this;
        }

        public Builder audience(@NonNull AudienceDto audience) {
            this.audiences.add(audience);
            return this;
        }

        public Builder audiences(@NonNull Collection<@NonNull AudienceDto> audiences) {
            this.audiences.addAll(audiences);
            return this;
        }

        public FlagDto build() {
            return new FlagDto(overrides, audiences, saltBase64);
        }
    }
}

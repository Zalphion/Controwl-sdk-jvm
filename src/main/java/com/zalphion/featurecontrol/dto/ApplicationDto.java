package com.zalphion.featurecontrol.dto;

import com.zalphion.featurecontrol.source.ApplicationSource;
import com.zalphion.featurecontrol.source.StaticApplicationSource;
import org.jspecify.annotations.NonNull;

import java.util.HashMap;
import java.util.Map;

public record ApplicationDto(
    @NonNull @lombok.NonNull Map<@NonNull String, String> properties,
    @NonNull @lombok.NonNull Map<@NonNull String, FlagDto> flags
) {
    public @NonNull ApplicationSource toSource() {
        return new StaticApplicationSource(this);
    }

    public static @NonNull Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, FlagDto> flags = new HashMap<>();

        public @NonNull Builder property(@NonNull @lombok.NonNull String key, @NonNull @lombok.NonNull String value) {
            this.properties.put(key, value);
            return this;
        }

        public @NonNull Builder properties(@NonNull @lombok.NonNull Map<@NonNull String, @NonNull String> properties) {
            this.properties.putAll(properties);
            return this;
        }

        public @NonNull Builder flag(@NonNull @lombok.NonNull String key, @NonNull @lombok.NonNull FlagDto flag) {
            this.flags.put(key, flag);
            return this;
        }

        public @NonNull Builder flags(@NonNull @lombok.NonNull Map<@NonNull String, @NonNull FlagDto> flags) {
            this.flags.putAll(flags);
            return this;
        }

        public @NonNull ApplicationDto build() {
            return new ApplicationDto(properties, flags);
        }
    }
}
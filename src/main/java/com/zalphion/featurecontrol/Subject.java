package com.zalphion.featurecontrol;

import com.zalphion.featurecontrol.dto.audience.AttributeRefDto;
import lombok.Builder;
import lombok.Singular;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Map;

public record Subject(
        @NonNull @lombok.NonNull String id,
        @NonNull @lombok.NonNull Map<String, String> attributes
) {
    public @Nullable String getAttribute(@NonNull @lombok.NonNull AttributeRefDto ref) {
        if (ref instanceof AttributeRefDto.SubjectId) {
            return id;
        } else if (ref instanceof AttributeRefDto.Attribute) {
            var name = ((AttributeRefDto.Attribute) ref).name();
            return attributes.get(name);
        }
        throw new IllegalStateException("Unsupported attribute reference type: " + ref.getClass().getName());
    }

    public static @NonNull Subject of(@NonNull @lombok.NonNull String id) {
        return new Subject(id, Map.of());
    }
}

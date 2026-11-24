package com.zalphion.featurecontrol.dto.audience;

import org.jspecify.annotations.NonNull;

public record RuleDto(
        @NonNull @lombok.NonNull AttributeRefDto attributeRef,
        @NonNull @lombok.NonNull OperatorDto operator,
        boolean negated
) {
    public static @NonNull RuleDto catchAll() {
        return new RuleDto(AttributeRefDto.subjectId(), new OperatorDto.Exists(), false);
    }
}

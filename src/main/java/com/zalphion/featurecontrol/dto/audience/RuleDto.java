package com.zalphion.featurecontrol.dto.audience;

import org.jspecify.annotations.NonNull;

public record RuleDto(
        @NonNull AttributeRefDto attributeRef,
        @NonNull OperatorDto operator,
        boolean negated
) {
    public static @NonNull RuleDto catchAll() {
        return new RuleDto(AttributeRefDto.subjectId(), new OperatorDto.Exists(), false);
    }
}

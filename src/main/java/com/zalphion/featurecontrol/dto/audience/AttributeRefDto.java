package com.zalphion.featurecontrol.dto.audience;

import org.jspecify.annotations.NonNull;

public sealed interface AttributeRefDto {
    record SubjectId() implements AttributeRefDto {}

    record Attribute(@NonNull @lombok.NonNull String name) implements AttributeRefDto {}

    static AttributeRefDto.SubjectId subjectId() {
        return new AttributeRefDto.SubjectId();
    }

    static AttributeRefDto.Attribute attribute(String name) {
        return new AttributeRefDto.Attribute(name);
    }
}

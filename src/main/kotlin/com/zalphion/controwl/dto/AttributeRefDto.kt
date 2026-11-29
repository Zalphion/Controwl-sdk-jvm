package com.zalphion.controwl.dto

import se.ansman.kotshi.JsonSerializable
import se.ansman.kotshi.Polymorphic
import se.ansman.kotshi.PolymorphicLabel

@JsonSerializable
@Polymorphic("type")
sealed class AttributeRefDto

@JsonSerializable
@PolymorphicLabel("subjectId")
data object SubjectIdAttributeRefDto : AttributeRefDto()

@JsonSerializable
@PolymorphicLabel("named")
data class NamedAttributeRefDto(val name: String) : AttributeRefDto()

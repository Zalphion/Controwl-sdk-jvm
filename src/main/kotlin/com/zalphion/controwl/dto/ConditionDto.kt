package com.zalphion.controwl.dto

import com.zalphion.controwl.Subject
import se.ansman.kotshi.JsonSerializable
import se.ansman.kotshi.Polymorphic
import se.ansman.kotshi.PolymorphicLabel

@JsonSerializable
@Polymorphic("type")
sealed class ConditionDto {
    abstract fun evaluate(subject: Subject): Boolean

    @JsonSerializable
    @PolymorphicLabel("none")
    data object None: ConditionDto() {
        override fun evaluate(subject: Subject) = true
    }

    @JsonSerializable
    @PolymorphicLabel("single")
    data class Single(
        val attributeRef: AttributeRefDto,
        val operator: OperatorDto,
        val negated: Boolean
    ): ConditionDto() {
        override fun evaluate(subject: Subject) =
            operator.evaluate(subject, attributeRef) != negated
    }

    @JsonSerializable
    @PolymorphicLabel("all")
    data class All(val conditions: List<Single>) : ConditionDto() {
        constructor(condition: Single, vararg conditions: Single): this(listOf(condition) + conditions)
        override fun evaluate(subject: Subject) =
            conditions.all { it.evaluate(subject) }
    }

    @JsonSerializable
    @PolymorphicLabel("any")
    data class Any(val conditions: List<Single>): ConditionDto() {
        override fun evaluate(subject: Subject) =
            conditions.any { it.evaluate(subject) }
    }
}

@JsonSerializable
@Polymorphic("type")
sealed class AttributeRefDto

@JsonSerializable
@PolymorphicLabel("subjectId")
data object SubjectIdAttributeRefDto : AttributeRefDto()

@JsonSerializable
@PolymorphicLabel("named")
data class NamedAttributeRefDto(val name: String) : AttributeRefDto()

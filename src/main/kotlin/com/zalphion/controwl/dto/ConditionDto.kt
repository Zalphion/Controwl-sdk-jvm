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
        override fun evaluate(subject: Subject): Boolean {
            val attribute = subject.getAttribute(attributeRef)
            return operator.evaluate(attribute) != negated
        }
    }

    @JsonSerializable
    @PolymorphicLabel("all")
    data class All(val conditions: List<Single>) : ConditionDto() {
        override fun evaluate(subject: Subject) = conditions.all { it.evaluate(subject) }
    }

    @JsonSerializable
    @PolymorphicLabel("any")
    data class Any(val conditions: List<Single>): ConditionDto() {
        override fun evaluate(subject: Subject) = conditions.any { it.evaluate(subject) }
    }
}
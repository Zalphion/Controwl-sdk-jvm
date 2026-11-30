package com.zalphion.controwl.dto

import com.zalphion.controwl.Subject
import se.ansman.kotshi.JsonSerializable
import se.ansman.kotshi.Polymorphic
import se.ansman.kotshi.PolymorphicLabel

@JsonSerializable
@Polymorphic("type")
sealed class OperatorDto {
    abstract fun evaluate(subject: Subject, ref: AttributeRefDto): Boolean

    @JsonSerializable
    @PolymorphicLabel("stringEqualTo")
    data class StringEqualTo(val operand: String) : OperatorDto() {
        override fun evaluate(subject: Subject, ref: AttributeRefDto) =
            subject.ifString(ref) { it == operand }
    }

    @JsonSerializable
    @PolymorphicLabel("stringEndsWith")
    data class StringEndsWith(val operand: String) : OperatorDto() {
        override fun evaluate(subject: Subject, ref: AttributeRefDto) =
            subject.ifString(ref) { it.endsWith(operand) }
    }

    @JsonSerializable
    @PolymorphicLabel("stringStartsWith")
    data class StringStartsWith(val operand: String) : OperatorDto() {
        override fun evaluate(subject: Subject, ref: AttributeRefDto) =
            subject.ifString(ref) { it.startsWith(operand) }
    }

    @JsonSerializable
    @PolymorphicLabel("stringContains")
    data class StringContains(val operand: String) : OperatorDto() {
        override fun evaluate(subject: Subject, ref: AttributeRefDto) =
            subject.ifString(ref) { operand in it }
    }

    @JsonSerializable
    @PolymorphicLabel("stringInSet")
    data class StringInSet(val operand: Set<String>) : OperatorDto() {
        constructor(vararg operands: String): this(operands.toSet())
        override fun evaluate(subject: Subject, ref: AttributeRefDto) =
            subject.ifString(ref) { it in operand }
    }

    @JsonSerializable
    @PolymorphicLabel("numberEqualTo")
    data class NumberEqualTo(val operand: Double) : OperatorDto() {
        override fun evaluate(subject: Subject, ref: AttributeRefDto) =
            subject.ifNumber(ref) { it == operand }
    }

    @JsonSerializable
    @PolymorphicLabel("numberLessThan")
    data class NumberLessThan(val operand: Double) : OperatorDto() {
        override fun evaluate(subject: Subject, ref: AttributeRefDto) =
            subject.ifNumber(ref) { it < operand }
    }

    @JsonSerializable
    @PolymorphicLabel("numberGreaterThan")
    data class NumberGreaterThan(val operand: Double) : OperatorDto() {
        override fun evaluate(subject: Subject, ref: AttributeRefDto) =
            subject.ifNumber(ref) { it > operand }
    }

    @JsonSerializable
    @PolymorphicLabel("numberInSet")
    data class NumberInSet(val operand: Set<Double>) : OperatorDto() {
        override fun evaluate(subject: Subject, ref: AttributeRefDto) =
            subject.ifNumber(ref) { it in operand }
    }

    @JsonSerializable
    @PolymorphicLabel("booleanEqualTo")
    data class BooleanEqualTo(val operand: Boolean) : OperatorDto() {
        override fun evaluate(subject: Subject, ref: AttributeRefDto) = ref.ifNamed { name ->
            subject.booleans[name]?.let { it == operand }
        }
    }


    @JsonSerializable
    @PolymorphicLabel("stringSetContains")
    data class StringSetContains(val operand: String) : OperatorDto() {
        override fun evaluate(subject: Subject, ref: AttributeRefDto) = ref.ifNamed { name ->
            subject.stringSets[name]?.let { operand in it }
        }
    }

    @JsonSerializable
    @PolymorphicLabel("numberSetContains")
    data class NumberSetContains(val operand: Double) : OperatorDto() {
        override fun evaluate(subject: Subject, ref: AttributeRefDto) = ref.ifNamed { name ->
            subject.numberSets[name]?.let { operand in it }
        }
    }

    @JsonSerializable
    @PolymorphicLabel("exists")
    data object Exists : OperatorDto() {
        override fun evaluate(subject: Subject, ref: AttributeRefDto) = when(ref) {
            is SubjectIdAttributeRefDto -> true
            is NamedAttributeRefDto -> ref.name in subject.strings
        }
    }
}


private fun Subject.ifString(ref: AttributeRefDto, fn: (String) -> Boolean): Boolean = when(ref) {
    is SubjectIdAttributeRefDto -> fn(id)
    is NamedAttributeRefDto -> strings[ref.name]?.let(fn) ?: false
}

private fun Subject.ifNumber(ref: AttributeRefDto, fn: (Double) -> Boolean) = ref.ifNamed { numbers[it]?.let(fn) }

private fun AttributeRefDto.ifNamed(fn: (String) -> Boolean?): Boolean = when(this) {
    is SubjectIdAttributeRefDto -> false
    is NamedAttributeRefDto -> fn(name) ?: false
}
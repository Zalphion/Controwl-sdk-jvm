package com.zalphion.controwl.dto

import com.zalphion.controwl.AttributeValue
import com.zalphion.controwl.BooleanAttributeValue
import com.zalphion.controwl.NumberAttributeValue
import com.zalphion.controwl.NumberSetAttributeValue
import com.zalphion.controwl.StringAttributeValue
import com.zalphion.controwl.StringSetAttributeValue
import se.ansman.kotshi.JsonSerializable
import se.ansman.kotshi.Polymorphic
import se.ansman.kotshi.PolymorphicLabel

@JsonSerializable
@Polymorphic("type")
sealed class OperatorDto {
    abstract fun evaluate(attributeValue: AttributeValue?): Boolean

    @JsonSerializable
    @PolymorphicLabel("stringEqualTo")
    data class StringEqualTo(val operand: String) : OperatorDto() {
        override fun evaluate(attributeValue: AttributeValue?) =
            attributeValue.ifString { it == operand }
    }

    @JsonSerializable
    @PolymorphicLabel("stringEndsWith")
    data class StringEndsWith(val operand: String) : OperatorDto() {
        override fun evaluate(attributeValue: AttributeValue?) =
            attributeValue.ifString { it.endsWith(operand) }
    }

    @JsonSerializable
    @PolymorphicLabel("stringStartsWith")
    data class StringStartsWith(val operand: String) : OperatorDto() {
        override fun evaluate(attributeValue: AttributeValue?) =
            attributeValue.ifString { it.startsWith(operand) }
    }

    @JsonSerializable
    @PolymorphicLabel("stringContains")
    data class StringContains(val operand: String) : OperatorDto() {
        override fun evaluate(attributeValue: AttributeValue?) =
            attributeValue.ifString { operand in it }
    }

    @JsonSerializable
    @PolymorphicLabel("stringInSet")
    data class StringInSet(val operand: Set<String>) : OperatorDto() {
        override fun evaluate(attributeValue: AttributeValue?) =
            attributeValue.ifString { it in operand }
    }

    @JsonSerializable
    @PolymorphicLabel("numberEqualTo")
    data class NumberEqualTo(val operand: Double) : OperatorDto() {
        override fun evaluate(attributeValue: AttributeValue?) =
            attributeValue.ifNumber { it == operand }
    }

    @JsonSerializable
    @PolymorphicLabel("numberLessThan")
    data class NumberLessThan(val operand: Double) : OperatorDto() {
        override fun evaluate(attributeValue: AttributeValue?) =
            attributeValue.ifNumber { it < operand }
    }

    @JsonSerializable
    @PolymorphicLabel("numberGreaterThan")
    data class NumberGreaterThan(val operand: Double) : OperatorDto() {
        override fun evaluate(attributeValue: AttributeValue?) =
            attributeValue.ifNumber { it > operand }
    }

    @JsonSerializable
    @PolymorphicLabel("numberInSet")
    data class NumberInSet(val operand: Set<Double>) : OperatorDto() {
        override fun evaluate(attributeValue: AttributeValue?) =
            attributeValue.ifNumber { it in operand }
    }

    @JsonSerializable
    @PolymorphicLabel("booleanEqualTo")
    data class BooleanEqualTo(val operand: Boolean) : OperatorDto() {
        override fun evaluate(attributeValue: AttributeValue?) = (attributeValue as? BooleanAttributeValue)
            ?.let { it.value == operand }
            ?: false
    }


    @JsonSerializable
    @PolymorphicLabel("stringSetContains")
    data class StringSetContains(val operand: String) : OperatorDto() {
        override fun evaluate(attributeValue: AttributeValue?) = (attributeValue as? StringSetAttributeValue)
            ?.let { operand in it.values }
            ?: false
    }

    @JsonSerializable
    @PolymorphicLabel("numberSetContains")
    data class NumberSetContains(val operand: Double) : OperatorDto() {
        override fun evaluate(attributeValue: AttributeValue?) = (attributeValue as? NumberSetAttributeValue)
            ?.let { operand in it.values }
            ?: false
    }

    @JsonSerializable
    @PolymorphicLabel("exists")
    data object Exists : OperatorDto() {
        override fun evaluate(attributeValue: AttributeValue?) = attributeValue != null
    }
}


private fun AttributeValue?.ifString(fn: (String) -> Boolean): Boolean = (this as? StringAttributeValue)
    ?.let { fn(it.value) }
    ?: false

private fun AttributeValue?.ifNumber(fn: (Double) -> Boolean): Boolean = (this as? NumberAttributeValue)
    ?.let { fn(it.value) }
    ?: false
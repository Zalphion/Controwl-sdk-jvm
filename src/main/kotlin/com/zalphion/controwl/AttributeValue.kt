package com.zalphion.controwl

import se.ansman.kotshi.JsonSerializable
import se.ansman.kotshi.Polymorphic
import se.ansman.kotshi.PolymorphicLabel

@JsonSerializable
@Polymorphic("type)")
sealed class AttributeValue

@JsonSerializable
@PolymorphicLabel("string")
data class StringAttributeValue(val value: String) : AttributeValue()

@JsonSerializable
@PolymorphicLabel("number")
data class NumberAttributeValue(val value: Double) : AttributeValue()

@JsonSerializable
@PolymorphicLabel("boolean")
data class BooleanAttributeValue(val value: Boolean) : AttributeValue()

@JsonSerializable
@PolymorphicLabel("stringSet")
data class StringSetAttributeValue(val values: Set<String>) : AttributeValue()

@JsonSerializable
@PolymorphicLabel("numberSet")
data class NumberSetAttributeValue(val values: Set<Double>) : AttributeValue()

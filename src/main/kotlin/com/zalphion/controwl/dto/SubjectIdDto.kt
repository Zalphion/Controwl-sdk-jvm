package com.zalphion.controwl.dto

import com.zalphion.controwl.AttributeValue
import com.zalphion.controwl.NumberAttributeValue
import com.zalphion.controwl.StringAttributeValue
import se.ansman.kotshi.JsonSerializable
import se.ansman.kotshi.Polymorphic
import se.ansman.kotshi.PolymorphicLabel

@JsonSerializable
@Polymorphic("type")
sealed class SubjectId {
    abstract fun toAttributeValue(): AttributeValue
}

@JsonSerializable
@PolymorphicLabel("string")
data class StringSubjectId(val value: String) : SubjectId() {
    override fun toAttributeValue() = StringAttributeValue(value)
}

@JsonSerializable
@PolymorphicLabel("number")
data class NumberSubjectId(val value: Double): SubjectId() {
    override fun toAttributeValue() = NumberAttributeValue(value)
}
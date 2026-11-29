package com.zalphion.controwl

import com.zalphion.controwl.dto.NumberSubjectId
import com.zalphion.controwl.dto.StringSubjectId
import com.zalphion.controwl.dto.SubjectId
import com.zalphion.controwl.dto.AttributeRefDto
import com.zalphion.controwl.dto.NamedAttributeRefDto
import com.zalphion.controwl.dto.SubjectIdAttributeRefDto
import se.ansman.kotshi.JsonSerializable

@JsonSerializable
data class Subject(
    val id: SubjectId,
    val attributes: Map<String, AttributeValue>
) {
    fun getAttribute(ref: AttributeRefDto): AttributeValue? = when(ref) {
        is SubjectIdAttributeRefDto -> id.toAttributeValue()
        is NamedAttributeRefDto -> attributes[ref.name]
    }

    companion object {
        @JvmStatic
        fun builder(id: SubjectId) = Builder(id, emptyMap())

        @JvmStatic
        fun builder(id: String) = builder(StringSubjectId(id))

        @JvmStatic
        fun builder(id: Double) = builder(NumberSubjectId(id))
    }

    data class Builder(
        private val name: SubjectId,
        private val attributes: Map<String, AttributeValue>
    ) {
        fun build() = Subject(name, attributes)

        fun attribute(name: String, value: AttributeValue) = copy(
            attributes = attributes + (name to value)
        )

        fun attribute(name: String, value: String): Builder = attribute(name, StringAttributeValue(value))
        fun attribute(name: String, value: Double): Builder = attribute(name, NumberAttributeValue(value))
        fun attribute(name: String, value: Boolean): Builder = attribute(name, BooleanAttributeValue(value))
        @JvmName("stringSetAttribute")
        fun attribute(name: String, values: Set<String>): Builder = attribute(name, StringSetAttributeValue(values))
        @JvmName("numberSetAttribute")
        fun attribute(name: String, values: Set<Double>): Builder = attribute(name, NumberSetAttributeValue(values))
    }
}

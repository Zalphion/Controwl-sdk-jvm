package com.zalphion.controwl.dto

import com.zalphion.controwl.Subject
import com.zalphion.controwl.lib.asResultOr
import se.ansman.kotshi.JsonSerializable

@JsonSerializable
data class FlagDto(
    val saltHex: String,
    val rules: List<TargetingRuleDto>
) {

    fun evaluate(subject: Subject) = rules
        .firstNotNullOfOrNull { it.evaluate(subject, saltHex) }
        .asResultOr { IllegalStateException("No matching rule found for $subject") }
}

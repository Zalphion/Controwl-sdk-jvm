package com.zalphion.controwl.dto

import com.zalphion.controwl.Subject
import com.zalphion.controwl.lib.asResultOr
import se.ansman.kotshi.JsonSerializable
import java.util.HexFormat

@JsonSerializable
data class FlagDto(
    val saltHex: String,
    val rules: List<TargetingRuleDto>
) {
    private val saltBytes by lazy {
        saltDecoder.parseHex(saltHex)
    }

    fun evaluate(subject: Subject) = rules
        .firstNotNullOfOrNull { it.evaluate(subject, saltBytes) }
        .asResultOr { "No matching rule found" }
}

private val saltDecoder = HexFormat.of()
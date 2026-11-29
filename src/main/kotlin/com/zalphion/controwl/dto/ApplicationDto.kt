package com.zalphion.controwl.dto

import com.zalphion.controwl.source.StaticControwl
import se.ansman.kotshi.JsonSerializable

@JsonSerializable
data class ApplicationDto(
    val properties: Map<String, String>,
    val flags: Map<String, FlagDto>
) {
    fun toSource() = StaticControwl(this)
}
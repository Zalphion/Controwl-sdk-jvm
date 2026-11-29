package com.zalphion.controwl.dto

import se.ansman.kotshi.JsonSerializable

@JsonSerializable
data class BucketDto(
    val variantName: String,
    val threshold: Int
)

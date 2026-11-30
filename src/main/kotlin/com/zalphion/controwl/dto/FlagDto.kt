package com.zalphion.controwl.dto

import com.zalphion.controwl.Subject
import com.zalphion.controwl.lib.asResultOr
import se.ansman.kotshi.JsonSerializable
import java.util.zip.CRC32

private const val PERCENTAGE_POINTS = 100

@JsonSerializable
data class FlagDto(
    val saltHex: String,
    val rules: List<TargetingRuleDto>
) {
    fun evaluate(subject: Subject) = rules
        .firstNotNullOfOrNull { it.evaluate(subject, saltHex) }
        .asResultOr { IllegalStateException("No matching rule found for $subject") }
}

@JsonSerializable
data class TargetingRuleDto(
    val condition: ConditionDto,
    val buckets: List<BucketDto>
) {
    init {
        for ((variantName, size) in buckets) {
            require(size in 0..PERCENTAGE_POINTS) { "$variantName size must be between 0 and $PERCENTAGE_POINTS" }
        }
        require(buckets.sumOf { it.size } == PERCENTAGE_POINTS) { "Sum of Bucket sizes must be $PERCENTAGE_POINTS" }
    }

    private val lookup by lazy {
        buildList(PERCENTAGE_POINTS) {
            for ((variantName, size) in buckets) {
                repeat(size) {
                    add(variantName)
                }
            }
        }.toTypedArray()
    }

    fun evaluate(subject: Subject, saltHex: String): String? {
        if (!condition.evaluate(subject)) {
            return null
        }

        val bucket = CRC32().run {
            val payload = "${subject.id}:$saltHex"
            update(payload.toByteArray(Charsets.UTF_8))
            (value % PERCENTAGE_POINTS).toInt()
        }

        return lookup[bucket]
    }
}

@JsonSerializable
data class BucketDto(
    val variantName: String,
    val size: Int
)
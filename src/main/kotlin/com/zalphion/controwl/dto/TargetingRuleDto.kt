package com.zalphion.controwl.dto

import com.zalphion.controwl.Subject
import se.ansman.kotshi.JsonSerializable
import java.util.zip.CRC32

@JsonSerializable
data class TargetingRuleDto(
    val condition: ConditionDto,
    val buckets: List<BucketDto>
) {
    fun evaluate(subject: Subject, saltBytes: ByteArray): String? {
        if (!condition.evaluate(subject)) {
            return null
        }

        val hash = CRC32().run {
            update(when(subject.id) {
                is StringSubjectId -> subject.id.value.toByteArray()
                is NumberSubjectId -> subject.id.value.toString().toByteArray()
            })
            update(saltBytes)

            val modulo = buckets[buckets.size - 1].threshold
            value % modulo
        }

        return buckets.stream()
            .filter { bucket -> hash < bucket.threshold }
            .findAny()
            .map(BucketDto::variantName)
            .orElse(null)
    }
}

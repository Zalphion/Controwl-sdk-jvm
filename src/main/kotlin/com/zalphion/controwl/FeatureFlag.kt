package com.zalphion.controwl

import com.zalphion.controwl.dto.NumberSubjectId
import com.zalphion.controwl.dto.StringSubjectId
import com.zalphion.controwl.dto.SubjectId

fun interface FeatureFlag {
    fun getVariant(subject: Subject): String

    fun getVariant(subjectId: SubjectId) = getVariant(Subject(subjectId, emptyMap()))
    fun getVariant(subjectId: String) = getVariant(StringSubjectId(subjectId))
    fun getVariant(subjectId: Number) = getVariant(NumberSubjectId(subjectId.toDouble()))

    companion object {
        @JvmStatic
        fun create(variant: String) = FeatureFlag { variant }

        @JvmStatic
        fun create(getVariant: (Subject) -> String) = FeatureFlag(getVariant)
    }
}

package com.zalphion.controwl

fun interface FeatureFlag {
    fun getVariant(subject: Subject): String

    fun getVariant(subjectId: String) = getVariant(Subject.builder().build(subjectId))

    companion object {
        @JvmStatic
        fun create(variant: String) = FeatureFlag { variant }

        @JvmStatic
        fun create(getVariant: (Subject) -> String) = FeatureFlag(getVariant)
    }
}

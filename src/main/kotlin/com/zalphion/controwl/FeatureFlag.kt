package com.zalphion.controwl

fun interface FeatureFlag {
    fun evaluate(subject: Subject): String

    fun evaluate(subjectId: String) = evaluate(Subject.builder().build(subjectId))

    companion object {
        @JvmStatic
        fun create(variant: String) = FeatureFlag { variant }

        @JvmStatic
        fun create(getVariant: (Subject) -> String) = FeatureFlag(getVariant)
    }
}

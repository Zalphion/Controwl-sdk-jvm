package com.zalphion.controwl.lib

import org.assertj.core.api.AbstractAssert
import kotlin.reflect.KClass

class ResultKAssert<T>(
    actual: ResultK<T>
): AbstractAssert<ResultKAssert<T>, ResultK<T>>(actual, ResultKAssert::class.java) {
    fun isSuccess(expected: T): ResultKAssert<T> {
        when(val actual = actual) {
            null -> failWithMessage("Expected result to be non-null.  Was null")
            is ResultK.Failure-> failWithMessage("Expected result to be success.  Was $actual")
            is ResultK.Success -> if (actual.value != expected) {
                failWithMessage("Expected result success to be $expected.  Was ${actual.value}")
            }
        }

        return this
    }

    fun isFailure(type: KClass<out Exception>, message: String): ResultKAssert<T> {
        when(val actual = actual) {
            null -> failWithMessage("Expected result to be failure.  Was null")
            is ResultK.Success -> failWithMessage("Expected result to be failure.  Was $actual")
            is ResultK.Failure -> when {
                !type.java.isAssignableFrom(actual.cause.javaClass) -> failWithMessage("Expected result to be failure of type $type.  Was $actual")
                actual.cause.message != message -> failWithMessage("Expected result failure message to be $message.  Was ${actual.cause.message}")
            }
        }

        return this
    }
}

fun <T> assertThat(actual: ResultK<T>) = ResultKAssert(actual)
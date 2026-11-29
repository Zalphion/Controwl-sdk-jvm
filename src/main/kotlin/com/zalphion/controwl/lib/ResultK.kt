package com.zalphion.controwl.lib

/**
 * A variation of the built-in Result with algebraic extensions.
 */
sealed interface ResultK<T> {

    fun <O> map(function: (T) -> O): ResultK<O>
    fun <O> flatMap(function: (T) -> ResultK<O>): ResultK<O>
    fun mapFailure(function: (String) -> String): ResultK<T>
    fun flatMapFailure(function: (String) -> ResultK<T>): ResultK<T>

    fun peek(consumer: (T) -> Unit): ResultK<T>
    fun peekFailure(consumer: (String) -> Unit): ResultK<T>

    fun recover(function: (String) -> T): T
    fun orElseThrow(): T

    data class Success<T>(val value: T): ResultK<T> {
        override fun <O> map(function: (T) -> O) = Success(function(value))
        override fun <O> flatMap(function: (T) -> ResultK<O>) = function(value)

        override fun mapFailure(function: (String) -> String) = this
        override fun flatMapFailure(function: (String) -> ResultK<T>) = this

        override fun peek(consumer: (T) -> Unit) = also { consumer(value) }
        override fun peekFailure(consumer: (String) -> Unit) = this

        override fun recover(function: (String) -> T) = value
        override fun orElseThrow(): T = value
    }

    data class Failure<T>(val reason: String): ResultK<T> {

        override fun <O> map(function: (T) -> O): ResultK<O> = Failure(reason)
        override fun <O> flatMap(function: (T) -> ResultK<O>): ResultK<O> = Failure(reason)

        override fun mapFailure(function: (String) -> String) = Failure<T>(function(reason))
        override fun flatMapFailure(function: (String) -> ResultK<T>) = function(reason)

        override fun peek(consumer: (T) -> Unit) = this
        override fun peekFailure(consumer: (String) -> Unit) = also { consumer(reason) }

        override fun recover(function: (String) -> T) = function(reason)
        override fun orElseThrow() = throw IllegalStateException(reason)
    }
}

fun <T: Any> T?.asResultOr(errorFunction: () -> String) = this?.let { ResultK.Success(it) } ?: ResultK.Failure(errorFunction())

fun <T> catching(block: () -> ResultK<T>) = try {
    block()
} catch (e: Exception) {
    ResultK.Failure(e.message ?: "Unknown error")
}

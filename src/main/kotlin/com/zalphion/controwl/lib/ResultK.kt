package com.zalphion.controwl.lib

/**
 * A variation of the built-in Result with algebraic extensions and no reliance on throwing exceptions.
 */
sealed interface ResultK<T> {

    fun <O> map(function: (T) -> O): ResultK<O>
    fun <O> flatMap(function: (T) -> ResultK<O>): ResultK<O>
    fun mapFailure(function: (Exception) -> Exception): ResultK<T>
    fun flatMapFailure(function: (Exception) -> ResultK<T>): ResultK<T>

    fun peek(consumer: (T) -> Unit): ResultK<T>
    fun peekFailure(consumer: (Exception) -> Unit): ResultK<T>

    fun recover(function: (Exception) -> T): T
    fun orElseThrow(): T

    data class Success<T>(val value: T): ResultK<T> {
        override fun <O> map(function: (T) -> O) = Success(function(value))
        override fun <O> flatMap(function: (T) -> ResultK<O>) = function(value)

        override fun mapFailure(function: (Exception) -> Exception) = this
        override fun flatMapFailure(function: (Exception) -> ResultK<T>) = this

        override fun peek(consumer: (T) -> Unit) = also { consumer(value) }
        override fun peekFailure(consumer: (Exception) -> Unit) = this

        override fun recover(function: (Exception) -> T) = value
        override fun orElseThrow(): T = value
    }

    data class Failure<T>(val cause: Exception): ResultK<T> {

        override fun <O> map(function: (T) -> O): ResultK<O> = Failure(cause)
        override fun <O> flatMap(function: (T) -> ResultK<O>): ResultK<O> = Failure(cause)

        override fun mapFailure(function: (Exception) -> Exception) = Failure<T>(function(cause))
        override fun flatMapFailure(function: (Exception) -> ResultK<T>) = function(cause)

        override fun peek(consumer: (T) -> Unit) = this
        override fun peekFailure(consumer: (Exception) -> Unit) = also { consumer(cause) }

        override fun recover(function: (Exception) -> T) = function(cause)
        override fun orElseThrow() = throw IllegalStateException(cause)
    }
}

fun <T: Any> T?.asResultOr(errorFunction: () -> Exception) = this
    ?.let { ResultK.Success(it) }
    ?: ResultK.Failure(errorFunction())

fun <T> catching(block: () -> ResultK<T>) = try {
    block()
} catch (e: Exception) {
    ResultK.Failure(e)
}

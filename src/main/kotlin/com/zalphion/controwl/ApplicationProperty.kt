package com.zalphion.controwl

fun interface ApplicationProperty<T> {
    fun getValue(): T

    companion object {
        @JvmStatic
        fun <T> create(value: T) = ApplicationProperty { value }

        @JvmStatic
        fun <T> create(supplier: () -> T) = ApplicationProperty(supplier)
    }
}

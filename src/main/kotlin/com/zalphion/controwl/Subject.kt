package com.zalphion.controwl

import se.ansman.kotshi.JsonSerializable

@JsonSerializable
data class Subject(
    val id: String,
    val strings: Map<String, String>,
    val numbers: Map<String, Double>,
    val booleans: Map<String, Boolean>,
    val stringSets: Map<String, Set<String>>,
    val numberSets: Map<String, Set<Double>>,
) {
    companion object {
        @JvmStatic
        fun builder() = Builder()
    }

    data class Builder(
        private val strings: Map<String, String> = emptyMap(),
        val numbers: Map<String, Double> = emptyMap(),
        val booleans: Map<String, Boolean> = emptyMap(),
        val stringSets: Map<String, Set<String>> = emptyMap(),
        val numberSets: Map<String, Set<Double>> = emptyMap(),
    ) {
        fun string(name: String, value: String) = copy(strings = strings + (name to value))
        fun number(name: String, value: Double) = copy(numbers = numbers + (name to value))
        fun boolean(name: String, value: Boolean) = copy(booleans = booleans + (name to value))
        fun stringSet(name: String, value: Set<String>) = copy(stringSets = stringSets + (name to value))
        fun numberSet(name: String, value: Set<Double>) = copy(numberSets = numberSets + (name to value))

        fun build(id: String) = Subject(id, strings, numbers, booleans, stringSets, numberSets)
    }
}
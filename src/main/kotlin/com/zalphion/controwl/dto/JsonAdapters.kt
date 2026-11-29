package com.zalphion.controwl.dto

import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import se.ansman.kotshi.KotshiJsonAdapterFactory

@KotshiJsonAdapterFactory
private object ControwlJsonAdapterFactory : JsonAdapter.Factory by KotshiControwlJsonAdapterFactory

object JsonAdapters {
    private val moshi = Moshi.Builder()
        .add(ControwlJsonAdapterFactory)
        .build()

    val applicationBundle: JsonAdapter<ApplicationDto> = moshi.adapter(ApplicationDto::class.java)
}
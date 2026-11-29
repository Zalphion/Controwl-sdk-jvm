package com.zalphion.controwl.source

import com.zalphion.controwl.Controwl
import com.zalphion.controwl.dto.ApplicationDto
import com.zalphion.controwl.dto.JsonAdapters
import com.zalphion.controwl.lib.ResultK
import com.zalphion.controwl.lib.catching
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URI

class HttpControwl(private val baseUri: URI, private val sdkKey: String) : Controwl {

    private val client = OkHttpClient.Builder().followRedirects(false).build()

    override fun getBundle(): ResultK<ApplicationDto> = catching {
        val request = Request.Builder()
            .get()
            .url(baseUri.resolve("/sdkapi/v1/bundle").toURL())
            .header("Authorization", "Bearer $sdkKey")
            .build()
        client.newCall(request).execute().use { response ->
            when (response.code) {
                200 -> response.body
                    ?.let { JsonAdapters.applicationBundle.fromJson(it.source()) }
                    ?.let { ResultK.Success(it) }
                    ?: ResultK.Failure(IllegalStateException("Error parsing response"))
                else -> ResultK.Failure(IllegalStateException("Unexpected status code: ${response.code} -> ${response.message}"))
            }
        }
    }
}

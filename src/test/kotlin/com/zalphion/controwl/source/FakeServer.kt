package com.zalphion.controwl.source

import com.zalphion.controwl.dto.ApplicationDto
import com.zalphion.controwl.dto.JsonAdapters
import io.javalin.Javalin
import io.javalin.http.Context
import io.javalin.http.HttpStatus
import jakarta.servlet.http.HttpServletRequest
import java.time.Duration

class FakeServer(private val maxAge: Duration) {
    private val responses = mutableListOf<Pair<String, HttpStatus>>()
    private val bundles = mutableMapOf<String, ApplicationDto>()

    private val app: Javalin = Javalin.create { config ->
        config.routes.get("/sdkapi/v1/bundle") { it.getBundle() }
        config.routes.after { ctx ->
            val sdkKey = ctx.req().getSdkKey() ?: ""
            responses.add(sdkKey to ctx.status())
        }
        config.startup.showJavalinBanner = false
    }


    fun withBundle(sdkKey: String, bundle: ApplicationDto): FakeServer {
        bundles[sdkKey] = bundle
        return this
    }

    fun getResponses() = responses.toList()

    fun start(): Int {
        return app.start().port()
    }

    fun stop() {
        app.stop()
    }

    private fun Context.getBundle() {
        header("Cache-Control", "max-age=${maxAge.seconds}")
        val sdkKey = req().getSdkKey() ?: ""
        val bundle = bundles.entries
            .filter { it.key == sdkKey }
            .map { it.value }
            .firstOrNull()

        if (bundle == null) {
            status(401)
            return
        }

        val eTag = "W/\"" + bundle.hashCode() + "\""
        header("ETag", eTag)
        if (eTag == header("If-None-Match")) {
            status(304)
            return
        }

        result(JsonAdapters.applicationBundle.toJson(bundle))
    }
}

private fun HttpServletRequest.getSdkKey() = getHeader("Authorization")?.substringAfter(" ")
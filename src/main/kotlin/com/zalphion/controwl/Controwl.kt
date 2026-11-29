package com.zalphion.controwl

import com.zalphion.controwl.dto.ApplicationDto
import com.zalphion.controwl.dto.JsonAdapters
import com.zalphion.controwl.lib.ResultK
import com.zalphion.controwl.lib.asResultOr
import com.zalphion.controwl.source.HttpControwl
import com.zalphion.controwl.source.PreFetchingControwl
import com.zalphion.controwl.source.StaticControwl
import org.slf4j.LoggerFactory
import java.net.URI
import java.net.URISyntaxException

fun interface Controwl {
    fun getBundle(): ResultK<ApplicationDto>

    // Properties
    fun <T> property(name: String, parseValue: (String) -> T, getDefault: T) = property(name, parseValue) { getDefault }
    fun property(name: String, getDefault: () -> String) = property(name, { it }, getDefault)
    fun property(name: String, defaultValue: String) = property(name) { defaultValue }
    fun <T> property(name: String, parse: (String) -> T, getDefault: () -> T) = ApplicationProperty { getBundle()
        .flatMap { source -> source.properties[name].asResultOr { IllegalStateException("Property '$name' not found in source") } }
        .map(parse)
        .peekFailure { logger.trace("Could not get property: $name", it) }
        .recover { getDefault() }
    }

    // Flags
    fun flag(name: String, defaultVariant: String) = flag(name) { defaultVariant }
    fun flag(name: String, getDefaultVariant: () -> String) =  FeatureFlag { subject -> getBundle()
            .flatMap { source -> source.flags[name].asResultOr { IllegalStateException("Flag '$name' not found in source") } }
            .flatMap { flag -> flag.evaluate(subject) }
            .peekFailure { logger.trace("Could not evaluate flag: $name", it) }
            .recover { getDefaultVariant() }
    }

    fun preFetching() = PreFetchingControwl(this)

    companion object {
        private val logger = LoggerFactory.getLogger(Controwl::class.java)

        @JvmStatic
        fun cloud(sdkKey: String) = HttpControwl(URI.create("https://cloud.featurecontrol.app"), sdkKey)

        @JvmStatic
        fun custom(baseUri: URI, sdkKey: String) = HttpControwl(baseUri, sdkKey)

        @JvmStatic
        @Throws(URISyntaxException::class)
        fun custom(baseUri: String, sdkKey: String) = HttpControwl(URI(baseUri), sdkKey)

        @JvmStatic
        fun fromJson(json: String) = JsonAdapters.applicationBundle.fromJson(json)
            ?.let(::StaticControwl)
            ?: error("Failed to parse json")

        @JvmOverloads
        @JvmStatic
        fun fromClasspath(
            absolutePath: String,
            classLoader: ClassLoader = Thread.currentThread().contextClassLoader
        ) = classLoader.getResourceAsStream(absolutePath).use { stream ->
            requireNotNull(stream) { "Could not find bundle at $absolutePath" }
            fromJson(stream.reader().readText())
        }
    }
}
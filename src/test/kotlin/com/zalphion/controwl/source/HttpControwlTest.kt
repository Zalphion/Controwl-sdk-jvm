package com.zalphion.controwl.source

import com.zalphion.controwl.Controwl.Companion.custom
import com.zalphion.controwl.dto.ApplicationDto
import com.zalphion.controwl.lib.ResultK
import io.javalin.http.HttpStatus
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import java.net.URISyntaxException
import java.time.Duration

class HttpControwlTest {
    private val bundle = ApplicationDto(mapOf("prop" to "value"), emptyMap())
    private val server = FakeServer(Duration.ofMinutes(30)).withBundle("key1", bundle)
    private val uri = "http://localhost:" + server.start()

    @AfterEach
    fun cleanup() {
        server.stop()
    }

    @Test
    @Throws(URISyntaxException::class)
    fun get_unauthorized() {
        val features = custom(uri, "key2")
        Assertions.assertThat(features.getBundle()).isEqualTo(ResultK.Failure<ApplicationDto>("Unexpected status code: 401 -> Unauthorized"))
        Assertions.assertThat(server.getResponses()).containsExactly(
            "key2" to HttpStatus.UNAUTHORIZED
        )
    }

    @Test
    @Throws(URISyntaxException::class)
    fun get_present() {
        val features = custom(uri, "key1")
        Assertions.assertThat(features.getBundle()).isEqualTo(ResultK.Success(bundle))
        Assertions.assertThat(server.getResponses()).containsExactly(
            "key1" to HttpStatus.OK
        )
    }
}

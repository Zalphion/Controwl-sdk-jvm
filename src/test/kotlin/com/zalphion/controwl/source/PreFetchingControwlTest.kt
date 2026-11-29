package com.zalphion.controwl.source

import com.zalphion.controwl.dto.ApplicationDto
import com.zalphion.controwl.lib.ResultK
import com.zalphion.controwl.lib.assertThat
import dev.forkhandles.time.DeterministicScheduler
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test
import java.time.Duration
import java.util.concurrent.atomic.AtomicReference

class PreFetchingControwlTest {
    private val refreshInterval = Duration.ofMinutes(1)
    private val scheduler = DeterministicScheduler()
    private val nextResult: AtomicReference<ResultK<ApplicationDto>> = AtomicReference(ResultK.Success(buildBundle("foo")))
    private var invocations = 0

    private val source = PreFetchingControwl(
        inner = { invocations++; nextResult.get() },
        refreshInterval = refreshInterval,
        scheduler = scheduler
    )

    private val property = source.property("prop", "default")

    @Test
    fun get_cached() {
        scheduler.tick(Duration.ZERO)

        assertThat(source.getBundle()).isSuccess(buildBundle("foo"))
        assertThat(source.getBundle()).isSuccess(buildBundle("foo"))
        Assertions.assertThat(invocations).isEqualTo(1)
    }

    @Test
    fun get_withRefreshAfterDelay() {
        scheduler.tick(Duration.ZERO)

        Assertions.assertThat(property.getValue()).isEqualTo("foo")
        Assertions.assertThat(invocations).isEqualTo(1)

        nextResult.set(ResultK.Success(buildBundle("bar")))
        Assertions.assertThat(property.getValue()).isEqualTo("foo")
        Assertions.assertThat(invocations).isEqualTo(1)

        scheduler.tick(Duration.ofSeconds(40))
        Assertions.assertThat(property.getValue()).isEqualTo("foo")
        Assertions.assertThat(invocations).isEqualTo(1)

        scheduler.tick(Duration.ofSeconds(40))
        Assertions.assertThat(property.getValue()).isEqualTo("bar")
        Assertions.assertThat(invocations).isEqualTo(2)
    }

    @Test
    fun gracefullyHandleSourceFailure() {
        nextResult.set(ResultK.Failure(IllegalStateException()))
        scheduler.tick(Duration.ZERO)
        Assertions.assertThat(invocations).isEqualTo(1)

        Assertions.assertThat(property.getValue()).isEqualTo("default")
    }

    @Test
    fun retry_beforeBundleReady() {
        nextResult.set(ResultK.Failure(IllegalStateException()))

        scheduler.tick(Duration.ZERO)
        Assertions.assertThat(property.getValue()).isEqualTo("default")
        Assertions.assertThat(invocations).isEqualTo(1)

        scheduler.tick(Duration.ofSeconds(1))
        Assertions.assertThat(property.getValue()).isEqualTo("default")
        Assertions.assertThat(invocations).isEqualTo(2)

        nextResult.set(ResultK.Success(buildBundle("foo")))

        scheduler.tick(Duration.ofSeconds(1))
        Assertions.assertThat(property.getValue()).isEqualTo("foo")
        Assertions.assertThat(invocations).isEqualTo(3)
    }

    @Test
    fun doesNotRetry_afterBundleReady() {
        scheduler.tick(Duration.ZERO)
        Assertions.assertThat(invocations).isEqualTo(1)
        assertThat(source.getBundle()).isSuccess(buildBundle("foo"))

        nextResult.set(ResultK.Failure(IllegalStateException()))

        scheduler.tick(Duration.ofMinutes(1))
        Assertions.assertThat(invocations).isEqualTo(2)
        assertThat(source.getBundle()).isSuccess(buildBundle("foo"))

        scheduler.tick(Duration.ofSeconds(30))
        Assertions.assertThat(invocations).isEqualTo(2)
        assertThat(source.getBundle()).isSuccess(buildBundle("foo"))

        scheduler.tick(Duration.ofSeconds(30))
        Assertions.assertThat(invocations).isEqualTo(3)
        assertThat(source.getBundle()).isSuccess(buildBundle("foo"))
    }

    @Test
    fun closeSource() {
        scheduler.tick(Duration.ZERO)
        Assertions.assertThat(property.getValue()).isEqualTo("foo")

        source.shutdown()
        Assertions.assertThat(property.getValue()).isEqualTo("foo")

        nextResult.set(ResultK.Success(buildBundle("bar")))
        scheduler.tick(Duration.ofMinutes(5))
        Assertions.assertThat(property.getValue()).isEqualTo("foo")
    }
}

private fun buildBundle(propValue: String) = ApplicationDto(mapOf("prop" to propValue), emptyMap())

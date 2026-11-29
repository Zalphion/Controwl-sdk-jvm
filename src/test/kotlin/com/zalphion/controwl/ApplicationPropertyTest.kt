package com.zalphion.controwl

import com.zalphion.controwl.ApplicationProperty.Companion.create
import com.zalphion.controwl.dto.ApplicationDto
import com.zalphion.controwl.lib.ResultK
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test
import java.util.concurrent.atomic.AtomicBoolean

class ApplicationPropertyTest {

    @Test
    fun missingProperty() {
        val property = ApplicationDto(emptyMap(), emptyMap()).toSource().property("missing", "default")

        Assertions.assertThat(property.getValue()).isEqualTo("default")
    }

    @Test
    fun stringProperty() {
        val property = ApplicationDto(
            properties = mapOf("str" to "prop one"),
            flags = emptyMap()
        ).toSource().property("str", "default")

        Assertions.assertThat(property.getValue()).isEqualTo("prop one")
    }

    @Test
    fun intProperty() {
        val property: ApplicationProperty<Int> = ApplicationDto(
            properties = mapOf("num" to "1"),
            flags = emptyMap()
        ).toSource().property("str", String::toInt, 42)

        Assertions.assertThat(property.getValue()).isEqualTo(42)
    }

    @Test
    fun propertyWithDefaultSupplier() {
        val ref = AtomicBoolean(false)
        val property = create<Boolean?> { ref.get() }

        Assertions.assertThat(property.getValue()).isEqualTo(false)

        ref.set(true)
        Assertions.assertThat(property.getValue()).isEqualTo(true)
    }

    @Test
    fun getValue_sourceFailure() {
        val source = Controwl { ResultK.Failure(IllegalStateException("foo")) }
        Assertions.assertThat(source.property("str", "default").getValue())
            .isEqualTo("default")
    }
}

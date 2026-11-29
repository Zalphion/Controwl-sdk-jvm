package com.zalphion.controwl.dto

import com.zalphion.controwl.Controwl
import com.zalphion.controwl.Subject
import com.zalphion.controwl.TestFixtures
import com.zalphion.controwl.lib.ResultK
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test
import java.util.concurrent.atomic.AtomicInteger

class TargetingRuleDtoTest {
    private val source = TestFixtures.getSource()
    private val flag = source.flag("lasers", "off")

    @Test
    fun getVariant_fromOverride() {
        Assertions.assertThat(flag.getVariant("user1")).isEqualTo("on")
        Assertions.assertThat(flag.getVariant("user2")).isEqualTo("off")
    }

    @Test
    fun getVariant_notFound() {
        Assertions.assertThat(source.flag("missing", "default").getVariant("user1"))
            .isEqualTo("default")
    }

    @Test
    fun getVariant_sourceFailure() {
        val source = Controwl { ResultK.Failure("foo") }
        Assertions.assertThat(source.flag("lasers", "default").getVariant("user1"))
            .isEqualTo("default")
    }

    @Test
    fun getVariant_fromBucketing() {
        Assertions.assertThat(flag.getVariant("user3")).isEqualTo("on")
        Assertions.assertThat(flag.getVariant("user6")).isEqualTo("off")
    }

    @Test
    fun getVariant_emptyBuckets() {
        Assertions.assertThat(source.flag("treats", "none").getVariant("toggles"))
            .isEqualTo("none")
    }

    @Test
    fun getVariant_stickyBuckets() {
        val offThreshold = AtomicInteger(2)
        val saltBytes = "salt".toByteArray()

        val rule = TargetingRuleDto(
            condition = ConditionDto.None,
            buckets = listOf(
                BucketDto("off", offThreshold.get()),
                BucketDto("on", 8)
            )
        )

        val offSubjectsBefore = rule.getManyVariants(saltBytes)
            .filter { it.second == "off" }
            .map { it.first }
            .toSet()

        offThreshold.set(4)

        val offSubjectsAfter = rule.getManyVariants(saltBytes)
            .filter { it.second == "off" }
            .map { it.first }
            .toSet()

        Assertions.assertThat(offSubjectsAfter).hasSizeGreaterThan(offSubjectsBefore.size)
        Assertions.assertThat(offSubjectsAfter).containsAll(offSubjectsBefore)
    }

    companion object {
        private fun TargetingRuleDto.getManyVariants(saltBytes: ByteArray) = (0..999).map {
            val recipient = Subject.builder("user$it").build()
            recipient to evaluate(recipient, saltBytes)
        }
    }
}

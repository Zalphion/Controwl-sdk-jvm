package com.zalphion.controwl.dto

import com.zalphion.controwl.Subject
import com.zalphion.controwl.lib.assertThat
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test

class FlagDtoTest {

    private val admin = Subject.builder()
        .string("type", "admin")
        .number("salesVolume", 0.toDouble())
        .build("admin1")

    private val ceo = Subject.builder()
        .string("type", "admin")
        .number("salesVolume", 0.toDouble())
        .build("ceo1")

    private val whale = Subject.builder()
        .string("type", "whale")
        .number("salesVolume", 9_001.toDouble())
        .build("whale1")

    private val bigSpender = Subject.builder()
        .string("type", "fish")
        .number("salesVolume", 8_000.toDouble())
        .build("bigSpender1")

    private val fish = Subject.builder()
        .string("type", "fish")
        .number("salesVolume", 100.toDouble())
        .build("fish1")

    private val gem = Subject.builder()
        .string("tag", "fish")
        .number("salesVolume", 1_200.toDouble())
        .build("gem3")

    private val importantUpgrade = FlagDto("ABC123", listOf(
        // override 1 (test accounts)
        TargetingRuleDto(
            condition = ConditionDto.Single(
                attributeRef = SubjectIdAttributeRefDto,
                operator = OperatorDto.StringInSet(setOf(admin.id, "admin2")),
                negated = false
            ),
            buckets = listOf(BucketDto("onForTesting", 100))
        ),
        // override 2 (non-technical admins)
        TargetingRuleDto(
            condition = ConditionDto.Single(
                attributeRef = SubjectIdAttributeRefDto,
                operator = OperatorDto.StringInSet(setOf(ceo.id)),
                negated = false
            ),
            buckets = listOf(BucketDto("don't let them find out", 100))
        ),
        // audience (whales)
        TargetingRuleDto(
            condition = ConditionDto.Any(listOf(
                ConditionDto.Single(
                    attributeRef = NamedAttributeRefDto("type"),
                    operator = OperatorDto.StringEqualTo("whale"),
                    negated = false
                ),
                ConditionDto.Single(
                    attributeRef = NamedAttributeRefDto("salesVolume"),
                    operator = OperatorDto.NumberLessThan(4_000.toDouble()),
                    negated = true
                )
            )),
            buckets = listOf(BucketDto("we are cowards", 100))
        ),
        // General Audience
        TargetingRuleDto(
            condition = ConditionDto.None,
            buckets = listOf(BucketDto("guinea pig", 40), BucketDto("soon", 60))
        )
    ))

    @Test
    fun `evaluate - matches override`() {
        assertThat(importantUpgrade.evaluate(admin)).isSuccess("onForTesting")
        assertThat(importantUpgrade.evaluate(ceo)).isSuccess("don't let them find out")
    }

    @Test
    fun `evaluate - not found`() {
        val flag = FlagDto("ABC123", emptyList())

        assertThat(flag.evaluate(admin)).isFailure(IllegalStateException::class, "No matching rule found for $admin")
    }

    @Test
    fun `evaluate - from general`() {
        assertThat(importantUpgrade.evaluate(gem)).isSuccess("guinea pig")
        assertThat(importantUpgrade.evaluate(fish)).isSuccess("soon")
    }

    @Test
    fun `evaluate - from audience`() {
        assertThat(importantUpgrade.evaluate(whale)).isSuccess("we are cowards")
        assertThat(importantUpgrade.evaluate(bigSpender)).isSuccess("we are cowards")
    }

    @Test
    fun `evaluate sticky buckets`() {
        fun flag(on: Int) = FlagDto("ABC123", listOf(
            TargetingRuleDto(
                condition = ConditionDto.None,
                buckets = listOf(BucketDto("off", 100 - on), BucketDto("on", on))
            )
        ))


        val onSubjectsBefore = flag(20).evaluateMany()
            .filter { it.second == "on" }
            .map { it.first }
            .toSet()

        val onSubjectsAfter = flag(60).evaluateMany()
            .filter { it.second == "on" }
            .map { it.first }
            .toSet()

        Assertions.assertThat(onSubjectsAfter).hasSizeGreaterThan(onSubjectsBefore.size)
        Assertions.assertThat(onSubjectsAfter).containsAll(onSubjectsBefore)
    }
}

private fun FlagDto.evaluateMany() = (0..999).map {
    val recipient = Subject.builder().build("user$it")
    recipient.id to evaluate(recipient).orElseThrow()
}

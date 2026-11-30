package com.zalphion.controwl.dto

import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test

class DeserializationTest {

    @Test
    fun deserialize() {
        val bundle = javaClass
            .getResourceAsStream("bundle1.json")!!
            .use { it.reader().readText() }
            .let { JsonAdapters.applicationBundle.fromJson(it) }

        Assertions.assertThat(bundle).isEqualTo(
            ApplicationDto(
                properties = mapOf(
                    "prop1" to "prop one",
                    "prop2" to "prop two"
                ),
                flags = mapOf(
                    "dashboard" to FlagDto(
                        saltHex = "CDE51E17BAC2CE09D57DAE38107E195C164DCBF59614FE576E68CDEA2AA3BD37",
                        rules = listOf(
                            TargetingRuleDto(
                                condition = ConditionDto.Single(
                                    attributeRef = SubjectIdAttributeRefDto,
                                    operator = OperatorDto.StringInSet("user1", "user2"),
                                    negated = false
                                ),
                                buckets = listOf(BucketDto("on", 100))
                            ),
                            TargetingRuleDto(
                                condition = ConditionDto.All(
                                    ConditionDto.Single(
                                        attributeRef = NamedAttributeRefDto("type"),
                                        operator = OperatorDto.StringEqualTo("whale"),
                                        negated = true
                                    ),
                                    ConditionDto.Single(
                                        attributeRef = NamedAttributeRefDto("monthlySpend"),
                                        operator = OperatorDto.NumberGreaterThan(1_000.toDouble()),
                                        negated = false
                                    )
                                ),
                                buckets = listOf(BucketDto("off", 100))
                            ),
                            TargetingRuleDto(
                                condition = ConditionDto.None,
                                buckets = listOf(BucketDto("off", 80), BucketDto("on", 20))
                            )
                        )
                    )
                )
            )
        )
    }
}
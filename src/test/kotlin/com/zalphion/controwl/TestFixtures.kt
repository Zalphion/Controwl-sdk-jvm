package com.zalphion.controwl

object TestFixtures {
    private val json = """
{
  "flags": {
    "dashboard": {
      "overrides": { "user0": "on" },
      "audiences": [
        {
          "strategy": {
            "type": "static",
            "weights": [
              { "variantName": "maybe", "threshold": 4 },
              { "variantName": "off", "threshold": 14 },
              { "variantName": "on", "threshold": 14 }
            ]
          },
          "operator": "Or",
          "rules": [
            {
              "attributeRef": { "type": "subjectId" },
              "operator": {
                "type": "stringIn",
                "operand": ["user42", "user123", "user999"]
              },
              "negated": false
            },
            {
              "attributeRef": { "type": "attribute", "name": "type" },
              "operator": { "type": "stringEqualTo", "operand": "tester" },
              "negated": false
            }
          ]
        }
      ],
      "saltHex": "ABCDEF123456"
    }
  },
  "properties": { "excitement": "2" }
}

""".trimIndent()

    fun getSource() = Controwl.fromJson(json)
}

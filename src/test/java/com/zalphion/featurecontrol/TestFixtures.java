package com.zalphion.featurecontrol;

import com.zalphion.featurecontrol.source.ApplicationSource;
import com.zalphion.featurecontrol.source.StaticApplicationSource;
import org.jspecify.annotations.NonNull;

public class TestFixtures {

    private TestFixtures() {}

    private static final String json = """
{
  "flags": {
    "lasers": {
      "overrides": {
        "user1": "on",
        "user2": "off"
      },
      "audiences": [
        {
          "rules": [],
          "operator": "And",
          "buckets": [
            {
              "variantName": "off",
              "threshold": 2
            },
            {
              "variantName": "on",
              "threshold": 8
            }
          ]
        }
      ],
      "saltBase64": "bG9sY2F0cw=="
    },
    "treats": {
      "overrides": {},
      "audiences": [],
      "saltBase64": "ZmxhZzI="
    }
  },
  "properties": {
    "str": "prop one",
    "num": 42
  }
}
""";

    @NonNull public static ApplicationSource getSource() {
        return StaticApplicationSource.fromString(json);
    }
}

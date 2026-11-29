# Controwl-sdk-java

[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)
[![License](https://img.shields.io/maven-central/v/com.zalphion.featurecontrol/sdk-java)](https://mvnrepository.com/artifact/com.zalphion.featurecontrol)

Official Java SDK for the Feature Control Platform.

## Requirements

- Java 17+

## Quickstart

```kotlin
dependencies {
    implementation("com.zalphion.controwl:sdk-java:<version>")
}
```

```java
// Build a client
final Controwl features = Controwl.cloud(System.getenv("CONTROWL_SDK_KEY"));

// Make a reference to a particular flag and inject it into your application
final FeatureFlag myFeature = features.flag("my-feature", "default-variant");

// evaluate it for a particular subject at any time
final String currentVariant = myFeature.getVariant("user1");
```

## Read More

See more [Examples](https://github.com/Zalphion/FeatureControl-sdk-java/tree/main/src/testFixtures/java/example),
including how to incorporate it into your application, and control it during tests.
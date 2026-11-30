# Controwl SDK for JVM

[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)
[![License](https://img.shields.io/maven-central/v/com.zalphion.featurecontrol/sdk-java)](https://mvnrepository.com/artifact/com.zalphion.featurecontrol)

Official Java/Kotlin SDK for Zalphion Controwl.
Evaluate flags and subscribe to properties in your applications.

## Requirements

- Java 17+

## QuickStart

### Gradle

```kotlin

dependencies {
    implementation("com.zalphion.controwl:sdk:<version>")
}
```

### Kotlin

```kotlin
// Build a client
val features = Controwl.cloud(System.getenv("CONTROWL_SDK_KEY"))

// Make a reference to a particular flag and inject it into your application
val myFeature = features.flag("my-feature", "default-variant")

// evaluate it for a particular subject at any time
val currentVariant = myFeature.evaluate("user1")
```

### Java

```java
// Build a client
final Controwl features = Controwl.cloud(System.getenv("CONTROWL_SDK_KEY"));

// Make a reference to a particular flag and inject it into your application
final FeatureFlag myFeature = features.flag("my-feature", "default-variant");

// evaluate it for a particular subject at any time
final String currentVariant = myFeature.evaluate("user1");
```

## Examples

Check out the [Examples Module](https://github.com/Zalphion/FeatureControl-sdk-java/tree/main/examples)
to learn how to use the SDK in your application, and control it in your tests.
plugins {
    `java-library`
    `java-test-fixtures`
    alias(libs.plugins.lombok)
    alias(libs.plugins.maven.publish)
    alias(libs.plugins.catalog.update)
}

dependencies {
    compileOnly(libs.jspecify)

    implementation(libs.moshi)
    implementation(libs.moshi.adapters)
    implementation(libs.okhttp3)
    implementation(libs.slf4j.api)

    testImplementation(libs.junit.jupiter.api)
    testImplementation(libs.assertj)
    testImplementation(libs.javalin)

    testRuntimeOnly(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)

    testFixturesRuntimeOnly(libs.slf4j.simple)
}

configurations {
    testFixturesApi {
        extendsFrom(configurations.compileOnly.get())
        extendsFrom(configurations.implementation.get())
    }
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

repositories {
    mavenCentral()
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.maven.publish)
    alias(libs.plugins.catalog.update)
    alias(libs.plugins.ksp)
}

allprojects {
    pluginManager.apply("kotlin")

    repositories {
        mavenCentral()
    }

    java {
        toolchain {
            languageVersion = JavaLanguageVersion.of(17)
        }
    }

    // targeting old java and kotlin versions for legacy codebase support
    kotlin {
        jvmToolchain(17)
        compilerOptions {
            apiVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_1_9)
            languageVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_1_9)
        }
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }
}

dependencies {
    api(libs.slf4j.api)
    api(libs.okhttp3)

    implementation(libs.moshi)
    implementation(libs.kotshi.api)

    ksp(libs.kotshi.compiler)

    testImplementation(libs.forkhandles.time4k)
    testImplementation(libs.javalin)
    testImplementation(libs.assertj)
    testImplementation(libs.junit.jupiter.api)

    testRuntimeOnly(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
    testRuntimeOnly(libs.slf4j.simple)
}
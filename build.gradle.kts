plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-test-fixtures`
    alias(libs.plugins.maven.publish)
    alias(libs.plugins.catalog.update)
    alias(libs.plugins.ksp)
}

dependencies {
    api(libs.jspecify)
    api(libs.slf4j.api)
    api(libs.okhttp3)

    implementation(libs.moshi)
    implementation(libs.kotshi.api)

    testRuntimeOnly(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)

    ksp(libs.kotshi.compiler)

    testImplementation(libs.forkhandles.time4k)

    testFixturesApi(libs.javalin)
    testFixturesApi(libs.assertj)
    testFixturesApi(libs.junit.jupiter.api)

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

// targeting old java and kotlin versions for legacy codebase support
kotlin {
    jvmToolchain(17)
     compilerOptions {
         apiVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_1_9)
         languageVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_1_9)
     }
 }

repositories {
    mavenCentral()
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

configure<SourceSetContainer> {
    getByName("main").java.srcDir(layout.buildDirectory.dir("generated/sources/apiAssetVersions/kotlin"))
}
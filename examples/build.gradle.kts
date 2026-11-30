dependencies {
    implementation(project(":"))
    implementation(libs.javalin)

    runtimeOnly(libs.slf4j.simple)

    testImplementation(libs.junit.jupiter.api)
    testImplementation(libs.assertj)

    testRuntimeOnly(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}
plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(libs.jsoup)
    testImplementation(kotlin("test"))
}

tasks.test {
    // No useJUnitPlatform(): kotlin("test") then resolves to kotlin-test-junit, which
    // brings JUnit 4 and its runner with it. On the JUnit 5 platform the engine is a
    // separate artifact, and if it is absent Gradle reports zero tests run rather
    // than failing — a silent hole under the project's whole verification story.
    testLogging { events("passed", "failed", "skipped") }
}

plugins {
    kotlin("jvm") version "1.9.0"
    application
}

group = "com.fauziyasin"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-jdk8:1.7.1")
    testImplementation("org.jetbrains.kotlin:kotlin-test:1.9.0")
}

application {
    mainClass.set("com.fauziyasin.onboarding.main.OnboardingAppKt")
}

kotlin {
    jvmToolchain(17)
}

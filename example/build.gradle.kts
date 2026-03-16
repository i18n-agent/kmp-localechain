plugins {
    kotlin("jvm") version "1.9.23"
    application
}

group = "com.i18nagent.example"
version = "1.0.0"

dependencies {
    // Published to mavenLocal from the parent project
    // (../gradlew :locale-chain:publishJvmPublicationToMavenLocal)
    implementation("com.i18nagent:locale-chain-kmp:0.1.0")
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("MainKt")
}

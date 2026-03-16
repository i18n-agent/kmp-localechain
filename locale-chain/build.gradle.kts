plugins {
    alias(libs.plugins.kotlinMultiplatform)
    id("maven-publish")
}

group = "com.i18nagent"
version = "0.1.0"

kotlin {
    jvm()

    iosArm64()
    iosSimulatorArm64()
    iosX64()

    js(IR) {
        browser()
        nodejs()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.coroutines.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.coroutines.test)
        }
    }
}

publishing {
    publications.withType<MavenPublication> {
        // Keep Kotlin's default per-target suffixed artifactIds (e.g. locale-chain-kmp-jvm)
        // but rebase them from "locale-chain" to "locale-chain-kmp"
        artifactId = artifactId.replace("locale-chain", "locale-chain-kmp")

        pom {
            name.set("LocaleChain for Kotlin Multiplatform")
            description.set("Smart locale fallback chains for Kotlin Multiplatform")
            url.set("https://github.com/i18n-agent/kmp-localechain")

            licenses {
                license {
                    name.set("MIT License")
                    url.set("https://opensource.org/licenses/MIT")
                }
            }

            developers {
                developer {
                    id.set("i18nagent")
                    name.set("i18nagent.ai")
                    url.set("https://i18nagent.ai")
                }
            }

            scm {
                url.set("https://github.com/i18n-agent/kmp-localechain")
                connection.set("scm:git:git://github.com/i18n-agent/kmp-localechain.git")
                developerConnection.set("scm:git:ssh://github.com/i18n-agent/kmp-localechain.git")
            }
        }
    }
}

plugins {
    // Umoznuje Gradlu automaticky stahnout JDK 25 toolchain, pokud ho
    // nemas lokalne nainstalovany (viz build.gradle.kts).
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.9.0"
}

rootProject.name = "qplay-plugin"

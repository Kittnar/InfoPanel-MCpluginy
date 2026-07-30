import org.gradle.jvm.toolchain.JvmVendorSpec

plugins {
    java
    id("com.gradleup.shadow") version "8.3.6"
}

group = "cz.qplay"
version = "1.0.0"
description = "QPlay - hlavni herni plugin (hrac. data, ekonomika, VIP, sync do MySQL pro web panel)"

// ---------------------------------------------------------------------
// Paper 26.2 (Minecraft 2026 "drop" versioning) vyzaduje JDK 25 pro
// preklad proti paper-api. Pokud lokalne nemas JDK 25, Gradle si ho
// (pri pripojeni k internetu) samo stahne diky toolchain resolveru
// - staci mit v ~/.gradle/init.d povoleny org.gradle.toolchains.foojay-resolver-convention
// plugin (viz settings.gradle.kts komentar) nebo JDK 25 doinstalovat rucne.
// ---------------------------------------------------------------------
java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
        vendor.set(JvmVendorSpec.ADOPTIUM)
    }
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/") { name = "papermc" }
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.2.build.+")

    // Vlastni DB vrstva (sdilena MySQL databaze s qplay-api / web panelem)
    implementation("com.zaxxer:HikariCP:6.2.1")
    implementation("com.mysql:mysql-connector-j:9.1.0")

    // Testy
    testImplementation(platform("org.junit:junit-bom:5.11.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

tasks {
    test {
        useJUnitPlatform()
    }

    compileJava {
        options.encoding = "UTF-8"
        options.release.set(25)
    }

    processResources {
        val props = mapOf("version" to project.version)
        inputs.properties(props)
        filteringCharset = "UTF-8"
        filesMatching("plugin.yml") {
            expand(props)
        }
    }

    shadowJar {
        archiveClassifier.set("")
        archiveBaseName.set("qplay-plugin")
        // Relokace tretich stran, aby nekolidovaly s jinymi pluginy na serveru
        relocate("com.zaxxer.hikari", "cz.qplay.plugin.libs.hikari")
        relocate("com.mysql", "cz.qplay.plugin.libs.mysql")
        minimize {
            exclude(dependency("com.mysql:mysql-connector-j:.*"))
        }
    }

    build {
        dependsOn(shadowJar)
    }
}

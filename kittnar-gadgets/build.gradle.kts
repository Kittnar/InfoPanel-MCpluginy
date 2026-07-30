import org.gradle.jvm.toolchain.JvmVendorSpec

plugins {
    java
    id("com.gradleup.shadow") version "8.3.6"
}

group = "cz.kittnar"
version = "1.0.0"
description = "Kittnar Gadgets - originalni sada kosmetickych gadgetu (rybarske/moreplavecke tema) + vestavene REST API"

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

    // Vlastni uloziste (SQLite - zero-config, jeden soubor; MySQL jde zapnout v config.yml)
    implementation("com.zaxxer:HikariCP:6.2.1")
    implementation("org.xerial:sqlite-jdbc:3.47.1.0")
    implementation("com.mysql:mysql-connector-j:9.1.0")

    // Vestavene REST API pro budouci web obchod / admin panel.
    // Zamerne pouzivame vestaveny JDK com.sun.net.httpserver.HttpServer misto
    // plnohodnotneho web frameworku (Javalin/Jetty apod.) - v shadovanem
    // Minecraft pluginu casto zpusobuje konflikty classloaderu se serverem
    // nebo jinymi pluginy. Jackson pouzivame jen pro (de)serializaci JSON.
    implementation("com.fasterxml.jackson.core:jackson-databind:2.18.2")
}

tasks {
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
        archiveBaseName.set("kittnar-gadgets")
        relocate("com.zaxxer.hikari", "cz.kittnar.gadgets.libs.hikari")
        relocate("org.sqlite", "cz.kittnar.gadgets.libs.sqlite")
        relocate("com.mysql", "cz.kittnar.gadgets.libs.mysql")
        relocate("com.fasterxml.jackson", "cz.kittnar.gadgets.libs.jackson")
        mergeServiceFiles()
    }

    build {
        dependsOn(shadowJar)
    }
}

plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.3.0"
    id("org.jetbrains.intellij.platform") version "2.16.0"
}

group = "sk.typecek"
version = "0.1.3"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    intellijPlatform {
        webstorm("2026.1.1")
        pluginVerifier()
    }
}

intellijPlatform {
    pluginConfiguration {
        id = "sk.typecek.jetbrains"
        name = "Typecek"
        description = """
            JetBrains IDE support for Typecek typed templates.
            Provides .tc file recognition, syntax highlighting, tag completions,
            hover documentation, Typecek language-server diagnostics, type-aware
            completions, and navigation for template and TypeScript references.
        """.trimIndent()
        version = project.version.toString()

        ideaVersion {
            sinceBuild = "251"
        }

        vendor {
            name = "Typecek"
            url = "https://github.com/rousek/typecek"
        }
    }

    signing {
        certificateChain = providers.gradleProperty("intellijPlatformSigningCertificateChain")
        privateKey = providers.gradleProperty("intellijPlatformSigningPrivateKey")
        password = providers.gradleProperty("intellijPlatformSigningPrivateKeyPassword")
    }

    publishing {
        token = providers.gradleProperty("intellijPlatformPublishingToken")
    }
}

tasks {
    patchPluginXml {
        changeNotes = """
            Improved native syntax highlighting for Typecek host code, TypeScript-like code, strings, comments, and HTML-like tags.
        """.trimIndent()
    }
}

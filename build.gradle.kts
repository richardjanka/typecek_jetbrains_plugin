plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.3.0"
    id("org.jetbrains.intellij.platform") version "2.16.0"
}

group = "sk.typecek"
version = "0.2.0"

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
        bundledPlugin("JavaScript")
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
            Delegate host-code highlighting to native WebStorm TypeScript, HTML, CSS, and SCSS highlighters, while highlighting Typecek tags separately.
        """.trimIndent()
    }
}

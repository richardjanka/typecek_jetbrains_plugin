plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.0.21"
    id("org.jetbrains.intellij.platform") version "2.16.0"
}

group = "sk.typecek"
version = "0.1.0"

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
        intellijIdeaCommunity("2025.1")
        bundledPlugin("com.intellij.java")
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
            hover documentation, basic template diagnostics, and navigation for
            template file references.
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
            Initial Typecek JetBrains plugin MVP.
        """.trimIndent()
    }
}

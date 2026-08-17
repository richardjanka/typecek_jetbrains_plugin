import org.jetbrains.intellij.platform.gradle.TestFrameworkType

plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.3.0"
    id("org.jetbrains.intellij.platform") version "2.16.0"
}

group = "sk.typecek"
version = "0.3.2"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    intellijPlatform {
        webstorm("2026.2.1")
        pluginVerifier()
        testFramework(TestFrameworkType.Platform)
    }
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.opentest4j:opentest4j:1.3.0")
}

tasks.test {
    useJUnit()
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
            sinceBuild = "262"
        }

        vendor {
            name = "Typecek"
            url = "https://github.com/rousek/typecek"
        }
    }

    pluginVerification {
        ides {
            recommended()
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
            <h3>0.3.2</h3>
            <ul>
                <li>Removed the hard dependency on the JavaScript plugin (<code>com.intellij.modules.javascript</code>), which no longer resolves in 2026.2 IDEs. The plugin now installs in any IntelliJ-based IDE; TypeScript/HTML/SCSS host highlighting inside <code>.tc</code> files is used when the corresponding plugins are present.</li>
                <li>Migrated to the renamed LSP API (<code>LspIntegrationProvider</code> / <code>ProjectWideLspClientDescriptor</code>) to drop deprecated API usages. Minimum supported IDE version is now 2026.2.</li>
            </ul>
            <h3>0.3.1</h3>
            <ul>
                <li>LSP support is now an optional dependency, so the plugin installs on IntelliJ IDEA Community and other IDEs without the LSP module (LSP features only activate where the module is present).</li>
                <li>Replaced deprecated <code>TextAttributesKey.createTextAttributesKey(name, TextAttributes)</code> calls with platform color-key fallbacks; replaced deprecated file-chooser APIs in the Settings panel.</li>
            </ul>
            <h3>0.3.0</h3>
            <ul>
                <li>Real PSI parser: every Typecek tag becomes a typed PSI node, blocks (#if/#for/#with/#switch/#layout/#raw) wrap as BLOCK_STATEMENT.</li>
                <li>Tag completion (previously implemented but never registered) now actually fires inside <code>{{ }}</code>.</li>
                <li>Cmd-/Ctrl-click on partial, layout, and import paths now navigates to the referenced file (previously dead code).</li>
                <li>Annotator: detects unmatched openers/closers, mismatched pairs (e.g. <code>{{#if}}</code> closed with <code>{{/for}}</code>), duplicate <code>#layout</code>, and unknown directives.</li>
                <li>Brace matcher for <code>{{ }}</code> and <code>{{{ }}}</code>; commenter for <code>{{! ... }}</code>.</li>
                <li>Folding for blocks and multi-line comments; structure view (Cmd-7) shows imports + nested blocks.</li>
                <li>Color settings page under Settings | Editor | Color Scheme | Typecek.</li>
                <li>Settings UI for Node.js path and LSP options under Settings | Languages &amp; Frameworks | Typecek.</li>
                <li>Balloon notification when Node.js cannot be found, with action to open the new settings panel.</li>
                <li>Multi-import support: templates with multiple <code>{{#import T from "..."}}</code> directives now resolve all of them.</li>
                <li>Lexer recognizes triple-brace raw output <code>{{{ ... }}}</code> and per-prefix tag tokens (<code>#</code>, <code>/</code>, <code>&gt;</code>, <code>!</code>, <code>@</code>).</li>
                <li>Completion list updated to upstream syntax: <code>#for</code> (was <code>#each</code>), <code>#switch</code>/<code>#case</code>/<code>#default</code>, <code>#raw</code>, <code>#empty</code>, <code>@content</code>/<code>@index</code>/<code>@first</code>/<code>@last</code>/<code>@length</code>.</li>
                <li>Removed dead code: duplicate goto-declaration handler and standalone documentation provider.</li>
                <li>Added lexer + parser test suites with golden PSI dumps.</li>
            </ul>
            <h3>0.2.0</h3>
            <ul>
                <li>Delegate host-code highlighting to native WebStorm TypeScript, HTML, CSS, and SCSS highlighters, while highlighting Typecek tags separately.</li>
            </ul>
        """.trimIndent()
    }
}

# Typecek JetBrains Plugin

JetBrains IDE support for [Typecek](https://github.com/rousek/typecek), a typed templating language for TypeScript.

## Features

- `.tc`, `.html.tc`, and `.ts.tc` file recognition
- Typecek tag syntax highlighting
- tag and directive completion
- hover documentation for Typecek tags
- TypeScript-aware Typecek diagnostics, property completions, hover type info, and go to definition through the bundled Typecek language server
- navigation for quoted template references in `{{#import}}`, `{{#layout}}`, and `{{> partial}}`
- basic diagnostics for unclosed or unmatched `{{ ... }}` tag delimiters

## Status

This plugin bundles the same Typecek language server used by the VS Code extension. It requires Node.js to be available. If WebStorm cannot find Node, set `TYPECEK_NODE_PATH` to the absolute path of your Node executable.

## Build

```bash
./gradlew buildPlugin
```

## Run In IDE

```bash
./gradlew runIde
```

This starts a WebStorm 2026.1.1 sandbox with the plugin installed.

## Install From Disk

```bash
./gradlew buildPlugin
```

Then install `build/distributions/typecek-jetbrains-0.2.0.zip` in WebStorm with Settings | Plugins | Install Plugin from Disk.

## Publish

The first JetBrains Marketplace upload must be done manually:

1. Build the plugin ZIP:

   ```bash
   ./gradlew buildPlugin
   ```

2. Upload `build/distributions/typecek-jetbrains-0.2.0.zip` in JetBrains Marketplace with Add new plugin.

For later versions, configure signing and a Marketplace token through Gradle properties or environment variables:

```bash
export ORG_GRADLE_PROJECT_intellijPlatformPublishingToken="..."
export ORG_GRADLE_PROJECT_intellijPlatformSigningCertificateChain="..."
export ORG_GRADLE_PROJECT_intellijPlatformSigningPrivateKey="..."
export ORG_GRADLE_PROJECT_intellijPlatformSigningPrivateKeyPassword="..."
./gradlew publishPlugin
```

## Next Steps

- Add plugin settings UI for Node path and Typecek language-server options.
- Add automated IDE tests for LSP startup and `.tc` language features.
- Revisit embedded HTML/TypeScript highlighting parity with the VS Code TextMate grammars.

## License

MIT

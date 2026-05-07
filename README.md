# Typecek JetBrains Plugin

JetBrains IDE support for [Typecek](https://github.com/rousek/typecek), a typed templating language for TypeScript.

## Features

- `.tc`, `.html.tc`, and `.ts.tc` file recognition
- Typecek tag syntax highlighting
- tag and directive completion
- hover documentation for Typecek tags
- navigation for quoted template references in `{{#import}}`, `{{#layout}}`, and `{{> partial}}`
- basic diagnostics for unclosed or unmatched `{{ ... }}` tag delimiters

## Status

This plugin provides the editor foundation for Typecek templates. Full TypeScript-driven diagnostics, property completions, and type-aware navigation are planned as a follow-up through a Typecek CLI or language-server integration.

## Build

```bash
./gradlew buildPlugin
```

## Run In IDE

```bash
./gradlew runIde
```

## Install From Disk

```bash
./gradlew buildPlugin
```

Then install `build/distributions/typecek-jetbrains-0.1.0.zip` in a JetBrains IDE with Settings | Plugins | Install Plugin from Disk.

## Publish

The first JetBrains Marketplace upload must be done manually:

1. Build the plugin ZIP:

   ```bash
   ./gradlew buildPlugin
   ```

2. Upload `build/distributions/typecek-jetbrains-0.1.0.zip` in JetBrains Marketplace with Add new plugin.

For later versions, configure signing and a Marketplace token through Gradle properties or environment variables:

```bash
export ORG_GRADLE_PROJECT_intellijPlatformPublishingToken="..."
export ORG_GRADLE_PROJECT_intellijPlatformSigningCertificateChain="..."
export ORG_GRADLE_PROJECT_intellijPlatformSigningPrivateKey="..."
export ORG_GRADLE_PROJECT_intellijPlatformSigningPrivateKeyPassword="..."
./gradlew publishPlugin
```

## Next Steps

The remaining high-value feature is full TypeScript-driven diagnostics and completions. The current plugin is structured so that an external Typecek CLI or language-server-backed implementation can be added without replacing the file type, highlighting, completion, hover, or navigation foundation.

## License

MIT

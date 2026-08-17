# Typecek JetBrains Plugin

JetBrains IDE support for [Typecek](https://github.com/rousek/typecek), a typed templating language for TypeScript.

## Features

- `.tc`, `.html.tc`, and `.ts.tc` file recognition with host-aware syntax highlighting (TypeScript / HTML / SCSS embedded between `{{ }}` tags)
- Real PSI parser: every Typecek tag is a typed PSI node, blocks (`#if`, `#for`, `#with`, `#switch`, `#layout`, `#raw`) wrap as `BLOCK_STATEMENT`
- Tag and directive completion inside `{{ }}` (`#if`, `#for`, `#with`, `#switch`, `#layout`, `#raw`, `#empty`, `else`, `else if`, `>`, `!`, `@content`, `@index`, `@first`, `@last`, `@length`, …)
- Hover documentation for Typecek tags; falls back to TypeScript-aware type info when available
- Cmd-/Ctrl-click navigates to:
  - the referenced file in `{{#import}}`, `{{#layout}}`, and `{{> "partial"}}`
  - the TypeScript declaration of identifiers and dotted property paths inside `{{ ... }}`
- Diagnostics:
  - block-pair validation (`{{#if}} … {{/if}}`)
  - mismatched closes (`{{#if}}` closed with `{{/for}}`)
  - duplicate `#layout` declarations
  - unknown directives
- Brace matcher for `{{ }}` and `{{{ }}}`; block commenter inserts `{{! ... }}`
- Folding for blocks and multi-line `{{! }}` comments
- Structure view (Cmd-7 / Alt-7) showing imports, layout, and the nested block hierarchy
- Color settings page under **Settings → Editor → Color Scheme → Typecek**
- Settings panel under **Settings → Languages & Frameworks → Typecek** (Node.js path, type-check options, hover/completion toggles)
- TypeScript-aware Typecek diagnostics, property completions, and hover type info through the bundled Typecek language server

## Compatibility

Requires an IntelliJ-based IDE 2026.2 or newer (`since-build` 262). The plugin has no hard dependency on the JavaScript plugin: on IDEs without it (e.g. IntelliJ IDEA Community) `.tc` files still get Typecek tag highlighting and the language server, only the native TypeScript/HTML/SCSS host highlighting is unavailable. LSP features require the platform LSP module (Ultimate/WebStorm/PhpStorm/PyCharm Pro etc.).

## Status

This plugin bundles the same Typecek language server used by the VS Code extension. It requires Node.js to be available. Configure the path in **Settings → Languages & Frameworks → Typecek**, or fall back to the `TYPECEK_NODE_PATH` environment variable. If neither is set, the plugin tries `/opt/homebrew/bin/node`, `/usr/local/bin/node`, `/usr/bin/node`, and finally `node` on `PATH`. If nothing is found, a balloon notification with a "Open Settings" action is shown when you open a `.tc` file.

## Build

```bash
./gradlew buildPlugin
```

## Test

```bash
./gradlew test
```

Lexer tests and parser tests with golden PSI dumps live under `src/test/`. Re-generate the goldens after intentional parser changes with:

```bash
OVERWRITE_TESTDATA=true ./gradlew test
```

## Run In IDE

```bash
./gradlew runIde
```

This starts a WebStorm 2026.2.1 sandbox with the plugin installed.

## Install From Disk

```bash
./gradlew buildPlugin
```

Then install `build/distributions/typecek-jetbrains-0.3.2.zip` in WebStorm with **Settings → Plugins → Install Plugin from Disk**.

## Publish

The first JetBrains Marketplace upload must be done manually:

1. Build the plugin ZIP:

   ```bash
   ./gradlew buildPlugin
   ```

2. Upload `build/distributions/typecek-jetbrains-0.3.2.zip` in JetBrains Marketplace with **Add new plugin**.

For later versions, configure signing and a Marketplace token through Gradle properties or environment variables:

```bash
export ORG_GRADLE_PROJECT_intellijPlatformPublishingToken="..."
export ORG_GRADLE_PROJECT_intellijPlatformSigningCertificateChain="..."
export ORG_GRADLE_PROJECT_intellijPlatformSigningPrivateKey="..."
export ORG_GRADLE_PROJECT_intellijPlatformSigningPrivateKeyPassword="..."
./gradlew publishPlugin
```

## Next Steps

- Replace the regex-based TypeScript reference resolver with one that walks JS PSI for proper rename support across `.ts` files.
- Annotator tests and completion tests via `BasePlatformTestCase` once plugin-descriptor loading in the test sandbox is sorted out.
- LSP integration tests against a real Node.js runtime in CI.

## License

MIT

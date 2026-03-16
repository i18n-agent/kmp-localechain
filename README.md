# LocaleChain for Kotlin Multiplatform

Smart locale fallback chains for Kotlin Multiplatform -- because pt-BR users deserve pt-PT, not English.

## The Problem

KMP i18n libraries (Lyricist, moko-resources, i18n4k) lack configurable fallback chains. When `pt-BR` translations are missing, they skip `pt-PT` entirely and show English (or whatever your default locale is).

The same thing happens with `es-MX` -> `es`, `fr-CA` -> `fr`, `de-AT` -> `de`, and every other regional variant.

Your users see English when a perfectly good translation exists in a sibling locale.

## The Solution

A standalone message-merging utility. Takes `Map<String, String>` messages per locale, returns a merged map with fallback chain priority applied. Works with any i18n library or message format.

```kotlin
// Configure once at startup
LocaleChain.configure()

// Resolve with pre-loaded messages
val messages = mapOf(
    "en" to mapOf("greeting" to "Hello", "farewell" to "Goodbye"),
    "pt" to mapOf("greeting" to "Ola", "farewell" to "Adeus"),
    "pt-BR" to mapOf("greeting" to "Oi")
)
val resolved = LocaleChain.resolve("pt-BR", messages)
// resolved = { "greeting": "Oi", "farewell": "Adeus" }
```

## Installation

**Gradle** (Maven Central):

```kotlin
dependencies {
    implementation("com.i18nagent:locale-chain-kmp:0.1.0")
}
```

Supports JVM, iOS (arm64, simulatorArm64, x64), and JS (browser, Node.js) targets.

## Quick Start

### Sync resolve (pre-loaded messages)

```kotlin
// 1. Configure chains once at startup
LocaleChain.configure()

// 2. Load your messages however you like
val messages = mapOf(
    "en" to mapOf("greeting" to "Hello", "farewell" to "Goodbye"),
    "pt" to mapOf("greeting" to "Ola", "farewell" to "Adeus"),
    "pt-PT" to mapOf("greeting" to "Ola (PT)"),
    "pt-BR" to mapOf("greeting" to "Oi")
)

// 3. Resolve with chain priority
val resolved = LocaleChain.resolve("pt-BR", messages)
// "greeting" -> "Oi"       (from pt-BR, most specific)
// "farewell" -> "Adeus"    (from pt, next in chain)
```

### Async resolve (lazy loading)

```kotlin
LocaleChain.configure()

val resolved = LocaleChain.resolve("pt-BR") { localeTag ->
    // Load messages from network, filesystem, database, etc.
    api.fetchMessages(localeTag)  // returns Map<String, String>? (null if not found)
}
```

### Debugging

```kotlin
LocaleChain.chainFor("pt-BR")
// Returns: ["pt-BR", "pt-PT", "pt", "en"]
```

## Custom Configuration

### Default (zero config)

```kotlin
LocaleChain.configure()
```

Uses all built-in fallback chains. Covers Portuguese, Spanish, French, German, Italian, Dutch, Norwegian, and Malay regional variants.

### With a custom default locale

```kotlin
LocaleChain.configure(defaultLocale = "de")
```

If your app's base locale is not English, specify it explicitly. The default locale is used as the final fallback when no chain entry matches.

### With overrides (merge with defaults)

```kotlin
LocaleChain.configure(
    overrides = mapOf("pt-BR" to listOf("pt-PT", "pt"))
)
```

Your overrides replace matching keys in the default map. All other defaults remain.

### Full custom (replace defaults)

```kotlin
LocaleChain.configure(
    fallbacks = mapOf(
        "pt-BR" to listOf("pt-PT", "pt"),
        "es-MX" to listOf("es-419", "es")
    ),
    mergeDefaults = false
)
```

Only the chains you specify will be active. No defaults.

## Default Fallback Map

### Portuguese

| Locale | Fallback Chain |
|--------|---------------|
| pt-BR | pt-PT -> pt -> (default) |
| pt-PT | pt -> (default) |

### Spanish

| Locale | Fallback Chain |
|--------|---------------|
| es-419 | es -> (default) |
| es-MX | es-419 -> es -> (default) |
| es-AR | es-419 -> es -> (default) |
| es-CO | es-419 -> es -> (default) |
| es-CL | es-419 -> es -> (default) |
| es-PE | es-419 -> es -> (default) |
| es-VE | es-419 -> es -> (default) |
| es-EC | es-419 -> es -> (default) |
| es-GT | es-419 -> es -> (default) |
| es-CU | es-419 -> es -> (default) |
| es-BO | es-419 -> es -> (default) |
| es-DO | es-419 -> es -> (default) |
| es-HN | es-419 -> es -> (default) |
| es-PY | es-419 -> es -> (default) |
| es-SV | es-419 -> es -> (default) |
| es-NI | es-419 -> es -> (default) |
| es-CR | es-419 -> es -> (default) |
| es-PA | es-419 -> es -> (default) |
| es-UY | es-419 -> es -> (default) |
| es-PR | es-419 -> es -> (default) |

### French

| Locale | Fallback Chain |
|--------|---------------|
| fr-CA | fr -> (default) |
| fr-BE | fr -> (default) |
| fr-CH | fr -> (default) |
| fr-LU | fr -> (default) |
| fr-MC | fr -> (default) |
| fr-SN | fr -> (default) |
| fr-CI | fr -> (default) |
| fr-ML | fr -> (default) |
| fr-CM | fr -> (default) |
| fr-MG | fr -> (default) |
| fr-CD | fr -> (default) |

### German

| Locale | Fallback Chain |
|--------|---------------|
| de-AT | de -> (default) |
| de-CH | de -> (default) |
| de-LU | de -> (default) |
| de-LI | de -> (default) |

### Italian

| Locale | Fallback Chain |
|--------|---------------|
| it-CH | it -> (default) |

### Dutch

| Locale | Fallback Chain |
|--------|---------------|
| nl-BE | nl -> (default) |

### Norwegian

| Locale | Fallback Chain |
|--------|---------------|
| nb | no -> (default) |
| nn | nb -> no -> (default) |

### Malay

| Locale | Fallback Chain |
|--------|---------------|
| ms-MY | ms -> (default) |
| ms-SG | ms -> (default) |
| ms-BN | ms -> (default) |

## How It Works

1. `configure()` stores the fallback chain configuration in memory.
2. `resolve()` builds the full chain for the requested locale (e.g. `pt-BR -> pt-PT -> pt -> en`).
3. The chain is walked in reverse order (default locale first, most specific last).
4. Message maps are merged layer by layer, so more-specific locales override less-specific ones.
5. Locales not in the fallback map get a simple two-step chain: `[locale, defaultLocale]`.
6. Async resolve calls the loader for each locale in the chain, skipping null results.

## Known Limitations

### Flat key-level merge

The KMP version works with flat `Map<String, String>` message maps. Deep merge of nested structures is not supported -- flatten your messages before passing them to `resolve()`.

### Thread safety

`LocaleChain` uses `@Volatile` for the resolver reference, which provides safe publication on JVM. On other targets (iOS, JS), the single-threaded nature of the platform provides inherent safety. If you need to call `configure()` and `resolve()` from different threads on JVM, the current implementation is safe for read-after-write scenarios.

## FAQ

**Is this safe for production?**
Yes. The library is pure Kotlin with zero platform-specific code and no external dependencies beyond kotlinx-coroutines.

**Performance impact?**
Negligible. Chain resolution is a simple map merge. Locales not in the fallback map get a trivial two-entry chain.

**Compose Multiplatform compatibility?**
Yes. Use `resolve()` to get your merged message map, then pass it to your Compose UI however you normally would.

**Can I use this with Lyricist / moko-resources / i18n4k?**
Yes. LocaleChain is a standalone utility. Extract your messages into `Map<String, String>` format, resolve with the chain, and feed the result back to your i18n framework.

**Can I deactivate it?**
Yes. Call `LocaleChain.reset()` to clear configuration.

**What if my app's default language is not English?**
Use `LocaleChain.configure(defaultLocale = "de")` (or `"fr"`, `"ja"`, etc.) to set your base locale.

## Example

A runnable JVM example is included in the `example/` directory:

```bash
cd example && ../gradlew run
```

## Contributing

- Open issues for bugs or feature requests.
- PRs welcome, especially for adding new locale fallback chains.
- Run `./gradlew :locale-chain:allTests` to run tests across all targets.

## License

MIT License - see [LICENSE](LICENSE) file.

Built by [i18nagent.ai](https://i18nagent.ai)

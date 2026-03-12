# Changelog

## [0.1.0] - 2026-03-12

### Added
- Core locale fallback chain resolution via `LocaleChain.configure()` / `LocaleChain.resolve()`
- Default fallback chains for Portuguese, Spanish (19 Latin American variants), French, German, Italian, Dutch, Norwegian, and Malay
- Configurable `defaultLocale` parameter (defaults to `"en"`)
- Thread-safe implementation with `@Volatile` and immutable snapshots
- Sync `resolve()` for pre-loaded message maps
- Async `suspend resolve()` for lazy-loading messages on demand
- `chainFor()` method for debugging and introspection
- Kotlin Multiplatform targets: JVM, iOS (arm64, simulatorArm64, x64), JS (browser, Node.js)
- Pure `commonMain` implementation with zero platform-specific code
- Unit tests for FallbackMap, FallbackResolver, and LocaleChain

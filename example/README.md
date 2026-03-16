# LocaleChain Example (JVM)

A minimal JVM app that demonstrates LocaleChain's locale fallback resolution.

## What it does

Defines messages for three locales (`en`, `pt`, `pt-BR`) and resolves keys for `pt-BR`, showing the fallback chain in action:

| Key       | Resolved From | Value                      |
|-----------|--------------|----------------------------|
| greeting  | pt-BR        | Oi                         |
| farewell  | pt           | Adeus                      |
| welcome   | en           | Welcome to LocaleChain     |

## Run

```bash
cd example
../gradlew run
```

## How it works

Uses Gradle [composite builds](https://docs.gradle.org/current/userguide/composite_builds.html) to depend on the parent library project directly, so no publishing step is needed.

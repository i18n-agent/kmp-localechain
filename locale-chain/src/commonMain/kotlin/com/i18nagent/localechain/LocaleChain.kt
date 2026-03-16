package com.i18nagent.localechain

/**
 * Main public API for locale fallback chain resolution.
 *
 * Call [configure] once at app startup, then use [resolve] to merge messages
 * from a fallback chain into a single map with correct priority ordering.
 */
object LocaleChain {

    const val VERSION = "0.1.0"

    @kotlin.concurrent.Volatile
    private var resolver: FallbackResolver? = null

    /**
     * Whether [configure] has been called and the resolver is ready.
     */
    val isConfigured: Boolean get() = resolver != null

    /**
     * Configure with all built-in default fallback chains.
     *
     * @param defaultLocale The base/fallback locale (defaults to "en")
     */
    fun configure(defaultLocale: String = "en") {
        resolver = FallbackResolver(
            fallbacks = FallbackMap.defaults,
            defaultLocale = defaultLocale
        )
    }

    /**
     * Configure with overrides merged on top of the default fallback chains.
     * Overrides replace matching keys; all other defaults remain.
     *
     * @param overrides     Locale chains that override matching defaults
     * @param defaultLocale The base/fallback locale (defaults to "en")
     */
    fun configure(overrides: Map<String, List<String>>, defaultLocale: String = "en") {
        resolver = FallbackResolver(
            fallbacks = FallbackMap.merge(FallbackMap.defaults, overrides),
            defaultLocale = defaultLocale
        )
    }

    /**
     * Configure with a fully custom fallback map.
     *
     * @param fallbacks      Custom fallback chains
     * @param mergeDefaults  If true, custom chains are merged on top of defaults;
     *                       if false, only the provided chains are used
     * @param defaultLocale  The base/fallback locale (defaults to "en")
     */
    fun configure(
        fallbacks: Map<String, List<String>>,
        mergeDefaults: Boolean,
        defaultLocale: String = "en"
    ) {
        val effective = if (mergeDefaults) {
            FallbackMap.merge(FallbackMap.defaults, fallbacks)
        } else {
            fallbacks
        }
        resolver = FallbackResolver(
            fallbacks = effective,
            defaultLocale = defaultLocale
        )
    }

    /**
     * Clear configuration. Subsequent calls to [resolve] will throw until
     * [configure] is called again.
     */
    fun reset() {
        resolver = null
    }

    /**
     * Synchronous resolve: merges pre-loaded message maps according to the
     * fallback chain for the given locale. More-specific locales override
     * less-specific ones.
     *
     * @param localeTag The target locale (e.g. "pt-BR")
     * @param messages  Pre-loaded messages keyed by locale tag
     * @return Merged message map
     * @throws IllegalStateException if [configure] has not been called
     */
    fun resolve(
        localeTag: String,
        messages: Map<String, Map<String, String>>
    ): Map<String, String> {
        val currentResolver = resolver
            ?: throw IllegalStateException(
                "LocaleChain.configure() must be called before resolve()"
            )
        return currentResolver.resolve(localeTag, messages)
    }

    /**
     * Asynchronous resolve: lazily loads messages for each locale in the
     * fallback chain using the provided [loader]. Null results are skipped.
     *
     * @param localeTag The target locale (e.g. "pt-BR")
     * @param loader    Suspending function that returns messages for a locale tag,
     *                  or null if unavailable
     * @return Merged message map
     * @throws IllegalStateException if [configure] has not been called
     */
    suspend fun resolve(
        localeTag: String,
        loader: suspend (String) -> Map<String, String>?
    ): Map<String, String> {
        val currentResolver = resolver
            ?: throw IllegalStateException(
                "LocaleChain.configure() must be called before resolve()"
            )
        return currentResolver.resolve(localeTag, loader)
    }

    /**
     * Returns the full fallback chain for the given locale, useful for
     * debugging and introspection.
     *
     * @param localeTag The locale to get the chain for
     * @return Ordered list of locales from most specific to default
     * @throws IllegalStateException if [configure] has not been called
     */
    fun chainFor(localeTag: String): List<String> {
        val currentResolver = resolver
            ?: throw IllegalStateException(
                "LocaleChain.configure() must be called before chainFor()"
            )
        return currentResolver.fullChain(localeTag)
    }
}

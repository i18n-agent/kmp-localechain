package com.i18nagent.localechain

internal class FallbackResolver(
    private val fallbacks: Map<String, List<String>>,
    private val defaultLocale: String
) {

    /**
     * Builds the full fallback chain for the given locale tag.
     * Returns [localeTag, ...chain entries, defaultLocale] with duplicates removed.
     */
    fun fullChain(localeTag: String): List<String> {
        val chain = mutableListOf(localeTag)
        chain.addAll(fallbacks[localeTag] ?: emptyList())
        if (!chain.contains(defaultLocale)) {
            chain.add(defaultLocale)
        }
        return chain.distinct()
    }

    /**
     * Sync resolve: walks the chain in reverse (default locale first, most specific last),
     * merging message maps so that more-specific locales override less-specific ones.
     *
     * @param localeTag The target locale (e.g. "pt-BR")
     * @param messages  Pre-loaded messages keyed by locale tag
     * @return Merged message map with chain priority applied
     */
    fun resolve(
        localeTag: String,
        messages: Map<String, Map<String, String>>
    ): Map<String, String> {
        val chain = fullChain(localeTag)
        val result = mutableMapOf<String, String>()

        // Walk in reverse: default first, most specific last (wins)
        for (tag in chain.reversed()) {
            val localeMessages = messages[tag]
            if (localeMessages != null) {
                result.putAll(localeMessages)
            }
        }

        return result
    }

    /**
     * Async resolve: walks the chain in reverse, calling the loader for each locale.
     * Null results from the loader are skipped.
     *
     * @param localeTag The target locale (e.g. "pt-BR")
     * @param loader    Suspending function that loads messages for a given locale tag
     * @return Merged message map with chain priority applied
     */
    suspend fun resolve(
        localeTag: String,
        loader: suspend (String) -> Map<String, String>?
    ): Map<String, String> {
        val chain = fullChain(localeTag)
        val result = mutableMapOf<String, String>()

        // Walk in reverse: default first, most specific last (wins)
        for (tag in chain.reversed()) {
            val localeMessages = loader(tag)
            if (localeMessages != null) {
                result.putAll(localeMessages)
            }
        }

        return result
    }
}

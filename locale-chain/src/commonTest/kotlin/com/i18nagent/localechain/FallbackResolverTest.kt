package com.i18nagent.localechain

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FallbackResolverTest {

    private val defaults = FallbackMap.defaults()

    @Test
    fun fullChain_includes_default_locale_at_end() {
        val resolver = FallbackResolver(defaults, "en")
        val chain = resolver.fullChain("pt-BR")

        assertEquals("pt-BR", chain.first())
        assertEquals("en", chain.last())
        assertEquals(listOf("pt-BR", "pt-PT", "pt", "en"), chain)
    }

    @Test
    fun fullChain_deduplicates() {
        // If default locale appears in the chain, it should not be duplicated
        val resolver = FallbackResolver(
            fallbacks = mapOf("custom" to listOf("en")),
            defaultLocale = "en"
        )
        val chain = resolver.fullChain("custom")

        assertEquals(listOf("custom", "en"), chain)
        // "en" appears only once even though it's both in the chain and the default
        assertEquals(1, chain.count { it == "en" })
    }

    @Test
    fun fullChain_for_complex_spanish_chains() {
        val resolver = FallbackResolver(defaults, "en")

        val chain = resolver.fullChain("es-MX")
        assertEquals(listOf("es-MX", "es-419", "es", "en"), chain)
    }

    @Test
    fun fullChain_for_norwegian() {
        val resolver = FallbackResolver(defaults, "en")

        val nnChain = resolver.fullChain("nn")
        assertEquals(listOf("nn", "nb", "no", "en"), nnChain)

        val nbChain = resolver.fullChain("nb")
        assertEquals(listOf("nb", "no", "en"), nbChain)
    }

    @Test
    fun fullChain_for_non_chain_locale_returns_locale_and_default() {
        val resolver = FallbackResolver(defaults, "en")

        val chain = resolver.fullChain("ja")
        assertEquals(listOf("ja", "en"), chain)
    }

    @Test
    fun resolve_merges_in_correct_priority_order() {
        val resolver = FallbackResolver(defaults, "en")

        val messages = mapOf(
            "en" to mapOf("a" to "en-a", "b" to "en-b", "c" to "en-c"),
            "pt" to mapOf("a" to "pt-a", "b" to "pt-b"),
            "pt-PT" to mapOf("a" to "pt-PT-a"),
            "pt-BR" to mapOf("a" to "pt-BR-a")
        )

        val result = resolver.resolve("pt-BR", messages)

        // pt-BR (most specific) wins for "a"
        assertEquals("pt-BR-a", result["a"])
        // pt wins for "b" (pt-BR and pt-PT don't have it)
        assertEquals("pt-b", result["b"])
        // en (default) provides "c" (no other locale has it)
        assertEquals("en-c", result["c"])
    }

    @Test
    fun resolve_with_missing_locale_in_messages_skips_it() {
        val resolver = FallbackResolver(defaults, "en")

        val messages = mapOf(
            "en" to mapOf("greeting" to "Hello"),
            // pt-PT and pt are missing from messages
            "pt-BR" to mapOf("greeting" to "Oi")
        )

        val result = resolver.resolve("pt-BR", messages)

        assertEquals("Oi", result["greeting"])
    }

    @Test
    fun resolve_with_empty_messages_returns_empty_map() {
        val resolver = FallbackResolver(defaults, "en")

        val result = resolver.resolve("pt-BR", emptyMap())

        assertTrue(result.isEmpty())
    }

    @Test
    fun custom_default_locale_appears_at_end_of_chain() {
        val resolver = FallbackResolver(defaults, "de")

        val chain = resolver.fullChain("pt-BR")
        assertEquals("de", chain.last())
        assertEquals(listOf("pt-BR", "pt-PT", "pt", "de"), chain)
    }

    @Test
    fun async_resolve_merges_correctly() = runTest {
        val resolver = FallbackResolver(defaults, "en")

        val store = mapOf(
            "en" to mapOf("a" to "en-a", "b" to "en-b"),
            "pt" to mapOf("a" to "pt-a"),
            "pt-BR" to mapOf("a" to "pt-BR-a")
        )

        val result = resolver.resolve("pt-BR") { tag -> store[tag] }

        assertEquals("pt-BR-a", result["a"])
        assertEquals("en-b", result["b"])
    }

    @Test
    fun async_resolve_skips_null_results() = runTest {
        val resolver = FallbackResolver(defaults, "en")

        val store = mapOf(
            "en" to mapOf("greeting" to "Hello")
            // pt-PT, pt, pt-BR all return null
        )

        val result = resolver.resolve("pt-BR") { tag -> store[tag] }

        assertEquals("Hello", result["greeting"])
    }
}

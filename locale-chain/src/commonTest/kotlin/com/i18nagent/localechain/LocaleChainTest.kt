package com.i18nagent.localechain

import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LocaleChainTest {

    @AfterTest
    fun tearDown() {
        LocaleChain.reset()
    }

    @Test
    fun configure_sets_isConfigured_to_true() {
        assertFalse(LocaleChain.isConfigured)
        LocaleChain.configure()
        assertTrue(LocaleChain.isConfigured)
    }

    @Test
    fun reset_clears_configuration() {
        LocaleChain.configure()
        assertTrue(LocaleChain.isConfigured)
        LocaleChain.reset()
        assertFalse(LocaleChain.isConfigured)
    }

    @Test
    fun configure_is_idempotent() {
        LocaleChain.configure()
        assertTrue(LocaleChain.isConfigured)
        LocaleChain.configure()
        assertTrue(LocaleChain.isConfigured)
        LocaleChain.configure(defaultLocale = "de")
        assertTrue(LocaleChain.isConfigured)
    }

    @Test
    fun resolve_sync_returns_merged_messages_with_chain_priority() {
        LocaleChain.configure()

        val messages = mapOf(
            "en" to mapOf("greeting" to "Hello", "farewell" to "Goodbye"),
            "pt" to mapOf("greeting" to "Ola", "farewell" to "Adeus"),
            "pt-PT" to mapOf("greeting" to "Ola (PT)"),
            "pt-BR" to mapOf("greeting" to "Oi")
        )

        val result = LocaleChain.resolve("pt-BR", messages)

        // pt-BR wins for "greeting" (most specific)
        assertEquals("Oi", result["greeting"])
        // pt has "farewell", pt-PT and pt-BR don't, so pt wins over en
        assertEquals("Adeus", result["farewell"])
    }

    @Test
    fun resolve_sync_with_non_chain_locale_returns_locale_merged_with_default() {
        LocaleChain.configure()

        val messages = mapOf(
            "en" to mapOf("greeting" to "Hello", "farewell" to "Goodbye"),
            "ja" to mapOf("greeting" to "Konnichiwa")
        )

        val result = LocaleChain.resolve("ja", messages)

        // ja has greeting, so it wins
        assertEquals("Konnichiwa", result["greeting"])
        // ja doesn't have farewell, en (default) provides it
        assertEquals("Goodbye", result["farewell"])
    }

    @Test
    fun resolve_async_works_with_loader() = runTest {
        LocaleChain.configure()

        val store = mapOf(
            "en" to mapOf("greeting" to "Hello", "farewell" to "Goodbye"),
            "pt" to mapOf("greeting" to "Ola", "farewell" to "Adeus"),
            "pt-PT" to mapOf("greeting" to "Ola (PT)"),
            "pt-BR" to mapOf("greeting" to "Oi")
        )

        val result = LocaleChain.resolve("pt-BR") { tag -> store[tag] }

        assertEquals("Oi", result["greeting"])
        assertEquals("Adeus", result["farewell"])
    }

    @Test
    fun resolve_async_skips_null_loader_results() = runTest {
        LocaleChain.configure()

        val store = mapOf(
            "en" to mapOf("greeting" to "Hello", "farewell" to "Goodbye"),
            // pt-PT and pt are not in the store (loader returns null)
            "pt-BR" to mapOf("greeting" to "Oi")
        )

        val result = LocaleChain.resolve("pt-BR") { tag -> store[tag] }

        assertEquals("Oi", result["greeting"])
        // Only en provides farewell since pt-PT and pt returned null
        assertEquals("Goodbye", result["farewell"])
    }

    @Test
    fun chainFor_returns_correct_chain() {
        LocaleChain.configure()

        val chain = LocaleChain.chainFor("pt-BR")
        assertEquals(listOf("pt-BR", "pt-PT", "pt", "en"), chain)
    }

    @Test
    fun chainFor_for_non_chain_locale_returns_locale_and_default() {
        LocaleChain.configure()

        val chain = LocaleChain.chainFor("ja")
        assertEquals(listOf("ja", "en"), chain)
    }

    @Test
    fun resolve_throws_if_not_configured() {
        assertFailsWith<IllegalStateException> {
            LocaleChain.resolve("pt-BR", emptyMap())
        }
    }

    @Test
    fun chainFor_throws_if_not_configured() {
        assertFailsWith<IllegalStateException> {
            LocaleChain.chainFor("pt-BR")
        }
    }

    @Test
    fun resolve_async_throws_if_not_configured() = runTest {
        assertFailsWith<IllegalStateException> {
            LocaleChain.resolve("pt-BR") { emptyMap() }
        }
    }
}

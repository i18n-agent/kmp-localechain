package com.i18nagent.localechain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FallbackMapTest {

    private val defaults = FallbackMap.defaults()

    @Test
    fun portuguese_chains_correct() {
        assertEquals(listOf("pt-PT", "pt"), defaults["pt-BR"])
        assertEquals(listOf("pt"), defaults["pt-PT"])
    }

    @Test
    fun spanish_chains_correct() {
        assertEquals(listOf("es"), defaults["es-419"])

        val latinAmericanLocales = listOf(
            "es-MX", "es-AR", "es-CO", "es-CL", "es-PE", "es-VE",
            "es-EC", "es-GT", "es-CU", "es-BO", "es-DO", "es-HN",
            "es-PY", "es-SV", "es-NI", "es-CR", "es-PA", "es-UY", "es-PR"
        )

        for (locale in latinAmericanLocales) {
            assertEquals(
                listOf("es-419", "es"),
                defaults[locale],
                "Chain for $locale should be [es-419, es]"
            )
        }

        // 19 Latin American locales + es-419 = 20 Spanish entries
        val spanishEntries = defaults.keys.filter { it.startsWith("es") }
        assertEquals(20, spanishEntries.size)
    }

    @Test
    fun french_chains_correct() {
        val frenchLocales = listOf(
            "fr-CA", "fr-BE", "fr-CH", "fr-LU", "fr-MC",
            "fr-SN", "fr-CI", "fr-ML", "fr-CM", "fr-MG", "fr-CD"
        )

        for (locale in frenchLocales) {
            assertEquals(
                listOf("fr"),
                defaults[locale],
                "Chain for $locale should be [fr]"
            )
        }

        assertEquals(11, frenchLocales.size)
    }

    @Test
    fun german_chains_correct() {
        val germanLocales = listOf("de-AT", "de-CH", "de-LU", "de-LI")

        for (locale in germanLocales) {
            assertEquals(
                listOf("de"),
                defaults[locale],
                "Chain for $locale should be [de]"
            )
        }

        assertEquals(4, germanLocales.size)
    }

    @Test
    fun italian_chain_correct() {
        assertEquals(listOf("it"), defaults["it-CH"])
    }

    @Test
    fun dutch_chain_correct() {
        assertEquals(listOf("nl"), defaults["nl-BE"])
    }

    @Test
    fun norwegian_chains_correct() {
        assertEquals(listOf("no"), defaults["nb"])
        assertEquals(listOf("nb", "no"), defaults["nn"])
    }

    @Test
    fun malay_chains_correct() {
        assertEquals(listOf("ms"), defaults["ms-MY"])
        assertEquals(listOf("ms"), defaults["ms-SG"])
        assertEquals(listOf("ms"), defaults["ms-BN"])
    }

    @Test
    fun no_empty_chains_in_defaults() {
        for ((locale, chain) in defaults) {
            assertTrue(
                chain.isNotEmpty(),
                "Chain for $locale should not be empty"
            )
        }
    }

    @Test
    fun merge_overrides_matching_keys() {
        val overrides = mapOf("pt-BR" to listOf("pt"))
        val merged = FallbackMap.merge(defaults, overrides)

        // Override replaces pt-BR chain
        assertEquals(listOf("pt"), merged["pt-BR"])
    }

    @Test
    fun merge_preserves_non_matching_defaults() {
        val overrides = mapOf("pt-BR" to listOf("pt"))
        val merged = FallbackMap.merge(defaults, overrides)

        // Other chains remain unchanged
        assertEquals(listOf("pt"), merged["pt-PT"])
        assertEquals(listOf("es-419", "es"), merged["es-MX"])
    }

    @Test
    fun merge_adds_new_locales() {
        val overrides = mapOf("en-AU" to listOf("en-GB", "en"))
        val merged = FallbackMap.merge(defaults, overrides)

        assertEquals(listOf("en-GB", "en"), merged["en-AU"])
        // Original defaults still present
        assertTrue(merged.containsKey("pt-BR"))
    }

    @Test
    fun no_cyclic_references_in_any_chain() {
        for ((locale, chain) in defaults) {
            assertFalse(
                chain.contains(locale),
                "Chain for $locale should not contain itself (cyclic reference)"
            )

            // Also verify no chain entry references back to the locale
            // through another chain (one level deep check)
            for (fallback in chain) {
                val fallbackChain = defaults[fallback]
                if (fallbackChain != null) {
                    assertFalse(
                        fallbackChain.contains(locale),
                        "Chain for $fallback should not reference $locale (indirect cycle)"
                    )
                }
            }
        }
    }
}

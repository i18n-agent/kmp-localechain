import com.i18nagent.localechain.LocaleChain

fun main() {
    // 1. Configure with default fallback chains
    LocaleChain.configure()

    // 2. Define messages per locale (inline maps)
    val messages = mapOf(
        "en" to mapOf(
            "greeting" to "Hello",
            "farewell" to "Goodbye",
            "welcome" to "Welcome to LocaleChain"
        ),
        "pt" to mapOf(
            "greeting" to "Ola",
            "farewell" to "Adeus"
        ),
        "pt-BR" to mapOf(
            "greeting" to "Oi"
        )
    )

    // 3. Show the fallback chain for pt-BR
    val chain = LocaleChain.chainFor("pt-BR")
    println("Fallback chain for pt-BR: $chain")

    // 4. Resolve all keys for pt-BR
    val resolved = LocaleChain.resolve("pt-BR", messages)

    println()
    println("Resolved messages for pt-BR:")
    println("  greeting = ${resolved["greeting"]}")
    println("  farewell = ${resolved["farewell"]}")
    println("  welcome  = ${resolved["welcome"]}")

    // 5. Verify expected results
    println()
    val pass = resolved["greeting"] == "Oi"
            && resolved["farewell"] == "Adeus"
            && resolved["welcome"] == "Welcome to LocaleChain"

    if (pass) {
        println("VERIFIED PASS: All keys resolved with correct fallback priority.")
    } else {
        println("FAILURE: Unexpected resolved values.")
        println("  Expected: greeting=Oi, farewell=Adeus, welcome=Welcome to LocaleChain")
        println("  Actual:   greeting=${resolved["greeting"]}, farewell=${resolved["farewell"]}, welcome=${resolved["welcome"]}")
    }
}

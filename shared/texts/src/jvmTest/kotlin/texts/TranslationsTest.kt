package texts

import java.lang.reflect.Method
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A translation is finished (GH-275): no text still reads as English, none is a placeholder, and a
 * Russian text is in Cyrillic. The snapshots pin the words; this pins that they were translated at all.
 */
class TranslationsTest {

    /** Texts that read the same in every language: the same word, a key's letters, or a name. */
    private val sameAsEnglish = setOf(
        "dialogs.ok", "boardSize", "reader.dragged", "reader.phonetic", "reader.cyrillicPhonetic", "reader.prereformPhonetic", "page.title", "page.mordieName", "page.tutorial", "page.footerVersion", "page.modeNormal", "page.modeSpeedrun",
    )

    private val translated = Language.entries - Language.EN

    /** Texts whose English count or name is said another way in a translation (GH-397): none yet. */
    private val countsOrNamesReworded = emptySet<String>()

    @Test
    fun `no translated text equals the English one, but the listed ones`() {
        translated.forEach { language ->
            val same = texts(language).filter { (key, value) -> value == english.getValue(key) && key !in sameAsEnglish }.keys
            assertEquals(emptySet(), same, "${language.code} still reads as English")
        }
    }

    @Test
    fun `no text is a placeholder`() {
        translated.forEach { language ->
            val bad = texts(language).filter { (_, value) -> listOf("TODO", "FIXME", "???").any { it in value } }.keys
            assertEquals(emptySet(), bad, language.code)
        }
    }

    @Test
    fun `a Russian text is in Cyrillic, but the listed ones`() {
        val latinOnly = texts(Language.RU).filter { (key, value) -> value.none { it in 'А'..'я' || it == 'ё' || it == 'Ё' } && key !in sameAsEnglish }.keys
        assertEquals(emptySet(), latinOnly)
    }

    @Test
    fun `a translation keeps the name and the count its English text carries`() {
        translated.forEach { language ->
            val lost = texts(language).filter { (key, value) ->
                key !in countsOrNamesReworded && listOf("foo", "5", "7", "9").any { it in english.getValue(key).words() && it !in value.words() }
            }.keys
            assertEquals(emptySet(), lost, "${language.code} drops a name or count")
        }
    }

    /** English quotes with `'foo'`, German with `„foo“`, Russian with `«foo»` (GH-397); a quote of another language never appears. */
    @Test
    fun `every language quotes in its own style`() {
        val foreign = mapOf(
            Language.EN to listOf("„", "“", "«", "»"),
            Language.DE to listOf("'", "\"", "«", "»"),
            Language.RU to listOf("'", "\"", "„", "“"),
        )
        Language.entries.forEach { language ->
            val wrong = texts(language).filter { (_, value) ->
                // A quote inside a Russian «…» is a German one (`«На экран „Домой“»`).
                val outside = if (language == Language.RU) value.replace(Regex("«[^»]*»"), "") else value
                foreign.getValue(language).any { it in outside }
            }.keys
            assertEquals(emptySet(), wrong, "${language.code} quotes in another style")
        }
    }

    /** The words and whole numbers of a text: `5x5` holds `5` twice, and `15` is not `5`. */
    private fun String.words() = Regex("\\d+|[\\p{L}]+").findAll(this).map { it.value }.toSet()

    private val english by lazy { texts(Language.EN) }

    /** Every key's text with sample arguments, as `group.name` to the text (lists joined). */
    private fun texts(language: Language): Map<String, String> {
        val root = language.texts
        return Texts::class.java.methods.flatMap { rootMethod ->
            val group = if (rootMethod.parameterCount == 0 && rootMethod.returnType.name.startsWith("texts.") && rootMethod.returnType != String::class.java) rootMethod.invoke(root) else null
            if (group != null) group.javaClass.interfaces.flatMap { it.methods.toList() }.map { "${name(rootMethod)}.${name(it)}" to call(group, it) }
            else listOf(name(rootMethod) to call(root, rootMethod))
        }.toMap()
    }

    private fun name(method: Method) =
        if (method.parameterCount == 0 && method.name.startsWith("get")) method.name.removePrefix("get").replaceFirstChar { it.lowercase() } else method.name

    private fun call(target: Any, method: Method): String {
        // Each number gets a sample of its own (5, 7, 9), so a text that drops one of two counts is found.
        val numbers = listOf(5, 7, 9).iterator()
        val args: List<Any> = method.parameterTypes.map { type ->
            when (type) {
                String::class.java -> "foo"
                Boolean::class.java -> true
                else -> numbers.next()
            }
        }
        val value = method.invoke(target, *args.toTypedArray())
        return if (value is List<*>) value.joinToString(" | ") else value.toString()
    }

    @Test
    fun `the texts of a language are found`() {
        assertTrue(texts(Language.RU).size > 100)
    }
}

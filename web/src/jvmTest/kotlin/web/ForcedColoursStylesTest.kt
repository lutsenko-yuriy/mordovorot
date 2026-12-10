package web

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** GH-398: forced colours (a high-contrast theme) replace the page's backgrounds and drop its shadows, so a chosen or current state
 *  marked only by those disappears. Each such state takes the system's highlight there, and the hidden run's cover a border. */
class ForcedColoursStylesTest {
    private val sheets = File("src/jsMain/resources").listFiles { file -> file.extension == "css" }.orEmpty()
        .associate { it.name to it.readText().replace(Regex("""(?s)/\*.*?\*/"""), "") }

    private fun forced(sheet: String) = sheets.getValue(sheet).substringAfter(FORCED, "").substringBefore("\n}")

    /** The declarations of every rule in [css] that lists [selector]. */
    private fun declarations(css: String, selector: String) = Regex("""([^{}]+)\{([^{}]*)}""").findAll(css)
        .filter { rule -> selector in rule.groupValues[1].split(",").map { it.trim() } }
        .joinToString("") { it.groupValues[2] }

    @Test
    fun `a chosen or current state takes the system's highlight`() {
        for ((sheet, selector) in HIGHLIGHTED) {
            val rule = declarations(forced(sheet), selector)
            for (declaration in listOf("forced-color-adjust: none;", "background: Highlight;", "color: HighlightText;")) {
                assertTrue(declaration in rule, "$sheet $selector lacks $declaration")
            }
        }
    }

    @Test
    fun `a Share switch shows both its states`() {
        val css = forced("toggle.css")
        assertTrue("forced-color-adjust: none;" in declarations(css, ".dialog button.toggle .switch"))
        assertTrue("box-shadow: inset 0 0 0 2px CanvasText;" in declarations(css, ".dialog button.toggle .switch"))
        assertTrue("background: CanvasText;" in declarations(css, ".dialog button.toggle .knob"))
        assertTrue("background: Highlight;" in declarations(css, ".dialog button.toggle .switch.on"))
        assertTrue("background: HighlightText;" in declarations(css, ".dialog button.toggle .switch.on .knob"))
    }

    @Test
    fun `the hidden run's cover keeps a frame and the save name field shows focus`() {
        assertTrue("border: 2px solid CanvasText;" in declarations(forced("speedrun.css"), ".cover"))
        assertTrue("outline: 2px solid Highlight;" in declarations(forced("dialogs.css"), ".dialog input:focus"))
    }

    @Test
    fun `the limit over a chosen scheme goes back to the system's colours`() {
        assertTrue("forced-color-adjust: auto;" in declarations(forced("labels.css"), ".dialog .choices.labels button.checked .limit"))
    }

    @Test
    fun `no state painted only by background or shadow is left without a forced-colours rule`() {
        val state = Regex("""\[aria-pressed="true"]|\.(checked|current|on|used)(?![\w-])""")
        val missing = sheets.flatMap { (name, css) ->
            Regex("""([^{}]+)\{([^{}]*)}""").findAll(css.replace(FORCED + forced(name), ""))
                .filter { Regex("""(?m)^\s*(background|box-shadow):""").containsMatchIn(it.groupValues[2]) }
                .flatMap { it.groupValues[1].split(",") }.map { it.trim() }
                .filter { state.containsMatchIn(it) && declarations(forced(name), it).isEmpty() }
                .map { "$name $it" }.toList()
        }
        assertEquals(emptyList(), missing)
    }

    private companion object {
        const val FORCED = "@media (forced-colors: active) {"
        val HIGHLIGHTED = listOf(
            "speedrun.css" to """.mode-toggle[aria-pressed="true"]""",
            "speedrun.css" to """.mode-toggle[aria-pressed="true"]:hover:not(:disabled)""",
            "language.css" to """.language-toggle[aria-pressed="true"]""",
            "language.css" to """.language-toggle[aria-pressed="true"]:hover:not(:disabled)""",
            "dialogs.css" to ".dialog .radios button.checked",
            "labels.css" to ".dialog .choices.labels button.checked",
            "labels.css" to ".dialog .alphabet .letter.used",
            "solution.css" to ".step.current",
        )
    }
}

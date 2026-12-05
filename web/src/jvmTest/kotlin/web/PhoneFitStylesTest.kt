package web

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** GH-147, GH-148: tall or wide, the whole game fits the window and nothing scrolls; the tiles shrink instead.
 *  GH-168: past 16px tiles, as larger text can take them, the page grows taller than the window and scrolls. */
class PhoneFitStylesTest {
    private val styles = File("src/jsMain/resources/styles.css").readText()
    private val board = File("src/jsMain/resources/board.css").readText()
    private val solution = File("src/jsMain/resources/solution.css").readText()
    private val fitSheet = File("src/jsMain/resources/fit.css").readText()
    private val buttons = File("src/jsMain/resources/buttons.css").readText()

    /** styles.css and fit.css, linked one after the other, which the fit's rules rely on. */
    private val layout = styles + fitSheet

    /** Every top-level block in [css] that opens with [opening], up to its closing brace, joined. */
    private fun block(opening: String, css: String = layout): String =
        Regex("""(?m)^${Regex.escape(opening)} \{(.*?)\n}""", RegexOption.DOT_MATCHES_ALL)
            .findAll(css).joinToString("") { it.groupValues[1] }

    /** Every declaration block for exactly [selector] inside [css], joined. */
    private fun rule(css: String, selector: String): String =
        Regex("""(?m)^\s*${Regex.escape(selector)} \{([^}]*)}""").findAll(css).joinToString("") { it.groupValues[1] }

    /** The tall layout's fit, for browsers with size container queries; others keep the estimate. */
    private val fit = block("@supports (container-type: size)")
    private val solutionFit = block("@supports (container-type: size)", solution)
    private val narrow = block("@media (orientation: portrait) and (max-width: 480px)")

    /** The wide layout's rules (GH-148). */
    private val wide = block("@media (orientation: landscape)")
    private val solutionWide = block("@media (orientation: landscape)", solution)

    @Test
    fun `the size-query fit is for the tall layout`() {
        assertTrue("@media (orientation: portrait) {" in fit, fit)
    }

    /** At least the window's height, and taller only when the rest leaves the board less than 16px tiles. */
    private fun assertWindowHeightAtLeast(body: String) {
        assertTrue("min-height: var(--vh);" in body && "minmax(0, 1fr)" in body, body)
        assertTrue(!Regex("""(?<!-)height: var\(--vh\)""").containsMatchIn(body), body)
    }

    @Test
    fun `the page is at least the window's height`() {
        assertWindowHeightAtLeast(rule(fit, "body"))
    }

    @Test
    fun `the board's row takes the height the rest leaves, down to 16px tiles`() {
        val app = rule(fit, ".app")

        assertTrue("minmax(calc(var(--board-min) + var(--hints)), 1fr)" in app && "min-height: 0;" in app, app)
        assertTrue("minmax(calc(var(--board-min) + var(--hints)), 1fr)" in rule(solutionFit, ".app.solution"), solutionFit)
    }

    /** GH-153: it overrides the base .steps at the same specificity, so it must come after it, in solution.css. */
    @Test
    fun `fewer steps show on short phones`() {
        val steps = solution.substringBefore("@supports")

        assertTrue("max-height: calc(6 * 1.9em);" in rule(steps, ".steps"), steps)
        assertTrue("max-height: clamp(" in rule(solutionFit, ".steps"), solutionFit)
    }

    @Test
    fun `the tiles are sized from the stage they sit in`() {
        val stage = rule(fit, ".stage")

        assertTrue("container-type: size;" in stage, stage)
        assertTrue(Regex("""--tile: clamp\(16px, min\(100cqw, 100cqh - var\(--hints\)\)""").containsMatchIn(stage), stage)
        // Each refers to --tile, so it must be declared again where --tile changes.
        for (name in listOf("--gap", "--pitch", "--arrow")) assertTrue("$name:" in stage, "$name in $stage")
    }

    @Test
    fun `the board sits in the stage everywhere`() {
        assertTrue("grid-area: board;" in rule(styles, ".stage"), rule(styles, ".stage"))
        assertTrue("grid-area" !in rule(board, ".board"), rule(board, ".board"))
    }

    @Test
    fun `the page doesn't bounce or pull to refresh`() {
        assertTrue("overscroll-behavior: none;" in rule(fit, "html"), rule(fit, "html"))
    }

    @Test
    fun `narrow tall windows show the footer's short line`() {
        assertTrue("display: none;" in rule(narrow, ".footer .wide-only"), narrow)
    }

    @Test
    fun `wide, the page is at least the window's height`() {
        assertWindowHeightAtLeast(rule(wide, "body"))
        assertTrue("min-height: 0;" in rule(wide, ".app"), rule(wide, ".app"))
        assertTrue("overscroll-behavior: none;" in rule(wide, "html"), rule(wide, "html"))
    }

    @Test
    fun `wide, the tiles take the room beside the panel and above the footer`() {
        val app = rule(wide, ".app")

        assertTrue("--tile: clamp(16px, min(100vw - var(--beside), var(--vh) - var(--footer) - var(--hints) - var(--pad-y) - var(--pad-top, var(--pad-y)))" in app, app)
    }

    @Test
    fun `wide, the room beside the board is the sum of named sizes`() {
        assertTrue(
            "--beside: calc(var(--panel) + var(--column-gap) + 2 * var(--pad-x));" in rule(wide, ".app"),
            rule(wide, ".app"),
        )
        assertTrue("grid-template-columns: auto var(--steps) var(--panel);" in rule(solutionWide, ".app.solution"), solutionWide)
        for (css in listOf(layout, solution)) {
            assertTrue(!Regex("""--beside: \d+px""").containsMatchIn(css), "no bare px --beside")
        }
    }

    @Test
    fun `wide, the footer is one line of fixed height`() {
        val footer = rule(wide, ".footer")

        assertTrue("height: var(--footer);" in footer && "white-space: nowrap;" in footer, footer)
    }

    @Test
    fun `short wide phones get a tighter panel`() {
        val short = block("@media (orientation: landscape) and (max-height: 500px)")

        assertTrue("--pad-y: 8px;" in rule(short, ".app"), short)
        assertTrue("gap: 6px;" in rule(short, ".panel"), short)
    }

    @Test
    fun `very short wide phones get a compact panel level with the board's top`() {
        val veryShort = block("@media (orientation: landscape) and (max-height: 340px)")

        assertTrue("margin-top: 0;" in rule(veryShort, ".panel"), veryShort)
        assertTrue("min-height: calc(3em * 1.4);" in rule(veryShort, ".panel > .mordie"), veryShort)
        assertTrue("font-size: 1.25rem;" in rule(veryShort, ".moves"), veryShort)
    }

    @Test
    fun `narrow wide phones get narrower columns and the tight toolbar`() {
        val narrowWide = "(orientation: landscape) and (max-width: 760px)"

        assertTrue("--panel-max: 18rem;" in rule(block("@media $narrowWide"), ".app"), block("@media $narrowWide"))
        assertTrue("--steps: min(9.5rem," in rule(block("@media $narrowWide", solution), ".app.solution"), solution)
        assertTrue("@media (max-width: 380px), $narrowWide {" in styles, "the toolbar's tight rule covers narrow wide phones")
        val narrowest = rule(block("@media (orientation: landscape) and (max-width: 600px)", solution), ".app.solution")
        assertTrue("--column-gap: 8px;" in narrowest && "--pad-x: 8px;" in narrowest, narrowest)
    }

    @Test
    fun `the Give Up row's three buttons take the toolbar's phone padding`() {
        val phones = "(max-width: 480px), (orientation: landscape) and (max-width: 760px)"
        val tight = "(max-width: 380px), (orientation: landscape) and (max-width: 760px)"

        assertTrue("padding: 0.55em 0.65em;" in rule(block("@media $phones", buttons), ".give-up button"), buttons)
        val narrowest = rule(block("@media $tight", buttons), ".give-up button")
        assertTrue("padding: 0.55em 0.35em;" in narrowest && "font-size: 0.95em;" in narrowest, narrowest)
    }

    /** GH-380: the row kept above the game for the Speedrun switch comes off the board's room when wide. */
    @Test
    fun `the Speedrun switch's row is kept as the app's top padding`() {
        val speedrun = File("src/jsMain/resources/speedrun.css").readText()

        assertTrue("padding: var(--pad-top, var(--pad-y)) var(--pad-x) var(--pad-y);" in rule(wide, ".app"), rule(wide, ".app"))
        val row = rule(speedrun, "body.speedrun-offered .app")
        assertTrue("padding-top: var(--pad-top);" in row, row)
    }

    /** GH-380: a speedrun on a wide computer stacks Moves, the board and the buttons, the tiles sized from the room left to the board's row. */
    @Test
    fun `a computer's wide speedrun stacks the panel around the board`() {
        val speedrun = File("src/jsMain/resources/speedrun.css").readText()
        val stacked = block("@supports (container-type: size)", speedrun)

        assertTrue("@media (orientation: landscape) {" in stacked, stacked)
        assertTrue("grid-template-areas: \"moves\" \"board\" \"toolbar\" \"status\";" in rule(stacked, ".app.speedrun.computer"), stacked)
        assertTrue("display: contents;" in rule(stacked, ".app.speedrun.computer .panel"), stacked)
        assertTrue("justify-content: center;" in rule(stacked, ".app.speedrun.computer .toolbar"), stacked)
        val stage = rule(stacked, ".app.speedrun.computer .stage")
        assertTrue("container-type: size;" in stage && "100cqh - var(--hints)" in stage && "var(--tile-max)" in stage, stage)
        for (name in listOf("--gap", "--pitch", "--arrow")) assertTrue("$name:" in stage, "$name in $stage")
        // Centred, Moves shares the switch's row rather than leaving it empty.
        assertTrue("padding-block: 8px 12px;" in rule(stacked, "body .app.speedrun.computer"), stacked)
    }

    /** GH-380: only a very short phone's panel rises into the switch's row, and only where the width keeps it clear of the switch: counted
     *  in text units, larger text would make an ordinary computer window short and put Moves under the switch. */
    @Test
    fun `the side panel rises beside the Speedrun switch on very short wide phones only`() {
        val speedrun = File("src/jsMain/resources/speedrun.css").readText()
        val rising = Regex("""(?m)^@media ([^{]+) \{\n    body\.speedrun-offered [^{]*\.panel \{""").findAll(speedrun).map { it.groupValues[1] }.toList()

        assertEquals(listOf("(orientation: landscape) and (max-height: 340px) and (min-width: 35.5em)"), rising)
    }
}

package web

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/** GH-381: the mode picker shows the three toggles where they fit beside the language picker and the dropdown otherwise, never both; the
 *  width is counted in text units, as larger text makes them wider (at 200%, 481px and 568px had the toggles over the language's). */
class ModePickerStylesTest {
    private val sheet = File("src/jsMain/resources/speedrun.css").readText()
    private val wide = "@media (min-width: 30em) {"

    @Test
    fun `the dropdown is the picker until the width in text units holds the toggles`() {
        assertTrue(Regex("""\.mode-toggles \{[^}]*display: none;""").containsMatchIn(sheet), sheet)
        assertTrue(Regex("""\.mode-dropdown \{[^}]*display: block;""").containsMatchIn(sheet), sheet)
        val toggles = sheet.substringAfter(wide)
        assertTrue(".mode-toggles {\n        display: flex;" in toggles && ".mode-dropdown {\n        display: none;" in toggles, toggles)
    }

    @Test
    fun `the picker keeps a ring for keyboard focus`() {
        assertTrue(Regex("""\.mode-toggle:focus-visible,\s*\.mode-dropdown:has\(select:focus-visible\) \{[^}]*outline: 3px solid""").containsMatchIn(sheet), sheet)
    }

    @Test
    fun `the native select is transparent over the visible mode`() {
        assertTrue(Regex("""\.mode-dropdown select \{[^}]*opacity: 0;""").containsMatchIn(sheet), sheet)
    }

    @Test
    fun `the cover fills the board's frame and its line is one size for every board and clipped`() {
        assertTrue(Regex("""\.cover \{[^}]*width: calc\(var\(--side\) \* var\(--pitch\)\);[^}]*height: calc\(var\(--side\) \* var\(--pitch\)\);""").containsMatchIn(sheet), sheet)
        assertTrue(Regex("""\.cover \{[^}]*overflow: hidden;[^}]*font-size: min\(1\.1rem, calc\(var\(--side\) \* var\(--pitch\) \* 0\.07\)\);""").containsMatchIn(sheet), sheet)
    }

    @Test
    fun `the cover rings for keyboard focus only once a key was pressed`() {
        assertTrue(Regex("""\.cover:focus-visible \{[^}]*outline: none;""").containsMatchIn(sheet), sheet)
        assertTrue(Regex("""\.app\.keyboard \.cover:focus-visible \{[^}]*outline: 3px solid""").containsMatchIn(sheet), sheet)
    }
}

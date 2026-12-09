package web

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/** GH-412: a save name has no spaces and no length limit, so the texts that carry it (a dialog's title, message and warning, and the
 *  status line) break it anywhere instead of scrolling the dialog or the page sideways. The dialog itself must not, or its buttons would. */
class UserTextWrapStylesTest {
    private val dialogs = File("src/jsMain/resources/dialogs.css").readText()
    private val styles = File("src/jsMain/resources/styles.css").readText()

    private fun rule(sheet: String, selector: String) =
        Regex("""(?m)^${Regex.escape(selector)} \{([^}]*)}""").findAll(sheet).joinToString("") { it.groupValues[1] }

    @Test
    fun `the texts that carry a save name break it anywhere`() {
        for (selector in listOf(".dialog .title", ".dialog .message", ".dialog .warning")) {
            assertTrue("overflow-wrap: anywhere;" in rule(dialogs, selector), selector)
        }
        assertTrue("overflow-wrap: anywhere;" in rule(styles, ".status"), ".status")
    }

    @Test
    fun `the dialog and its button rows don't, so a button's word is never broken`() {
        for (selector in listOf(".dialog", ".dialog .actions")) {
            assertTrue("overflow-wrap" !in rule(dialogs, selector), selector)
        }
    }
}

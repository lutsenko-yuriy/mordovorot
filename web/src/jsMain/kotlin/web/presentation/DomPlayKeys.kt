package web.presentation

import kotlinx.browser.document
import org.w3c.dom.Element
import org.w3c.dom.events.KeyboardEvent
import web.presentation.a11y.focusedKey

/** The keys outside dialogs (GH-171): [game] says whether it took each, and a key it took does
 *  nothing else, so the 2 that opens Save isn't typed into its name field. [pressedWith] hears
 *  every press first, in the capture phase, whichever control it lands on. */
internal fun listenForPlayKeys(root: Element, pressedWith: PressedWith, game: () -> WebGame) {
    document.addEventListener("keydown", { pressedWith.key() }, true)
    document.addEventListener("pointerdown", { pressedWith.pointer() }, true)
    // The key the game took, until released: held, it would repeat into the dialog it opened.
    var held: String? = null
    document.addEventListener("keydown", { event ->
        val key = event as KeyboardEvent
        if (root.querySelector(".dialog") != null) {
            if (key.repeat && key.key == held) key.preventDefault()
            return@addEventListener
        }
        val press = KeyPress(key.key, key.ctrlKey || key.altKey || key.metaKey || key.composing, key.repeat, key.code, focusedTarget())
        if (game().onKey(press, focusedKey())) {
            held = key.key
            key.preventDefault()
        // A held Space the game took once mustn't scroll the page.
        } else if (key.repeat && key.key == held) key.preventDefault()
    })
    document.addEventListener("keyup", { if ((it as KeyboardEvent).key == held) held = null })
}

private fun focusedTarget() = when (document.activeElement?.tagName) {
    "BUTTON", "A" -> KeyTarget.BUTTON
    "SELECT" -> KeyTarget.SELECT
    else -> KeyTarget.OTHER
}

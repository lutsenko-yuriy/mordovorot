package web.presentation

import org.w3c.dom.Element
import org.w3c.dom.events.MouseEvent
import web.presentation.a11y.asCover
import web.presentation.a11y.focusKey

/** A hidden run's cover (GH-381): one Tab stop in the board's place, [line] on it. Not a `<button>`, whose Enter and Space would press it before
 *  the page's keys could: any key but the system's uncovers the board, and a click or tap does. Its key is the board's, so focus lands on it. */
internal fun cover(line: String, onReveal: () -> Unit): Element = element("div", "cover").apply {
    focusKey(Focus.Board)
    setAttribute("tabindex", "0")
    asCover(this, line)
    textContent = line
    addEventListener("pointerdown", { (it as MouseEvent).preventDefault(); onReveal() })
}

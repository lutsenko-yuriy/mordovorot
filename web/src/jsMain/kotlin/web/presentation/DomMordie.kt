package web.presentation

import kotlinx.browser.window
import kotlinx.dom.clear
import org.w3c.dom.Element
import org.w3c.dom.HTMLElement
import texts.texts

/** Mordie's spot in the panel: his lines come and go like chat messages (feed), risen towards Moves or from under the toolbar.
 *  Split from [DomRenderer] (GH-381). */
internal class DomMordie {

    /** Mordie's line, or its [ending] once solved. */
    private data class Line(val text: String, val ending: Boolean)

    private val feed = MessageFeed<Line>(OUT_MS, IN_MS)

    /** This frame's Moves, Mordie's spot and toolbar: the feed measures how far its lines travel. */
    var moves: Element? = null
    var spot: Element? = null
    var toolbar: Element? = null

    /** Takes [state]'s line at [now]; [still] puts it in at once. A line in another language than [before]'s is swapped in place, not risen out and in (GH-275). */
    fun show(state: WebState, before: WebState?, now: Double, still: Boolean) {
        feed.outMs = if (still) 0.0 else OUT_MS
        feed.inMs = if (still) 0.0 else IN_MS
        val line = state.mordie?.let { Line(it, ending = state.solved) }
        if (line != null && before != null && state.language != before.language) feed.replace(line) else feed.show(line, now)
    }

    fun moving(time: Double) = feed.moving(time)

    /** Mordie's spot as the feed has it at [time]: a leaving line rises towards Moves; an arriving
     *  one rises from under the toolbar when it is beside Mordie (wide), else from just below. */
    fun draw(time: Double) {
        val spot = spot ?: return
        val line = spot.firstElementChild as? HTMLElement ?: return
        val frame = feed.at(time)
        val message = frame.message
        if (line.getAttribute("data-text") != message?.toString()) {
            line.setAttribute("data-text", message.toString())
            line.clear()
            line.className = if (message?.ending == true) "line ending" else "line"
            when {
                message == null -> {}
                message.ending -> line.textContent = message.text
                else -> line.append(element("span", "name").apply { textContent = texts().page.mordieName }, " ${message.text}")
            }
        }
        val place = spot.getBoundingClientRect()
        val distance = when {
            frame.rise < 0 -> moves?.let { place.top - it.getBoundingClientRect().top } ?: 0.0
            frame.rise > 0 && window.matchMedia("(orientation: landscape)").matches ->
                toolbar?.let { it.getBoundingClientRect().bottom - place.top } ?: 0.0
            else -> place.height
        }
        line.style.transform = "translateY(${frame.rise * distance}px)"
        line.style.opacity = frame.alpha.toString()
    }

    private companion object {
        const val OUT_MS = 220.0
        const val IN_MS = 340.0
    }
}

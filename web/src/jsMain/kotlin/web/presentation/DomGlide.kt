package web.presentation

import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.DOMRect
import org.w3c.dom.Element
import org.w3c.dom.HTMLElement
import org.w3c.dom.asList
import kotlin.js.json

/** Draws a frame that carries a [Glide] through the browser's View Transitions (GH-380): from the page as it is to the page as [draw]
 *  leaves it, the parts glide.css names travelling between the two. Drawn at once where the browser has none, or while [still]. */
internal class DomGlide(private val still: () -> Boolean, private val draw: (WebState) -> Unit) {

    /** The frame the glide under way has yet to draw: the browser pictures the old page first. */
    private var waiting: WebState? = null
    private var runs = 0
    /** The rules for the cells only one of the two boards has. */
    private var edges: Element? = null
    /** The buttons' bent ways: they hold their last frame, so they are cancelled, or the next glide would inherit them. */
    private val bends = mutableListOf<dynamic>()

    /** [shown] is the frame on the page now. */
    fun show(state: WebState, shown: WebState?) {
        waiting?.let {
            waiting = state.replacing(it)
            return
        }
        val glide = state.glide
        if (glide == null || shown == null || still() || document.asDynamic().startViewTransition == null) draw(state) else start(glide, state, shown.side)
    }

    private fun start(glide: Glide, state: WebState, from: Int) {
        waiting = state
        val run = ++runs
        clear()
        val page = document.documentElement ?: return
        page.classList.add("gliding")
        // A computer's wide window moves the buttons from beside the board to below it, so the two take turns.
        val staged = glide != Glide.NEW_SIZE && state.computer && window.matchMedia("(orientation: landscape)").matches
        if (staged) page.classList.add(if (glide == Glide.SPEEDRUN_ON) "glide-staged-in" else "glide-staged-out")
        val before = if (staged) buttonPlaces() else emptyMap()
        edges = element("style", "").apply { textContent = edgeCells(from, state.side).joinToString("\n", transform = ::rule) }
            .also { document.head?.append(it) }
        val transition = document.asDynamic().startViewTransition({
            val next = waiting
            waiting = null
            next?.let(draw)
        })
        val done = { if (run == runs) clear() }
        // One that is skipped, as in a hidden tab, still draws and finishes; only `ready` fails.
        transition.ready.then({ bend(before, buttonPlaces(), delayed = glide == Glide.SPEEDRUN_OFF) }, {})
        transition.finished.then(done, done)
    }

    /** Where the buttons both modes have are, by their glide names. */
    private fun buttonPlaces(): Map<String, DOMRect> = document.querySelectorAll(".app .toolbar button").asList()
        .filterIsInstance<HTMLElement>()
        .mapNotNull { button -> button.style.getPropertyValue("--glide").trim().takeIf { it.isNotEmpty() }?.let { it to button.getBoundingClientRect() } }
        .toMap()

    /** A straight way between the side panel and the row under the board would clip the board's corner, so the buttons turn one:
     *  down beside the board and then across under it, or back the same way. */
    private fun bend(before: Map<String, DOMRect>, after: Map<String, DOMRect>, delayed: Boolean) {
        for ((name, from) in before) {
            val to = after[name] ?: continue
            val turnX = if (from.top < to.top) from.left else to.left
            val turnY = maxOf(from.top, to.top)
            fun at(x: Double, y: Double) = json("transform" to "translate(${x}px, ${y}px)")
            val way: dynamic = document.documentElement.asDynamic().animate(
                arrayOf(at(from.left, from.top), at(turnX, turnY), at(to.left, to.top)),
                json("pseudoElement" to "::view-transition-group($name)", "duration" to HALF_MS, "delay" to if (delayed) HALF_MS else 0, "easing" to "ease-in-out", "fill" to "both"),
            )
            bends.add(way)
        }
    }

    private fun rule(cell: EdgeCell): String {
        val side = if (cell.arriving) "new" else "old"
        val way = if (cell.arriving) "in" else "out"
        return "::view-transition-$side(${cell.name}):only-child { animation-name: glide-$way-${cell.edge.name.lowercase()}; }"
    }

    private fun clear() {
        document.documentElement?.classList?.remove("gliding", "glide-staged-in", "glide-staged-out")
        edges?.remove()
        edges = null
        bends.forEach { it.cancel() }
        bends.clear()
    }

    private companion object {
        /** Half the glide, as glide.css's `--glide-half`. */
        const val HALF_MS = 300
    }
}

package web.presentation

import kotlinx.browser.window
import org.w3c.dom.Element
import application.viewmodel.SpeedrunState
import application.viewmodel.SpeedrunTime

/** A speedrun's time beside Moves (GH-380). While the clock runs it rewrites only its own text, so the page isn't redrawn for it. [now] is the game's clock. */
internal class DomSpeedrunTimer(private val now: () -> Long) {

    private var run: SpeedrunState? = null
    private var shown: Element? = null
    private var ticking: Int? = null

    /** The time of [run] for a frame being drawn; `null` off the mode. */
    fun draw(run: SpeedrunState?): Element? {
        this.run = run
        shown = run?.let { element("span", "timer") }
        write()
        val running = run?.startedAt != null && !run.solved
        if (running && ticking == null) ticking = window.setInterval({ write() }, TICK_MS)
        if (!running) ticking?.let { window.clearInterval(it); ticking = null }
        return shown
    }

    private fun write() {
        val state = run ?: return
        shown?.textContent = SpeedrunTime.format(state.elapsedMs(now()))
    }

    private companion object {
        /** Shorter than a second, so a shown second is never late by much. */
        const val TICK_MS = 250
    }
}

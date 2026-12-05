package web.presentation

import kotlinx.browser.document
import org.w3c.dom.HTMLElement
import web.presentation.a11y.asSwitch
import web.presentation.a11y.focusKey
import web.presentation.a11y.hiddenFromReaders

/** The `Speedrun` switch in the page's top left corner (GH-380), in [host] outside `#app`, kept across frames as the language picker is, so focus
 *  stays on it. While it shows, `body.speedrun-offered` has speedrun.css keep a row above the game for it on screens where it would cover it. */
internal class DomSpeedrunToggle(private val host: HTMLElement, onToggle: (byPointer: Boolean) -> Unit) {

    // Not `name`, which inside the button's `apply` is the button's own.
    private val word = element("span", "name")

    // A key's click has `detail` 0, a mouse's doesn't.
    private val toggle = clickButton("", "speedrun-toggle") { onToggle(it.detail != 0) }.focusKey(Focus.ModePicker(PickerControl.DROPDOWN, GameMode.SPEEDRUN)).apply {
        // The stopwatch stands for the word where the screen is too narrow for it (speedrun.css).
        append(
            hiddenFromReaders(element("span", "stopwatch").apply { innerHTML = STOPWATCH }),
            word,
            hiddenFromReaders(element("span", "switch").apply { append(element("span", "knob")) }),
        )
    }

    init {
        host.append(toggle)
        host.hidden = true
    }

    /** Draws the switch [on] or off, named [label]; `null` hides it. */
    fun show(on: Boolean?, label: String) {
        host.hidden = on == null
        document.body?.classList?.toggle("speedrun-offered", on != null)
        word.textContent = label
        asSwitch(toggle, on == true, label)
    }

    companion object {
        /** The element the page keeps for the switch, before the game in tab order. */
        fun create(): HTMLElement = element("div", "speedrun-corner") as HTMLElement

        private const val STOPWATCH = """<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><circle cx="12" cy="14" r="7.5"/><path d="M9.5 2.5h5M12 2.5v4M12 14l3-3"/></svg>"""
    }
}

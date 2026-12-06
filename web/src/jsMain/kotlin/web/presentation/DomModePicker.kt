package web.presentation

import kotlinx.browser.document
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLSelectElement
import org.w3c.dom.events.MouseEvent
import texts.PageTexts
import web.presentation.a11y.asPickerGroup
import web.presentation.a11y.asToggle
import web.presentation.a11y.focusKey
import web.presentation.a11y.hiddenFromReaders
import web.presentation.a11y.named

/** The mode picker in the page's top left corner (GH-381; the Speedrun switch before it, GH-380), in [host] outside `#app`, which this keeps
 *  rather than rebuilds so focus stays on the pick. Both forms are built; speedrun.css shows the `Hidden ▾` dropdown where the three toggles
 *  would not fit beside the language picker. While it shows, `body.speedrun-offered` has speedrun.css keep a row above the game for it on
 *  screens where it would cover it. */
internal class DomModePicker(private val host: HTMLElement, private val onPick: (GameMode, PickerControl, Boolean) -> Unit) {

    private val toggles = GameMode.entries.associateWith { mode ->
        element("button", "mode-toggle").apply {
            focusKey(Focus.ModePicker(PickerControl.TOGGLES, mode))
            // A key's click has `detail` 0, a mouse's doesn't.
            addEventListener("click", { onPick(mode, PickerControl.TOGGLES, (it as MouseEvent).detail != 0) })
        }
    }

    private val current = element("span", "mode-current")

    private val select = (element("select") as HTMLSelectElement).apply {
        focusKey(Focus.ModePicker(PickerControl.DROPDOWN, GameMode.NORMAL))
        GameMode.entries.forEach { mode -> append(element("option").apply { setAttribute("value", mode.name) }) }
        addEventListener("change", { GameMode.entries.firstOrNull { it.name == value }?.let { onPick(it, PickerControl.DROPDOWN, false) } })
    }

    /** The words the picker has now. */
    private var worded: Map<GameMode, String>? = null

    init {
        host.append(
            element("div", "mode-toggles").apply { toggles.values.forEach { append(it) } },
            element("div", "mode-dropdown").apply { append(hiddenFromReaders(current), select) },
        )
        host.hidden = true
    }

    /** Draws [mode] as the pick, in place, in [page]'s words; `null` hides the picker. */
    fun show(mode: GameMode?, page: PageTexts) {
        host.hidden = mode == null
        document.body?.classList?.toggle("speedrun-offered", mode != null)
        if (mode == null) return
        asPickerGroup(host, page.modePicker)
        named(select, page.modePicker)
        val words = GameMode.entries.associateWith { page.wordFor(it) }
        // Only when the language changed: a native list open on a phone is not to be rebuilt under the player's finger.
        if (words != worded) {
            worded = words
            toggles.forEach { (each, button) -> button.textContent = words.getValue(each) }
            select.options.let { options -> GameMode.entries.forEachIndexed { i, each -> options.item(i)?.textContent = words.getValue(each) } }
        }
        toggles.forEach { (each, button) -> asToggle(button, each == mode) }
        select.value = mode.name
        current.textContent = "${words.getValue(mode)} ▾"
    }

    private fun PageTexts.wordFor(mode: GameMode) = when (mode) {
        GameMode.NORMAL -> modeNormal
        GameMode.SPEEDRUN -> modeSpeedrun
        GameMode.HIDDEN -> modeHidden
    }

    companion object {
        /** The element the page keeps for the picker, before the game in tab order. */
        fun create(): HTMLElement = element("div", "mode-picker") as HTMLElement
    }
}

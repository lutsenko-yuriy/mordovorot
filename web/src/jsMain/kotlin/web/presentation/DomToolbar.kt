package web.presentation

import org.w3c.dom.Element
import org.w3c.dom.HTMLElement
import texts.texts
import application.viewmodel.RestartButton
import web.presentation.a11y.focusKey

/** The toolbar of [state]: the buttons the page has now (GH-380: a speedrun drops most). [game] is read only on a click, as in [giveUpRow]. */
internal fun toolbarRow(state: WebState, game: () -> WebGame): Element = element("div", "toolbar").apply {
    fun toolbarButton(label: String, key: ToolbarButton, focus: Focus, onClick: () -> Unit) =
        if (state.offers(key)) button(label, onClick = onClick).focusKey(focus).withDigit(state.digitOf(key)).also {
            it.disabled = state.dialog != null
            if (key.inSpeedrun) it.glides(key.name.lowercase())
        } else null
    append(
        *listOfNotNull(
            toolbarButton(texts().page.toolbarNew, ToolbarButton.NEW, Focus.NewButton) { game().onNew() },
            restartButton(state, game),
            toolbarButton(texts().page.toolbarSave, ToolbarButton.SAVE, Focus.SaveButton) { game().onSave() },
            toolbarButton(texts().page.toolbarLoad, ToolbarButton.LOAD, Focus.LoadButton) { game().onLoad() },
            toolbarButton(texts().page.toolbarLabels, ToolbarButton.LABELS, Focus.LabelsButton) { game().labels.open() },
            toolbarButton(texts().page.toolbarShare, ToolbarButton.SHARE, Focus.ShareButton) { game().share.open() },
        ).toTypedArray(),
    )
    // A row of its own under the five (GH-171).
    val controls = toolbarButton(texts().page.toolbarControls, ToolbarButton.CONTROLS, Focus.ControlsButton) { game().controls.open() }
    if (state.computer && controls != null) append(element("div", "controls-row").apply { append(controls) })
}

/** `[ Restart R ]` after `[ New ]` (GH-349), dimmed until a shift and disabled while a dialog is open; none when hidden. */
private fun restartButton(state: WebState, game: () -> WebGame) = state.restart.takeIf { it != RestartButton.HIDDEN }?.let { shownAs ->
    button(texts().page.toolbarRestart) { game().restart.onRestart("button") }.focusKey(Focus.RestartButton).withKey(state.restartKey)
        .also {
            it.disabled = state.dialog != null || shownAs == RestartButton.DIMMED
            it.glides("restart")
        }
}

/** Names a button both modes have, so it travels to its new place in a glide (GH-380, glide.css). */
private fun Element.glides(name: String) {
    (this as HTMLElement).style.setProperty("--glide", "glide-$name")
}

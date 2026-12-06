package web.presentation

import org.w3c.dom.Element
import texts.texts
import web.presentation.a11y.focusKey

/** The explanation of Speedrun mode (GH-380). */
internal fun Element.speedrunExplanation(dialog: WebDialog.Speedrun, game: WebGame) {
    dialog.friendLine?.let { append(text("message friend", it)) }
    append(
        text("message", dialog.message),
        actions(
            button(texts().dialogs.cancel, "secondary") { game.speedrun.onStartAnswered(false) }.focusKey(Focus.DialogCancel),
            button(texts().dialogs.speedrunStart) { game.speedrun.onStartAnswered(true) }.focusKey(Focus.DialogOk),
        ),
    )
}

/** A solved speedrun's stats (GH-380), with Share for its result (GH-382). */
internal fun Element.speedrunStats(dialog: WebDialog.SpeedrunStats, game: WebGame) = append(
    element("div", "stats").apply {
        for ((name, value) in dialog.rows) append(element("div", "stat").apply { append(text("stat-name", name), text("stat-value", value)) })
    },
    actions(
        button(texts().page.toolbarNew) { game.speedrun.onStatsAnswered(StatsChoice.NEW) }.focusKey(Focus.DialogOk),
        button(texts().page.toolbarShare, "secondary") { game.speedrun.onStatsAnswered(StatsChoice.SHARE) }.focusKey(Focus.StatsShare),
        button(texts().dialogs.close, "secondary") { game.speedrun.onStatsAnswered(StatsChoice.CLOSE) }.focusKey(Focus.DialogCancel),
    ),
)

/** The save question before a speedrun (GH-380). */
internal fun Element.speedrunSaveQuestion(game: WebGame) = append(
    text("message", WebDialog.SpeedrunSave.message),
    actions(
        button(texts().dialogs.cancel, "secondary") { game.speedrun.onSaveAnswered(ReplaySaveChoice.CANCEL) }.focusKey(Focus.DialogCancel),
        button(texts().dialogs.dontSave, "secondary") { game.speedrun.onSaveAnswered(ReplaySaveChoice.DONT_SAVE) }.focusKey(Focus.ReplayDontSave),
        button(texts().dialogs.save) { game.speedrun.onSaveAnswered(ReplaySaveChoice.SAVE) }.focusKey(Focus.ReplaySaveSave),
    ),
)

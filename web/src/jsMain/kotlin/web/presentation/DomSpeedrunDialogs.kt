package web.presentation

import org.w3c.dom.Element
import texts.texts
import web.presentation.a11y.focusKey

/** The explanation of Speedrun mode (GH-380). */
internal fun Element.speedrunExplanation(game: WebGame) = append(
    text("message", WebDialog.Speedrun.message),
    actions(
        button(texts().dialogs.cancel, "secondary") { game.speedrun.onStartAnswered(false) }.focusKey(Focus.DialogCancel),
        button(texts().dialogs.speedrunStart) { game.speedrun.onStartAnswered(true) }.focusKey(Focus.DialogOk),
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

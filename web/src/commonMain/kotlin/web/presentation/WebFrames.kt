package web.presentation

import texts.texts
import application.viewmodel.GameViewModel
import application.viewmodel.GiveUpButton
import application.viewmodel.RestartButton
import application.viewmodel.SpeedrunVariant
import web.presentation.drag.LineOffset

/** What [WebGame] shows now, as a [WebState]. */
internal class WebFrames(private val game: WebGame, private val viewModel: GameViewModel, private val computer: Boolean) {

    /** [slide], [focus] and [WebGame.saying] are this frame's alone; [dialog], [drag] and [opening] are [WebGame]'s to know. */
    fun of(slide: LineOffset?, focus: Focus?, dialog: WebDialog?, drag: LineOffset?, opening: Boolean): WebState {
        val solved = viewModel.isSolved()
        val guidance = game.tutorial.guidance(game.keys.shownSelection(), game.controls.layout)
        // Mordie and the Give Up row sit a speedrun out (GH-380).
        val speedrun = viewModel.speedrun()
        return WebState(
            language = viewModel.language(),
            side = viewModel.squareSide(),
            tiles = viewModel.boardState().map { it + 1 },
            moves = viewModel.moveCount(),
            mordie = when {
                speedrun != null || game.tutorial.holdsEnding -> null
                solved -> viewModel.mordieEnding() ?: texts().page.solved
                else -> viewModel.mordieLine()
            },
            solved = solved,
            status = game.status,
            dialog = dialog,
            drag = drag,
            giveUp = if (guidance == null && speedrun == null) viewModel.giveUpButton() else GiveUpButton.HIDDEN,
            restart = if (guidance == null) viewModel.restartButton() else RestartButton.HIDDEN,
            solution = viewModel.solution(),
            slide = slide,
            // The Labels dialog's marked scheme, or a share link's labels, previewed until OK or Yes keeps them or Cancel or No drops them.
            labels = (dialog as? WebDialog.Labels)?.selected ?: (dialog as? WebDialog.SharedLabels)?.labels ?: viewModel.tileLabels(),
            focus = focus,
            announcement = game.saying,
            computer = computer,
            selection = game.keys.shownSelection(),
            selectionShown = game.keys.outlined(),
            hints = when {
                !computer -> null
                viewModel.solution() != null -> KeyHints.SOLUTION
                speedrun != null -> KeyHints.speedrun(game.controls.layout, restart = speedrun.variant != SpeedrunVariant.HIDDEN)
                else -> KeyHints.board(game.controls.layout)
            },
            footer = game.install.footer,
            guidance = guidance,
            tutorialButton = game.tutorial.offered,
            alphabetHint = game.alphabetHint.button(),
            opening = opening,
            speedrun = speedrun,
            modePicker = game.speedrun.picker(),
        )
    }
}

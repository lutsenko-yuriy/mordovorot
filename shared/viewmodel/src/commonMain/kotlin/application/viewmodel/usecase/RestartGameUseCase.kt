package application.viewmodel.usecase

import infrastructure.analytics.contracts.AnalyticsService
import domain.board_model.BoardModel
import application.viewmodel.GameShiftSources
import application.viewmodel.GameStart
import application.viewmodel.MordieHooks
import application.viewmodel.RestartButton
import application.viewmodel.UnsavedProgress

/** Restart (GH-349): puts the same board back to its starting arrangement, with its size, labels and
 *  save name; Mordie keeps his search. Asking about the save first is the view's. */
internal class RestartGameUseCase(
    private val board: BoardModel,
    private val gameStart: GameStart,
    private val mordieHooks: MordieHooks,
    private val analytics: AnalyticsService,
    private val solution: SolutionUseCase,
    private val gameShiftSources: GameShiftSources,
    private val unsavedProgress: UnsavedProgress,
    private val speedrun: SpeedrunUseCase,
) {

    fun button(): RestartButton {
        val start = gameStart.arrangement()
        return when {
            // A hidden run has none: its start has been seen (GH-381).
            solution.onScreen || speedrun.hidden -> RestartButton.HIDDEN
            // A speedrun's clock may be going on a board no shift has moved (GH-380).
            start == null || board.moveCount == gameStart.moves && board.boardArray.contentEquals(start) && !speedrun.running -> RestartButton.DIMMED
            else -> RestartButton.LIVE
        }
    }

    /** The moves a restart would discard: those made since the start. */
    fun discardable(): Int = board.moveCount - gameStart.moves

    /** [saveChoice] is `not_asked`, `dont_save` or `saved`; does nothing unless the button is live. */
    fun restart(openedFrom: String, saveChoice: String) {
        if (button() != RestartButton.LIVE) return
        val wasSolved = board.isCorrect()
        val discarded = discardable()
        val abandoned = speedrun.abandonment("restart")
        board.restoreState(gameStart.arrangement()!!, gameStart.moves)
        mordieHooks.onRestart()
        gameShiftSources.reset()
        unsavedProgress.unsaved = false
        gameStart.restarts++
        speedrun.reset()
        // A speedrun's restart is told by its abandoned run and the next one's restart_count (GH-380).
        if (speedrun.on) return speedrun.trackAbandoned(abandoned)
        analytics.track(
            "game_restarted",
            mapOf(
                "board_size" to board.squareSide,
                "move_count" to discarded,
                "was_solved" to wasSolved,
                "save_choice" to saveChoice,
                "opened_from" to openedFrom,
            ),
        )
    }
}

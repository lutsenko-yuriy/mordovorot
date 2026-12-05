package application.viewmodel.usecase

import infrastructure.analytics.contracts.AnalyticsService
import domain.board_model.BoardModel
import domain.storage.SaveRepository
import application.viewmodel.AutosaveResult
import application.viewmodel.AutosaveSlot
import application.viewmodel.CurrentSaveName
import application.viewmodel.MordieHooks
import application.viewmodel.ReturnPoint
import application.viewmodel.SessionTileLabels
import application.viewmodel.UnsavedProgress

/** Writes the game to its [AutosaveSlot] when the page is left (GH-338): what Save writes, but silently, with the current save name untouched.
 *  Not `suspend`: it runs inside `beforeunload`, which cannot wait. */
internal class AutosaveUseCase(
    private val board: BoardModel,
    private val saves: SaveRepository,
    private val mordieHooks: MordieHooks,
    private val analytics: AnalyticsService,
    private val unsavedProgress: UnsavedProgress,
    private val tileLabels: SessionTileLabels,
    private val solution: SolutionUseCase,
    private val speedrun: SpeedrunUseCase,
    private val currentSaveName: CurrentSaveName,
) {

    /** [trigger] is what left the game: `page_left`, `update`, `shared_link`, `tutorial_replay` or `speedrun`. */
    fun autosave(trigger: String): AutosaveResult = if (!unsavedProgress.unsaved || noGame()) AutosaveResult.SKIPPED else write(trigger)

    /** What speedrun mode, about to be switched on, brings this game back by (GH-380): the current save or the autosave slot where one
     *  holds it as it is, as after the page was hidden, else the slot, written now. */
    fun keepReturnPoint(): ReturnPoint {
        listOfNotNull(currentSaveName.name, slot()).firstOrNull(::holds)?.let { return ReturnPoint.Saved(it) }
        // Moves with nothing unsaved are a restarted game, or one whose save is gone.
        if (noGame() || !unsavedProgress.unsaved && board.moveCount == 0) return ReturnPoint.Nothing
        return if (write("speedrun") == AutosaveResult.SAVED) ReturnPoint.Saved(slot()) else ReturnPoint.Failed
    }

    // A solved board or the solution screen is no game to come back to; the tutorial's game is not the player's;
    // a speedrun is never saved (GH-380).
    private fun noGame() = speedrun.on || board.isCorrect() || solution.onScreen || mordieHooks.tutorialGame

    private fun slot() = AutosaveSlot.nameFor(tileLabels.current, board.squareSide)

    private fun holds(name: String): Boolean = try {
        saves.load(name)?.let { it.moveCount == board.moveCount && it.state.contentEquals(board.boardArray) } == true
    } catch (e: Exception) {
        false
    }

    private fun write(trigger: String): AutosaveResult {
        val result = try {
            saves.save(slot(), board.boardArray, board.squareSide, board.moveCount, mordieHooks.snapshot(), tileLabels.current.wireName)
            unsavedProgress.unsaved = false
            AutosaveResult.SAVED
        } catch (e: Exception) {
            AutosaveResult.FAILED
        }
        analytics.track(
            "autosave_written",
            mapOf(
                "result" to if (result == AutosaveResult.SAVED) "success" else "error",
                "board_size" to board.squareSide,
                "tile_labels" to tileLabels.current.wireName,
                "moves" to board.moveCount,
                "trigger" to trigger,
            ),
        )
        return result
    }
}

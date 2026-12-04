package application.viewmodel.usecase

import infrastructure.analytics.contracts.AnalyticsService
import domain.board_model.BoardModel
import domain.board_model.Solvability
import domain.storage.SaveRepository
import domain.storage.SavedBoard
import texts.texts
import application.viewmodel.CurrentSaveName
import application.viewmodel.GameShiftSources
import application.viewmodel.GameStart
import application.viewmodel.MordieHooks
import application.viewmodel.SaveInfo
import application.viewmodel.SessionTileLabels
import application.viewmodel.TileLabels
import application.viewmodel.UiRequest
import application.viewmodel.UiRequestChannel
import application.viewmodel.UnsavedProgress
import application.viewmodel.UnsolvableSaveChoice
import application.viewmodel.displayWithSize

/** What happens to a save no sequence of shifts can solve (GH-74): repair or new game. */
internal class ResolveUnsolvableSaveUseCase(
    private val board: BoardModel,
    private val saves: SaveRepository,
    private val mordieHooks: MordieHooks,
    private val analytics: AnalyticsService,
    private val ui: UiRequestChannel,
    private val newGame: NewGameUseCase,
    private val currentSaveName: CurrentSaveName,
    private val gameShiftSources: GameShiftSources,
    private val unsavedProgress: UnsavedProgress,
    private val solution: SolutionUseCase,
    private val tileLabels: SessionTileLabels,
    private val gameStart: GameStart,
) {

    /** The repair / new game choice for an unsolvable save (GH-74). At startup, New game
     *  returns [LoadResult.NOT_LOADED] so `restoreOnStartup`'s own size prompt runs. */
    suspend fun resolve(name: String, saved: SavedBoard, trigger: String): LoadResult {
        val atStartup = trigger == "startup_prompt"
        val info = SaveInfo(name, saved.squareSide, solvable = false)
        ui.showMessage(texts().status.cantBeSolved(info.displayWithSize()))
        val choice = ui.ask(UiRequest.ResolveUnsolvableSave(info, atStartup))
        fun track(extra: Map<String, Any> = emptyMap()) = analytics.track(
            "unsolvable_save_resolved",
            mapOf("choice" to choice.name.lowercase(), "trigger" to trigger, "board_size" to saved.squareSide) + extra,
        )
        when (choice) {
            UnsolvableSaveChoice.REPAIR -> {
                val fixed = Solvability.repaired(saved.state)
                // Restored first, so a board that can't take the save (a hand-edited size) never
                // rewrites the file. A failed overwrite still loads - the file keeps its mark.
                board.restoreState(fixed, saved.moveCount)
                solution.leave()
                mordieHooks.onRepaired()
                gameStart.record(board, mordieHooks.original())
                currentSaveName.name = name
                gameShiftSources.reset()
                unsavedProgress.unsaved = false
                tileLabels.applySave(TileLabels.fromWireName(saved.labels), board.squareSide)
                val error = try {
                    saves.save(name, fixed, saved.squareSide, saved.moveCount, labels = saved.labels)
                    null
                } catch (e: Exception) {
                    e
                }
                track(mapOf("repair_saved" to (error == null)))
                ui.showMessage(
                    if (error == null) texts().status.repaired(name)
                    else texts().status.repairedNotUpdated(name)
                )
                return LoadResult.LOADED
            }
            UnsolvableSaveChoice.NEW_GAME -> {
                track()
                if (!atStartup) {
                    val size = ui.ask(UiRequest.ChooseBoardSize(board.squareSide, origin = "unsolvable_save"))
                    newGame.newGame(size ?: board.squareSide, trigger = "unsolvable_save")
                }
                return LoadResult.NOT_LOADED
            }
        }
    }
}

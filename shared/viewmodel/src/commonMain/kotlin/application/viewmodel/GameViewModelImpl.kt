package application.viewmodel

import infrastructure.analytics.contracts.AnalyticsService
import domain.board_model.BoardModel
import domain.board_model.BoardSize
import domain.board_model.Solvability
import kotlin.math.abs
import kotlinx.coroutines.channels.ReceiveChannel
import application.viewmodel.usecase.ControlsDialogUseCase
import application.viewmodel.usecase.AutosaveUseCase
import application.viewmodel.usecase.DeleteSaveUseCase
import texts.Language
import application.viewmodel.usecase.LanguageUseCase
import application.viewmodel.usecase.LoadGameUseCase
import application.viewmodel.usecase.LoadResult
import application.viewmodel.usecase.NewGameUseCase
import application.viewmodel.usecase.RestartGameUseCase
import application.viewmodel.usecase.SaveGameUseCase
import application.viewmodel.usecase.SolutionUseCase
import application.viewmodel.usecase.SpeedrunUseCase
import application.viewmodel.usecase.StartupRestoreUseCase
import application.viewmodel.usecase.TileLabelsUseCase

/** The one [GameViewModel] implementation (GH-42 WU3, collapsing GH-23's `BaseViewModel` +
 *  `ConsoleViewModelImpl` + `TuiViewModelImpl` split): shifts and the
 *  read-only query surface live here, and each other flow is a use case in `application.viewmodel.usecase`
 *  (GH-78). Holds no `View` reference; talks to whichever View is driving it through
 *  [uiRequests] instead of a constructor-injected dependency. Built by [buildGameViewModel]. */
class GameViewModelImpl internal constructor(
    private val board: BoardModel,
    private val analytics: AnalyticsService,
    private val mordieHooks: MordieHooks,
    private val ui: UiRequestChannel,
    private val catalog: SaveCatalog,
    private val newGameUseCase: NewGameUseCase,
    private val saveGameUseCase: SaveGameUseCase,
    private val autosaveUseCase: AutosaveUseCase,
    private val loadGameUseCase: LoadGameUseCase,
    private val deleteSaveUseCase: DeleteSaveUseCase,
    private val startupRestoreUseCase: StartupRestoreUseCase,
    private val solutionUseCase: SolutionUseCase,
    private val restartGameUseCase: RestartGameUseCase,
    private val gameStart: GameStart,
    private val tileLabelsUseCase: TileLabelsUseCase,
    private val controlsDialogUseCase: ControlsDialogUseCase,
    private val currentSaveName: CurrentSaveName,
    private val gameShiftSources: GameShiftSources,
    private val unsavedProgress: UnsavedProgress,
    private val tileLabels: SessionTileLabels,
    private val language: SessionLanguage,
    private val languageUseCase: LanguageUseCase,
    private val speedrunUseCase: SpeedrunUseCase,
) : GameViewModel {

    override val uiRequests: ReceiveChannel<UiRequest<*>> = ui.requests

    override fun shiftLeft(row: Int, source: ShiftSource?) = shift(source) { board.shiftLeft(row) }

    override fun shiftRight(row: Int, source: ShiftSource?) = shift(source) { board.shiftRight(row) }

    override fun shiftUp(col: Int, source: ShiftSource?) = shift(source) { board.shiftUp(col) }

    override fun shiftDown(col: Int, source: ShiftSource?) = shift(source) { board.shiftDown(col) }

    override fun shiftRow(row: Int, steps: Int, source: ShiftSource?) =
        shift(source, steps) { if (steps > 0) board.shiftRight(row) else board.shiftLeft(row) }

    override fun shiftColumn(col: Int, steps: Int, source: ShiftSource?) =
        shift(source, steps) { if (steps > 0) board.shiftDown(col) else board.shiftUp(col) }

    /** Runs a shift and tracks `board_solved` when it turns an unsolved board into a solved one
     *  (GH-62). Loads never pass through here, so restoring a solved save doesn't fire it.
     *  Mordie's check runs first, so a solution it reveals on the solving shift counts.
     *  `shift_keys` (GH-101) and `shift_input` (GH-110) follow the solving shift's [source].
     *  [action] runs `|steps|` times (GH-110), each one counted by Mordie, and solved is checked
     *  once at the end, so a drag passing through the solved board doesn't count. The solution
     *  screen (GH-126) takes no shifts; the views don't offer any there, nor does a solved speedrun (GH-380), whose
     *  clock the first shift starts and which a save never holds, or a covered board (GH-381). */
    private fun shift(source: ShiftSource?, steps: Int = 1, action: () -> Unit) {
        if (steps == 0 || solutionUseCase.onScreen || speedrunUseCase.solved || speedrunUseCase.covered) return
        val wasSolved = board.isCorrect()
        speedrunUseCase.shifting(abs(steps))
        repeat(abs(steps)) {
            action()
            mordieHooks.onShift()
        }
        source?.let(gameShiftSources::record)
        if (!speedrunUseCase.on) unsavedProgress.unsaved = true
        if (!wasSolved && board.isCorrect()) {
            val mordieProps = mordieHooks.onSolved()
            analytics.track(
                "board_solved",
                mapOf("move_count" to board.moveCount, "board_size" to board.squareSide, "tile_labels" to tileLabels.current.wireName, "tutorial" to mordieHooks.tutorialGame, "restart_count" to gameStart.restarts) +
                    mordieProps +
                    speedrunUseCase.solve() +
                    gameShiftSources.propertiesFor(source),
            )
        }
    }

    override fun newGame(size: Int, trigger: String) = newGameUseCase.newGame(size, trigger)

    override fun newGameFrom(arrangement: IntArray, sender: SharedProgress?, tutorial: Boolean) {
        newGameUseCase.newGameFrom(arrangement, sender, tutorial)
        if (tutorial) startupRestoreUseCase.rearm()
    }

    override suspend fun saveGame(name: String): Boolean = saveGameUseCase.saveGame(name)

    override fun autosave(trigger: String): AutosaveResult = autosaveUseCase.autosave(trigger)

    override suspend fun loadGame(name: String): Boolean = loadGameUseCase.loadGame(name) == LoadResult.LOADED

    override fun deleteSave(save: SaveInfo, trigger: String): DeleteResult = deleteSaveUseCase.deleteSave(save, trigger)

    override suspend fun restoreOnStartup() = startupRestoreUseCase.restoreOnStartup()

    override fun listSaves(): List<SaveInfo> = catalog.listSaves()

    override fun saveExists(name: String): Boolean = catalog.saveExists(name)

    override fun currentSaveName(): String? = currentSaveName.name

    override fun hasUnsavedProgress(): Boolean = unsavedProgress.unsaved

    override fun isSolved(): Boolean = board.isCorrect()

    // A defensive copy - board.boardArray is the live, mutable backing array; handing it out
    // directly would let a caller (or a future one) mutate board state without going through
    // shiftLeft/Right/Up/Down (audit finding on PR #22).
    // On the solution screen (GH-126), the replay's tiles.
    override fun boardState(): IntArray = solutionUseCase.tiles() ?: board.boardArray.copyOf()

    override fun squareSide(): Int = board.squareSide

    override fun moveCount(): Int = board.moveCount

    override fun mordieLine(): String? = solutionUseCase.line() ?: mordieHooks.line()

    override fun mordieEnding(): String? = if (solutionUseCase.onScreen) null else mordieHooks.ending()

    override fun giveUpButton(): GiveUpButton = solutionUseCase.button()

    override fun restartButton(): RestartButton = restartGameUseCase.button()

    override fun restartMoves(): Int = restartGameUseCase.discardable()

    override fun restartGame(openedFrom: String, saveChoice: String) = restartGameUseCase.restart(openedFrom, saveChoice)

    override fun giveUp() = solutionUseCase.giveUp()

    override fun showSolution() = solutionUseCase.showAfterWin()

    override fun solution(): SolutionState? = solutionUseCase.state()

    override fun replayNext(): SolutionStep? = solutionUseCase.next()

    override fun replayPrevious(): SolutionStep? = solutionUseCase.previous()

    override fun replayRestart() = solutionUseCase.restart()

    override fun tileLabels(): TileLabels = tileLabels.current

    override fun useSharedLabels(labels: TileLabels) = tileLabels.applyShared(labels, board.squareSide)

    override fun tileLabelsDialogOpened(openedFrom: String) = tileLabelsUseCase.dialogOpened(openedFrom)

    override fun alphabetHintOpened(openedFrom: String) = tileLabelsUseCase.alphabetHintOpened(openedFrom)

    override fun changeTileLabels(labels: TileLabels) = tileLabelsUseCase.change(labels)

    override fun startingBoard(): IntArray? = mordieHooks.original()

    override fun sharedProgress(): SharedProgress? = solutionUseCase.sharedProgress()

    override fun controlsDialogOpened(openedFrom: String) = controlsDialogUseCase.dialogOpened(openedFrom)

    override fun language(): Language = language.current

    override fun changeLanguage(language: Language, control: String) = languageUseCase.change(language, control)

    override fun speedrun(): SpeedrunState? = speedrunUseCase.state()

    override fun keepReturnPoint(): ReturnPoint = autosaveUseCase.keepReturnPoint()

    override fun switchSpeedrun(variant: SpeedrunVariant?, trigger: String) = speedrunUseCase.switch(variant, trigger)

    override fun solvedRun(): SolvedRun? = speedrunUseCase.solvedResult()?.let { result -> gameStart.arrangement()?.let { SolvedRun(it, result) } }

    override fun startSharedSpeedrun(arrangement: IntArray, variant: SpeedrunVariant) {
        val side = kotlin.math.sqrt(arrangement.size.toDouble()).toInt()
        require(side * side == arrangement.size && BoardSize.isValid(side, BoardSize.VERY_LARGE.last) && arrangement.sorted() == List(arrangement.size) { it }) {
            "Not a board of a size the game offers"
        }
        require(Solvability.isSolvable(arrangement)) { "No sequence of shifts solves this board" }
        speedrunUseCase.switch(variant, "shared_link", fromSharedResult = true)
        newGameUseCase.newGameFrom(arrangement, null)
    }

    override suspend fun returnFromSpeedrun(name: String, saveName: String?): Boolean = loadGameUseCase.returnTo(name, saveName) == LoadResult.LOADED

    override fun revealSpeedrun() = speedrunUseCase.reveal()

    override fun cursorStep() = speedrunUseCase.cursorStep()

    override fun tileSelected() = speedrunUseCase.input()
}

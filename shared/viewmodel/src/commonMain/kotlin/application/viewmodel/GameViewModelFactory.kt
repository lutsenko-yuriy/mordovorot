package application.viewmodel

import infrastructure.analytics.contracts.AnalyticsService
import domain.board_model.BoardModel
import domain.mordie.Mordie
import domain.storage.SaveRepository
import application.viewmodel.usecase.AutosaveUseCase
import application.viewmodel.usecase.ControlsDialogUseCase
import application.viewmodel.usecase.DeleteSaveUseCase
import application.viewmodel.usecase.LanguageUseCase
import application.viewmodel.usecase.LoadGameUseCase
import application.viewmodel.usecase.NewGameUseCase
import application.viewmodel.usecase.ResolveUnsolvableSaveUseCase
import application.viewmodel.usecase.RestartGameUseCase
import application.viewmodel.usecase.SaveGameUseCase
import application.viewmodel.usecase.SolutionUseCase
import application.viewmodel.usecase.SpeedrunUseCase
import application.viewmodel.usecase.StartupRestoreUseCase
import application.viewmodel.usecase.TileLabelsUseCase

/** Builds a [GameViewModelImpl] and its use cases (GH-41) - the only way a platform gets one.
 *  [MordieHooks] is built here, per call, so it tracks through this [analytics]. [gameStart] (GH-349) is the session's. [ui] is shared
 *  by the viewModel and every use case, and with the View that answers its requests. [solutionScreen] (GH-126), [tileLabels] (GH-139), [language] (GH-275) and [speedrun] (GH-380)
 *  are the session's; [clock], in milliseconds, times a speedrun. */
fun buildGameViewModel(
    board: BoardModel,
    saves: SaveRepository,
    analytics: AnalyticsService,
    mordie: Mordie,
    currentSaveName: CurrentSaveName,
    gameShiftSources: GameShiftSources,
    unsavedProgress: UnsavedProgress,
    solutionScreen: SolutionScreen,
    tileLabels: SessionTileLabels,
    language: SessionLanguage,
    ui: UiRequestChannel,
    speedrun: Speedrun,
    clock: () -> Long,
    gameStart: GameStart = GameStart(),
): GameViewModelImpl {
    val mordieHooks = MordieHooks(mordie, board, analytics, solutionScreen, speedrun)
    val speedrunUseCase = SpeedrunUseCase(speedrun, board, analytics, gameStart, currentSaveName, clock)
    // A launch in the mode runs no startup restore, so the board it opens on is recorded here.
    if (speedrun.on) gameStart.recordIfNone(board, null)
    val solution = SolutionUseCase(board, mordieHooks, analytics, solutionScreen, unsavedProgress)
    val catalog = SaveCatalog(saves)
    val newGame = NewGameUseCase(board, mordieHooks, analytics, currentSaveName, gameShiftSources, unsavedProgress, solution, tileLabels, gameStart, speedrunUseCase)
    val saveGame = SaveGameUseCase(board, saves, mordieHooks, analytics, ui, currentSaveName, unsavedProgress, tileLabels)
    val autosave = AutosaveUseCase(board, saves, mordieHooks, analytics, unsavedProgress, tileLabels, solution, speedrunUseCase, currentSaveName)
    val resolveUnsolvable = ResolveUnsolvableSaveUseCase(
        board, saves, mordieHooks, analytics, ui, newGame, currentSaveName, gameShiftSources, unsavedProgress, solution, tileLabels, gameStart,
    )
    val tileLabelsUseCase = TileLabelsUseCase(board, tileLabels, analytics, solution)
    val loadGame = LoadGameUseCase(
        board, saves, mordieHooks, analytics, ui, catalog, resolveUnsolvable, currentSaveName, gameShiftSources, unsavedProgress,
        solution, tileLabels, tileLabelsUseCase, gameStart,
    )
    val deleteSave = DeleteSaveUseCase(saves, catalog, analytics, currentSaveName)
    val startupRestore = StartupRestoreUseCase(
        board, catalog, analytics, ui, loadGame, newGame, mordieHooks, gameStart,
    )
    val restartGame = RestartGameUseCase(board, gameStart, mordieHooks, analytics, solution, gameShiftSources, unsavedProgress, speedrunUseCase)
    return GameViewModelImpl(
        board, analytics, mordieHooks, ui, catalog, newGame, saveGame, autosave, loadGame, deleteSave, startupRestore, solution, restartGame, gameStart, tileLabelsUseCase,
        ControlsDialogUseCase(board, analytics, solution), currentSaveName, gameShiftSources, unsavedProgress, tileLabels,
        language, LanguageUseCase(board, language, analytics, solution), speedrunUseCase,
    )
}

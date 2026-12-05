package testing

import infrastructure.analytics.contracts.AnalyticsService
import domain.board_model.BoardModel
import domain.mordie.Mordie
import domain.mordie.MordieSearchFactory
import domain.storage.SaveRepository
import application.viewmodel.CurrentSaveName
import application.viewmodel.GameShiftSources
import application.viewmodel.GameViewModelImpl
import application.viewmodel.LanguagePreference
import application.viewmodel.SessionLanguage
import application.viewmodel.SessionTileLabels
import application.viewmodel.SolutionScreen
import application.viewmodel.Speedrun
import application.viewmodel.TileLabelsPreference
import application.viewmodel.UiRequestChannel
import application.viewmodel.UnsavedProgress
import application.viewmodel.buildGameViewModel

/** Builds a [GameViewModelImpl] for tests (GH-41). */
internal fun testViewModel(
    board: BoardModel = FakeBoardModel(),
    saves: SaveRepository = FakeSaveRepository(),
    analytics: AnalyticsService = RecordingAnalyticsService(),
    mordie: Mordie = Mordie(MordieSearchFactory.NONE),
    currentSaveName: CurrentSaveName = CurrentSaveName(),
    gameShiftSources: GameShiftSources = GameShiftSources(),
    unsavedProgress: UnsavedProgress = UnsavedProgress(),
    solutionScreen: SolutionScreen = SolutionScreen(),
    tileLabels: SessionTileLabels = SessionTileLabels(TileLabelsPreference(FakePreferenceRepository())),
    /** English unless a test says otherwise: building sets the global language every time (GH-275). */
    language: SessionLanguage = SessionLanguage(LanguagePreference(FakePreferenceRepository()), emptyList()),
    speedrun: Speedrun = Speedrun(),
    clock: () -> Long = { 0L },
): GameViewModelImpl = buildGameViewModel(
    board, saves, analytics, mordie, currentSaveName, gameShiftSources,
    unsavedProgress, solutionScreen, tileLabels, language, UiRequestChannel(),
    speedrun = speedrun, clock = clock,
)

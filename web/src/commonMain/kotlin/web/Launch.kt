package web

import infrastructure.analytics.contracts.AnalyticsService
import infrastructure.analytics.InputMethodAnalyticsService
import infrastructure.analytics.PlatformAnalyticsService
import domain.board_model.BoardImpl
import domain.board_model.BoardModel
import domain.board_model.BoardSize
import kotlinx.coroutines.CoroutineScope
import domain.mordie.Mordie
import domain.storage.PreferenceRepository
import domain.storage.SaveRepository
import application.viewmodel.CurrentSaveName
import application.viewmodel.GameShiftSources
import application.viewmodel.KeyboardLayoutPreference
import application.viewmodel.LanguagePreference
import application.viewmodel.SessionLanguage
import application.viewmodel.SessionKeyboardLayout
import application.viewmodel.SessionTileLabels
import application.viewmodel.TileLabelsPreference
import application.viewmodel.SolutionScreen
import application.viewmodel.Speedrun
import application.viewmodel.SpeedrunVariant
import application.viewmodel.UiRequestChannel
import application.viewmodel.UnsavedProgress
import application.viewmodel.buildGameViewModel
import web.application.ShareTogglePreference
import web.application.SpeedrunPreference
import web.application.TutorialPreference
import web.infrastructure.contracts.AppInstall
import web.infrastructure.contracts.AppUpdates
import web.infrastructure.contracts.Clipboard
import web.infrastructure.contracts.PageAddress
import web.presentation.PressedWith
import web.presentation.WebGame
import web.presentation.WebRenderer

/** The page's board: the web client alone offers [BoardSize.VERY_LARGE] (GH-207). */
fun webBoard(): BoardImpl = BoardImpl(maxSide = BoardSize.VERY_LARGE.last)

/** The page's wiring (GH-110), shared by the page's `main` and the scenario tests: tracks
 *  `app_launched` (with [appVersion] and [host], GH-111, and the tile labels kept in
 *  [preferences], GH-139), then starts a [WebGame] on [scope].
 *  Every event gets `platform: web`, and all but `app_launched` get `input_method` from
 *  [pressedWith] (GH-171). A share link in [address] starts its board (GH-243). On a [touch] screen the keys and Controls are out of reach (GH-287).
 *  [updates] checks for a new version of the page (GH-262). [install] offers the game's installation through the footer's entry when [installOn] (GH-360). The first-launch [tutorial] runs when it is on (GH-288).
 *  The session speaks the stored language, else the first of [browserLanguages] that is ours, when [languages] is on (GH-275).
 *  [speedrun] is Speedrun mode's switch (GH-380): off, a remembered mode starts off. [clock], in milliseconds, times a run. */
fun startWebGame(
    board: BoardModel,
    saves: SaveRepository,
    preferences: PreferenceRepository,
    analytics: AnalyticsService,
    mordie: Mordie,
    renderer: WebRenderer,
    scope: CoroutineScope,
    layout: Layout,
    appVersion: String,
    host: Host,
    touch: Boolean,
    pressedWith: PressedWith,
    address: PageAddress,
    clipboard: Clipboard,
    updates: AppUpdates,
    install: AppInstall,
    installOn: Boolean,
    tutorial: Boolean,
    browserLanguages: List<String>,
    languages: Boolean,
    speedrun: Boolean,
    clock: () -> Long,
): WebGame {
    val platform = PlatformAnalyticsService(analytics, "web")
    val tileLabels = SessionTileLabels(TileLabelsPreference(preferences))
    val language = SessionLanguage(LanguagePreference(preferences), browserLanguages, enabled = languages)
    val speedrunPreference = SpeedrunPreference(preferences)
    val remembered = speedrunPreference.variant().takeIf { speedrun }
    val mode = Speedrun(on = remembered != null, countsCursorSteps = !touch, variant = remembered ?: SpeedrunVariant.STANDARD)
    trackAppLaunched(platform, layout, appVersion, host, tileLabels.effectivePreference.wireName, language.current.code, if (install.standalone) "standalone" else "browser", remembered)
    val pressed = InputMethodAnalyticsService(platform) { pressedWith.inputMethod }
    val viewModel = buildGameViewModel(
        board, saves, pressed,
        mordie = mordie,
        currentSaveName = CurrentSaveName(),
        gameShiftSources = GameShiftSources(),
        unsavedProgress = UnsavedProgress(),
        solutionScreen = SolutionScreen(),
        tileLabels = tileLabels,
        language = language,
        ui = UiRequestChannel(),
        speedrun = mode,
        clock = clock,
    )
    val keyboardLayout = SessionKeyboardLayout(KeyboardLayoutPreference(preferences))
    return WebGame(viewModel, pressed, renderer, scope, pressedWith, keyboardLayout, !touch, address, clipboard, updates, install, installOn, appVersion, ShareTogglePreference(preferences, "share_labels"), ShareTogglePreference(preferences, "share_progress"), TutorialPreference(preferences), tutorial, speedrunPreference, speedrun).also { it.start() }
}

fun trackAppLaunched(analytics: AnalyticsService, layout: Layout, appVersion: String, host: Host, tileLabels: String, language: String, displayMode: String, speedrun: SpeedrunVariant?) {
    analytics.track(
        "app_launched",
        mapOf(
            "layout" to layout.name.lowercase(),
            "app_version" to appVersion,
            "host" to host.name.lowercase(),
            "tile_labels" to tileLabels,
            "language" to language,
            "display_mode" to displayMode,
            "speedrun" to (speedrun != null),
        ) + speedrun?.let { mapOf("speedrun_variant" to it.wire) }.orEmpty(),
    )
}

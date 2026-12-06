@file:OptIn(ExperimentalCoroutinesApi::class)

package web.scenario

import domain.board_model.BoardImpl
import web.webBoard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import domain.mordie.Mordie
import domain.mordie.SearchProgress
import domain.mordie.SolutionMove
import domain.mordie.SolutionSource
import domain.storage.SavedMordie
import domain.storage.SavedMove
import testing.FakeMordieSearchFactory
import testing.RecordingAnalyticsService
import application.viewmodel.KeyboardLayout
import web.presentation.Focus
import web.presentation.LabelMotion
import web.Host
import web.presentation.KeyPress
import web.presentation.KeyTarget
import web.infrastructure.contracts.AppUpdates
import web.infrastructure.contracts.Clipboard
import web.Layout
import web.infrastructure.contracts.PageAddress
import web.application.ShareLink
import web.presentation.PressedWith
import web.presentation.WebDialog
import web.presentation.WebGame
import web.presentation.WebRenderer
import web.presentation.WebState
import web.startWebGame
import web.infrastructure.storage.BrowserPreferenceRepository
import web.infrastructure.storage.BrowserSaveRepository
import web.infrastructure.storage.InMemoryKeyValueStore

/** Solved 4x4 with row 0 shifted one tile right: `shiftLeft(0)` solves it. */
internal val ONE_SHIFT_FROM_SOLVED = intArrayOf(3, 0, 1, 2) + IntArray(12) { it + 4 }

/** The page over the production wiring ([startWebGame]): a real [BoardImpl], the browser's save
 *  and preference repositories over an in-memory [store], a fake Mordie search and recording
 *  analytics. A new harness over the same [store] is a reload. */
internal class WebHarness(
    private val scope: CoroutineScope,
    val board: BoardImpl = webBoard(),
    val store: InMemoryKeyValueStore = InMemoryKeyValueStore(),
    private val layout: Layout = Layout.WIDE,
    private val appVersion: String = "9.9.9",
    private val host: Host = Host.LOCALHOST,
    private val touch: Boolean = false,
    val address: FakePageAddress = FakePageAddress(),
    /** The first-launch tutorial (GH-288) shows when nothing is saved: off unless asked for, so a scenario starts as it did before it. */
    private val firstLaunch: Boolean = false,
    /** The tutorial's kill switch (GH-288, GH-289): on unless a scenario turns it off. */
    private val tutorialOn: Boolean = true,
    /** The browser's languages, first the most wanted (GH-275). */
    private val browserLanguages: List<String> = emptyList(),
    /** The `languages` switch (GH-275): on, so a scenario sees the mechanism the page keeps off until its picker is there. */
    private val languages: Boolean = true,
    /** The page's real label motion on the test clock (GH-343): a move waits for a running wave. Off unless a scenario asks, so the others shift at once. */
    private val motion: Boolean = false,
    /** With [motion], the system asks for less motion: no wave runs. */
    private val reducedMotion: Boolean = false,
    /** The browser's install support (GH-360): one that can't install, unless a scenario scripts it. */
    val install: FakeAppInstall = FakeAppInstall(),
    /** The `install` switch (GH-360): on. */
    private val installOn: Boolean = true,
    /** The `speedrun` switch (GH-380): on, so a scenario sees the mode the page keeps off until its toggle is there. */
    private val speedrunOn: Boolean = true,
) {
    val saves = BrowserSaveRepository(store)
    val preferences = BrowserPreferenceRepository(store)
    val analytics = RecordingAnalyticsService()
    val mordieSearches = FakeMordieSearchFactory()
    val mordie = Mordie(mordieSearches)
    val pressedWith = PressedWith()
    val clipboard = FakeClipboard()
    val updates = FakeAppUpdates()
    private val renderer = FakeWebRenderer(if (motion) LabelMotion { scope.coroutineContext[TestCoroutineScheduler]!!.currentTime.toDouble() } else null, reducedMotion)
    lateinit var game: WebGame
        private set

    val state: WebState get() = renderer.frames.last()

    /** Every frame drawn so far, the latest last. */
    val frames: List<WebState> get() = renderer.frames

    /** Whether a label wave is running on the board now (GH-343). */
    val waving: Boolean get() = renderer.waveRemainingMs() != null

    /** Every announcement so far (GH-166), one per announcing frame; [startOn] clears it. */
    val said: MutableList<String> get() = renderer.said

    /** Every request to scroll the solution's steps, in lines (GH-171). */
    val scrolled: List<Int> get() = renderer.scrolled

    fun start(): WebHarness {
        if (!firstLaunch) preferences.set("tutorial", "seen")
        game = startWebGame(board, saves, preferences, analytics, mordie, renderer, scope, layout, appVersion, host, touch, pressedWith, address, clipboard, updates, install, installOn, tutorial = tutorialOn, browserLanguages = browserLanguages, languages = languages, speedrun = speedrunOn,
            clock = { scope.coroutineContext[TestCoroutineScheduler]!!.currentTime })
        return this
    }

    /** Starts as a visit to the share link to [tiles] (a [side] x [side] board), restore prompt and all;
     *  [labels] and [progress] are the raw values of its `l=` and `p=` parts, `null` for a link without one (GH-267, GH-272). */
    fun startWithLink(side: Int, tiles: IntArray, labels: String? = null, progress: String? = null): WebHarness =
        startWithFragment(linkTo(side, tiles, labels, progress))

    /** Starts with [fragment] in the address bar. */
    fun startWithFragment(fragment: String): WebHarness {
        address.fragment = fragment
        return start()
    }

    /** The address changes to the share link to [tiles]: the page's `hashchange`. */
    fun changeLink(side: Int, tiles: IntArray, labels: String? = null, progress: String? = null) =
        changeFragment(linkTo(side, tiles, labels, progress))

    private fun linkTo(side: Int, tiles: IntArray, labels: String?, progress: String?) =
        ShareLink.of("", side, tiles) + (labels?.let { "&l=$it" } ?: "") + (progress?.let { "&p=$it" } ?: "")

    fun changeFragment(fragment: String) {
        address.fragment = fragment
        game.share.onLinkChanged()
    }

    /** Starts on [tiles] with the startup restore and size picker cancelled and the events and
     *  announcements so far cleared. */
    fun startOn(tiles: IntArray = ONE_SHIFT_FROM_SOLVED): WebHarness {
        board.restoreState(tiles, 0)
        start()
        if (state.dialog is WebDialog.Load) game.onLoadChosen(null)
        game.onSizeChosen(null)
        analytics.events.clear()
        said.clear()
        return this
    }

    /** Remembers the keyboard layout [keys] and the language code [language] (any text, as a damaged store has), as an earlier visit would. */
    fun remembering(keys: KeyboardLayout? = null, language: String? = null): WebHarness {
        keys?.let { preferences.set("keyboard_layout", it.wireName) }
        language?.let { preferences.set("language", it) }
        return this
    }

    /** A key pressed outside a dialog with focus on [from]; whether the game took it. */
    fun press(key: String, from: Focus? = null, modified: Boolean = false, repeat: Boolean = false, code: String = "", target: KeyTarget = KeyTarget.OTHER): Boolean =
        game.onKey(KeyPress(key, modified, repeat, code, target), from?.key)

    fun seed(name: String, tiles: IntArray, moves: Int = 0, mordie: SavedMordie? = null): WebHarness {
        saves.save(name, tiles, sideOf(tiles), moves, mordie)
        return this
    }

    /** An entry under [name] that no save decodes (GH-251): it lists by name alone. */
    fun seedCorrupted(name: String): WebHarness {
        store.entries["mordovorot.save.$name"] = "not a save"
        return this
    }

    /** [props] without the decorators' properties. */
    fun ownProps(event: String) = props(event).map { it - "platform" - "input_method" }

    fun props(event: String) = analytics.events.filter { it.name == event }.map { it.properties }
}

/** An address bar that counts its cleanings. */
internal class FakePageAddress(var fragment: String = "", private val base: String = "https://mordovorot.test/play/") : PageAddress {
    var cleared = 0
        private set

    override fun base() = base
    override fun fragment() = fragment
    override fun clearFragment() {
        fragment = ""
        cleared++
    }
}

/** A clipboard that takes the text, or refuses it when not [allowed]. */
internal class FakeClipboard(var allowed: Boolean = true) : Clipboard {
    val copied = mutableListOf<String>()
    var refused = 0
        private set

    override fun copy(text: String, done: (Boolean) -> Unit) {
        if (allowed) copied += text else refused++
        done(allowed)
    }
}

/** A page where no new version is ready until [ready] says so, or from the start when [readyAtStart]. It counts
 *  its checks and records the [apply] calls. */
internal class FakeAppUpdates(var readyAtStart: Boolean = false) : AppUpdates {
    var checks = 0
        private set
    var applied = 0
        private set
    private var onFound: (() -> Unit)? = null
    private var onReady: (() -> Unit)? = null

    override fun start(onFound: () -> Unit, onReady: () -> Unit) {
        this.onFound = onFound
        this.onReady = onReady
        if (readyAtStart) {
            onFound()
            onReady()
        }
    }

    override fun check() {
        checks++
    }

    override fun apply() {
        applied++
    }

    /** A new version starts downloading. */
    fun found() {
        downloading = true
        onFound?.invoke()
    }

    /** A new version finishes caching and waits; [ready] alone is a download that started and ended at once. */
    fun ready() {
        if (!downloading) found()
        downloading = false
        onReady?.invoke()
    }

    private var downloading = false
}

private class FakeWebRenderer(private val motion: LabelMotion?, private val still: Boolean) : WebRenderer {
    val frames = mutableListOf<WebState>()
    val said = mutableListOf<String>()
    val scrolled = mutableListOf<Int>()

    override fun scrollSteps(lines: Int) {
        scrolled += lines
    }

    override fun waveRemainingMs(): Double? = motion?.boardRemainingMs()

    override fun render(state: WebState) {
        motion?.start(frames.lastOrNull(), state, still)
        frames += state
        state.announcement?.let { said += it }
    }
}

/** Runs [block] with the page's coroutines running eagerly, so each intent has finished when it returns. */
@OptIn(ExperimentalCoroutinesApi::class)
internal fun webTest(block: suspend TestScope.() -> Unit): TestResult = runTest(UnconfinedTestDispatcher()) { block() }

/** A 3x3 with two tiles swapped: no sequence of shifts solves it. */
internal val UNSOLVABLE_3X3 = intArrayOf(2, 1, 0, 3, 4, 5, 6, 7, 8)

/** The solved board of [side]. */
internal fun solved(side: Int) = IntArray(side * side) { it }

private fun sideOf(tiles: IntArray) = generateSequence(1) { it + 1 }.first { it * it >= tiles.size }

/** [tiles] as the page shows them: 1-based. */
internal fun shown(tiles: IntArray) = tiles.map { it + 1 }

/** The frame without its one-time focus (GH-163), announcement (GH-166) and slide, and the page's opening flag (GH-343), for comparing what
 *  two frames show. */
internal fun WebState.unfocused() = copy(focus = null, announcement = null, slide = null, opening = false)

/** The fast solver's answer of [n] moves, not proven shortest (GH-225: the only kind on 6x6 and up). */
internal fun fastAnswer(n: Int) = SearchProgress(
    n, found = true, elapsedMs = 4, solution = List(n) { SolutionMove(isRow = true, index = 0, amount = 1) },
    ruledOut = 3, provenShortest = false, source = SolutionSource.FAST_SOLVER,
)

/** [n] steps of "row 0 right once", as a save stores them. */
internal fun savedSteps(n: Int) = List(n) { SavedMove(isRow = true, index = 0, amount = 1) }

/** [side] x [side] solved but for row 0 one cell left: n steps of "row 0 right once" solve it when n mod side = 1. */
internal fun rotatedRow(side: Int) = IntArray(side * side) { if (it < side) (it + 1) % side else it }

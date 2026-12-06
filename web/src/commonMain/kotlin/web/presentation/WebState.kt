package web.presentation

import texts.Language
import texts.texts
import application.viewmodel.GiveUpButton
import application.viewmodel.RestartButton
import application.viewmodel.SolutionState
import application.viewmodel.SpeedrunState
import application.viewmodel.TileLabels
import application.viewmodel.TileSelection
import web.presentation.a11y.Announcements
import web.presentation.drag.LineOffset

/** One frame of the page (GH-110): what [WebRenderer] draws. [tiles] are 1-based, row by row. */
data class WebState(
    /** The language the page is worded in (GH-275). */
    val language: Language = Language.EN,
    val side: Int,
    val tiles: List<Int>,
    val moves: Int,
    /** Mordie's line while playing, its ending (or `Congratulations ✓`) once solved; `null` when silent, as in a speedrun. */
    val mordie: String?,
    val solved: Boolean,
    /** The last status message (D4), cleared by the next action. */
    val status: String?,
    val dialog: WebDialog?,
    /** The line being dragged and how far, before the release snaps it. */
    val drag: LineOffset? = null,
    /** The row above the toolbar (GH-126). */
    val giveUp: GiveUpButton = GiveUpButton.HIDDEN,
    /** Mordie's solution screen (GH-126); `null` off it. */
    val solution: SolutionState? = null,
    /** The replay shift just made, for this frame to slide its line from. */
    val slide: LineOffset? = null,
    /** How the tiles are labelled (GH-139). */
    val labels: TileLabels = TileLabels.DEFAULT,
    /** The control to focus once this frame is drawn (GH-163); `null` leaves focus alone. */
    val focus: Focus? = null,
    /** What a screen reader says once this frame is drawn (GH-166); `null` says nothing. One-time
     *  like [focus], so the same text on two frames is said twice. */
    val announcement: String? = null,
    /** The main input isn't touch (GH-287): the keys, digits, hints and `[ Controls 6 ]` show, hidden on touch screens. */
    val computer: Boolean = false,
    /** The selected tile, on a computer during play (GH-171). */
    val selection: TileSelection? = null,
    /** Whether the outlines on [selection] show (GH-287): after a select or shift key, until a press on a tile or an arrow. The selection drives the grid and the Tab stop either way. */
    val selectionShown: Boolean = false,
    /** The key hints under the board, or the solution screen's keys, on a computer (GH-171). */
    val hints: List<KeyHint>? = null,
    /** The footer line, with the New version available notice once one is ready (GH-262). */
    val footer: List<FooterPart> = emptyList(),
    /** The tutorial's panel (GH-288), in place of the Give Up row and the toolbar; `null` off the guided steps. */
    val guidance: Guidance? = null,
    /** `[ Tutorial ]` shows in the Give Up row (GH-289): the tutorial can be replayed. */
    val tutorialButton: Boolean = false,
    /** `[ Hint ]` in the Give Up row (GH-332): hidden on the solution screen and in the tutorial, dimmed for a scheme with no letters to show. */
    val alphabetHint: AlphabetHintButton = AlphabetHintButton.HIDDEN,
    /** `[ Restart ]` in the toolbar after `[ New ]` (GH-349): hidden on the solution screen and in the tutorial, dimmed until a shift. */
    val restart: RestartButton = RestartButton.HIDDEN,
    /** The page is still opening (GH-343): drawn before the startup is over, so a change of labels has no earlier board to leave. */
    val opening: Boolean = false,
    /** The speedrun under way (GH-380); `null` off the mode. */
    val speedrun: SpeedrunState? = null,
    /** The mode the mode picker shows (GH-381); `null` hides it. */
    val modePicker: GameMode? = null,
    /** The change this frame glides into (GH-380), one-time like [focus]. */
    val glide: Glide? = null,
) {
    /** Whether the board is a hidden run's, not yet revealed (GH-381): the page draws a cover in its place. */
    val covered: Boolean get() = speedrun?.covered == true

    /** The cover's words, naming the tap or the click and key that lift it (GH-381); `null` on a board in view. */
    val coverLine: String? get() = with(texts().page) { if (computer) coverComputer else coverTouch }.takeIf { covered }

    /** Whether the page has [button] at all: a speedrun drops most (GH-380). */
    fun offers(button: ToolbarButton): Boolean = speedrun == null || button.inSpeedrun

    /** The digit [button] shows, `null` when it shows none (GH-171). */
    fun digitOf(button: ToolbarButton): Int? = button.digit.takeIf { offers(button) && WebKeys.live(button, computer) }

    /** The key `[ Restart ]` shows, `null` on touch (GH-349). */
    val restartKey: String? get() = RESTART_KEY.takeIf { computer }

    /** A computer's board is a Tab stop, during play and on the solution screen (GH-171). */
    val boardFocusable: Boolean get() = selection != null || boardName != null

    /** What a reader calls the solution screen's board on taking focus (GH-171); `null` off it and on touch. */
    val boardName: String? get() = solution?.takeIf { computer }?.let { Announcements.boardStep(it.moves, it.current) }

    /** Whether the page keeps the board's element and updates it in place: rebuilt and refocused, it
     *  has VoiceOver say the board over the live region, or keep saying the tile just left (GH-171). A new language
     *  rebuilds it, so its `Board` name and Read board text are reworded (GH-275), and so do other labels, so
     *  the board's class for Cyrillic pairs follows them (GH-313: a link or a load can change them with no dialog). So does a speedrun coming or going,
     *  as the page's own class for it is set with a rebuild (GH-380). So does a cover coming or going (GH-381). */
    fun keepsBoardFrom(before: WebState): Boolean =
        language == before.language && labels == before.labels && boardFocusable && before.boardFocusable && dialog == null && before.dialog == null &&
            side == before.side && solved == before.solved && (solution == null) == (before.solution == null) &&
            (guidance == null) == (before.guidance == null) && (speedrun == null) == (before.speedrun == null) && covered == before.covered

    /** Whether this frame's board plays the solve: the frame after [before] that won, and the one that opens a speedrun's stats
     *  straight after it, which rebuilds the board before the solve has played (GH-380). */
    fun justSolved(before: WebState?): Boolean =
        solved && before != null && (!before.solved || dialog is WebDialog.SpeedrunStats && before.dialog == null)

    /** Each tile's text, in [tiles]' order. */
    val tileTexts: List<String> get() = tiles.map { labels.label(it - 1, side) }

    /** During play, whether each tile, in [tiles]' order, is home (GH-167); empty off play. */
    val home: List<Boolean> get() = if (arrowsEnabled) tiles.mapIndexed { i, value -> value == i + 1 } else emptyList()

    /** Read board's words during play (GH-167), `null` off play. */
    val boardWords: String? get() = if (arrowsEnabled) Announcements.board(tileTexts, home, side) else null

    val arrowsEnabled: Boolean get() = !solved && solution == null && !covered
    val movesShown: Boolean get() = solution == null
}

/** The key that presses `[ Restart ]`, as the button shows it (GH-349). */
const val RESTART_KEY = "R"

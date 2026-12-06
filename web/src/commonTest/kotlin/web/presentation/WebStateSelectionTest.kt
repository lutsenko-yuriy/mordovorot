package web.presentation

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import application.viewmodel.SpeedrunState
import application.viewmodel.SpeedrunVariant
import application.viewmodel.TileSelection
import web.presentation.drag.Axis

/** GH-287: only the outlines follow `selectionShown`, so a change to it alone keeps the board's element (VoiceOver, GH-171). */
class WebStateSelectionTest {

    private val shown = WebState(side = 3, tiles = (1..9).toList(), moves = 4, mordie = null, solved = false, status = null, dialog = null, computer = true, selection = TileSelection(1, 1), selectionShown = true)

    @Test
    fun `hiding the outlines keeps the board`() {
        assertTrue(shown.copy(selectionShown = false).keepsBoardFrom(shown))
    }

    private val guided = shown.copy(guidance = Guidance(1, "Hi", controls = true, highlight = TutorialHighlight(Axis.ROW, 0, Arrow.LEFT)))

    /** GH-288: the tutorial's highlight is built with the board, so it is rebuilt when the panel comes or goes, and kept from one step to the next. */
    @Test
    fun `the panel coming or going rebuilds the board, a step change keeps it`() {
        assertFalse(guided.keepsBoardFrom(shown))
        assertFalse(shown.keepsBoardFrom(guided))
        assertTrue(guided.copy(guidance = Guidance(2, "Up", controls = true, highlight = TutorialHighlight(Axis.COLUMN, 1, Arrow.UP))).keepsBoardFrom(guided))
    }

    /** GH-380: the app's `speedrun` class, which sizes the board and drops Mordie's line, is set when the board is rebuilt. */
    @Test
    fun `a speedrun coming or going rebuilds the board, its clock starting keeps it`() {
        val run = shown.copy(speedrun = SpeedrunState(startedAt = null, solvedMs = null, moves = 0, shifts = 0, cursorSteps = 0, variant = SpeedrunVariant.STANDARD, covered = false))

        assertFalse(run.keepsBoardFrom(shown))
        assertFalse(shown.keepsBoardFrom(run))
        assertTrue(run.copy(speedrun = run.speedrun?.copy(startedAt = 5, shifts = 1)).keepsBoardFrom(run))
    }

    /** GH-381: the cover gives way to the board's own element, which has to be built. */
    @Test
    fun `revealing a covered board rebuilds it`() {
        val covered = shown.copy(speedrun = SpeedrunState(startedAt = null, solvedMs = null, moves = 0, shifts = 0, cursorSteps = 0, variant = SpeedrunVariant.HIDDEN, covered = true))
        val revealed = covered.copy(speedrun = covered.speedrun?.copy(startedAt = 5, covered = false))
        assertTrue(covered.keepsBoardFrom(covered))
        assertFalse(revealed.keepsBoardFrom(covered))
    }

    /** GH-380: the stats open on the frame after the solving one, which rebuilds the board before the solve has played. */
    @Test
    fun `the solving frame plays the solve, and so does the one that opens a speedrun's stats`() {
        val won = shown.copy(solved = true)
        val stats = won.copy(dialog = WebDialog.SpeedrunStats("00:05", moves = 1, shifts = 1, cursorSteps = 0))

        assertTrue(won.justSolved(shown))
        assertFalse(won.justSolved(won))
        assertFalse(won.justSolved(null))
        assertTrue(stats.justSolved(won))
        assertFalse(stats.justSolved(stats))
        assertFalse(won.justSolved(stats))
    }

    @Test
    fun `a new language rebuilds the board, so its name and Read board text are reworded`() {
        assertTrue(shown.keepsBoardFrom(shown.copy()))
        assertFalse(shown.copy(language = texts.Language.DE).keepsBoardFrom(shown))
    }

    @Test
    fun `other labels rebuild the board, so its Cyrillic pairs class follows them (GH-313)`() {
        assertFalse(shown.copy(labels = application.viewmodel.TileLabels.CYRILLIC_LETTER_PAIRS).keepsBoardFrom(shown))
        assertFalse(shown.keepsBoardFrom(shown.copy(labels = application.viewmodel.TileLabels.CYRILLIC_LETTER_PAIRS)))
    }
}

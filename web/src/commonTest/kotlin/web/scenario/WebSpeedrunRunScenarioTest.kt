package web.scenario

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestScope
import application.viewmodel.RestartButton
import web.presentation.StatsChoice
import web.presentation.Arrow
import web.presentation.Focus
import web.presentation.WebDialog
import web.presentation.drag.Axis

/** GH-380: Speedrun mode, a run, its clock and its stats. */
class WebSpeedrunRunScenarioTest {

    private fun TestScope.running(touch: Boolean = false) = WebHarness(backgroundScope, touch = touch).startOn().also { it.switchSpeedrunOn() }

    private fun TestScope.nearlySolved(touch: Boolean = false) = WebHarness(backgroundScope, touch = touch).startOn().also { it.speedrunOneShiftFromSolved() }

    /** A select key, 65 s, then the solving shift key. */
    private fun TestScope.solvedByKeys() = nearlySolved().also {
        it.press("d", from = Focus.Board)
        wait(65)
        it.press("ArrowLeft", from = Focus.Board)
    }

    private fun WebHarness.stats() = assertIs<WebDialog.SpeedrunStats>(state.dialog)

    @Test
    fun theClockWaitsForTheFirstShift() = webTest {
        val page = running()
        wait(10)
        assertEquals("00:00", timer(page))

        page.game.onArrow(Arrow.RIGHT, 1)
        wait(5)

        assertEquals("00:05", timer(page))
        assertEquals(1, page.state.speedrun!!.moves)
    }

    @Test
    fun aSelectionKeyStartsTheClockAndCountsAsACursorStep() = webTest {
        val page = nearlySolved()

        page.press("d", from = Focus.Board)
        wait(3)

        assertEquals("00:03", timer(page))
        assertEquals(1, page.state.speedrun!!.cursorSteps)
        assertEquals(0, page.state.speedrun!!.shifts)
        page.press("ArrowLeft", from = Focus.Board)
        assertEquals(1, page.stats().cursorSteps)
    }

    @Test
    fun aTilePressStartsTheClockWithoutACursorStep() = webTest {
        val page = nearlySolved()

        page.game.onTilePressed(2, 1)
        wait(3)

        assertEquals("00:03", timer(page))
        page.solveByArrow()
        assertEquals(0, page.stats().cursorSteps)
        assertEquals("00:03", page.stats().time)
    }

    @Test
    fun theClockNeverPauses() = webTest {
        val page = running()
        page.game.onArrow(Arrow.RIGHT, 1)

        page.press("4")
        wait(20)
        page.game.onEscape()
        page.game.onPageLeft()
        wait(40)
        page.game.onArrow(Arrow.RIGHT, 2)

        assertEquals("01:00", timer(page))
    }

    @Test
    fun restartGivesTheSameStartWithoutAsking() = webTest {
        val page = running()
        val start = page.state.tiles
        page.game.onArrow(Arrow.RIGHT, 1)
        wait(5)

        page.press("r")

        assertNull(page.state.dialog)
        assertEquals(start, page.state.tiles)
        assertEquals(0, page.state.moves)
        assertEquals(Focus.Board, page.state.focus)
        assertEquals(RestartButton.DIMMED, page.state.restart)
        wait(5)
        assertEquals("00:00", timer(page))
    }

    @Test
    fun restartZeroesAClockThatOnlyASelectionStarted() = webTest {
        val page = running()
        page.press("d", from = Focus.Board)
        assertEquals(RestartButton.LIVE, page.state.restart)
        wait(5)

        page.press("r")

        assertNull(page.state.dialog)
        assertEquals(RestartButton.DIMMED, page.state.restart)
        wait(5)
        assertEquals("00:00", timer(page))
    }

    @Test
    fun newAsksOnlyForTheSize() = webTest {
        val page = running()
        page.game.onArrow(Arrow.RIGHT, 1)

        page.game.onNew()
        assertIs<WebDialog.Size>(page.state.dialog)
        page.game.onSizeChosen(null)
        wait(5)
        assertEquals("00:05", timer(page))

        page.game.onNew()
        page.game.onSizeChosen(6)

        assertNull(page.state.dialog)
        assertEquals(6, page.state.side)
        wait(5)
        assertEquals("00:00", timer(page))
        assertEquals(0, page.state.speedrun!!.shifts)
        assertNull(page.state.mordie)
    }

    @Test
    fun solvingStopsTheClockAndShowsTheStats() = webTest {
        val page = solvedByKeys()

        val stats = page.stats()
        assertEquals("01:05", stats.time)
        assertEquals(1, stats.moves)
        assertEquals(1, stats.shifts)
        assertEquals(1, stats.cursorSteps)
        assertEquals(listOf("Time" to "01:05", "Moves" to "1", "Shifts" to "1", "Cursor steps" to "1"), stats.rows)
        assertTrue(page.state.solved)
        assertNull(page.state.mordie)
        wait(30)
        assertEquals("01:05", timer(page))
        val tiles = page.state.tiles
        page.game.onArrow(Arrow.RIGHT, 1)
        assertEquals(tiles, page.state.tiles)
    }

    @Test
    fun aDragThatSolvesShowsTheStatsWithEachStepAShift() = webTest {
        val page = nearlySolved()

        page.dragLine(Axis.ROW, 0, 3)

        assertEquals(3, page.stats().shifts)
        assertEquals(1, page.stats().moves)
    }

    @Test
    fun aTouchScreenShowsNoCursorSteps() = webTest {
        val page = nearlySolved(touch = true)

        page.solveByArrow()

        assertNull(page.stats().cursorSteps)
        assertEquals(listOf("Time", "Moves", "Shifts"), page.stats().rows.map { it.first })
    }

    @Test
    fun closingTheStatsLeavesTheBoardForRestart() = webTest {
        val page = nearlySolved()
        page.solveByArrow()
        val solvedTiles = page.state.tiles

        page.game.speedrun.onStatsAnswered(StatsChoice.CLOSE)

        assertNull(page.state.dialog)
        assertEquals(solvedTiles, page.state.tiles)
        assertEquals(Focus.RestartButton, page.state.focus)
        assertEquals(RestartButton.LIVE, page.state.restart)
        page.game.restart.onRestart("button")
        assertNull(page.state.dialog)
        assertFalse(page.state.solved)
        assertEquals("00:00", timer(page))
    }

    @Test
    fun newFromTheStatsOpensTheSizePicker() = webTest {
        val page = nearlySolved()
        page.solveByArrow()

        page.game.speedrun.onStatsAnswered(StatsChoice.NEW)
        assertIs<WebDialog.Size>(page.state.dialog)
        page.game.onSizeChosen(null)
        assertTrue(page.state.solved)
        assertEquals(Focus.RestartButton, page.state.focus)

        page.game.restart.onRestart("button")
        page.board.restoreState(ONE_SHIFT_FROM_SOLVED, 0)
        page.solveByArrow()
        page.game.speedrun.onStatsAnswered(StatsChoice.NEW)
        page.game.onSizeChosen(5)

        assertNull(page.state.dialog)
        assertEquals(5, page.state.side)
        assertEquals(Focus.Board, page.state.focus)
        assertFalse(page.state.solved)
        assertEquals("00:00", timer(page))
    }

    @Test
    fun anUnfinishedRunIsDroppedSilently() = webTest {
        val page = running()
        page.game.onArrow(Arrow.RIGHT, 1)
        val stored = page.store.entries.toMap()

        assertFalse(page.game.onPageLeft())
        assertFalse(page.game.hasUnsavedProgress())

        assertEquals(stored, page.store.entries.toMap())
        val reloaded = WebHarness(backgroundScope, store = page.store).start()
        assertIs<WebDialog.Size>(reloaded.state.dialog)
    }
}

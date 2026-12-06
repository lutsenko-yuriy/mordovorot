package web.scenario

import application.viewmodel.GiveUpButton
import kotlinx.coroutines.test.TestScope
import application.viewmodel.RestartButton
import web.presentation.StatsChoice
import web.presentation.Arrow
import web.presentation.Focus
import web.presentation.GameMode
import web.presentation.KeyHint
import web.presentation.KeyTarget
import web.presentation.PickerControl
import web.presentation.RESTART_KEY
import texts.texts
import web.presentation.ToolbarButton
import web.presentation.WebDialog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** GH-381: a hidden start run, covered until the first tap, click or key. */
class WebHiddenStartScenarioTest {

    @Test
    fun theCoveredBoardWaitsWithOnlyNewAndLabels() = webTest {
        val page = WebHarness(backgroundScope).startOn()
        page.switchSpeedrunOn(mode = GameMode.HIDDEN)

        wait(10)

        assertEquals("00:00", timer(page))
        assertTrue(page.state.covered)
        assertEquals(texts().page.coverComputer, page.state.coverLine)
        assertNull(page.state.boardWords)
        assertEquals(emptyList(), page.state.home)
        assertFalse(page.state.arrowsEnabled)
        assertEquals(listOf(ToolbarButton.NEW, ToolbarButton.LABELS), ToolbarButton.entries.filter(page.state::offers))
        assertEquals(RestartButton.HIDDEN, page.state.restart)
        assertEquals(GiveUpButton.HIDDEN, page.state.giveUp)

        // Nothing on a covered board moves it or starts the clock.
        val tiles = page.state.tiles
        page.game.onArrow(Arrow.LEFT, 0)
        page.game.onTilePressed(1, 1)
        page.game.onDragStart(0, 0, 0.0, 0.0, 10.0)
        page.game.onDragMove(25.0, 0.0)
        page.game.onDragEnd()
        wait(2)

        assertTrue(page.state.covered)
        assertEquals(tiles, page.state.tiles)
        assertEquals(0, page.state.moves)
        assertEquals("00:00", timer(page))
    }

    @Test
    fun aTapOnTheCoverRevealsAndStartsTheClock() = webTest {
        val page = WebHarness(backgroundScope, touch = true).startOn()
        page.switchSpeedrunOn(mode = GameMode.HIDDEN)
        assertEquals(texts().page.coverTouch, page.state.coverLine)

        page.game.speedrun.onReveal()

        assertFalse(page.state.covered)
        assertNull(page.state.coverLine)
        assertTrue(page.state.arrowsEnabled)
        assertNotNull(page.state.boardWords)
        assertEquals(0, page.state.moves)
        // Touch has no keys for the board to take.
        assertNull(page.state.focus)
        wait(3)
        assertEquals("00:03", timer(page))

        // A click on a computer goes on to the board.
        val computer = WebHarness(backgroundScope).startOn()
        computer.switchSpeedrunOn(mode = GameMode.HIDDEN)
        computer.game.speedrun.onReveal()
        assertEquals(Focus.Board, computer.state.focus)
    }

    @Test
    fun theRevealingKeyDoesNothingElse() = webTest {
        val page = covered()
        val selection = page.state.selection

        assertTrue(page.press("d", Focus.Board))

        assertFalse(page.state.covered)
        assertEquals(selection, page.state.selection)
        assertEquals(Focus.Board, page.state.focus)

        // Held, it still does nothing else.
        assertTrue(page.press("d", Focus.Board, repeat = true))
        assertEquals(selection, page.state.selection)

        page.press("d", Focus.Board)
        assertEquals(selection!!.col + 1, page.state.selection!!.col)

        // From nowhere the keys go on to the board; another control keeps focus.
        val nowhere = covered()
        nowhere.press("x")
        assertEquals(Focus.Board, nowhere.state.focus)
        val onNew = covered()
        onNew.press("x", Focus.NewButton, target = KeyTarget.BUTTON)
        assertFalse(onNew.state.covered)
        assertNull(onNew.state.focus)
    }

    @Test
    fun anArrowKeyRevealsWithoutShifting() = webTest {
        val page = covered()
        val tiles = page.state.tiles

        page.press("ArrowRight", Focus.Board)

        assertFalse(page.state.covered)
        assertEquals(tiles, page.state.tiles)
        assertEquals(0, page.state.moves)
    }

    @Test
    fun browserKeysLeaveTheBoardCovered() = webTest {
        val page = covered()

        assertFalse(page.press("Tab", Focus.Board))
        assertFalse(page.press("r", Focus.Board, modified = true))
        assertFalse(page.press("F5", Focus.Board))
        assertFalse(page.press("Escape", Focus.Board))
        assertFalse(page.press("Shift", Focus.Board))
        assertFalse(page.press("Enter", Focus.NewButton, target = KeyTarget.BUTTON))
        assertFalse(page.press("d", Focus.ModePicker(PickerControl.DROPDOWN, GameMode.HIDDEN), target = KeyTarget.SELECT))
        assertFalse(page.press("d", Focus.Board, repeat = true))

        assertTrue(page.state.covered)
        wait(3)
        assertEquals("00:00", timer(page))
    }

    @Test
    fun newAndLabelsWorkUnderTheCover() = webTest {
        val page = covered()

        page.press("4", Focus.Board)
        assertIs<WebDialog.Labels>(page.state.dialog)
        page.game.onEscape()
        assertTrue(page.state.covered)

        // The browser turns Enter on the focused button into its click.
        assertFalse(page.press("Enter", Focus.NewButton, target = KeyTarget.BUTTON))
        page.game.onNew()
        assertIs<WebDialog.Size>(page.state.dialog)
        assertTrue(page.state.covered)
        page.game.onEscape()

        page.press("1", Focus.Board)
        assertIs<WebDialog.Size>(page.state.dialog)
        assertTrue(page.state.covered)
    }

    @Test
    fun aRevealedRunHasNoRestart() = webTest {
        val page = covered()
        val restartHint = KeyHint(RESTART_KEY, texts().keys.hintRestart)
        assertFalse(restartHint in page.state.hints.orEmpty())
        page.game.speedrun.onReveal()
        page.game.onArrow(Arrow.LEFT, 0)
        val tiles = page.state.tiles
        wait(3)

        page.press("r", Focus.Board)

        assertNull(page.state.dialog)
        assertEquals(tiles, page.state.tiles)
        assertEquals(1, page.state.moves)
        assertFalse(page.state.covered)
        assertEquals("00:03", timer(page))
        assertEquals(RestartButton.HIDDEN, page.state.restart)
        assertFalse(restartHint in page.state.hints.orEmpty())
        assertTrue(page.state.hints.orEmpty().isNotEmpty())
    }

    @Test
    fun newGivesAnotherCoveredBoard() = webTest {
        val page = WebHarness(backgroundScope).startOn()
        page.switchSpeedrunOn(mode = GameMode.HIDDEN)
        page.game.speedrun.onReveal()
        wait(3)

        page.game.onNew()
        page.game.onSizeChosen(4)

        assertTrue(page.state.covered)
        assertEquals(4, page.state.side)
        assertEquals(Focus.Board, page.state.focus)
        wait(3)
        assertEquals("00:00", timer(page))
    }

    @Test
    fun closingTheStatsLeavesFocusOnNew() = webTest {
        val page = covered()
        page.game.onNew()
        page.game.onSizeChosen(4)
        page.board.restoreState(ONE_SHIFT_FROM_SOLVED, 0)
        page.game.speedrun.onReveal()
        wait(3)

        page.solveByArrow()

        assertEquals("00:03", assertIs<WebDialog.SpeedrunStats>(page.state.dialog).time)
        page.game.speedrun.onStatsAnswered(StatsChoice.CLOSE)
        assertNull(page.state.dialog)
        assertTrue(page.state.solved)
        assertEquals(Focus.NewButton, page.state.focus)
    }

    private fun TestScope.covered() = WebHarness(backgroundScope).startOn().apply { switchSpeedrunOn(mode = GameMode.HIDDEN) }
}

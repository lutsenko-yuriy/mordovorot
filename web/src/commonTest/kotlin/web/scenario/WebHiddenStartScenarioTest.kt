package web.scenario

import application.viewmodel.GiveUpButton
import application.viewmodel.RestartButton
import web.presentation.Arrow
import web.presentation.Focus
import web.presentation.GameMode
import web.presentation.ToolbarButton
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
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

        page.game.speedrun.onReveal()

        assertFalse(page.state.covered)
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
        // TODO: 1. Start a hidden run.
        // TODO: 2. Press `d`.
        // TODO: 3. The board shows.
        // TODO: 4. The selected tile hasn't moved.
        // TODO: 5. Press `d` again.
        // TODO: 6. The selected tile moves.
    }

    @Test
    fun anArrowKeyRevealsWithoutShifting() = webTest {
        // TODO: 1. Start a hidden run.
        // TODO: 2. Press an arrow key.
        // TODO: 3. The board shows its starting tiles with `Moves: 0`.
    }

    @Test
    fun browserKeysLeaveTheBoardCovered() = webTest {
        // TODO: 1. Start a hidden run.
        // TODO: 2. Press Tab.
        // TODO: 3. Press a Ctrl shortcut.
        // TODO: 4. Press F5.
        // TODO: 5. Press Escape.
        // TODO: 6. The board is still covered.
    }

    @Test
    fun newAndLabelsWorkUnderTheCover() = webTest {
        // TODO: 1. Start a hidden run.
        // TODO: 2. Press `4`.
        // TODO: 3. The Labels dialog opens.
        // TODO: 4. Close it.
        // TODO: 5. Press Enter on the focused `New`.
        // TODO: 6. The size picker opens over a still covered board.
    }

    @Test
    fun aRevealedRunHasNoRestart() = webTest {
        // TODO: 1. Start a hidden run and reveal it.
        // TODO: 2. Make one shift.
        // TODO: 3. Press `R`.
        // TODO: 4. The board and clock carry on.
        // TODO: 5. The key hints don't mention `R`.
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
        // TODO: 1. Reveal a hidden run one shift from solved.
        // TODO: 2. Wait 3 seconds.
        // TODO: 3. Make the last shift.
        // TODO: 4. The stats show `00:03`.
        // TODO: 5. Press `Close`.
        // TODO: 6. Focus is on `New`.
    }
}

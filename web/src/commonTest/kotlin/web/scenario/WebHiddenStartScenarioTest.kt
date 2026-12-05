package web.scenario

import kotlin.test.Test

/** GH-381: a hidden start run, covered until the first tap, click or key. */
class WebHiddenStartScenarioTest {

    @Test
    fun theCoveredBoardWaitsWithOnlyNewAndLabels() = webTest {
        // TODO: 1. Start a hidden run.
        // TODO: 2. Wait 10 seconds.
        // TODO: 3. The clock reads `00:00`.
        // TODO: 4. The board is covered, with nothing readable from it.
        // TODO: 5. Only `New` and `Labels` are offered.
    }

    @Test
    fun aTapOnTheCoverRevealsAndStartsTheClock() = webTest {
        // TODO: 1. Start a hidden run.
        // TODO: 2. Tap the cover.
        // TODO: 3. The board shows with `Moves: 0`.
        // TODO: 4. Wait 3 seconds.
        // TODO: 5. The clock reads `00:03`.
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
        // TODO: 1. Start a hidden run and reveal it.
        // TODO: 2. Press `New`.
        // TODO: 3. Pick a size.
        // TODO: 4. The board is covered.
        // TODO: 5. The clock reads `00:00`.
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

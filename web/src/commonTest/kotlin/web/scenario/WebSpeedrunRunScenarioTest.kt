package web.scenario

import kotlin.test.Test

/** GH-380: Speedrun mode, a run, its clock and its stats. */
class WebSpeedrunRunScenarioTest {

    @Test
    fun theClockWaitsForTheFirstShift() = webTest {
        // TODO: 1. wait 10 s
        // TODO: 2. the timer shows 00:00
        // TODO: 3. shift
        // TODO: 4. wait 5 s
        // TODO: 5. the timer shows 00:05 with 1 move
    }

    @Test
    fun aSelectionKeyStartsTheClockAndCountsAsACursorStep() = webTest {
        // TODO: 1. press a select key
        // TODO: 2. wait
        // TODO: 3. the clock has run
        // TODO: 4. solve
        // TODO: 5. 1 cursor step
    }

    @Test
    fun aTilePressStartsTheClockWithoutACursorStep() = webTest {
        // TODO: 1. click a tile
        // TODO: 2. wait
        // TODO: 3. the clock has run
        // TODO: 4. solve
        // TODO: 5. 0 cursor steps
    }

    @Test
    fun theClockNeverPauses() = webTest {
        // TODO: 1. start a run
        // TODO: 2. open Labels
        // TODO: 3. wait
        // TODO: 4. close it
        // TODO: 5. hide the tab
        // TODO: 6. wait
        // TODO: 7. both waits are counted
    }

    @Test
    fun restartGivesTheSameStartWithoutAsking() = webTest {
        // TODO: 1. shift
        // TODO: 2. press R
        // TODO: 3. no question
        // TODO: 4. the starting board with 0 moves and 00:00
        // TODO: 5. wait
        // TODO: 6. still 00:00
    }

    @Test
    fun newAsksOnlyForTheSize() = webTest {
        // TODO: 1. start a run
        // TODO: 2. New
        // TODO: 3. the size picker, no question
        // TODO: 4. Cancel
        // TODO: 5. the clock is still running
        // TODO: 6. New
        // TODO: 7. pick a size
        // TODO: 8. a fresh run
    }

    @Test
    fun solvingStopsTheClockAndShowsTheStats() = webTest {
        // TODO: 1. solve
        // TODO: 2. the stats show Time, Moves, Shifts and Cursor steps
        // TODO: 3. wait
        // TODO: 4. the time is unchanged
        // TODO: 5. a further shift does nothing
    }

    @Test
    fun aTouchScreenShowsNoCursorSteps() = webTest {
        // TODO: 1. a touch screen
        // TODO: 2. solve
        // TODO: 3. the stats have no Cursor steps row
    }

    @Test
    fun closingTheStatsLeavesTheBoardForRestart() = webTest {
        // TODO: 1. solve
        // TODO: 2. Close
        // TODO: 3. the solved board stays
        // TODO: 4. Restart
        // TODO: 5. the starting board with 00:00
    }

    @Test
    fun newFromTheStatsOpensTheSizePicker() = webTest {
        // TODO: 1. solve
        // TODO: 2. New
        // TODO: 3. the size picker opens
        // TODO: 4. pick a size
        // TODO: 5. a fresh run
    }

    @Test
    fun anUnfinishedRunIsDroppedSilently() = webTest {
        // TODO: 1. start a run
        // TODO: 2. leave the page
        // TODO: 3. no prompt
        // TODO: 4. nothing is saved
        // TODO: 5. reload
        // TODO: 6. the size picker opens
    }
}

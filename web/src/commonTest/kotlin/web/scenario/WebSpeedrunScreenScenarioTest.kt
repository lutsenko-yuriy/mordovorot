package web.scenario

import kotlin.test.Test

/** GH-380: Speedrun mode, what the page offers while the mode is on. */
class WebSpeedrunScreenScenarioTest {

    @Test
    fun onlyNewRestartAndLabelsRemain() = webTest {
        // TODO: 1. switch on
        // TODO: 2. only New, Restart and Labels are offered
        // TODO: 3. no Mordie line
        // TODO: 4. no Mordie search starts
    }

    @Test
    fun theHiddenKeysDoNothing() = webTest {
        // TODO: 1. switch on
        // TODO: 2. press 2, 3 and 5 to 9
        // TODO: 3. no dialog opens, the board is unchanged
    }

    @Test
    fun theKeyHintsListOnlyWhatWorks() = webTest {
        // TODO: 1. a computer
        // TODO: 2. switch on
        // TODO: 3. the hints show New, Labels, Restart and the board keys
        // TODO: 4. no others
    }
}

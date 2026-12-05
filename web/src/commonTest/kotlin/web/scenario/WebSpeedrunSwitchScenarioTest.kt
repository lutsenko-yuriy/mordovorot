package web.scenario

import kotlin.test.Test

/** GH-380: Speedrun mode, switching the mode on and off. */
class WebSpeedrunSwitchScenarioTest {

    @Test
    fun theToggleAppearsOnlyAfterTheTutorial() = webTest {
        // TODO: 1. a first visit
        // TODO: 2. no toggle
        // TODO: 3. skip the tutorial
        // TODO: 4. the toggle is shown, off
    }

    @Test
    fun switchingOnExplainsTheModeEveryTime() = webTest {
        // TODO: 1. flip the toggle on
        // TODO: 2. the explanation opens
        // TODO: 3. Cancel
        // TODO: 4. the same board, the mode off
        // TODO: 5. flip it on again
        // TODO: 6. the explanation opens again
    }

    @Test
    fun startSavesTheGameAndOpensTheSizePicker() = webTest {
        // TODO: 1. make 3 moves
        // TODO: 2. flip the toggle on
        // TODO: 3. Start speedrun
        // TODO: 4. the autosave is written
        // TODO: 5. the size picker opens
        // TODO: 6. pick a size
        // TODO: 7. the mode is on with 0 moves and 00:00
    }

    @Test
    fun cancellingTheSizePickerLeavesTheModeOff() = webTest {
        // TODO: 1. make moves
        // TODO: 2. flip the toggle on
        // TODO: 3. Start speedrun
        // TODO: 4. cancel the size picker
        // TODO: 5. the mode is off, the same board and moves
    }

    @Test
    fun switchingOffBringsTheNormalGameBack() = webTest {
        // TODO: 1. make 3 moves
        // TODO: 2. switch on and pick a size
        // TODO: 3. switch off
        // TODO: 4. the same board with 3 moves
        // TODO: 5. the status says Back to your game
        // TODO: 6. Mordie is back
    }

    @Test
    fun switchingOffWithNothingToReturnToStartsAFreshGame() = webTest {
        // TODO: 1. an untouched board
        // TODO: 2. switch on at 5x5
        // TODO: 3. switch off
        // TODO: 4. a fresh normal 5x5
        // TODO: 5. no size picker
    }

    @Test
    fun aFailedAutosaveAsksToSaveFirst() = webTest {
        // TODO: 1. storage refuses the autosave
        // TODO: 2. Start speedrun
        // TODO: 3. Save your game first? opens
        // TODO: 4. Cancel
        // TODO: 5. the mode is off, the game unchanged
    }

    @Test
    fun dontSaveGoesOnToTheSizePicker() = webTest {
        // TODO: 1. storage refuses the autosave
        // TODO: 2. Start speedrun
        // TODO: 3. Don't save
        // TODO: 4. the size picker opens
        // TODO: 5. pick a size
        // TODO: 6. switch off
        // TODO: 7. a fresh game
    }

    @Test
    fun savingFirstBringsThatSaveBack() = webTest {
        // TODO: 1. the autosave is refused
        // TODO: 2. Start speedrun
        // TODO: 3. Save
        // TODO: 4. enter a name
        // TODO: 5. pick a size
        // TODO: 6. switch off
        // TODO: 7. the named game returns
    }

    @Test
    fun aCancelledSaveDialogLeavesTheModeOff() = webTest {
        // TODO: 1. the autosave is refused
        // TODO: 2. Start speedrun
        // TODO: 3. Save
        // TODO: 4. cancel the Save dialog
        // TODO: 5. the mode is off, the game unchanged
    }

    @Test
    fun aRememberedModeOpensTheSizePicker() = webTest {
        // TODO: 1. switch on
        // TODO: 2. reload
        // TODO: 3. no explanation
        // TODO: 4. no restore prompt
        // TODO: 5. the size picker opens
    }

    @Test
    fun theNormalGameSurvivesAReload() = webTest {
        // TODO: 1. make moves
        // TODO: 2. switch on
        // TODO: 3. reload
        // TODO: 4. switch off
        // TODO: 5. the game returns with its moves
    }
}

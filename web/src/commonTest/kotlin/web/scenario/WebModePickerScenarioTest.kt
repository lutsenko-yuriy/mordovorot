package web.scenario

import kotlin.test.Test

/** GH-381: the mode picker, switching between Normal, Speedrun and Hidden. */
class WebModePickerScenarioTest {

    @Test
    fun pickingHiddenExplainsItAndCoversTheBoard() = webTest {
        // TODO: 1. Start a normal game with three moves.
        // TODO: 2. Pick `Hidden`.
        // TODO: 3. The Hidden explanation opens.
        // TODO: 4. Press `Start speedrun`.
        // TODO: 5. Pick size 5.
        // TODO: 6. The picker shows `Hidden` over a covered board.
    }

    @Test
    fun cancellingTheExplanationLeavesTheNormalGame() = webTest {
        // TODO: 1. Start a normal game with three moves.
        // TODO: 2. Pick `Hidden`.
        // TODO: 3. Press `Cancel`.
        // TODO: 4. The picker shows `Normal`.
        // TODO: 5. The board and move count are unchanged.
    }

    @Test
    fun cancellingTheSizePickerKeepsTheRunningSpeedrun() = webTest {
        // TODO: 1. Start a standard speedrun with one shift made.
        // TODO: 2. Pick `Hidden`.
        // TODO: 3. Press `Start speedrun`.
        // TODO: 4. Wait 5 seconds.
        // TODO: 5. Cancel the size picker.
        // TODO: 6. The standard run continues, with its clock at 5 seconds.
    }

    @Test
    fun switchingBetweenVariantsDropsTheRunWithoutAsking() = webTest {
        // TODO: 1. Start a hidden run and reveal it.
        // TODO: 2. Pick `Speedrun`.
        // TODO: 3. The standard explanation opens.
        // TODO: 4. Press `Start speedrun`.
        // TODO: 5. The size picker opens with no save question.
        // TODO: 6. After a size, the board is visible and the clock hasn't started.
    }

    @Test
    fun normalBringsTheKeptGameBackAfterBothVariants() = webTest {
        // TODO: 1. Start a normal game with three moves.
        // TODO: 2. Switch to `Speedrun`.
        // TODO: 3. Switch to `Hidden`.
        // TODO: 4. Pick `Normal`.
        // TODO: 5. The first game is back with its three moves.
    }

    @Test
    fun aShareLinkLeavesHiddenForNormal() = webTest {
        // TODO: 1. Start a hidden run.
        // TODO: 2. Open a share link.
        // TODO: 3. The picker shows `Normal`.
        // TODO: 4. The link's board is visible.
    }

    @Test
    fun aRememberedHiddenStartComesBackCovered() = webTest {
        // TODO: 1. Switch to `Hidden`.
        // TODO: 2. Reload the page.
        // TODO: 3. The size picker opens with `Hidden` marked.
        // TODO: 4. Pick a size.
        // TODO: 5. The board is covered.
    }

    @Test
    fun focusAfterPickingNormalDependsOnHowItWasPicked() = webTest {
        // TODO: 1. Start a hidden run.
        // TODO: 2. Pick `Normal` with the pointer.
        // TODO: 3. Focus is on the board.
        // TODO: 4. Switch to `Hidden` again.
        // TODO: 5. Pick `Normal` with a key.
        // TODO: 6. Focus stays on the picker.
    }
}

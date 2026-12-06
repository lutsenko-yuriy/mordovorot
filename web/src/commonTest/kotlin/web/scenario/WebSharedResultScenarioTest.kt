package web.scenario

import kotlin.test.Test

/** GH-382: a result link met in an open tab (docs/ANALYTICS_EVENTS.md, section GH-382). */
class WebSharedResultScenarioTest {

    @Test
    fun aResultLinkOpensTheExplanation() = webTest {
        // A result link opens the variant's explanation naming the result.
        // TODO: 1. In Normal with moves made, a result link arrives.
        // TODO: 2. The variant's explanation opens, with the line `A friend did this 5x5 board in 01:23 with 48 moves.`
        // TODO: 3. `shared_board_opened` is sent with `result_shared` of that variant.
        // TODO: 4. `screen_speedrun_dialog` is sent with `from_shared_result: true`.
    }

    @Test
    fun startBeginsTheBoardWithoutAPicker() = webTest {
        // Start speedrun begins the link's board in the link's variant.
        // TODO: 1. Press Start speedrun in that explanation.
        // TODO: 2. The size picker doesn't open.
        // TODO: 3. The mode is the link's variant, and the board is the link's board with 0 moves.
        // TODO: 4. `speedrun_mode_changed` is sent with `from_shared_result: true`.
        // TODO: 5. Mordie is absent.
    }

    @Test
    fun aHiddenResultStartsCovered() = webTest {
        // A hidden result starts with the board under the cover.
        // TODO: 1. Start from a hidden result link.
        // TODO: 2. The board is under the cover.
    }

    @Test
    fun theNormalGameComesBack() = webTest {
        // The normal game is kept and comes back on switching to Normal.
        // TODO: 1. Start a shared race from Normal with moves made.
        // TODO: 2. The game was autosaved.
        // TODO: 3. Switch to Normal.
        // TODO: 4. The earlier game is back.
    }

    @Test
    fun aFailedAutosaveAsksFirst() = webTest {
        // A failed autosave asks `Save your game first?` before the race starts.
        // TODO: 1. Make the autosave fail.
        // TODO: 2. Start a shared race from Normal with moves made.
        // TODO: 3. `Save your game first?` opens before the race starts.
    }

    @Test
    fun cancelLeavesEverything() = webTest {
        // Cancel in the explanation changes nothing.
        // TODO: 1. Cancel in the explanation.
        // TODO: 2. The game, the mode and the focus are as before.
        // TODO: 3. Only `dialog_cancelled` is sent, with `from_shared_result: true`.
    }

    @Test
    fun midRunSameVariantRestartsOnTheLink() = webTest {
        // A running run of the link's variant is dropped and the link's board starts.
        // TODO: 1. A standard run is going, and a standard result link arrives.
        // TODO: 2. Press Start speedrun.
        // TODO: 3. `speedrun_abandoned` is sent with trigger `shared_link`.
        // TODO: 4. `speedrun_mode_changed` is not sent.
        // TODO: 5. The board is the link's.
    }

    @Test
    fun midRunOtherVariantSwitches() = webTest {
        // A running run of the other variant is dropped and the mode switches.
        // TODO: 1. A standard run is going, and a hidden result link arrives.
        // TODO: 2. Press Start speedrun.
        // TODO: 3. `speedrun_abandoned` is sent with trigger `shared_link`.
        // TODO: 4. The mode switches to Hidden.
    }

    @Test
    fun restartGivesTheLinksBoard() = webTest {
        // Restart in a shared standard race gives the link's starting board.
        // TODO: 1. Start a shared standard race and make a move.
        // TODO: 2. Press R.
        // TODO: 3. The board is the link's starting board.
    }

    @Test
    fun anUnreadableResultOpensAPlainGame() = webTest {
        // An unreadable `r=` opens the board as a plain normal game.
        // TODO: 1. A link with `r=s83` arrives.
        // TODO: 2. The usual `Open the shared board?` flow runs and the mode goes to Normal.
        // TODO: 3. `shared_board_opened` is sent with `result_shared: unreadable`.
    }

    @Test
    fun theKillSwitchOffOpensAPlainGame() = webTest {
        // With the speedrun kill switch off, a result link opens as a plain game.
        // TODO: 1. Switch the speedrun mode off by the kill switch.
        // TODO: 2. A result link arrives and opens as a plain game.
        // TODO: 3. `result_shared` is `unreadable`.
    }
}

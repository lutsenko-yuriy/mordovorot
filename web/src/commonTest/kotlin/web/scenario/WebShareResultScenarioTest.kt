package web.scenario

import kotlin.test.Test

/** GH-382: the sender shares a speedrun's result from `Solved!` (docs/ANALYTICS_EVENTS.md, section GH-382). */
class WebShareResultScenarioTest {

    @Test
    fun solvedDialogOffersShare() = webTest {
        // `Solved!` of a speedrun shows New, Share and Close.
        // TODO: 1. Solve a standard speedrun.
        // TODO: 2. `Solved!` opens.
        // TODO: 3. Its buttons are New, Share, Close, in Tab order.
    }

    @Test
    fun shareOpensTheResultDialog() = webTest {
        // Share opens the result version of the Share dialog.
        // TODO: 1. Solve a speedrun and press Share.
        // TODO: 2. The dialog is titled `Share this result`.
        // TODO: 3. It names the board's size, the variant and the time.
        // TODO: 4. It has no toggles.
        // TODO: 5. `screen_share_dialog` is sent with `opened_from` `speedrun_stats` and the variant.
    }

    @Test
    fun theStandardLinkCarriesTheStartAndTheResult() = webTest {
        // A standard run's link has the starting board and `&r=s<seconds>.<moves>`.
        // TODO: 1. Solve a standard run in 83 s with 48 moves.
        // TODO: 2. Open Share.
        // TODO: 3. The link's board is the run's starting board, not the solved one.
        // TODO: 4. The link ends `&r=s83.48`.
    }

    @Test
    fun theHiddenLinkCarriesTheStartAndTheResult() = webTest {
        // A hidden run's link has the starting board and `&r=h<seconds>.<moves>`.
        // TODO: 1. Solve a hidden run in 83 s with 48 moves.
        // TODO: 2. Open Share.
        // TODO: 3. The link's board is the run's starting board, not the solved one.
        // TODO: 4. The link ends `&r=h83.48`.
    }

    @Test
    fun copyLinkSendsIncludesResult() = webTest {
        // Copy link copies the result link and reports it.
        // TODO: 1. Open Share from `Solved!`.
        // TODO: 2. Press Copy link.
        // TODO: 3. The clipboard holds the link, and the status line says `Link copied.`.
        // TODO: 4. `board_share_link_copied` is sent with `includes_result: true`.
    }

    @Test
    fun closingReturnsToSolvedOnShare() = webTest {
        // Close and Escape return to `Solved!` with focus on Share.
        // TODO: 1. Open Share from `Solved!`.
        // TODO: 2. Close it with Close, and again with Escape.
        // TODO: 3. `Solved!` is open again, with focus on Share.
        // TODO: 4. `dialog_cancelled` is sent with `dialog` `share`.
        // TODO: 5. No second `screen_speedrun_stats_dialog` is sent.
    }

    @Test
    fun newStillWorksAfterSharing() = webTest {
        // New in `Solved!` still opens the size picker after sharing.
        // TODO: 1. Open and close Share.
        // TODO: 2. Press New.
        // TODO: 3. The size picker opens.
    }
}

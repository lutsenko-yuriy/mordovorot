package web.scenario

import application.viewmodel.SharedResult
import application.viewmodel.SpeedrunVariant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestScope
import texts.texts
import web.application.ShareLink
import web.presentation.Focus
import web.presentation.GameMode
import web.presentation.StatsChoice
import web.presentation.WebDialog
import web.presentation.title

/** GH-382: the sender shares a speedrun's result from `Solved!` (docs/ANALYTICS_EVENTS.md, section GH-382). */
class WebShareResultScenarioTest {

    /** The board a run started from, kept by [solved]. */
    private val starts = mutableMapOf<WebHarness, IntArray>()

    private val WebHarness.start: IntArray get() = starts.getValue(this)

    /** A 4x4 run in [mode], solved [seconds] s after its first key, at `Solved!`. */
    private fun TestScope.solved(mode: GameMode = GameMode.SPEEDRUN, seconds: Int = 83) = WebHarness(backgroundScope).startOn().also {
        it.switchSpeedrunOn(4, mode)
        starts[it] = it.board.boardArray.copyOf()
        if (mode == GameMode.HIDDEN) it.game.speedrun.onReveal()
        it.board.restoreState(ONE_SHIFT_FROM_SOLVED, 0)
        it.press("d", from = Focus.Board)
        wait(seconds)
        it.press("ArrowLeft", from = Focus.Board)
    }

    private fun WebHarness.share() = assertIs<WebDialog.Share>(state.dialog)

    private fun WebHarness.stats() = assertIs<WebDialog.SpeedrunStats>(state.dialog)

    private fun WebHarness.expectedLink(variant: SpeedrunVariant): String {
        val stats = stats()
        return ShareLink.of(address.base(), 4, start, result = SharedResult(variant, 83, stats.moves))
    }

    @Test
    fun solvedDialogOffersShare() = webTest {
        val page = solved()

        page.stats()
        assertEquals(Focus.DialogOk, page.state.focus)
    }

    @Test
    fun shareOpensTheResultDialog() = webTest {
        val page = solved()

        page.game.speedrun.onStatsAnswered(StatsChoice.SHARE)

        val dialog = page.share()
        assertEquals(texts().dialogs.shareResultTitle, dialog.title)
        assertEquals(texts().dialogs.shareResultNote(4, "01:23"), dialog.note)
        assertFalse(dialog.hasToggles)
        assertEquals(Focus.CopyLink, page.state.focus)
        assertEquals(
            listOf(mapOf<String, Any>("board_size" to 4, "start_known" to true, "include_labels" to false, "include_progress" to false, "opened_from" to "speedrun_stats", "speedrun_variant" to "standard")),
            page.ownProps("screen_share_dialog"),
        )
    }

    @Test
    fun theStandardLinkCarriesTheStartAndTheResult() = webTest {
        val page = solved()
        val expected = page.expectedLink(SpeedrunVariant.STANDARD)

        page.game.speedrun.onStatsAnswered(StatsChoice.SHARE)

        assertEquals(expected, page.share().link)
        assertTrue(expected.contains("&r=s83."))
    }

    @Test
    fun theHiddenLinkCarriesTheStartAndTheResult() = webTest {
        val page = solved(GameMode.HIDDEN)
        val expected = page.expectedLink(SpeedrunVariant.HIDDEN)

        page.game.speedrun.onStatsAnswered(StatsChoice.SHARE)

        assertEquals(expected, page.share().link)
        assertTrue(expected.contains("&r=h83."))
        assertEquals("hidden", page.ownProps("screen_share_dialog").single()["speedrun_variant"])
        assertEquals(texts().dialogs.shareResultNoteHidden(4, "01:23"), page.share().note)
    }

    @Test
    fun copyLinkSendsIncludesResult() = webTest {
        val page = solved()
        val expected = page.expectedLink(SpeedrunVariant.STANDARD)
        page.game.speedrun.onStatsAnswered(StatsChoice.SHARE)

        page.game.share.onCopyLink(fromKeyboard = false)

        assertEquals(listOf(expected), page.clipboard.copied)
        assertEquals(texts().status.linkCopied, page.state.status)
        assertEquals(
            listOf(mapOf<String, Any>("board_size" to 4, "start_known" to true, "includes_labels" to false, "includes_progress" to false, "includes_result" to true, "via" to "button")),
            page.ownProps("board_share_link_copied"),
        )
    }

    @Test
    fun aResultTheLinkCannotCarryIsNotClaimed() = webTest {
        val page = solved(seconds = 10_000_000)

        page.game.speedrun.onStatsAnswered(StatsChoice.SHARE)
        page.game.share.onCopyLink(fromKeyboard = false)

        assertFalse(page.share().link.contains("&r="))
        assertEquals(texts().dialogs.shareNoteSame(4), page.share().note)
        assertEquals(false, page.ownProps("board_share_link_copied").single()["includes_result"])
    }

    @Test
    fun aBoardLinkSaysNoResult() = webTest {
        val page = WebHarness(backgroundScope).startOn()
        page.threeMoves()
        page.game.share.open()
        page.game.share.onCopyLink(fromKeyboard = false)

        assertEquals(false, page.ownProps("board_share_link_copied").single()["includes_result"])
        assertNull(page.ownProps("screen_share_dialog").single()["opened_from"])
    }

    @Test
    fun closingReturnsToSolvedOnShare() = webTest {
        val page = solved()
        page.game.speedrun.onStatsAnswered(StatsChoice.SHARE)
        page.game.share.onClosed()

        page.stats()
        assertEquals(Focus.StatsShare, page.state.focus)
        assertEquals("button", page.props("dialog_cancelled").last()["via"])
        assertEquals("share", page.props("dialog_cancelled").last()["dialog"])

        page.game.speedrun.onStatsAnswered(StatsChoice.SHARE)
        page.game.onEscape()

        page.stats()
        assertEquals(Focus.StatsShare, page.state.focus)
        assertEquals("escape", page.props("dialog_cancelled").last()["via"])
        assertEquals(1, page.ownProps("screen_speedrun_stats_dialog").size)
        assertEquals(2, page.ownProps("screen_share_dialog").size)
    }

    @Test
    fun newStillWorksAfterSharing() = webTest {
        val page = solved()
        page.game.speedrun.onStatsAnswered(StatsChoice.SHARE)
        page.game.share.onClosed()

        page.game.speedrun.onStatsAnswered(StatsChoice.NEW)

        assertIs<WebDialog.Size>(page.state.dialog)
    }

    @Test
    fun closeAfterSharingLeavesTheBoard() = webTest {
        val page = solved()
        page.game.speedrun.onStatsAnswered(StatsChoice.SHARE)
        page.game.share.onClosed()

        page.game.speedrun.onStatsAnswered(StatsChoice.CLOSE)

        assertNull(page.state.dialog)
        assertEquals(Focus.RestartButton, page.state.focus)
        assertEquals("speedrun_stats", page.props("dialog_cancelled").last()["dialog"])
    }
}

package web.scenario

import application.viewmodel.SharedResult
import application.viewmodel.SpeedrunVariant
import texts.texts
import web.application.ShareLink
import web.presentation.Focus
import web.presentation.GameMode
import web.presentation.ReplaySaveChoice
import web.presentation.WebDialog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestScope

/** A solvable 4x4 other than the harness's: column 0 shifted one tile down. */
private val FRIEND_4X4 = intArrayOf(12, 1, 2, 3, 0, 5, 6, 7, 4, 9, 10, 11, 8, 13, 14, 15)

private val STANDARD = SharedResult(SpeedrunVariant.STANDARD, 83, 48)
private val HIDDEN = SharedResult(SpeedrunVariant.HIDDEN, 83, 48)

private fun resultLink(result: SharedResult = STANDARD, side: Int = 4, tiles: IntArray = FRIEND_4X4) = ShareLink.of("", side, tiles, result = result)

/** GH-382: a result link met in an open tab (docs/ANALYTICS_EVENTS.md, section GH-382). */
class WebSharedResultScenarioTest {

    /** A normal game with three moves made. */
    private fun TestScope.mid() = WebHarness(backgroundScope).startOn().also { it.threeMoves() }

    @Test
    fun aResultLinkOpensTheExplanation() = webTest {
        val page = mid()

        page.changeFragment(resultLink())

        val dialog = assertIs<WebDialog.Speedrun>(page.state.dialog)
        assertEquals(SpeedrunVariant.STANDARD, dialog.variant)
        assertEquals("A friend solved this 4x4 board in 01:23 with 48 moves.", dialog.friendLine)
        assertEquals(Focus.DialogOk, page.state.focus)
        assertEquals(listOf(mapOf<String, Any>("board_size" to 4, "move_count" to 3, "speedrun_variant" to "standard", "from_shared_result" to true)), page.ownProps("screen_speedrun_dialog"))
        assertEquals(emptyList(), page.ownProps("shared_board_opened"))
    }

    @Test
    fun startLeavesFocusOnTheBoardAndNamesTheLinksSize() = webTest {
        val page = mid()
        val five = rotatedRow(5)
        page.game.onSave()
        page.changeFragment(resultLink(side = 5, tiles = five))
        page.game.onEscape()

        page.game.speedrun.onStartAnswered(true)

        assertEquals(Focus.Board, page.state.focus)
        assertEquals(5, page.ownProps("screen_speedrun_dialog").single()["board_size"])
    }

    @Test
    fun theFriendLineIsOnlyOnAResultLink() = webTest {
        val page = mid()

        page.pickMode(GameMode.SPEEDRUN)

        assertNull(assertIs<WebDialog.Speedrun>(page.state.dialog).friendLine)
        assertEquals(false, page.ownProps("screen_speedrun_dialog").single()["from_shared_result"])
    }

    @Test
    fun startBeginsTheBoardWithoutAPicker() = webTest {
        val page = mid()
        page.changeFragment(resultLink())

        page.game.speedrun.onStartAnswered(true)

        assertNull(page.state.dialog)
        assertEquals(SpeedrunVariant.STANDARD, page.state.speedrun?.variant)
        assertEquals(shown(FRIEND_4X4), page.state.tiles)
        assertEquals(0, page.state.moves)
        assertNull(page.state.mordie)
        assertEquals(texts().status.startedShared(4), page.state.status)
        assertEquals("", page.address.fragment)
        assertEquals(listOf(mapOf<String, Any>("enabled" to true, "trigger" to "shared_link", "from_shared_result" to true, "speedrun_variant" to "standard")), page.ownProps("speedrun_mode_changed"))
        assertEquals(
            listOf(mapOf<String, Any>("result" to "started", "board_size" to 4, "labels" to "none", "progress" to "none", "result_shared" to "standard")),
            page.ownProps("shared_board_opened"),
        )
        assertEquals(emptyList(), page.ownProps("screen_size_dialog"))
    }

    @Test
    fun aHiddenResultStartsCovered() = webTest {
        val page = mid()
        page.changeFragment(resultLink(HIDDEN))

        assertEquals(SpeedrunVariant.HIDDEN, assertIs<WebDialog.Speedrun>(page.state.dialog).variant)
        page.game.speedrun.onStartAnswered(true)

        assertEquals(SpeedrunVariant.HIDDEN, page.state.speedrun?.variant)
        assertTrue(page.state.covered)
        assertEquals("hidden", page.ownProps("shared_board_opened").single()["result_shared"])
    }

    @Test
    fun theNormalGameComesBack() = webTest {
        val page = mid()
        val before = page.state.tiles
        page.changeFragment(resultLink())

        page.game.speedrun.onStartAnswered(true)
        page.pickMode(GameMode.NORMAL)

        assertNull(page.state.speedrun)
        assertEquals(before, page.state.tiles)
        assertEquals(3, page.state.moves)
    }

    @Test
    fun aFailedAutosaveAsksFirst() = webTest {
        val page = mid()
        page.store.setException = IllegalStateException("quota")
        page.changeFragment(resultLink())

        page.game.speedrun.onStartAnswered(true)

        assertEquals(WebDialog.SpeedrunSave, page.state.dialog)
        assertNull(page.state.speedrun)
        page.game.speedrun.onSaveAnswered(ReplaySaveChoice.DONT_SAVE)
        assertEquals(shown(FRIEND_4X4), page.state.tiles)
        assertNotNull(page.state.speedrun)
    }

    @Test
    fun cancelLeavesEverything() = webTest {
        val page = mid()
        val tiles = page.state.tiles
        page.changeFragment(resultLink())

        page.game.speedrun.onStartAnswered(false)

        assertNull(page.state.dialog)
        assertNull(page.state.speedrun)
        assertEquals(tiles, page.state.tiles)
        assertEquals(3, page.state.moves)
        assertEquals(
            listOf(mapOf<String, Any>("dialog" to "speedrun", "via" to "button", "speedrun_variant" to "standard", "from_shared_result" to true)),
            page.ownProps("dialog_cancelled"),
        )
        assertEquals(emptyList(), page.ownProps("speedrun_mode_changed"))
        assertEquals(emptyList(), page.ownProps("shared_board_opened"))
    }

    @Test
    fun midRunSameVariantRestartsOnTheLink() = webTest {
        val page = WebHarness(backgroundScope).startOn()
        page.switchSpeedrunOn(4)
        page.game.onArrow(web.presentation.Arrow.RIGHT, 1)
        wait(4)
        page.changeFragment(resultLink())

        page.game.speedrun.onStartAnswered(true)

        assertEquals(
            listOf(mapOf<String, Any>("trigger" to "shared_link", "board_size" to 4, "duration_seconds" to 4L, "move_count" to 1, "shift_count" to 1, "speedrun_variant" to "standard")),
            page.ownProps("speedrun_abandoned"),
        )
        // Only the switch on from the mode picker: the link changes no mode.
        assertEquals(listOf("mode_picker"), page.ownProps("speedrun_mode_changed").map { it["trigger"] })
        assertEquals(shown(FRIEND_4X4), page.state.tiles)
        assertEquals(0, page.state.moves)
    }

    @Test
    fun midRunOtherVariantSwitches() = webTest {
        val page = WebHarness(backgroundScope).startOn()
        page.switchSpeedrunOn(4)
        page.game.onArrow(web.presentation.Arrow.RIGHT, 1)
        page.changeFragment(resultLink(HIDDEN))

        page.game.speedrun.onStartAnswered(true)

        assertEquals("shared_link", page.ownProps("speedrun_abandoned").single()["trigger"])
        assertEquals(SpeedrunVariant.HIDDEN, page.state.speedrun?.variant)
        assertEquals(shown(FRIEND_4X4), page.state.tiles)
    }

    @Test
    fun restartGivesTheLinksBoard() = webTest {
        val page = mid()
        page.changeFragment(resultLink())
        page.game.speedrun.onStartAnswered(true)
        page.game.onArrow(web.presentation.Arrow.RIGHT, 1)

        page.press("r")

        assertEquals(shown(FRIEND_4X4), page.state.tiles)
        assertEquals(0, page.state.moves)
    }

    @Test
    fun anUnreadableResultOpensAPlainGame() = webTest {
        val page = mid()
        page.store.setException = IllegalStateException("quota")

        page.changeFragment(ShareLink.of("", 4, FRIEND_4X4) + "&r=s83")
        assertIs<WebDialog.OpenShared>(page.state.dialog)
        page.game.share.onOpenAnswered(true)

        assertNull(page.state.speedrun)
        assertEquals(shown(FRIEND_4X4), page.state.tiles)
        assertEquals("unreadable", page.ownProps("shared_board_opened").single()["result_shared"])
    }

    @Test
    fun aPlainLinkSaysNoResult() = webTest {
        val page = mid()

        page.changeFragment(ShareLink.of("", 4, FRIEND_4X4))
        page.game.share.onOpenAnswered(true)

        assertEquals("none", page.ownProps("shared_board_opened").single()["result_shared"])
    }

    @Test
    fun theKillSwitchOffOpensAPlainGame() = webTest {
        val page = WebHarness(backgroundScope, speedrunOn = false).startOn().also { it.threeMoves() }
        page.store.setException = IllegalStateException("quota")

        page.changeFragment(resultLink())
        assertIs<WebDialog.OpenShared>(page.state.dialog)
        page.game.share.onOpenAnswered(true)

        assertNull(page.state.speedrun)
        assertEquals(shown(FRIEND_4X4), page.state.tiles)
        assertEquals("unreadable", page.ownProps("shared_board_opened").single()["result_shared"])
    }
}

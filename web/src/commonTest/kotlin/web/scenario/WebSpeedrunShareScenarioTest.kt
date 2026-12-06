package web.scenario

import web.presentation.GameMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import application.viewmodel.SpeedrunState
import web.presentation.Arrow
import web.presentation.WebDialog

/** GH-380: Speedrun mode, share links met while the mode is on. */
class WebSpeedrunShareScenarioTest {

    @Test
    fun aShareLinkAtLaunchSwitchesTheModeOff() = webTest {
        val page = WebHarness(backgroundScope).startOn()
        page.switchSpeedrunOn()

        val visit = WebHarness(backgroundScope, store = page.store).startWithLink(4, ONE_SHIFT_FROM_SOLVED)

        assertNull(visit.state.dialog)
        assertNull(visit.state.speedrun)
        assertEquals(GameMode.NORMAL, visit.state.modePicker)
        assertEquals(shown(ONE_SHIFT_FROM_SOLVED), visit.state.tiles)
        assertNotNull(visit.state.mordie)
        assertEquals(emptyList(), visit.props("screen_size_dialog"))
        assertEquals(listOf(mapOf<String, Any>("enabled" to false, "trigger" to "shared_link", "from_shared_result" to false)), visit.ownProps("speedrun_mode_changed"))
        assertEquals("off", visit.preferences.get("speedrun"))
    }

    @Test
    fun aShareLinkMidRunSwitchesTheModeOff() = webTest {
        val page = WebHarness(backgroundScope).startOn()
        page.threeMoves()
        page.switchSpeedrunOn(3)
        page.game.onArrow(Arrow.RIGHT, 1)

        page.changeLink(4, ONE_SHIFT_FROM_SOLVED)

        assertNull(page.state.dialog)
        assertNull(page.state.speedrun)
        assertEquals(shown(ONE_SHIFT_FROM_SOLVED), page.state.tiles)
        assertNotNull(page.state.mordie)
        assertEquals("shared_link", page.props("speedrun_abandoned").single()["trigger"])
        assertEquals(3, page.saves.load("Autosave_numbers_4x4")?.moveCount)
    }

    @Test
    fun aBrokenLinkKeepsTheMode() = webTest {
        val page = WebHarness(backgroundScope).startOn()
        page.switchSpeedrunOn()

        page.changeFragment("#b=!!!")
        assertIs<WebDialog.LinkRejected>(page.state.dialog)
        page.game.share.onNoticeAnswered()

        assertNotNull<SpeedrunState>(page.state.speedrun)
        assertEquals(GameMode.SPEEDRUN, page.state.modePicker)
        assertEquals(1, page.props("speedrun_mode_changed").size)
    }
}

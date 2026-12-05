package web.scenario

import kotlin.test.Test
import kotlin.test.assertEquals
import web.presentation.ReplaySaveChoice

/** GH-380: Speedrun mode, the events of docs/ANALYTICS_EVENTS.md. */
class WebSpeedrunAnalyticsScenarioTest {

    @Test
    fun aRunSendsItsEvents() = webTest {
        // TODO: 1. flip the toggle on
        // TODO: 2. screen_speedrun_dialog is sent
        // TODO: 3. pick a size
        // TODO: 4. speedrun_mode_changed is sent
        // TODO: 5. shift
        // TODO: 6. speedrun_started is sent
        // TODO: 7. Restart
        // TODO: 8. speedrun_abandoned is sent
        // TODO: 9. solve
        // TODO: 10. board_solved is sent with the speedrun properties
    }

    @Test
    fun aFailedAutosaveSendsItsEvents() = webTest {
        val page = WebHarness(backgroundScope).startOn()
        page.threeMoves()
        page.store.setException = IllegalStateException("quota")

        page.game.speedrun.onToggle()
        assertEquals(listOf(mapOf<String, Any>("board_size" to 4, "move_count" to 3)), page.ownProps("screen_speedrun_dialog"))
        page.game.speedrun.onStartAnswered(false)
        assertEquals("speedrun", page.props("dialog_cancelled").last()["dialog"])

        page.game.speedrun.onToggle()
        page.game.speedrun.onStartAnswered(true)
        assertEquals("speedrun", page.props("autosave_written").single()["trigger"])
        assertEquals(listOf(mapOf<String, Any>("move_count" to 3)), page.ownProps("screen_speedrun_save_dialog"))
        page.game.speedrun.onSaveAnswered(ReplaySaveChoice.CANCEL)
        assertEquals("speedrun_save", page.props("dialog_cancelled").last()["dialog"])

        page.game.speedrun.onToggle()
        page.game.speedrun.onStartAnswered(true)
        page.game.speedrun.onSaveAnswered(ReplaySaveChoice.SAVE)
        assertEquals("speedrun", page.props("screen_save_dialog").single()["opened_from"])
        page.game.onSaveAnswered(null)

        page.game.speedrun.onToggle()
        page.game.speedrun.onStartAnswered(true)
        page.game.speedrun.onSaveAnswered(ReplaySaveChoice.DONT_SAVE)
        assertEquals(listOf("save", "dont_save"), page.props("speedrun_save_decision").map { it["decision"] })
        assertEquals(mapOf<String, Any>("opened_from" to "speedrun_toggle", "speedrun" to true), page.ownProps("screen_size_dialog").last())

        page.game.onSizeChosen(5)
        assertEquals(listOf(mapOf<String, Any>("size" to 5, "trigger" to "speedrun_toggle", "speedrun" to true)), page.ownProps("new_game_size_selected"))
        assertEquals(listOf(mapOf<String, Any>("enabled" to true, "trigger" to "toggle")), page.ownProps("speedrun_mode_changed"))
    }
}

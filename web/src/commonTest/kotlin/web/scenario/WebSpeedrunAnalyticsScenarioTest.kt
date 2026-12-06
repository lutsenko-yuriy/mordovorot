package web.scenario

import web.presentation.StatsChoice
import web.presentation.GameMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import web.presentation.Arrow
import web.presentation.Focus
import web.presentation.ReplaySaveChoice

/** GH-380: Speedrun mode, the events of docs/ANALYTICS_EVENTS.md. */
class WebSpeedrunAnalyticsScenarioTest {

    @Test
    fun aRunSendsItsEvents() = webTest {
        val page = WebHarness(backgroundScope).startOn()

        page.pickMode(GameMode.SPEEDRUN)
        assertEquals(listOf(mapOf<String, Any>("board_size" to 4, "move_count" to 0, "speedrun_variant" to "standard", "from_shared_result" to false)), page.ownProps("screen_speedrun_dialog"))
        page.game.speedrun.onStartAnswered(true)
        page.game.onSizeChosen(4)
        assertEquals(listOf(mapOf<String, Any>("enabled" to true, "trigger" to "mode_picker", "from_shared_result" to false, "speedrun_variant" to "standard")), page.ownProps("speedrun_mode_changed"))
        assertEquals(emptyList(), page.ownProps("speedrun_started"))

        page.game.onArrow(Arrow.RIGHT, 1)
        assertEquals(listOf(mapOf<String, Any>("board_size" to 4, "restart_count" to 0, "speedrun_variant" to "standard")), page.ownProps("speedrun_started"))

        wait(7)
        page.press("r")
        assertEquals(
            listOf(mapOf<String, Any>("trigger" to "restart", "board_size" to 4, "duration_seconds" to 7L, "move_count" to 1, "shift_count" to 1, "speedrun_variant" to "standard")),
            page.ownProps("speedrun_abandoned"),
        )
        assertEquals(emptyList(), page.ownProps("game_restarted"))
        assertEquals(emptyList(), page.ownProps("screen_restart_save_dialog"))

        page.board.restoreState(ONE_SHIFT_FROM_SOLVED, 0)
        page.press("d", from = Focus.Board)
        wait(3)
        page.press("ArrowLeft", from = Focus.Board)
        val solved = page.props("board_solved").single()
        assertEquals(true, solved["speedrun"])
        assertEquals(3L, solved["duration_seconds"])
        assertEquals(1, solved["shift_count"])
        assertEquals(1, solved["cursor_steps"])
        assertEquals("standard", solved["speedrun_variant"])
        assertFalse(solved.keys.any { it.startsWith("mordie") })
        assertEquals(listOf(mapOf<String, Any>("board_size" to 4, "speedrun_variant" to "standard")), page.ownProps("screen_speedrun_stats_dialog"))
        assertEquals(emptyList(), page.ownProps("screen_congratulations"))

        page.game.speedrun.onStatsAnswered(StatsChoice.CLOSE)
        assertEquals("speedrun_stats", page.props("dialog_cancelled").last()["dialog"])
        assertEquals("button", page.props("dialog_cancelled").last()["via"])

        page.press("r")
        page.board.restoreState(ONE_SHIFT_FROM_SOLVED, 0)
        page.solveByArrow()
        page.game.onEscape()
        assertEquals("escape", page.props("dialog_cancelled").last()["via"])
        assertEquals("speedrun_stats", page.props("dialog_cancelled").last()["dialog"])

        page.press("r")
        page.board.restoreState(ONE_SHIFT_FROM_SOLVED, 0)
        page.solveByArrow()
        page.game.speedrun.onStatsAnswered(StatsChoice.NEW)
        assertEquals(mapOf<String, Any>("opened_from" to "speedrun_stats", "speedrun" to true, "speedrun_variant" to "standard"), page.ownProps("screen_size_dialog").last())
        page.game.onSizeChosen(5)
        assertEquals(mapOf<String, Any>("size" to 5, "trigger" to "toolbar", "speedrun" to true, "speedrun_variant" to "standard"), page.ownProps("new_game_size_selected").last())
    }

    @Test
    fun aFailedAutosaveSendsItsEvents() = webTest {
        val page = WebHarness(backgroundScope).startOn()
        page.threeMoves()
        page.store.setException = IllegalStateException("quota")

        page.pickMode(GameMode.SPEEDRUN)
        assertEquals(listOf(mapOf<String, Any>("board_size" to 4, "move_count" to 3, "speedrun_variant" to "standard", "from_shared_result" to false)), page.ownProps("screen_speedrun_dialog"))
        page.game.speedrun.onStartAnswered(false)
        assertEquals("speedrun", page.props("dialog_cancelled").last()["dialog"])
        assertEquals("standard", page.props("dialog_cancelled").last()["speedrun_variant"])

        page.pickMode(GameMode.SPEEDRUN)
        page.game.speedrun.onStartAnswered(true)
        assertEquals("speedrun", page.props("autosave_written").single()["trigger"])
        assertEquals(listOf(mapOf<String, Any>("move_count" to 3)), page.ownProps("screen_speedrun_save_dialog"))
        page.game.speedrun.onSaveAnswered(ReplaySaveChoice.CANCEL)
        assertEquals("speedrun_save", page.props("dialog_cancelled").last()["dialog"])

        page.pickMode(GameMode.SPEEDRUN)
        page.game.speedrun.onStartAnswered(true)
        page.game.speedrun.onSaveAnswered(ReplaySaveChoice.SAVE)
        assertEquals("speedrun", page.props("screen_save_dialog").single()["opened_from"])
        page.game.onSaveAnswered(null)

        page.pickMode(GameMode.SPEEDRUN)
        page.game.speedrun.onStartAnswered(true)
        page.game.speedrun.onSaveAnswered(ReplaySaveChoice.DONT_SAVE)
        assertEquals(listOf("save", "dont_save"), page.props("speedrun_save_decision").map { it["decision"] })
        assertEquals(mapOf<String, Any>("opened_from" to "mode_picker", "speedrun" to true, "speedrun_variant" to "standard"), page.ownProps("screen_size_dialog").last())

        page.game.onSizeChosen(5)
        assertEquals(listOf(mapOf<String, Any>("size" to 5, "trigger" to "mode_picker", "speedrun" to true, "speedrun_variant" to "standard")), page.ownProps("new_game_size_selected"))
        assertEquals(listOf(mapOf<String, Any>("enabled" to true, "trigger" to "mode_picker", "from_shared_result" to false, "speedrun_variant" to "standard")), page.ownProps("speedrun_mode_changed"))
    }

    // GH-381: the hidden start.

    @Test
    fun aHiddenRunSendsItsVariant() = webTest {
        val page = WebHarness(backgroundScope).startOn()

        page.switchSpeedrunOn(4, GameMode.HIDDEN)
        assertEquals(listOf(mapOf<String, Any>("board_size" to 4, "move_count" to 0, "speedrun_variant" to "hidden", "from_shared_result" to false)), page.ownProps("screen_speedrun_dialog"))
        assertEquals(listOf(mapOf<String, Any>("opened_from" to "mode_picker", "speedrun" to true, "speedrun_variant" to "hidden")), page.ownProps("screen_size_dialog"))
        assertEquals(listOf(mapOf<String, Any>("enabled" to true, "trigger" to "mode_picker", "from_shared_result" to false, "speedrun_variant" to "hidden")), page.ownProps("speedrun_mode_changed"))
        assertEquals(listOf(mapOf<String, Any>("size" to 4, "trigger" to "mode_picker", "speedrun" to true, "speedrun_variant" to "hidden")), page.ownProps("new_game_size_selected"))
        assertEquals(emptyList(), page.ownProps("speedrun_started"))

        page.game.speedrun.onReveal()
        assertEquals(listOf(mapOf<String, Any>("board_size" to 4, "restart_count" to 0, "speedrun_variant" to "hidden")), page.ownProps("speedrun_started"))

        page.board.restoreState(ONE_SHIFT_FROM_SOLVED, 0)
        page.solveByArrow()
        assertEquals("hidden", page.props("board_solved").single()["speedrun_variant"])
        assertEquals(listOf(mapOf<String, Any>("board_size" to 4, "speedrun_variant" to "hidden")), page.ownProps("screen_speedrun_stats_dialog"))
    }

    @Test
    fun aVariantSwitchSendsTheDroppedRun() = webTest {
        val page = WebHarness(backgroundScope).startOn()
        page.switchSpeedrunOn(4, GameMode.HIDDEN)
        page.game.speedrun.onReveal()
        wait(2)

        page.switchSpeedrunOn(4, GameMode.SPEEDRUN)

        assertEquals(mapOf<String, Any>("board_size" to 4, "speedrun_variant" to "standard", "from_shared_result" to false), page.ownProps("screen_speedrun_dialog").last())
        assertEquals(
            listOf(mapOf<String, Any>("trigger" to "variant_switch", "board_size" to 4, "duration_seconds" to 2L, "move_count" to 0, "shift_count" to 0, "speedrun_variant" to "hidden")),
            page.ownProps("speedrun_abandoned"),
        )
        assertEquals(mapOf<String, Any>("enabled" to true, "trigger" to "mode_picker", "from_shared_result" to false, "speedrun_variant" to "standard"), page.ownProps("speedrun_mode_changed").last())
    }

    @Test
    fun cancellingAnExplanationNamesTheVariant() = webTest {
        val page = WebHarness(backgroundScope).startOn()

        page.pickMode(GameMode.HIDDEN)
        page.game.speedrun.onStartAnswered(false)

        assertEquals(listOf(mapOf<String, Any>("dialog" to "speedrun", "via" to "button", "speedrun_variant" to "hidden", "from_shared_result" to false)), page.ownProps("dialog_cancelled"))
    }

    @Test
    fun aRememberedHiddenStartIsReportedAtLaunch() = webTest {
        val page = WebHarness(backgroundScope).start()
        assertFalse("speedrun_variant" in page.props("app_launched").single())
        page.game.onSizeChosen(null)
        page.switchSpeedrunOn(4, GameMode.HIDDEN)

        val again = WebHarness(backgroundScope, store = page.store).start()

        val launch = again.props("app_launched").single()
        assertEquals(true, launch["speedrun"])
        assertEquals("hidden", launch["speedrun_variant"])
        assertEquals(listOf(mapOf<String, Any>("opened_from" to "startup", "speedrun" to true, "speedrun_variant" to "hidden")), again.ownProps("screen_size_dialog"))
    }
}

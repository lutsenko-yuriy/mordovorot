package web.scenario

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
        assertEquals(listOf(mapOf<String, Any>("board_size" to 4, "move_count" to 0)), page.ownProps("screen_speedrun_dialog"))
        page.game.speedrun.onStartAnswered(true)
        page.game.onSizeChosen(4)
        assertEquals(listOf(mapOf<String, Any>("enabled" to true, "trigger" to "mode_picker", "speedrun_variant" to "standard")), page.ownProps("speedrun_mode_changed"))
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
        assertEquals(listOf(mapOf<String, Any>("board_size" to 4)), page.ownProps("screen_speedrun_stats_dialog"))
        assertEquals(emptyList(), page.ownProps("screen_congratulations"))

        page.game.speedrun.onStatsAnswered(false)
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
        page.game.speedrun.onStatsAnswered(true)
        assertEquals(mapOf<String, Any>("opened_from" to "speedrun_stats", "speedrun" to true), page.ownProps("screen_size_dialog").last())
        page.game.onSizeChosen(5)
        assertEquals(mapOf<String, Any>("size" to 5, "trigger" to "toolbar", "speedrun" to true, "speedrun_variant" to "standard"), page.ownProps("new_game_size_selected").last())
    }

    @Test
    fun aFailedAutosaveSendsItsEvents() = webTest {
        val page = WebHarness(backgroundScope).startOn()
        page.threeMoves()
        page.store.setException = IllegalStateException("quota")

        page.pickMode(GameMode.SPEEDRUN)
        assertEquals(listOf(mapOf<String, Any>("board_size" to 4, "move_count" to 3)), page.ownProps("screen_speedrun_dialog"))
        page.game.speedrun.onStartAnswered(false)
        assertEquals("speedrun", page.props("dialog_cancelled").last()["dialog"])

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
        assertEquals(mapOf<String, Any>("opened_from" to "speedrun_toggle", "speedrun" to true), page.ownProps("screen_size_dialog").last())

        page.game.onSizeChosen(5)
        assertEquals(listOf(mapOf<String, Any>("size" to 5, "trigger" to "speedrun_toggle", "speedrun" to true, "speedrun_variant" to "standard")), page.ownProps("new_game_size_selected"))
        assertEquals(listOf(mapOf<String, Any>("enabled" to true, "trigger" to "mode_picker", "speedrun_variant" to "standard")), page.ownProps("speedrun_mode_changed"))
    }

    // GH-381: the hidden start.

    @Test
    fun aHiddenRunSendsItsVariant() = webTest {
        // TODO: 1. Switch to `Hidden`: the dialog, mode and size events are sent.
        // TODO: 2. Reveal the board: `speedrun_started` is sent.
        // TODO: 3. Solve it: `board_solved` is sent.
        // TODO: 4. The `screen_speedrun_stats_dialog` view is sent.
    }

    @Test
    fun aVariantSwitchSendsTheDroppedRun() = webTest {
        // TODO: 1. Reveal a hidden run.
        // TODO: 2. Switch to `Speedrun`.
        // TODO: 3. `speedrun_abandoned` is sent.
        // TODO: 4. `speedrun_mode_changed` is sent.
    }

    @Test
    fun cancellingAnExplanationNamesTheVariant() = webTest {
        // TODO: 1. Pick `Hidden`.
        // TODO: 2. Press `Cancel`.
        // TODO: 3. `dialog_cancelled` is sent.
    }

    @Test
    fun aRememberedHiddenStartIsReportedAtLaunch() = webTest {
        // TODO: 1. Switch to `Hidden`.
        // TODO: 2. Reload.
        // TODO: 3. `app_launched` is sent with the variant.
    }
}

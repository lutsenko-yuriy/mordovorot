package web.scenario

import kotlin.test.Test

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
        // TODO: 1. the autosave is refused
        // TODO: 2. Start speedrun
        // TODO: 3. screen_speedrun_save_dialog is sent
        // TODO: 4. Don't save
        // TODO: 5. speedrun_save_decision is sent
    }
}

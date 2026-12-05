package web.scenario

import kotlin.test.Test

/** GH-380: Speedrun mode, share links met while the mode is on. */
class WebSpeedrunShareScenarioTest {

    @Test
    fun aShareLinkAtLaunchSwitchesTheModeOff() = webTest {
        // TODO: 1. the mode is remembered
        // TODO: 2. visit a share link
        // TODO: 3. the mode is off
        // TODO: 4. the link's board shows
        // TODO: 5. no size picker
    }

    @Test
    fun aShareLinkMidRunSwitchesTheModeOff() = webTest {
        // TODO: 1. start a run
        // TODO: 2. open a link
        // TODO: 3. no question
        // TODO: 4. the mode is off with the link's board
        // TODO: 5. the earlier autosave is kept
    }

    @Test
    fun aBrokenLinkKeepsTheMode() = webTest {
        // TODO: 1. the mode is on
        // TODO: 2. open a broken link
        // TODO: 3. the mode is still on
    }
}

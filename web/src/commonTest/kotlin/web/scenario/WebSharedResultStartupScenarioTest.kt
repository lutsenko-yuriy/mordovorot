package web.scenario

import application.viewmodel.SharedResult
import application.viewmodel.SpeedrunVariant
import web.application.ShareLink
import web.presentation.WebDialog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private val LINK_TILES = ONE_SHIFT_FROM_SOLVED
private val LINK = ShareLink.of("", 4, LINK_TILES, result = SharedResult(SpeedrunVariant.STANDARD, 83, 48))

/** GH-382: a result link met at launch, and during the first-launch tutorial (docs/ANALYTICS_EVENTS.md, section GH-382). */
class WebSharedResultStartupScenarioTest {

    @Test
    fun aVisitWithAResultLinkStartsTheRace() = webTest {
        val page = WebHarness(backgroundScope).seed("foo", solved(4)).startWithFragment(LINK)

        assertIs<WebDialog.Speedrun>(page.state.dialog)
        page.game.speedrun.onStartAnswered(true)

        assertNull(page.state.dialog)
        assertEquals(SpeedrunVariant.STANDARD, page.state.speedrun?.variant)
        assertEquals(shown(LINK_TILES), page.state.tiles)
        assertEquals("", page.address.fragment)
    }

    @Test
    fun cancelAtLaunchGoesOnToTheRestoreOffer() = webTest {
        val page = WebHarness(backgroundScope).seed("foo", solved(4)).startWithFragment(LINK)

        page.game.speedrun.onStartAnswered(false)

        assertIs<WebDialog.Load>(page.state.dialog)
    }

    @Test
    fun cancelAtLaunchWithoutSavesOpensThePicker() = webTest {
        val page = WebHarness(backgroundScope).startWithFragment(LINK)

        page.game.speedrun.onStartAnswered(false)

        assertIs<WebDialog.Size>(page.state.dialog)
    }

    @Test
    fun aFirstLaunchShowsTheTutorialFirst() = webTest {
        val page = WebHarness(backgroundScope, firstLaunch = true).startWithFragment(LINK)

        assertNotNull(page.state.guidance)
        assertTrue(page.address.fragment.isNotEmpty())

        page.game.tutorial.onSkip()

        assertIs<WebDialog.Speedrun>(page.state.dialog)
    }

    @Test
    fun theLinkWaitsThroughTheTutorialsEnd() = webTest {
        val page = WebHarness(backgroundScope, firstLaunch = true).startWithFragment(LINK)
        page.playSteps()
        assertNull(page.state.dialog)

        waitPause()

        assertIs<WebDialog.Speedrun>(page.state.dialog)
    }

    @Test
    fun skipThenCancelKeepsTheTutorialBoard() = webTest {
        val page = WebHarness(backgroundScope, firstLaunch = true).startWithFragment(LINK)
        page.game.tutorial.onSkip()
        val tiles = page.state.tiles

        page.game.speedrun.onStartAnswered(false)

        assertNull(page.state.dialog)
        assertEquals(tiles, page.state.tiles)
        assertNull(page.state.speedrun)
    }
}

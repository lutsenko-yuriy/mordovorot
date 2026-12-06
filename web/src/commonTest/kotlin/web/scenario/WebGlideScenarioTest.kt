package web.scenario

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.TestScope
import web.presentation.StatsChoice
import web.presentation.Arrow
import web.presentation.GameMode
import web.presentation.Glide
import web.presentation.WebState

/** GH-380: which frames glide: a speedrun switched on or off, and a New that picks another size. */
class WebGlideScenarioTest {

    private fun TestScope.fresh() = WebHarness(backgroundScope).startOn()

    /** The glides of the frames drawn by [action], with each one's board side. */
    private fun WebHarness.glides(action: WebHarness.() -> Unit): List<Pair<Glide, Int>> {
        val from = frames.size
        action()
        return frames.drop(from).mapNotNull { frame: WebState -> frame.glide?.let { it to frame.side } }
    }

    @Test
    fun switchingOnGlidesIntoTheSpeedrunsBoard() = webTest {
        val page = fresh()

        assertEquals(listOf(Glide.SPEEDRUN_ON to 5), page.glides { switchSpeedrunOn(5) })
        // One-time: the next frame stays put.
        page.game.onArrow(Arrow.LEFT, 0)
        assertNull(page.state.glide)
    }

    @Test
    fun switchingOffGlidesBackToTheKeptGame() = webTest {
        val page = fresh().also { it.threeMoves() }
        page.switchSpeedrunOn(5)

        val from = page.frames.size

        assertEquals(listOf(Glide.SPEEDRUN_OFF to 4), page.glides { pickMode(GameMode.NORMAL) })
        // On the first frame out of the mode: the return's message draws one before the flow ends.
        assertEquals(Glide.SPEEDRUN_OFF, page.frames.drop(from).first { it.speedrun == null }.glide)
    }

    @Test
    fun aNewOfAnotherSizeGlidesAndOneOfTheSameSizeDoesNot() = webTest {
        val page = fresh()

        assertEquals(listOf(Glide.NEW_SIZE to 5), page.glides { game.onNew(); game.onSizeChosen(5) })
        assertEquals(emptyList(), page.glides { game.onNew(); game.onSizeChosen(5) })
        assertEquals(emptyList(), page.glides { game.onNew(); game.onSizeChosen(null) })
    }

    @Test
    fun theStatsNewOfAnotherSizeGlides() = webTest {
        val page = fresh()
        page.speedrunOneShiftFromSolved()
        page.solveByArrow()

        assertEquals(listOf(Glide.NEW_SIZE to 3), page.glides { game.speedrun.onStatsAnswered(StatsChoice.NEW); game.onSizeChosen(3) })
    }

    @Test
    fun aLaunchInTheModeDoesNotGlide() = webTest {
        val page = fresh()
        page.switchSpeedrunOn(5)
        val reloaded = WebHarness(backgroundScope, store = page.store).start()

        reloaded.game.onSizeChosen(3)

        assertEquals(emptyList(), reloaded.frames.mapNotNull { it.glide })
    }
}

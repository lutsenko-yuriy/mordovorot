package web.scenario

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestScope
import application.viewmodel.SpeedrunVariant
import web.presentation.Focus
import web.presentation.GameMode
import web.presentation.PickerControl
import web.presentation.WebDialog
import web.presentation.title

/** GH-381: the mode picker, switching between Normal, Speedrun and Hidden. */
class WebModePickerScenarioTest {

    private fun TestScope.fresh() = WebHarness(backgroundScope).startOn()

    /** A game with three moves made. */
    private fun TestScope.mid() = fresh().also { it.threeMoves() }

    private val standardDialog = WebDialog.Speedrun(SpeedrunVariant.STANDARD)
    private val hiddenDialog = WebDialog.Speedrun(SpeedrunVariant.HIDDEN)

    @Test
    fun pickingHiddenExplainsItAndCoversTheBoard() = webTest {
        val page = mid()

        page.pickMode(GameMode.HIDDEN)

        assertEquals(hiddenDialog, page.state.dialog)
        assertEquals("Hidden speedrun", hiddenDialog.title)
        assertTrue("covered" in hiddenDialog.message)
        assertEquals("Speedrun mode", standardDialog.title)
        page.game.speedrun.onStartAnswered(true)
        assertIs<WebDialog.Size>(page.state.dialog)
        page.game.onSizeChosen(5)
        assertEquals(GameMode.HIDDEN, page.state.modePicker)
        assertEquals(5, page.state.side)
        val run = assertNotNull(page.state.speedrun)
        assertTrue(run.covered)
        assertEquals("hidden", page.preferences.get("speedrun"))
    }

    @Test
    fun cancellingTheExplanationLeavesTheNormalGame() = webTest {
        val page = mid()
        val tiles = page.state.tiles

        page.pickMode(GameMode.HIDDEN)
        page.game.speedrun.onStartAnswered(false)

        assertEquals(GameMode.NORMAL, page.state.modePicker)
        assertNull(page.state.speedrun)
        assertEquals(tiles, page.state.tiles)
        assertEquals(3, page.state.moves)
        assertEquals(modeButton(GameMode.HIDDEN), page.state.focus)

        page.game.speedrun.onMode(GameMode.HIDDEN, PickerControl.DROPDOWN)
        page.game.onEscape()
        assertEquals(Focus.ModePicker(PickerControl.DROPDOWN, GameMode.HIDDEN), page.state.focus)
    }

    @Test
    fun cancellingTheSizePickerKeepsTheRunningSpeedrun() = webTest {
        val page = fresh()
        page.switchSpeedrunOn()
        page.game.onArrow(web.presentation.Arrow.RIGHT, 1)
        val tiles = page.state.tiles

        page.pickMode(GameMode.HIDDEN)
        page.game.speedrun.onStartAnswered(true)
        wait(5)
        page.game.onSizeChosen(null)

        assertEquals(GameMode.SPEEDRUN, page.state.modePicker)
        assertEquals(tiles, page.state.tiles)
        assertEquals("00:05", timer(page))
        assertEquals(modeButton(GameMode.HIDDEN), page.state.focus)
        assertEquals("on", page.preferences.get("speedrun"))
    }

    @Test
    fun switchingBetweenVariantsDropsTheRunWithoutAsking() = webTest {
        val page = mid()
        page.switchSpeedrunOn(5, GameMode.HIDDEN)
        page.game.speedrun.onReveal()
        // A store that refuses writes would ask about a save from Normal; between variants nothing is kept.
        page.store.setException = IllegalStateException("quota")

        page.pickMode(GameMode.SPEEDRUN)
        assertEquals(standardDialog, page.state.dialog)
        page.game.speedrun.onStartAnswered(true)

        assertIs<WebDialog.Size>(page.state.dialog)
        page.game.onSizeChosen(4)
        assertEquals(GameMode.SPEEDRUN, page.state.modePicker)
        val run = assertNotNull(page.state.speedrun)
        assertEquals(false, run.covered)
        assertNull(run.startedAt)
        assertEquals(Focus.Board, page.state.focus)
    }

    @Test
    fun normalBringsTheKeptGameBackAfterBothVariants() = webTest {
        val page = mid()
        val tiles = page.state.tiles

        page.switchSpeedrunOn(5)
        page.switchSpeedrunOn(3, GameMode.HIDDEN)
        page.pickMode(GameMode.NORMAL)

        assertNull(page.state.speedrun)
        assertEquals(GameMode.NORMAL, page.state.modePicker)
        assertEquals(tiles, page.state.tiles)
        assertEquals(3, page.state.moves)
    }

    @Test
    fun aShareLinkLeavesHiddenForNormal() = webTest {
        val page = fresh()
        page.switchSpeedrunOn(3, GameMode.HIDDEN)

        page.changeLink(4, ONE_SHIFT_FROM_SOLVED)

        assertNull(page.state.dialog)
        assertNull(page.state.speedrun)
        assertEquals(GameMode.NORMAL, page.state.modePicker)
        assertEquals(shown(ONE_SHIFT_FROM_SOLVED), page.state.tiles)
        assertEquals("off", page.preferences.get("speedrun"))
    }

    @Test
    fun aRememberedHiddenStartComesBackCovered() = webTest {
        val page = fresh()
        page.switchSpeedrunOn(5, GameMode.HIDDEN)

        val again = WebHarness(backgroundScope, store = page.store).start()

        assertIs<WebDialog.Size>(again.state.dialog)
        assertEquals(GameMode.HIDDEN, again.state.modePicker)
        assertTrue(again.frames.all { it.speedrun?.covered == true })
        again.game.onSizeChosen(3)
        assertEquals(3, again.state.side)
        assertTrue(assertNotNull(again.state.speedrun).covered)
    }

    @Test
    fun focusAfterPickingNormalDependsOnHowItWasPicked() = webTest {
        val page = mid()
        page.switchSpeedrunOn(5, GameMode.HIDDEN)

        page.pickMode(GameMode.NORMAL, byPointer = true)
        assertEquals(Focus.Board, page.state.focus)

        page.switchSpeedrunOn(5, GameMode.HIDDEN)
        page.pickMode(GameMode.NORMAL)
        assertEquals(modeButton(GameMode.NORMAL), page.state.focus)
    }
}

package web.scenario

import application.viewmodel.SpeedrunVariant
import web.presentation.GameMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestScope
import texts.texts
import application.viewmodel.SpeedrunTime
import web.presentation.Focus
import web.presentation.ReplaySaveChoice
import web.presentation.WebDialog

/** GH-380: Speedrun mode, switching the mode on and off. */
class WebSpeedrunSwitchScenarioTest {

    private val slot = "Autosave_numbers_4x4"

    private fun TestScope.fresh() = WebHarness(backgroundScope).startOn()

    /** A game with three moves made. */
    private fun TestScope.mid() = fresh().also { it.threeMoves() }

    private fun TestScope.reload(page: WebHarness) = WebHarness(backgroundScope, store = page.store).start()

    /** [mid], the storage then refusing the autosave and the save question open. */
    private fun TestScope.refused() = mid().also {
        it.store.setException = IllegalStateException("quota")
        it.pickMode(GameMode.SPEEDRUN)
        it.game.speedrun.onStartAnswered(true)
    }

    private fun WebHarness.assertModeOff(tiles: List<Int>, moves: Int) {
        assertNull(state.dialog)
        assertNull(state.speedrun)
        assertEquals(GameMode.NORMAL, state.modePicker)
        assertEquals(tiles, state.tiles)
        assertEquals(moves, state.moves)
    }

    @Test
    fun theToggleAppearsOnlyAfterTheTutorial() = webTest {
        val page = tutorialPage(backgroundScope)
        assertNull(page.state.modePicker)

        page.game.tutorial.onSkip()
        page.game.onSizeChosen(null)
        assertEquals(GameMode.NORMAL, page.state.modePicker)

        page.game.tutorial.onReplay("button")
        assertNull(page.state.modePicker)
    }

    @Test
    fun withTheSwitchOffTheToggleIsHiddenAndARememberedModeStartsOff() = webTest {
        val page = mid()
        page.switchSpeedrunOn()

        val off = WebHarness(backgroundScope, store = page.store, speedrunOn = false).start()

        assertNull(off.state.modePicker)
        assertNull(off.state.speedrun)
        assertIs<WebDialog.Load>(off.state.dialog)
        assertEquals(false, off.props("app_launched").single()["speedrun"])
        off.pickMode(GameMode.SPEEDRUN)
        assertIs<WebDialog.Load>(off.state.dialog)
    }

    @Test
    fun switchingOnExplainsTheModeEveryTime() = webTest {
        val page = mid()
        val tiles = page.state.tiles

        page.pickMode(GameMode.SPEEDRUN)
        assertEquals(WebDialog.Speedrun(SpeedrunVariant.STANDARD), page.state.dialog)
        page.game.speedrun.onStartAnswered(false)

        page.assertModeOff(tiles, 3)
        assertEquals(modeButton(GameMode.SPEEDRUN), page.state.focus)
        page.pickMode(GameMode.SPEEDRUN)
        assertEquals(WebDialog.Speedrun(SpeedrunVariant.STANDARD), page.state.dialog)
    }

    @Test
    fun startSavesTheGameAndOpensTheSizePicker() = webTest {
        val page = mid()

        page.pickMode(GameMode.SPEEDRUN)
        page.game.speedrun.onStartAnswered(true)

        assertEquals(3, page.saves.load(slot)?.moveCount)
        assertIs<WebDialog.Size>(page.state.dialog)
        page.game.onSizeChosen(5)
        assertEquals(GameMode.SPEEDRUN, page.state.modePicker)
        assertEquals(5, page.state.side)
        val run = assertNotNull(page.state.speedrun)
        assertNull(run.startedAt)
        assertEquals(0, run.moves)
        assertEquals("00:00", SpeedrunTime.format(run.elapsedMs(testScheduler.currentTime)))
        assertNull(page.state.mordie)
        assertEquals(Focus.Board, page.state.focus)
    }

    @Test
    fun cancellingTheSizePickerLeavesTheModeOff() = webTest {
        val page = mid()
        val tiles = page.state.tiles

        page.pickMode(GameMode.SPEEDRUN)
        page.game.speedrun.onStartAnswered(true)
        page.game.onSizeChosen(null)

        page.assertModeOff(tiles, 3)
        assertEquals(modeButton(GameMode.SPEEDRUN), page.state.focus)
    }

    @Test
    fun switchingOffBringsTheNormalGameBack() = webTest {
        val page = mid()
        val tiles = page.state.tiles
        // Hiding the tab autosaves, which leaves nothing unsaved at the switch.
        page.game.onPageLeft()
        page.switchSpeedrunOn()

        page.pickMode(GameMode.NORMAL, byPointer = true)

        page.assertModeOff(tiles, 3)
        assertEquals(texts().status.backToYourGame, page.state.status)
        assertNotNull(page.state.mordie)
        assertEquals(Focus.Board, page.state.focus)
        page.switchSpeedrunOn()
        page.pickMode(GameMode.NORMAL)
        page.assertModeOff(tiles, 3)
        assertEquals(modeButton(GameMode.NORMAL), page.state.focus)
    }

    @Test
    fun switchingOffWithNothingToReturnToStartsAFreshGame() = webTest {
        val page = fresh()
        page.switchSpeedrunOn(5)

        page.pickMode(GameMode.NORMAL)

        assertNull(page.state.dialog)
        assertNull(page.state.speedrun)
        assertEquals(5, page.state.side)
        assertEquals(0, page.state.moves)
        assertNotNull(page.state.mordie)
        assertEquals("speedrun_off", page.props("new_game_size_selected").last()["trigger"])
        assertEquals(1, page.props("screen_size_dialog").size)
    }

    @Test
    fun aReturnSaveThatIsGoneStartsAFreshGame() = webTest {
        val page = mid()
        page.switchSpeedrunOn(5)
        page.saves.delete(slot)

        page.pickMode(GameMode.NORMAL)

        assertNull(page.state.speedrun)
        assertEquals(texts().status.gameNotReturned, page.state.status)
        assertEquals(5, page.state.side)
        assertEquals(0, page.state.moves)
        assertEquals("speedrun_off", page.props("new_game_size_selected").last()["trigger"])
    }

    @Test
    fun aFailedAutosaveAsksToSaveFirst() = webTest {
        val page = refused()
        val tiles = page.state.tiles

        assertEquals(WebDialog.SpeedrunSave, page.state.dialog)
        page.game.speedrun.onSaveAnswered(ReplaySaveChoice.CANCEL)

        page.assertModeOff(tiles, 3)
        assertEquals(modeButton(GameMode.SPEEDRUN), page.state.focus)
    }

    @Test
    fun dontSaveGoesOnToTheSizePicker() = webTest {
        val page = refused()

        page.game.speedrun.onSaveAnswered(ReplaySaveChoice.DONT_SAVE)
        assertIs<WebDialog.Size>(page.state.dialog)
        page.game.onSizeChosen(5)
        assertNotNull(page.state.speedrun)
        page.pickMode(GameMode.NORMAL)

        assertNull(page.state.speedrun)
        assertEquals(5, page.state.side)
        assertEquals(0, page.state.moves)
    }

    @Test
    fun savingFirstBringsThatSaveBack() = webTest {
        val page = refused()
        val tiles = page.state.tiles
        page.store.setException = null

        page.game.speedrun.onSaveAnswered(ReplaySaveChoice.SAVE)
        assertIs<WebDialog.Save>(page.state.dialog)
        page.game.onSaveAnswered("mine")
        page.game.onSizeChosen(5)
        page.pickMode(GameMode.NORMAL)

        page.assertModeOff(tiles, 3)
        assertEquals(texts().status.backToYourGame, page.state.status)
    }

    @Test
    fun aCancelledOrFailedSaveLeavesTheModeOff() = webTest {
        for (name in listOf(null, "mine")) {
            val page = refused()
            val tiles = page.state.tiles

            page.game.speedrun.onSaveAnswered(ReplaySaveChoice.SAVE)
            page.game.onSaveAnswered(name)

            page.assertModeOff(tiles, 3)
            assertEquals(modeButton(GameMode.SPEEDRUN), page.state.focus)
        }
    }

    @Test
    fun aRememberedModeOpensTheSizePicker() = webTest {
        val page = fresh()
        page.switchSpeedrunOn()

        val again = reload(page)

        assertIs<WebDialog.Size>(again.state.dialog)
        assertNotNull(again.state.speedrun)
        assertEquals(GameMode.SPEEDRUN, again.state.modePicker)
        assertTrue(again.mordieSearches.started.isEmpty())
        assertEquals(true, again.props("app_launched").single()["speedrun"])
        assertEquals(listOf(mapOf<String, Any>("opened_from" to "startup", "speedrun" to true, "speedrun_variant" to "standard")), again.ownProps("screen_size_dialog"))
        again.game.onSizeChosen(3)
        assertEquals(3, again.state.side)
        assertNotNull(again.state.speedrun)
        assertTrue(again.mordieSearches.started.isEmpty())
    }

    @Test
    fun theNormalGameSurvivesAReload() = webTest {
        val page = mid()
        val tiles = page.state.tiles
        page.switchSpeedrunOn()

        val again = reload(page)
        again.game.onSizeChosen(null)
        again.pickMode(GameMode.NORMAL)

        again.assertModeOff(tiles, 3)
        assertEquals(texts().status.backToYourGame, again.state.status)
    }

    @Test
    fun theSaveNameSurvivesAReload() = webTest {
        val page = fresh().seed("mine", ONE_SHIFT_FROM_SOLVED, moves = 2)
        page.game.onLoad()
        page.game.onLoadChosen("mine")
        // The moves since the load leave through the autosave slot.
        page.threeMoves()
        page.switchSpeedrunOn()

        val again = reload(page)
        again.game.onSizeChosen(null)
        again.pickMode(GameMode.NORMAL)
        again.game.onSave()

        assertEquals("mine", assertIs<WebDialog.Save>(again.state.dialog).name)
        assertEquals(5, again.state.moves)
    }
}

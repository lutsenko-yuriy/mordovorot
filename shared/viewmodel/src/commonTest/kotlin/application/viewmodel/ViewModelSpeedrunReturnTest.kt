package application.viewmodel

import domain.board_model.BoardImpl
import domain.mordie.Mordie
import domain.storage.SavedBoard
import domain.storage.SavedMordie
import kotlinx.coroutines.test.runTest
import testing.FakeMordieSearchFactory
import testing.FakeSaveRepository
import testing.FakeViewModelUi
import testing.RecordingAnalyticsService
import testing.testViewModel
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** GH-380: the quiet return to the normal game after a speedrun. */
class ViewModelSpeedrunReturnTest {

    private val original = intArrayOf(1, 2, 3, 6, 4, 5, 0, 7, 8)
    private val left = intArrayOf(2, 3, 1, 6, 4, 5, 0, 7, 8)
    private val saves = FakeSaveRepository(
        mutableMapOf(
            "mine" to SavedBoard(3, left, 4, SavedMordie(original, 0, found = false)),
            "broken" to SavedBoard(3, intArrayOf(1, 0, 2, 3, 4, 5, 6, 7, 8), 1),
        ),
    )
    private val analytics = RecordingAnalyticsService()
    private val searches = FakeMordieSearchFactory()
    private val viewModel = testViewModel(BoardImpl(4), saves, analytics, Mordie(searches))
    private val ui = FakeViewModelUi()

    private fun playASpeedrun() {
        viewModel.switchSpeedrun(SpeedrunVariant.STANDARD, "mode_picker")
        viewModel.newGame(5, "speedrun_toggle")
        viewModel.switchSpeedrun(null, "mode_picker")
    }

    @Test
    fun `the game comes back with its moves and Mordie, saying so, and no load is tracked`() = runTest {
        playASpeedrun()
        var returned = false

        ui.drive(viewModel) { returned = viewModel.returnFromSpeedrun("mine", "mine") }

        assertTrue(returned)
        assertContentEquals(left, viewModel.boardState())
        assertEquals(3, viewModel.squareSide())
        assertEquals(4, viewModel.moveCount())
        assertEquals(listOf("Back to your game."), ui.shownMessages)
        assertContentEquals(original, viewModel.startingBoard())
        assertEquals(1, searches.started.size)
        assertTrue(analytics.events.none { it.name == "load_command_used" })
    }

    @Test
    fun `a game that left through its autosave slot keeps the name it had`() = runTest {
        ui.drive(viewModel) { viewModel.loadGame("mine") }
        viewModel.shiftLeft(0)
        assertEquals(AutosaveResult.SAVED, viewModel.autosave("speedrun"))
        playASpeedrun()

        ui.drive(viewModel) { viewModel.returnFromSpeedrun("Autosave_numbers_3x3", "mine") }

        assertEquals("mine", viewModel.currentSaveName())
    }

    @Test
    fun `a game with no name leaves the autosave slot's out of the Save dialog`() = runTest {
        viewModel.shiftLeft(0)
        viewModel.autosave("speedrun")
        playASpeedrun()

        ui.drive(viewModel) { viewModel.returnFromSpeedrun("Autosave_numbers_4x4", null) }

        assertEquals(4, viewModel.squareSide())
        assertNull(viewModel.currentSaveName())
    }

    @Test
    fun `a save that is gone returns nothing, saying so, and tracks no load`() = runTest {
        playASpeedrun()
        var returned = true

        ui.drive(viewModel) { returned = viewModel.returnFromSpeedrun("gone", null) }

        assertFalse(returned)
        assertEquals(5, viewModel.squareSide())
        assertEquals(listOf("Couldn't bring your game back."), ui.shownMessages)
        assertTrue(analytics.events.none { it.name == "load_command_used" })
    }

    @Test
    fun `a save that cannot be read returns nothing with the same line`() = runTest {
        playASpeedrun()
        saves.loadException = IllegalStateException("damaged")
        var returned = true

        ui.drive(viewModel) { returned = viewModel.returnFromSpeedrun("mine", "mine") }

        assertFalse(returned)
        assertEquals(listOf("Couldn't bring your game back."), ui.shownMessages)
        assertTrue(analytics.events.none { it.name == "load_command_used" })
    }

    @Test
    fun `a save that cannot be solved returns nothing, without asking about a repair`() = runTest {
        playASpeedrun()
        var returned = true

        ui.drive(viewModel) { returned = viewModel.returnFromSpeedrun("broken", null) }

        assertFalse(returned)
        assertEquals(5, viewModel.squareSide())
        assertEquals(listOf("Couldn't bring your game back."), ui.shownMessages)
    }
}

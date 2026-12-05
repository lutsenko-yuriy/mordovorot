package application.viewmodel

import domain.board_model.BoardImpl
import kotlinx.coroutines.test.runTest
import testing.FakeSaveRepository
import testing.FakeViewModelUi
import testing.RecordingAnalyticsService
import testing.testViewModel
import kotlin.test.Test
import kotlin.test.assertEquals

/** GH-380: what holds the normal game as the mode is switched on, so it can come back. */
class ViewModelSpeedrunReturnPointTest {

    private val board = BoardImpl(3).apply { restoreState(intArrayOf(8, 1, 2, 3, 4, 5, 6, 7, 0), 0) }
    private val saves = FakeSaveRepository()
    private val analytics = RecordingAnalyticsService()
    private val viewModel = testViewModel(board, saves, analytics)
    private val ui = FakeViewModelUi()
    private val slot = "Autosave_numbers_3x3"

    private fun autosaves() = analytics.events.filter { it.name == "autosave_written" }.map { it.properties["trigger"] }

    @Test
    fun `an untouched board has nothing to come back to`() {
        assertEquals(ReturnPoint.Nothing, viewModel.keepReturnPoint())
        assertEquals(emptyList(), autosaves())
    }

    @Test
    fun `unsaved moves go to the autosave slot`() {
        viewModel.shiftLeft(0)

        assertEquals(ReturnPoint.Saved(slot), viewModel.keepReturnPoint())
        assertEquals(listOf<Any?>("speedrun"), autosaves())
    }

    @Test
    fun `a game already autosaved as the page was hidden is found in the slot`() {
        viewModel.shiftLeft(0)
        viewModel.autosave("page_left")

        assertEquals(ReturnPoint.Saved(slot), viewModel.keepReturnPoint())
        assertEquals(listOf<Any?>("page_left"), autosaves())
    }

    @Test
    fun `a saved game comes back under its name, with nothing written`() = runTest {
        viewModel.shiftLeft(0)
        ui.drive(viewModel) { viewModel.saveGame("mine") }

        assertEquals(ReturnPoint.Saved("mine"), viewModel.keepReturnPoint())
        assertEquals(emptyList(), autosaves())
    }

    @Test
    fun `moves made since the save and autosaved win over the named save`() = runTest {
        ui.drive(viewModel) { viewModel.saveGame("mine") }
        viewModel.shiftLeft(0)
        viewModel.autosave("page_left")

        assertEquals(ReturnPoint.Saved(slot), viewModel.keepReturnPoint())
    }

    @Test
    fun `moves no save holds any more are written again`() {
        viewModel.shiftLeft(0)
        viewModel.autosave("page_left")
        saves.delete(slot)

        assertEquals(ReturnPoint.Saved(slot), viewModel.keepReturnPoint())
        assertEquals(listOf<Any?>("page_left", "speedrun"), autosaves())
    }

    @Test
    fun `a refused write says the game could not be kept`() {
        viewModel.shiftLeft(0)
        saves.saveException = IllegalStateException("full")

        assertEquals(ReturnPoint.Failed, viewModel.keepReturnPoint())
    }

    @Test
    fun `a solved board has nothing to come back to`() {
        board.restoreState(intArrayOf(2, 0, 1, 3, 4, 5, 6, 7, 8), 0)
        viewModel.shiftLeft(0)

        assertEquals(ReturnPoint.Nothing, viewModel.keepReturnPoint())
    }
}

package application.viewmodel

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import testing.FakeBoardModel
import testing.RecordingAnalyticsService
import testing.testViewModel

/** Covers [ViewModelImpl.newGame] (GH-44): delegates to [domain.board_model.BoardModel.newGame],
 *  then tracks `new_game_size_selected` - unless the board rejects the size, in which case
 *  nothing is tracked and the throw propagates unchanged (mirrors `shiftLeft`'s contract). */
class ViewModelNewGameTest {

    @Test
    fun `newGame delegates to board_newGame with the given size`() {
        val board = FakeBoardModel()
        val viewModel = testViewModel(board, analytics = RecordingAnalyticsService())

        viewModel.newGame(5, trigger = "toolbar")

        assertEquals(listOf("newGame(5)"), board.calls)
    }

    @Test
    fun `newGame tracks new_game_size_selected with the size and trigger`() {
        val board = FakeBoardModel()
        val analytics = RecordingAnalyticsService()
        val viewModel = testViewModel(board, analytics = analytics)

        viewModel.newGame(3, trigger = "toolbar")

        assertEquals(
            listOf(RecordingAnalyticsService.Event("new_game_size_selected", mapOf("size" to 3, "trigger" to "toolbar", "speedrun" to false))),
            analytics.events,
        )
    }

    @Test
    fun `an out-of-range size throws and tracks nothing`() {
        val board = FakeBoardModel().apply { newGameException = IllegalArgumentException("Board size must be between 3 and 5, got 9") }
        val analytics = RecordingAnalyticsService()
        val viewModel = testViewModel(board, analytics = analytics)

        assertFailsWith<IllegalArgumentException> { viewModel.newGame(9, trigger = "toolbar") }

        assertEquals(emptyList(), analytics.events)
    }
}

package application.viewmodel

import kotlinx.coroutines.test.runTest
import domain.board_model.BoardImpl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import domain.storage.SavedBoard
import testing.FakeSaveRepository
import testing.FakeViewModelUi
import testing.RecordingAnalyticsService
import testing.testViewModel

/** GH-101: `board_solved.shift_keys` - which keys made this game's shifts, keyboard mode only.
 *  GH-110: `shift_input` - arrow clicks or drags, on the web. Both are reset by a new game, a
 *  load or a repair, not by a save. */
class ViewModelShiftSourcesTest {

    /** 3x3, solved by shifting row 0 left twice (or right once). */
    private fun nearlySolved() = BoardImpl(3).apply { restoreState(intArrayOf(1, 2, 0, 3, 4, 5, 6, 7, 8)) }

    private fun solved(analytics: RecordingAnalyticsService) = analytics.events.single { it.name == "board_solved" }.properties

    private fun shiftKeys(analytics: RecordingAnalyticsService) = solved(analytics)["shift_keys"]

    private fun shiftInput(analytics: RecordingAnalyticsService) = solved(analytics)["shift_input"]

    @Test
    fun `shifts made with the arrow keys report arrows`() {
        val analytics = RecordingAnalyticsService()
        val viewModel = testViewModel(nearlySolved(), analytics = analytics)

        viewModel.shiftRight(0, ShiftKey.ARROW)

        assertEquals("arrows", shiftKeys(analytics))
    }

    @Test
    fun `shifts made with HJKL report hjkl`() {
        val analytics = RecordingAnalyticsService()
        val viewModel = testViewModel(nearlySolved(), analytics = analytics)

        viewModel.shiftRight(0, ShiftKey.HJKL)

        assertEquals("hjkl", shiftKeys(analytics))
    }

    @Test
    fun `both kinds of key report mixed`() {
        val analytics = RecordingAnalyticsService()
        val viewModel = testViewModel(nearlySolved(), analytics = analytics)

        viewModel.shiftLeft(0, ShiftKey.ARROW)
        viewModel.shiftLeft(0, ShiftKey.HJKL)

        assertEquals("mixed", shiftKeys(analytics))
    }

    @Test
    fun `a solving shift without a key - mouse mode - sends no shift_keys`() {
        val analytics = RecordingAnalyticsService()
        val viewModel = testViewModel(nearlySolved(), analytics = analytics)

        viewModel.shiftLeft(0, ShiftKey.HJKL)
        viewModel.shiftLeft(0)

        assertFalse("shift_keys" in analytics.events.single { it.name == "board_solved" }.properties)
    }

    @Test
    fun `mouse clicks earlier in the game aren't counted - only the keys are`() {
        val analytics = RecordingAnalyticsService()
        val viewModel = testViewModel(nearlySolved(), analytics = analytics)

        viewModel.shiftLeft(0)
        viewModel.shiftLeft(0, ShiftKey.ARROW)

        assertEquals("arrows", shiftKeys(analytics))
    }

    @Test
    fun `a new game resets the tally`() {
        val analytics = RecordingAnalyticsService()
        val board = BoardImpl(3)
        val viewModel = testViewModel(board, analytics = analytics)

        viewModel.shiftUp(0, ShiftKey.ARROW)
        viewModel.newGame(3, trigger = "toolbar")
        board.restoreState(intArrayOf(1, 2, 0, 3, 4, 5, 6, 7, 8))
        viewModel.shiftRight(0, ShiftKey.HJKL)

        assertEquals("hjkl", shiftKeys(analytics))
    }

    @Test
    fun `a load and a repair reset the tally, a save doesn't`() = runTest {
        val saves = FakeSaveRepository(
            mutableMapOf(
                "near" to SavedBoard(3, intArrayOf(1, 2, 0, 3, 4, 5, 6, 7, 8), 0),
                "odd" to SavedBoard(3, intArrayOf(2, 1, 0, 3, 4, 5, 6, 7, 8), 0),
            ),
        )
        val analytics = RecordingAnalyticsService()
        val viewModel = testViewModel(BoardImpl(3), saves, analytics)
        val ui = FakeViewModelUi(resolveUnsolvableSaveResponses = mutableListOf(UnsolvableSaveChoice.REPAIR))

        ui.drive(viewModel) {
            viewModel.shiftUp(1, ShiftKey.ARROW)
            viewModel.loadGame("odd") // repaired: 1 2 0 ... - the arrow shift above no longer counts
            viewModel.shiftUp(1, ShiftKey.ARROW)
            viewModel.loadGame("near") // the arrow shift above no longer counts either
            viewModel.shiftLeft(0, ShiftKey.HJKL)
            viewModel.saveGame("kept") // a save keeps the tally
            viewModel.shiftLeft(0, ShiftKey.HJKL)
        }

        assertEquals("hjkl", shiftKeys(analytics))
    }

    @Test
    fun `shifts made with arrow clicks report shift_input arrows`() {
        val analytics = RecordingAnalyticsService()
        val viewModel = testViewModel(nearlySolved(), analytics = analytics)

        viewModel.shiftRight(0, PointerShift.ARROW)

        assertEquals("arrows", shiftInput(analytics))
        assertFalse("shift_keys" in solved(analytics))
    }

    @Test
    fun `shifts made by dragging report shift_input drag`() {
        val analytics = RecordingAnalyticsService()
        val viewModel = testViewModel(nearlySolved(), analytics = analytics)

        viewModel.shiftLeft(0, PointerShift.DRAG)
        viewModel.shiftLeft(0, PointerShift.DRAG)

        assertEquals("drag", shiftInput(analytics))
    }

    @Test
    fun `arrow clicks and drags report shift_input mixed`() {
        val analytics = RecordingAnalyticsService()
        val viewModel = testViewModel(nearlySolved(), analytics = analytics)

        viewModel.shiftLeft(0, PointerShift.DRAG)
        viewModel.shiftLeft(0, PointerShift.ARROW)

        assertEquals("mixed", shiftInput(analytics))
    }

    @Test
    fun `a keyboard solve reports shift_keys and no shift_input`() {
        val analytics = RecordingAnalyticsService()
        val viewModel = testViewModel(nearlySolved(), analytics = analytics)

        viewModel.shiftRight(0, ShiftKey.ARROW)

        assertFalse("shift_input" in solved(analytics))
    }

    @Test
    fun `a solving shift with no source sends neither property`() {
        val analytics = RecordingAnalyticsService()
        val viewModel = testViewModel(nearlySolved(), analytics = analytics)

        viewModel.shiftRight(0)

        assertFalse("shift_keys" in solved(analytics))
        assertFalse("shift_input" in solved(analytics))
    }

    @Test
    fun `a new game resets shift_input`() {
        val analytics = RecordingAnalyticsService()
        val board = BoardImpl(3)
        val viewModel = testViewModel(board, analytics = analytics)

        viewModel.shiftUp(0, PointerShift.DRAG)
        viewModel.newGame(3, trigger = "toolbar")
        board.restoreState(intArrayOf(1, 2, 0, 3, 4, 5, 6, 7, 8))
        viewModel.shiftRight(0, PointerShift.ARROW)

        assertEquals("arrows", shiftInput(analytics))
    }

    @Test
    fun `web key shifts report shift_input keys and shift_keys`() {
        val analytics = RecordingAnalyticsService()
        val viewModel = testViewModel(nearlySolved(), analytics = analytics)

        viewModel.shiftRight(0, KeyShift(ShiftKey.HJKL))

        assertEquals("keys", shiftInput(analytics))
        assertEquals("hjkl", shiftKeys(analytics))
    }

    @Test
    fun `a left-handed web key shift reports keys and no shift_keys`() {
        val analytics = RecordingAnalyticsService()
        val viewModel = testViewModel(nearlySolved(), analytics = analytics)

        viewModel.shiftRight(0, KeyShift(null))

        assertEquals("keys", shiftInput(analytics))
        assertFalse("shift_keys" in solved(analytics))
    }

    @Test
    fun `web key shifts and pointers report mixed, whichever solved it`() {
        val byKey = RecordingAnalyticsService()
        testViewModel(nearlySolved(), analytics = byKey).apply {
            shiftLeft(0, PointerShift.ARROW)
            shiftLeft(0, KeyShift(ShiftKey.ARROW))
        }
        assertEquals("mixed", shiftInput(byKey))
        assertEquals("arrows", shiftKeys(byKey))

        val byPointer = RecordingAnalyticsService()
        testViewModel(nearlySolved(), analytics = byPointer).apply {
            shiftLeft(0, KeyShift(null))
            shiftLeft(0, PointerShift.DRAG)
        }
        assertEquals("mixed", shiftInput(byPointer))
        assertFalse("shift_keys" in solved(byPointer))
    }

    @Test
    fun `a new game forgets web key shifts`() {
        val analytics = RecordingAnalyticsService()
        val board = BoardImpl(3)
        val viewModel = testViewModel(board, analytics = analytics)

        viewModel.shiftUp(0, KeyShift(ShiftKey.HJKL))
        viewModel.newGame(3, trigger = "toolbar")
        board.restoreState(intArrayOf(1, 2, 0, 3, 4, 5, 6, 7, 8))
        viewModel.shiftRight(0, PointerShift.ARROW)

        assertEquals("arrows", shiftInput(analytics))
    }
}

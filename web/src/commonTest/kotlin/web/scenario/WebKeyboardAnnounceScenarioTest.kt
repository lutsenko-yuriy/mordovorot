package web.scenario

import texts.texts
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import domain.mordie.SearchProgress
import domain.mordie.SolutionMove
import web.presentation.Arrow
import web.presentation.Focus

/** GH-171: what a screen reader hears in keyboard mode. The reader says the selected cell itself, on
 *  a selection move and on the board taking focus (`docs/knowledge/notes/GH-171.md`). */
class WebKeyboardAnnounceScenarioTest {
    private val readerTexts = texts().reader


    /** Row 0 is 4 1 2 3, one shift from solved; the second row is out of place too. */
    private val mixedUp = intArrayOf(3, 0, 1, 2, 5, 6, 7, 4) + IntArray(8) { it + 8 }

    private fun WebHarness.key(key: String) = press(key, from = Focus.Board)

    @Test
    fun `moving the selection says nothing of its own`() = webTest {
        val page = WebHarness(backgroundScope).remembering().startOn(mixedUp)

        page.key("d")
        page.key("s")
        assertEquals(emptyList(), page.said)
    }

    @Test
    fun `a shift by key adds the tile now under the selection`() = webTest {
        val page = WebHarness(backgroundScope).remembering().startOn(mixedUp)
        page.key("s")

        page.key("h")
        assertEquals("Row 2 left, 1 move. Now 7", page.said.last())
        page.key("ArrowLeft")
        assertEquals("Row 2 left. Now 8", page.said.last())
    }

    @Test
    fun `a drag adds it too, on the selection the press made`() = webTest {
        val page = WebHarness(backgroundScope).remembering().startOn(mixedUp)

        page.game.onTilePressed(1, 1)
        page.game.onDragStart(1, 1, 0.0, 0.0, 10.0)
        page.game.onDragMove(10.0, 0.0)
        page.game.onDragEnd()
        assertEquals("Row 2 right 1, 1 move. Now 6", page.said.last())
    }

    @Test
    fun `a solving shift says only the win, and touch adds nothing`() = webTest {
        val solving = WebHarness(backgroundScope).remembering().startOn()
        solving.key("h")
        assertEquals(readerTexts.solved(1), solving.said.last())

        val touch = WebHarness(backgroundScope, touch = true).startOn(mixedUp)
        touch.game.onArrow(Arrow.LEFT, 1)
        assertEquals(readerTexts.withMoves(readerTexts.rowLeft(2), 1), touch.said.last())
    }

    @Test
    fun `the solution's board is named after the current step, on a computer only`() = webTest {
        val original = intArrayOf(9, 2, 3, 0, 4, 13, 6, 7, 8, 1, 10, 11, 12, 5, 14, 15)
        val path = listOf(SolutionMove(isRow = true, index = 0, amount = 1), SolutionMove(isRow = false, index = 1, amount = 2))
        fun WebHarness.givenUp(): WebHarness {
            mordieSearches.latest.progress = SearchProgress(path.size, found = true, elapsedMs = 0, solution = path)
            repeat(5) { game.onArrow(Arrow.UP, 3) }
            game.solution.onGiveUp()
            game.solution.onGiveUpAnswered(true)
            return this
        }

        val page = WebHarness(backgroundScope).remembering().startOn(original).givenUp()
        assertEquals(readerTexts.boardStep(readerTexts.stepStart(2)), page.state.boardName)
        page.key("l")
        assertEquals(readerTexts.boardStep(readerTexts.stepOf(1, 2, readerTexts.rowRight(1), 1)), page.state.boardName)

        assertNull(WebHarness(backgroundScope).remembering().startOn(mixedUp).state.boardName, "in play, the grid is plain `Board`")
        assertNull(WebHarness(backgroundScope, touch = true).startOn(original).givenUp().state.boardName)
    }

    @Test
    fun `a frame's own words stay when focus comes back to the board`() = webTest {
        val page = WebHarness(backgroundScope).remembering().startOn(mixedUp)

        page.key("1")
        page.game.onSizeChosen(4)
        assertEquals("New 4x4 game", page.said.last())
        assertEquals(Focus.Board, page.state.focus)
    }

    @Test
    fun `0 reads the board in keyboard mode, during play`() = webTest {
        val page = WebHarness(backgroundScope).remembering().startOn(mixedUp)

        assertTrue(page.press("0"))
        assertEquals(page.state.boardWords, page.said.last().takeIf { it.startsWith("Row 1: 4, 1, 2, 3.") })
        assertTrue(page.press("0", from = Focus.NewButton), "wherever focus is")
        assertEquals(2, page.said.size)
    }

    @Test
    fun `0 says nothing in a dialog, on touch or off play`() = webTest {
        val dialog = WebHarness(backgroundScope).remembering().startOn(mixedUp)
        dialog.key("2")
        assertFalse(dialog.press("0"))
        assertEquals(emptyList(), dialog.said)

        val touch = WebHarness(backgroundScope, touch = true).startOn(mixedUp)
        assertFalse(touch.press("0"))
        assertEquals(emptyList(), touch.said)

        val won = WebHarness(backgroundScope).remembering().startOn()
        won.key("h")
        val before = won.said.size
        won.press("0")
        assertEquals(before, won.said.size)
    }
}

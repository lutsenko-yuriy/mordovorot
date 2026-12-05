package web.presentation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** GH-380: what a glide between two boards needs to know. */
class GlideTest {

    @Test
    fun `a bigger board's new column comes from the right, its new row from below, their corner diagonally`() {
        val edges = edgeCells(from = 3, to = 4)

        assertEquals(7, edges.size)
        assertEquals(EdgeCell("cell-0-3", Edge.RIGHT, arriving = true), edges.first { it.name == "cell-0-3" })
        assertEquals(EdgeCell("cell-3-0", Edge.BELOW, arriving = true), edges.first { it.name == "cell-3-0" })
        assertEquals(EdgeCell("cell-3-3", Edge.CORNER, arriving = true), edges.first { it.name == "cell-3-3" })
    }

    @Test
    fun `a smaller board sends the same cells out the same ways`() {
        assertEquals(edgeCells(from = 3, to = 5).map { it.copy(arriving = false) }, edgeCells(from = 5, to = 3))
    }

    @Test
    fun `boards of one size have no edge cells`() {
        assertEquals(emptyList(), edgeCells(from = 4, to = 4))
    }

    private val frame = WebState(side = 3, tiles = (1..9).toList(), moves = 0, mordie = null, solved = false, status = null, dialog = null)

    @Test
    fun `a frame arriving before the glide has drawn takes the waiting one's place, with its focus unless it has its own`() {
        val waiting = frame.copy(glide = Glide.SPEEDRUN_ON, focus = Focus.Board)

        val next = frame.copy(moves = 1).replacing(waiting)
        assertEquals(1, next.moves)
        assertEquals(Focus.Board, next.focus)
        assertNull(next.glide)
        assertEquals(Focus.NewButton, frame.copy(focus = Focus.NewButton).replacing(waiting).focus)
    }
}

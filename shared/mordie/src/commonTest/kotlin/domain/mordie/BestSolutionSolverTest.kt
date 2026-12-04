package domain.mordie

import domain.board_model.BoardImpl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BestSolutionSolverTest {

    /** 3x3, needs 2 moves: row 0 rotated, then column 2 rotated. */
    private val twoMoves = intArrayOf(2, 0, 8, 3, 4, 1, 6, 7, 5)

    /** 5x5 reversed (an even permutation, so solvable) - the exact search doesn't run on it (GH-260). */
    private val hard = IntArray(25) { 24 - it }

    private fun BestSolutionSolver.runToProven() {
        while (!step(1_000)) { }
    }

    @Test
    fun `the fast answer arrives on the first step, before the exact search could finish`() {
        val solver = BestSolutionSolver(hard)

        assertFalse(solver.step(10))

        assertTrue(solver.solution!!.isNotEmpty())
        assertEquals(SolutionSource.FAST_SOLVER, solver.source)
        assertFalse(solver.provenShortest)
        assertEquals(solver.solution!!.size, solver.bestLength)
    }

    @Test
    fun `nothing is found before the first step`() {
        val solver = BestSolutionSolver(hard)

        assertNull(solver.bestLength)
        assertNull(solver.solution)
        assertNull(solver.source)
        assertFalse(solver.provenShortest)
    }

    @Test
    fun `the exact search replaces the fast answer with a shorter one`() {
        val solver = BestSolutionSolver(twoMoves)

        solver.step(1)
        val fastLength = solver.bestLength!!
        solver.runToProven()

        assertTrue(fastLength > 2)
        assertEquals(2, solver.bestLength)
        assertEquals(2, solver.solution!!.size)
        assertTrue(solver.provenShortest)
    }

    @Test
    fun `the source stays the one that gave the first solution`() {
        val solver = BestSolutionSolver(twoMoves)

        solver.runToProven()

        assertEquals(SolutionSource.FAST_SOLVER, solver.source)
    }

    @Test
    fun `an answer is proven once the longest length ruled out is one below it`() {
        // The fast solution of a board one move from solved is that one move: ruling out 0 proves it.
        val oneMove = intArrayOf(1, 2, 0, 3, 4, 5, 6, 7, 8)
        val solver = BestSolutionSolver(oneMove)

        solver.runToProven()

        assertEquals(1, solver.bestLength)
        assertTrue(solver.provenShortest)
    }

    @Test
    fun `stepping stops once proven`() {
        val solver = BestSolutionSolver(twoMoves)
        solver.runToProven()
        val ruledOut = solver.ruledOut

        assertTrue(solver.step(1_000))

        assertEquals(ruledOut, solver.ruledOut)
        assertEquals(2, solver.bestLength)
    }

    @Test
    fun `a saved N does not stop the fast solver`() {
        val solver = BestSolutionSolver(hard, ruledOut = 9)

        solver.step(10)

        assertTrue(solver.bestLength!! > 10)
        assertTrue(solver.ruledOut >= 9)
    }

    @Test
    fun `a solved board is proven with no moves and an exact source`() {
        val solver = BestSolutionSolver(IntArray(9) { it })

        assertTrue(solver.step(10))

        assertEquals(0, solver.bestLength)
        assertEquals(emptyList(), solver.solution)
        assertEquals(SolutionSource.EXACT_SEARCH, solver.source)
    }

    @Test
    fun `the best length is the true minimum on every 3x3 board sampled`() {
        ThreeByThreeOracle.solvableStates().filterIndexed { i, _ -> i % 997 == 0 }.forEach { state ->
            val solver = BestSolutionSolver(state)
            solver.runToProven()
            assertEquals(ThreeByThreeOracle.distance(state), solver.bestLength)
        }
    }

    @Test
    fun `progress reports the best length while searching and the ruled out length`() {
        val solver = BestSolutionSolver(hard)
        solver.step(10)

        val progress = solver.progress(elapsedMs = 7)

        assertTrue(progress.found)
        assertEquals(solver.bestLength, progress.moves)
        assertEquals(solver.ruledOut, progress.ruledOut)
        assertFalse(progress.provenShortest)
        assertEquals(SolutionSource.FAST_SOLVER, progress.source)
        assertEquals(7, progress.elapsedMs)
    }

    @Test
    fun `progress before any solution reports the ruled out length as N`() {
        val progress = BestSolutionSolver(hard, ruledOut = 9).progress(elapsedMs = 0)

        assertFalse(progress.found)
        assertEquals(9, progress.moves)
        assertEquals(9, progress.ruledOut)
        assertNull(progress.solution)
    }

    /** 4x4 reversed: the exact search runs on it but takes far longer than a test steps. */
    private val hard4 = IntArray(16) { 15 - it }

    @Test
    fun `a 5x5 never steps the exact search (GH-260)`() {
        val solver = BestSolutionSolver(hard)
        val ruledOutAtStart = solver.ruledOut

        repeat(20) { solver.step(100_000) }

        assertEquals(ruledOutAtStart, solver.ruledOut)
        assertEquals(SolutionSource.FAST_SOLVER, solver.source)
        assertFalse(solver.provenShortest)
        assertEquals(solver.solution!!.size, solver.bestLength)
    }

    @Test
    fun `a 5x5 is done once the fast answer is in, and not before`() {
        val solver = BestSolutionSolver(hard)

        assertFalse(solver.done)
        solver.step(10)

        assertTrue(solver.done)
    }

    @Test
    fun `a 5x5 with a kept best is done before any step and keeps the saved N`() {
        val kept = List(30) { move(1) }
        val solver = BestSolutionSolver(hard, ruledOut = 9, best = kept)

        assertTrue(solver.done)
        solver.step(100_000)

        assertEquals(kept, solver.solution)
        assertEquals(9, solver.ruledOut)
    }

    @Test
    fun `a resumed 5x5 with no answer gets the fast one and keeps the saved N`() {
        val solver = BestSolutionSolver(hard, ruledOut = 9)

        solver.step(100_000)

        assertTrue(solver.bestLength!! > 10)
        assertEquals(9, solver.ruledOut)
        assertTrue(solver.done)
    }

    @Test
    fun `a solved 5x5 is still proven with no moves`() {
        val solver = BestSolutionSolver(IntArray(25) { it })

        assertTrue(solver.step(10))

        assertEquals(0, solver.bestLength)
        assertTrue(solver.provenShortest)
        assertTrue(solver.done)
    }

    private val ticketBoard = intArrayOf(2, 15, 1, 0, 4, 5, 9, 8, 3, 7, 12, 6, 14, 11, 13, 10)

    private fun stepsToProve(solver: BestSolutionSolver): Int {
        var steps = 0
        while (!solver.step(1_000)) steps++
        return steps + 1
    }

    @Test
    fun `a short 4x4 board is proven long before the table is built (GH-282)`() {
        val state = BoardImpl(4).apply { restoreState(IntArray(16) { it }); shiftRight(0); shiftDown(1); shiftRight(2) }.boardArray

        val solver = BestSolutionSolver(state)

        assertTrue(stepsToProve(solver) < 100)
        assertEquals(3, solver.bestLength)
    }

    @Test
    fun `the table is not built in the step that gives the first answer (GH-282)`() {
        val solver = BestSolutionSolver(ticketBoard)

        solver.step(1_000)
        assertEquals(0, solver.patternStatesBuilt)
        assertNotNull(solver.solution)

        solver.step(1_000)
        assertTrue(solver.patternStatesBuilt > 0)
    }

    @Test
    fun `a long 4x4 board gets the table and is proven in a tenth of the steps without it (GH-282)`() {
        val solver = BestSolutionSolver(ticketBoard)

        // 2.1 M nodes with the table, 2.6 k steps of building it; the plain bound takes 34.5 k steps.
        assertTrue(stepsToProve(solver) < 8_000)
        assertEquals(11, solver.bestLength)
    }

    @Test
    fun `a 4x4 still runs the exact search`() {
        val solver = BestSolutionSolver(hard4)

        solver.step(1)
        val ruledOutAfterFirst = solver.ruledOut
        repeat(50) { solver.step(1_000) }

        assertTrue(solver.ruledOut > ruledOutAfterFirst)
        assertFalse(solver.done)
    }

    private fun move(amount: Int) = SolutionMove(isRow = true, index = 0, amount = amount)

    @Test
    fun `a seeded best skips the fast solver and is reported at once`() {
        val kept = List(30) { move(1) }
        val solver = BestSolutionSolver(hard, ruledOut = 9, best = kept)

        assertEquals(30, solver.bestLength)
        assertEquals(kept, solver.solution)
        assertFalse(solver.provenShortest)

        solver.step(10)

        assertEquals(kept, solver.solution)
        assertEquals(30, solver.progress(elapsedMs = 0).moves)
    }

    @Test
    fun `a seeded best is never replaced by a longer solution`() {
        val kept = List(2) { move(1) }
        val solver = BestSolutionSolver(twoMoves, ruledOut = -1, best = kept)

        solver.runToProven()

        assertEquals(kept, solver.solution)
        assertEquals(2, solver.bestLength)
    }

    @Test
    fun `an exact answer shorter than the seeded best replaces it`() {
        val solver = BestSolutionSolver(twoMoves, ruledOut = 0, best = List(9) { move(1) })

        solver.runToProven()

        assertEquals(2, solver.bestLength)
        assertEquals(2, solver.solution!!.size)
        assertTrue(solver.provenShortest)
    }

    @Test
    fun `a seeded best is proven once R reaches best minus one`() {
        val solver = BestSolutionSolver(twoMoves, ruledOut = 1, best = List(2) { move(1) })

        assertTrue(solver.step(1))
        assertTrue(solver.progress(elapsedMs = 0).provenShortest)
    }

    @Test
    fun `a 9x9 gets an unproven fast answer on the first step, and it solves the board (GH-225)`() {
        val side = 9
        // Row 0 and column 4 each shifted, so the answer isn't a single rotation.
        val board = IntArray(side * side) { it }
        board.rotate(isRow = true, index = 0, amount = 3, side)
        board.rotate(isRow = false, index = 4, amount = 2, side)
        val solver = BestSolutionSolver(board.copyOf())

        assertFalse(solver.step(10))

        val moves = solver.solution!!
        assertTrue(moves.isNotEmpty())
        assertFalse(solver.provenShortest)
        assertTrue(solver.done)
        assertEquals(SolutionSource.FAST_SOLVER, solver.source)
        moves.forEach { board.rotate(it.isRow, it.index, it.amount, side) }
        assertEquals(IntArray(side * side) { it }.toList(), board.toList())
    }

    /** Rotates a row right, or a column down, by [amount] cells. */
    private fun IntArray.rotate(isRow: Boolean, index: Int, amount: Int, side: Int) {
        val cells = IntArray(side) { if (isRow) index * side + it else it * side + index }
        val values = cells.map { this[it] }
        for (k in 0 until side) this[cells[(k + amount) % side]] = values[k]
    }
}

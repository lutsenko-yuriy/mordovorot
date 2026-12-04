package infrastructure.mordie

import domain.mordie.MordieSearchFactory
import domain.mordie.SearchProgress
import domain.mordie.SolutionMove
import domain.mordie.SolutionSource
import domain.mordie.start
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BackgroundMordieSearchTest {

    /** 3x3, needs 2 moves: row 0 rotated, then column 2 rotated. */
    private val twoMoves = intArrayOf(2, 0, 8, 3, 4, 1, 6, 7, 5)

    /** 5x5 reversed (an even permutation, so solvable) - its search ends after the fast answer (GH-260). */
    private val hard = IntArray(25) { 24 - it }

    /** 4x4 reversed - the exact search runs on it and doesn't finish within a test. */
    private val hard4 = IntArray(16) { 15 - it }

    /** runTest skips delays in virtual time, but the search runs on Dispatchers.Default, so wait in real time. */
    private fun realTime(block: suspend CoroutineScope.() -> Unit) = runTest {
        withContext(Dispatchers.Default) { block() }
    }

    @Test
    fun `a 3x3 search ends proven at the minimum`() = realTime {
        val search = BackgroundMordieSearch.Factory().start(twoMoves, ruledOut = -1)

        withTimeout(10_000) { while (!search.progress().provenShortest) delay(5) }

        assertEquals(2, search.progress().moves)
        assertEquals(2, search.progress().solution?.size)
    }

    @Test
    fun `elapsed time freezes once a solution exists`() = realTime {
        val search = BackgroundMordieSearch.Factory().start(twoMoves, ruledOut = -1)
        withTimeout(10_000) { while (!search.progress().provenShortest) delay(5) }
        val elapsed = search.progress().elapsedMs

        delay(50)

        assertEquals(elapsed, search.progress().elapsedMs)
    }

    @Test
    fun `a resumed search starts at the saved N`() {
        val search = BackgroundMordieSearch.Factory().start(hard, ruledOut = 9)

        assertTrue(search.progress().moves >= 9)
        search.cancel()
    }

    @Test
    fun `cancel stops the search`() = realTime {
        val search = BackgroundMordieSearch(hard4, ruledOut = -1)
        delay(50)

        search.cancel()
        val stopped = search.progress()
        withTimeout(5_000) { search.join() }
        delay(50)

        assertEquals(stopped, search.progress())
        assertFalse(stopped.provenShortest)
    }

    @Test
    fun `a 5x5 search has the fast answer at once but is never proven`() = realTime {
        val search = BackgroundMordieSearch(hard, ruledOut = -1)

        withTimeout(10_000) { while (!search.progress().found) delay(5) }
        val first = search.progress()
        delay(50)

        assertEquals(SolutionSource.FAST_SOLVER, first.source)
        assertFalse(first.provenShortest)
        assertEquals(first.elapsedMs, search.progress().elapsedMs)
        search.cancel()
    }

    @Test
    fun `a 5x5 search ends by itself after the fast answer (GH-260)`() = realTime {
        val seen = mutableListOf<SearchProgress>()
        val search = BackgroundMordieSearch(hard, ruledOut = -1, onSnapshot = { seen += it })

        withTimeout(10_000) { search.join() }

        val last = seen.last()
        assertTrue(last.found)
        assertFalse(last.provenShortest)
        assertEquals(SolutionSource.FAST_SOLVER, last.source)
        assertEquals(search.progress(), last)
    }

    @Test
    fun `a 5x5 search with a kept answer ends by itself and keeps it (GH-260)`() = realTime {
        val kept = List(30) { SolutionMove(isRow = true, index = 0, amount = 1) }
        val search = BackgroundMordieSearch(hard, ruledOut = 9, best = kept)

        withTimeout(10_000) { search.join() }

        assertEquals(kept, search.progress().solution)
        assertEquals(30, search.progress().moves)
    }

    @Test
    fun `the listener sees the proven snapshot with its solution`() = realTime {
        val seen = mutableListOf<SearchProgress>()
        val search = BackgroundMordieSearch(twoMoves, ruledOut = -1, onSnapshot = { seen += it })

        withTimeout(10_000) { search.join() }

        val last = seen.last()
        assertTrue(last.provenShortest)
        assertEquals(2, last.solution?.size)
        assertEquals(search.progress(), last)
    }

    @Test
    fun `the listener is not called after cancel settles`() = realTime {
        var calls = 0
        val search = BackgroundMordieSearch(hard4, ruledOut = -1, onSnapshot = { calls++ })
        delay(50)

        search.cancel()
        withTimeout(5_000) { search.join() }
        val settled = calls
        delay(50)

        assertEquals(settled, calls)
    }

    @Test
    fun `the NONE factory never searches`() {
        val search = MordieSearchFactory.NONE.start(twoMoves, ruledOut = 4)

        assertEquals(SearchProgress(moves = 4, found = false, elapsedMs = 0, solution = null), search.progress())
        search.cancel()
    }

    @Test
    fun `a seeded search is found from its first snapshot`() {
        val kept = List(30) { SolutionMove(isRow = true, index = 0, amount = 1) }
        val search = BackgroundMordieSearch.Factory().start(hard, ruledOut = 9, best = kept)

        val progress = search.progress()

        assertTrue(progress.found)
        assertEquals(30, progress.moves)
        assertEquals(kept, progress.solution)
        assertFalse(progress.provenShortest)
        search.cancel()
    }
}

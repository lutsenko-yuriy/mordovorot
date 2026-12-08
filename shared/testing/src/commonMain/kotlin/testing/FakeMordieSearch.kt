package testing

import domain.mordie.MordieSearch
import domain.mordie.MordieSearchFactory
import domain.mordie.SearchProgress
import domain.mordie.SolutionMove

/** A [MordieSearch] whose [progress] the test sets; records [cancel]. */
class FakeMordieSearch(val original: IntArray, val ruledOut: Int, val best: List<SolutionMove>? = null) : MordieSearch {

    var progress = best?.let { SearchProgress(it.size, found = true, elapsedMs = 0, solution = it, ruledOut = ruledOut, provenShortest = false) }
        ?: SearchProgress(moves = ruledOut.coerceAtLeast(0), found = false, elapsedMs = 0)
    var cancelled = false
        private set

    override fun progress() = progress
    override fun cancel() {
        cancelled = true
    }
}

/** Records every search it starts; [latest] is the one a test scripts. */
class FakeMordieSearchFactory : MordieSearchFactory {

    val started = mutableListOf<FakeMordieSearch>()
    val latest: FakeMordieSearch get() = started.last()

    override fun start(original: IntArray, ruledOut: Int, best: List<SolutionMove>?): MordieSearch =
        FakeMordieSearch(original.copyOf(), ruledOut, best).also { started += it }
}

/** Never searches: progress stays at the given `ruledOut`, never found. */
object InertMordieSearchFactory : MordieSearchFactory {
    override fun start(original: IntArray, ruledOut: Int, best: List<SolutionMove>?): MordieSearch = object : MordieSearch {
        private val progress = SearchProgress(moves = ruledOut, found = false, elapsedMs = 0)
        override fun progress() = progress
        override fun cancel() = Unit
    }
}

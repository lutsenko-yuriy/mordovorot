package application.viewmodel

/** What a result link says (GH-382): the sender solved a speedrun of [variant] in [seconds] whole seconds (what `Solved!` shows)
 *  with [moves] moves. */
data class SharedResult(val variant: SpeedrunVariant, val seconds: Long, val moves: Int) {
    /** The time as the clock shows it, `mm:ss`. */
    val time: String get() = SpeedrunTime.format(seconds * 1000)
}

/** A solved speedrun as a result link needs it: the board it [start]ed from and its [result]. */
class SolvedRun(val start: IntArray, val result: SharedResult)

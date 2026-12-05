package application.viewmodel

/** The two ways to play a speedrun (GH-381): [HIDDEN] keeps the board covered until the run starts. [wire] is
 *  `speedrun_variant`'s value. */
enum class SpeedrunVariant(val wire: String) { STANDARD("standard"), HIDDEN("hidden") }

/** The session's speedrun mode (GH-380) and its current run. One per session, like [SolutionScreen]; [on] starts as
 *  the remembered mode. [countsCursorSteps] is false where there is no keyboard to step the selection with. */
class Speedrun(on: Boolean = false, internal val countsCursorSteps: Boolean = true, variant: SpeedrunVariant = SpeedrunVariant.STANDARD) {
    var on: Boolean = on
        internal set
    var variant: SpeedrunVariant = variant
        internal set
    internal var run = SpeedrunRun()
}

/** One speedrun (GH-380): the clock waits for the first input, never pauses, and a solve freezes it. */
internal class SpeedrunRun {
    var startedAt: Long? = null
        private set
    private var solvedAt: Long? = null

    /** Shifts made, a drag counting each step. */
    var shifts = 0

    /** Selection moves made with keys. */
    var cursorSteps = 0

    val running: Boolean get() = startedAt != null && solvedAt == null
    val solved: Boolean get() = solvedAt != null

    /** Starts the clock; returns whether this call did. */
    fun start(now: Long): Boolean {
        if (startedAt != null) return false
        startedAt = now
        return true
    }

    fun solve(now: Long) {
        solvedAt = now
    }

    fun elapsedMs(now: Long): Long = startedAt?.let { ((solvedAt ?: now) - it).coerceAtLeast(0) } ?: 0
}

package application.viewmodel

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

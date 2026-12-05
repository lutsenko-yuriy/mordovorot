package application.viewmodel

/** What a view draws of a speedrun (GH-380). [startedAt] is `null` until the first input, [solvedMs] until the solve;
 *  [cursorSteps] is `null` where they aren't counted. */
data class SpeedrunState(
    val startedAt: Long?,
    val solvedMs: Long?,
    val moves: Int,
    val shifts: Int,
    val cursorSteps: Int?,
    val variant: SpeedrunVariant,
) {
    val solved: Boolean get() = solvedMs != null

    /** The time on the clock at [now]. */
    fun elapsedMs(now: Long): Long = solvedMs ?: startedAt?.let { (now - it).coerceAtLeast(0) } ?: 0
}

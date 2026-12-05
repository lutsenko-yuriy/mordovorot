package application.viewmodel

/** A speedrun's time (GH-380): whole seconds, floored, which the clock, the stats and `duration_seconds` all show. */
object SpeedrunTime {
    fun seconds(ms: Long): Long = ms / 1000

    /** `mm:ss`; minutes past 59 keep growing (`75:03`). */
    fun format(ms: Long): String {
        val seconds = seconds(ms)
        return "${twoDigits(seconds / 60)}:${twoDigits(seconds % 60)}"
    }

    private fun twoDigits(value: Long) = value.toString().padStart(2, '0')
}

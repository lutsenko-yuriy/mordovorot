package application.viewmodel

/** What speedrun mode can bring the normal game back by (GH-380). */
sealed interface ReturnPoint {
    /** The save [name] holds the game as it is. */
    data class Saved(val name: String) : ReturnPoint
    /** There is no game worth bringing back: untouched, solved or given up. */
    data object None : ReturnPoint
    /** The game couldn't be written. */
    data object Failed : ReturnPoint
}

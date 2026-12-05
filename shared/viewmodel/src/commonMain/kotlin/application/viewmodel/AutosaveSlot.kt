package application.viewmodel

/** The slot an autosave writes (GH-338): one per tile label scheme and board size, named like `Autosave_letter_pairs_9x9`
 *  in every language. A hand-typed Save name equal to a slot overwrites it. */
object AutosaveSlot {
    private const val PREFIX = "Autosave_"

    fun nameFor(labels: TileLabels, side: Int): String = "$PREFIX${labels.wireName}_${side}x$side"

    fun isAutosave(name: String): Boolean = name.startsWith(PREFIX)
}

/** What [GameViewModel.autosave] did: nothing to save, wrote the slot, or could not write it. */
enum class AutosaveResult { SKIPPED, SAVED, FAILED }

/** What speedrun mode can bring the normal game back by (GH-380). */
sealed interface ReturnPoint {
    /** The save [name] holds the game as it is. */
    data class Saved(val name: String) : ReturnPoint
    /** There is no game worth bringing back: untouched, solved or given up. */
    data object Nothing : ReturnPoint
    /** The game couldn't be written. */
    data object Failed : ReturnPoint
}

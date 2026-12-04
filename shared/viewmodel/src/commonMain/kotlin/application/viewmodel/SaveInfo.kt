package application.viewmodel

import texts.texts

/** A save's name plus its board size (GH-44 WU4) - every save-listing surface (startup restore
 *  prompts, the mid-game Load dialog/command) shows both, so a player can tell at a glance
 *  what size loading a save will resize the board to (WU5). [squareSide] is
 *  `null` when it couldn't be determined (a corrupted or unreadable save) - callers show the
 *  name alone rather than failing the whole listing over one bad entry. */
data class SaveInfo(
    val name: String,
    val squareSide: Int?,
    /** `false` when no sequence of shifts can solve the saved board (GH-74). An unreadable save
     *  stays `true` - unmarked, same "degrade, don't fail" rule as a `null` [squareSide]. */
    val solvable: Boolean = true,
)

/** `"name (NxN)"`, or just `"name"` when [SaveInfo.squareSide] is unknown. */
fun SaveInfo.displayWithSize(): String = if (squareSide != null) "$name (${texts().boardSize(squareSide)})" else name

/** Appended by [display] to a save that can't be solved; `load` strips it back off (GH-74). */
val UNSOLVABLE_MARK: String get() = texts().page.unsolvable

/** [displayWithSize] plus the [UNSOLVABLE_MARK] when the save can't be solved (GH-74). */
fun SaveInfo.display(): String = if (solvable) displayWithSize() else "${displayWithSize()} $UNSOLVABLE_MARK"

/** `corrupted` (no size: the save couldn't be read), `unsolvable` or `ok`: the `save_state` property
 *  of `screen_delete_save_dialog` and `save_deleted` (GH-251). */
fun SaveInfo.analyticsState(): String = when {
    squareSide == null -> "corrupted"
    !solvable -> "unsolvable"
    else -> "ok"
}

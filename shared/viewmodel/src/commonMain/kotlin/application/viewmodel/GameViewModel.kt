package application.viewmodel

import texts.Language

import kotlinx.coroutines.channels.ReceiveChannel

/** The platform-independent viewModel surface (GH-41, split out of GH-42's `ViewModel`) -
 *  shift (one step, or several with `shiftRow`/`shiftColumn`)/new game/save/load plus the
 *  read-only query surface (`listSaves`/`saveExists`/`currentSaveName`/`hasUnsavedProgress`/
 *  `isSolved`/`boardState`/`squareSide`) a View needs to render/re-render. */
interface GameViewModel {

    /** The UI interactions this viewModel is waiting on, in emission order (GH-42 WU2). Exactly
     *  one consumer - the View that owns this viewModel's session, draining it in a coroutine
     *  alongside its own event loop. See [UiRequestChannel.ask]. */
    val uiRequests: ReceiveChannel<UiRequest<*>>

    /** [source] is what made the shift (GH-101, GH-110), `null` for a click. */
    fun shiftLeft(row: Int, source: ShiftSource? = null)
    fun shiftRight(row: Int, source: ShiftSource? = null)

    fun shiftUp(col: Int, source: ShiftSource? = null)
    fun shiftDown(col: Int, source: ShiftSource? = null)

    /** Shifts [row] by [steps] tiles, right when positive (GH-110, a drag): `|steps|` shifts, one
     *  move, with the board checked for solved only once it lands. Zero steps does nothing. */
    fun shiftRow(row: Int, steps: Int, source: ShiftSource? = null)

    /** [shiftRow] for a column, down when [steps] is positive. */
    fun shiftColumn(col: Int, steps: Int, source: ShiftSource? = null)

    /** Starts a fresh shuffled game at [size] (GH-44) - throws (matching `shiftLeft`'s
     *  "Incorrect row" contract) and tracks nothing if [size] is out of range, otherwise tracks
     *  `new_game_size_selected {size, trigger}`. [trigger] is `"startup_prompt"`, `"toolbar"`
     *  (`[ New ]` -> size-picker dialog), or `"unsolvable_save"` - see docs/ANALYTICS_EVENTS.md. */
    fun newGame(size: Int, trigger: String)

    /** Starts a fresh game on [arrangement] (GH-243, a share link's board): 0 moves, a new Mordie
     *  race, and tracks nothing. Throws, changing nothing, unless it is a valid, solvable board.
     *  [sender] is the progress the link carries (GH-272): Mordie opens by telling it.
     *  [tutorial] (GH-288) marks the first-launch tutorial's game: its `board_solved` and
     *  `mordie_solution_found` say so, until the next new game, load or repair. It also lets
     *  [restoreOnStartup] run again (GH-289), as the tutorial replaces the startup and a replay comes after one. */
    fun newGameFrom(arrangement: IntArray, sender: SharedProgress? = null, tutorial: Boolean = false)

    /** Returns whether the save actually succeeded. `suspend` (GH-42): asks the
     *  View for confirmation/messages instead of returning synchronously. */
    suspend fun saveGame(name: String): Boolean

    /** Writes the game to its [AutosaveSlot] when it has unsaved shifts (GH-338): silent, the current save name
     *  untouched, and a success clears [hasUnsavedProgress]. [trigger] is `page_left`, `update`, `shared_link`,
     *  `tutorial_replay` or `speedrun`. A solved board, the solution screen and the tutorial are [AutosaveResult.SKIPPED].
     *  Not `suspend`, so a page can call it from `beforeunload`. */
    fun autosave(trigger: String): AutosaveResult
    /** Whether a save was restored, a repaired one included (GH-277). */
    suspend fun loadGame(name: String): Boolean

    /** Deletes [save] and tracks `save_deleted` (GH-251); [trigger] is `command` or
     *  `startup_prompt`. Deleting the current save clears [currentSaveName]; the board, moves and
     *  [hasUnsavedProgress] are untouched. Unlike [saveGame] and [loadGame] it is not `suspend`
     *  and raises no [UiRequest], so a View may call it while answering `ConfirmRestore` or
     *  `ChooseSaveToRestore`; the View shows the outcome itself. */
    fun deleteSave(save: SaveInfo, trigger: String): DeleteResult

    /** Saves with their board size (GH-44 WU4), sorted by name; empty when nothing has been
     *  saved yet, or on a storage error - lets the mouse-driven Load dialog (GH-3) show what's
     *  available without exposing storage errors to the UI layer. A save whose size couldn't be
     *  read has a `null` [SaveInfo.squareSide] rather than being dropped from the list. */
    fun listSaves(): List<SaveInfo>

    /** Whether a save named [name] already exists. Backs the mouse-driven Save dialog's
     *  overwrite warning (GH-3); degrades to `false` on a storage error, same non-throwing
     *  discipline as [listSaves]. */
    fun saveExists(name: String): Boolean

    /** The name the current game was last loaded from or saved to - the Save dialog's prefill
     *  (GH-99); `null` after a new game or at launch. */
    fun currentSaveName(): String?

    /** Whether the game has shifts no save holds yet (GH-110) - backs the web's leave-site
     *  prompt; see [UnsavedProgress]. */
    fun hasUnsavedProgress(): Boolean

    /** Whether the board is currently solved - lets a View show the
     *  Congratulations screen and disable the shift arrows. */
    fun isSolved(): Boolean

    /** Offers to restore a previous save at startup (0/1/2+ saves) before play begins. Public so
     *  the View can run it before play starts (GH-3). */
    suspend fun restoreOnStartup()

    /** Current board tile values (0-based, GH-10 dialect) - lets a View render/re-render after
     *  every command or click. */
    fun boardState(): IntArray

    /** The board's square side (rows == columns), paired with [boardState] for layout. */
    fun squareSide(): Int

    /** Moves made this game (GH-62) - see [domain.board_model.BoardModel.moveCount]. */
    fun moveCount(): Int

    /** What Mordie says now, without the `Mordie:` prefix (GH-83); `null` for an empty
     *  stretch or a solved board. */
    fun mordieLine(): String?

    /** Mordie's ending for the solved title (GH-83); `null` when Mordie has no result, and the
     *  view falls back to `Congratulations`. */
    fun mordieEnding(): String?

    /** The row above the toolbar (GH-126) - see [GiveUpButton]. */
    fun giveUpButton(): GiveUpButton

    /** The toolbar's `[ Restart ]` (GH-349) - see [RestartButton]. */
    fun restartButton(): RestartButton

    /** The moves a restart would discard (GH-349): those made since the game's start, which `game_restarted.move_count` and
     *  `screen_restart_save_dialog.move_count` report. */
    fun restartMoves(): Int

    /** Puts the game back to its starting arrangement, same size, labels and save name (GH-349), when
     *  [restartButton] is [RestartButton.LIVE]; otherwise does nothing. [openedFrom] is `button` or
     *  `shortcut`, [saveChoice] `not_asked`, `dont_save` or `saved`: the view asks about the save first. */
    fun restartGame(openedFrom: String, saveChoice: String)

    /** Gives up for Mordie's solution once the player has confirmed, when [giveUpButton] is
     *  [GiveUpButton.GIVE_UP]: tracks `game_given_up` and opens the solution screen on the
     *  original arrangement, discarding the player's moves. Otherwise does nothing. */
    fun giveUp()

    /** Opens the solution screen after a win, when [giveUpButton] is
     *  [GiveUpButton.MORDIES_SOLUTION]; otherwise does nothing. */
    fun showSolution()

    /** The solution screen to draw (GH-126); `null` off it. On it, [boardState] is the replay's,
     *  [mordieLine] says how many moves Mordie made, and shifts do nothing. */
    fun solution(): SolutionState?

    /** The solution screen's Next: applies one shift and returns it, for a view to animate;
     *  `null` at the end or off the screen. */
    fun replayNext(): SolutionStep?

    /** The solution screen's Prev: undoes one shift and returns the shift that did so; `null`
     *  at the start or off the screen. */
    fun replayPrevious(): SolutionStep?

    /** The solution screen's Restart: back to the original arrangement; nothing off the screen. */
    fun replayRestart()

    /** How the current game's tiles are labelled (GH-139): its save's, else the preference's. */
    fun tileLabels(): TileLabels

    /** Shows [labels] for this game only (a share link's, GH-267): the preference is untouched, the
     *  next new game goes back to it, and nothing is tracked. */
    fun useSharedLabels(labels: TileLabels)

    /** Tracks `screen_labels_dialog` as the Tile labels dialog opens; [openedFrom] is `toolbar`
     *  or `shortcut`. */
    fun tileLabelsDialogOpened(openedFrom: String)

    /** Tracks `screen_alphabet_hint_dialog` as the alphabet hint opens (GH-332); [openedFrom] is `button` or `shortcut`. */
    fun alphabetHintOpened(openedFrom: String)

    /** The Tile labels dialog's OK: relabels and remembers [labels] as the preference, tracking
     *  `tile_labels_changed`. Does nothing when [labels] is already shown. */
    fun changeTileLabels(labels: TileLabels)

    /** The board Mordie started from, which a share link names (GH-243); `null` when Mordie sits the game out
     *  (an old save, a repaired board). */
    fun startingBoard(): IntArray?

    /** What a share link can say about the game now (GH-272): solving, solved or gave up, with its move count;
     *  `null` at 0 moves, when there is nothing to tell. */
    fun sharedProgress(): SharedProgress?

    /** Tracks `screen_controls_dialog` as the Controls dialog opens (GH-170); [openedFrom] is
     *  `toolbar` or `shortcut`. */
    fun controlsDialogOpened(openedFrom: String)

    /** The session's language (GH-275). */
    fun language(): Language

    /** The language picker's pick (GH-275): switches `texts()` and remembers [language] as the preference, tracking
     *  `language_changed`; [control] is `dropdown` or `toggles`. Does nothing when [language] is already the one. */
    fun changeLanguage(language: Language, control: String)

    /** The speedrun to draw (GH-380); `null` off the mode. In it Mordie sits out, [autosave] is
     *  [AutosaveResult.SKIPPED], nothing is unsaved, [restartGame] tracks no `game_restarted`, and a solved run takes
     *  no more shifts. A hidden run (GH-381) has no Restart. */
    fun speedrun(): SpeedrunState?

    /** Before the mode is switched on: what brings the normal game back afterwards, writing the autosave slot
     *  (`autosave_written`, trigger `speedrun`) when nothing holds the game yet. */
    fun keepReturnPoint(): ReturnPoint

    /** Switches to [variant] of the mode, `null` being Normal, tracking `speedrun_mode_changed` ([trigger] `mode_picker`
     *  or `shared_link`); does nothing when the session is already there. Any switch drops a started run. The board stays:
     *  the caller starts or returns to a game, after switching, as Mordie joins or sits out a game as it begins. */
    fun switchSpeedrun(variant: SpeedrunVariant?, trigger: String)

    /** Back to the normal game saved as [name] after switching the mode off: a load with no `load_command_used`, which
     *  says `Back to your game.` [saveName] is the current save name it had as it was left (the view keeps it, a
     *  reload included), which it takes back from an autosave slot. Returns whether it was restored. */
    suspend fun returnFromSpeedrun(name: String, saveName: String?): Boolean

    /** The solved speedrun for a result link (GH-382): the arrangement it started from and its result; `null` unless a
     *  speedrun is solved. (A speedrun has no [startingBoard]: Mordie sits it out.) */
    fun solvedRun(): SolvedRun?

    /** Starts a shared race on [arrangement] in [variant] (GH-382): drops a started run as `speedrun_abandoned` (trigger
     *  `shared_link`), switches to [variant] (`speedrun_mode_changed`, trigger `shared_link`, `from_shared_result` true),
     *  then starts the game as [newGameFrom] does, a hidden board covered. Throws, changing nothing, unless it is a
     *  solvable board. */
    fun startSharedSpeedrun(arrangement: IntArray, variant: SpeedrunVariant)

    /** Uncovers a hidden speedrun's board (GH-381), starting its clock; counts no move or cursor step. Until then the
     *  board takes no shift, [cursorStep] or [tileSelected]. Does nothing on a board that isn't covered. */
    fun revealSpeedrun()

    /** A key moved the selection: starts a speedrun's clock and counts the step. */
    fun cursorStep()

    /** A tile was pressed to select it: starts a speedrun's clock, without counting a cursor step. */
    fun tileSelected()
}

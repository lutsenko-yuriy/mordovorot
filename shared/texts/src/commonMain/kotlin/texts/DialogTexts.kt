package texts

/** Dialog titles, messages, buttons and accessible names. */
interface DialogTexts {
    val sizeTitle: String
    val saveTitle: String
    val loadTitle: String
    val restoreTitle: String
    fun deleteTitle(name: String): String
    val unsolvableTitle: String
    val labelsTitle: String
    val giveUpTitle: String
    val controlsTitle: String

    /** The alphabet hint's title by alphabet (GH-332). */
    val alphabetLatin: String
    val alphabetCyrillic: String
    val alphabetGreek: String
    val alphabetPrereform: String
    val linkRejectedTitle: String
    val openSharedTitle: String
    fun sharedLabelsTitle(labels: String): String
    val shareTitle: String
    val shareResultTitle: String
    val updateTitle: String
    /** The Install dialog (GH-360): its title is [PageTexts.footerInstall]'s wording. */
    val installTitle: String
    /** Add to the Home Screen, on an iPhone or iPad. */
    val installStepsPhone: String
    /** Add to the Dock, on a Mac. */
    val installStepsMac: String
    /** The installed game starts with no saves, and how to take one across. */
    val installSaves: String
    val replaySaveTitle: String

    /** Speedrun mode (GH-380): the explanation and its button, and the save question's message under [replaySaveTitle]. */
    val speedrunTitle: String
    val speedrunMessage: String
    val speedrunStart: String
    val speedrunSaveMessage: String
    /** The hidden start's explanation (GH-381), under [speedrunStart]'s button too. */
    val speedrunHiddenTitle: String
    val speedrunHiddenMessage: String
    /** The line naming a shared result (GH-382), above the explanation: a friend's [side] x [side] board, [time] as the clock shows it and [moves]. */
    fun speedrunSharedResult(side: Int, time: String, moves: Int): String

    /** A solved speedrun's stats: the dialog's title and its rows' names. */
    val speedrunStatsTitle: String
    val speedrunTime: String
    val speedrunMoves: String
    val speedrunShifts: String
    val speedrunCursorSteps: String

    val veryLargeTitle: String
    val veryLargeWarning: String

    val cancel: String
    val ok: String
    val save: String
    val dontSave: String
    val delete: String
    val close: String
    val open: String
    val update: String
    val yes: String
    val no: String
    val newGame: String
    val repairAndLoad: String
    val copyLink: String
    val copied: String

    val noSaves: String
    val deleteMessage: String
    val openSharedMessage: String
    val updateMessage: String
    val sharedLabelsMessage: String
    val replaySaveMessage: String
    /** The same question before a restart (GH-349); its title is [replaySaveTitle]. */
    val restartSaveMessage: String
    fun overwriteWarning(name: String): String

    /** The Share dialog's note, the link starting from the same board or from the board as it is now. */
    fun shareNoteSame(side: Int): String
    fun shareNoteNow(side: Int): String
    /** The result Share dialog's note (GH-382): the link races [time] on the same [side] x [side] board, in the standard or the hidden start. */
    fun shareResultNote(side: Int, time: String): String
    fun shareResultNoteHidden(side: Int, time: String): String
    fun shareLabels(labels: String): String
    val shareProgress: String
    fun shareProgressSolving(moves: Int): String
    fun shareProgressSolved(moves: Int): String
    val shareProgressGaveUp: String
    fun shareProgressGaveUpAfter(moves: Int): String

    /** A Load row's trash button. */
    fun deleteName(name: String): String

    val saveNameName: String
    val shareLinkName: String
    val tileLabelsName: String
    val keyboardKeysName: String
}

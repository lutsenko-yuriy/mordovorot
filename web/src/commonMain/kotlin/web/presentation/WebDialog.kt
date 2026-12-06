package web.presentation

import texts.texts
import application.viewmodel.KeyboardLayout
import application.viewmodel.SharedProgress
import application.viewmodel.SharedResult
import application.viewmodel.SpeedrunVariant
import application.viewmodel.TileLabelGroup
import application.viewmodel.TileLabels
import web.presentation.a11y.Announcements
import web.infrastructure.contracts.InstallDevice
import web.presentation.qr.QrCode

/** The modal dialog open over the board. */
sealed interface WebDialog {
    /** The new-game size picker, with Cancel; [current] is the board's side. [veryLarge] are the
     *  sizes offered in their own warned section (GH-207). */
    data class Size(val sizes: List<Int>, val current: Int, val veryLarge: List<Int> = emptyList()) : WebDialog

    /** The name being typed, with the overwrite warning when a save by that name exists. */
    data class Save(val name: String, val warning: String?) : WebDialog

    /** The toolbar's Load, or with [restore] the startup offer to restore one of [saves]. [focus] is
     *  where it opens when not on the first save, and [message] a line above the list: both set when
     *  it is shown again after a delete (GH-251). */
    data class Load(val restore: Boolean, val saves: List<SaveEntry>, val focus: Focus? = null, val message: String? = null) : WebDialog

    /** The confirmation before deleting the save [name] (GH-251): Cancel, where focus starts, or Delete. */
    data class DeleteSave(val name: String) : WebDialog

    /** A save no sequence of shifts solves: Repair & load or New game, and no Exit. */
    data class Unsolvable(val message: String) : WebDialog

    /** The give-up confirmation (GH-126): Yes or No. */
    data object GiveUp : WebDialog

    /** The tile labels picker (GH-139): [selected] is marked until Cancel or OK. [message] says why
     *  a load opened it (GH-160). Only the [open] group lists its schemes (GH-323); the mark can be in another. */
    data class Labels(
        val options: List<LabelOption>,
        val selected: TileLabels,
        val message: String? = null,
        val open: TileLabelGroup = TileLabelGroup.of(selected),
        /** The row that doesn't fit the board and was pressed or reached by an arrow (GH-343): its limit shows over it. Never marked. */
        val tip: TileLabels? = null,
    ) : WebDialog {
        /** The preview strip: the marked scheme's first labels, the same on every board (GH-323). */
        val preview: List<String> get() = selected.sampleRow(PREVIEW_LENGTH)

        /** A group header's name for screen readers: the group's title, and for a closed group that holds the mark, which scheme
         *  is marked too, since the preview strip is hidden from readers and a closed group lists no rows. */
        fun headerName(group: TileLabelGroup): String =
            if (group != open && TileLabelGroup.of(selected) == group) texts().page.labelGroupMarked(group.title, group.rowTitle(selected)) else group.title

        /** The [open] group's options, in order. */
        val openOptions: List<LabelOption> get() = open.schemes.mapNotNull { scheme -> options.firstOrNull { it.labels == scheme } }
    }

    /** The Controls dialog (GH-171): [layout] is marked until Cancel or OK; [keyList]
     *  names the marked layout's keys. */
    data class Controls(val layout: KeyboardLayout, val keyList: List<String>) : WebDialog

    /** The Share dialog (GH-243): the [link] to a [side] x [side] board - the one Mordie started from when
     *  [startKnown], else the board as it is; [qr] is the link as a code, `null` when too long for one. */
    data class Share(
        val link: String,
        val side: Int,
        val startKnown: Boolean,
        val qr: QrCode?,
        val copied: Boolean = false,
        /** The scheme shown on the board, which the link carries when [includeLabels] is on (GH-267). */
        val labels: TileLabels = TileLabels.DEFAULT,
        val includeLabels: Boolean = false,
        /** What the sender's game says now, which the link carries when [includeProgress] is on; `null` at 0 moves (GH-272). */
        val progress: SharedProgress? = null,
        val includeProgress: Boolean = false,
        /** A solved speedrun's result, which the link carries and which stands in for the toggles (GH-382); `null` off `Solved!`. */
        val result: SharedResult? = null,
    ) : WebDialog {
        /** The toggles are shown: a result link carries the board and the result alone. */
        val hasToggles: Boolean get() = result == null

        /** The toggle's text, which also names it for readers. */
        val labelsToggle: String get() = texts().dialogs.shareLabels(labels.title)

        /** The progress toggle's text: what it would send. */
        val progressToggle: String get() = with(texts().dialogs) {
            when (progress) {
                null -> shareProgress
                is SharedProgress.Solving -> shareProgressSolving(progress.moves)
                is SharedProgress.Solved -> shareProgressSolved(progress.moves)
                is SharedProgress.GaveUp -> progress.moves.let { if (it == null) shareProgressGaveUp else shareProgressGaveUpAfter(it) }
            }
        }

        /** The progress toggle can be flipped: there is progress to send. */
        val progressAvailable: Boolean get() = progress != null

        val note: String get() = with(texts().dialogs) {
            when {
                result == null -> if (startKnown) shareNoteSame(side) else shareNoteNow(side)
                result.variant == SpeedrunVariant.HIDDEN -> shareResultNoteHidden(side, result.time)
                else -> shareResultNote(side, result.time)
            }
        }
    }

    /** A share link's board can't be opened (GH-243): [message] says why; OK. */
    data class LinkRejected(val message: String) : WebDialog

    /** A share link's [side] x [side] board would replace a game with unsaved moves (GH-243): Cancel or Open. */
    data class OpenShared(val side: Int) : WebDialog

    /** A share link's tile labels differ from the player's own (GH-267): Yes shows the sender's [labels] for this
     *  game only, No keeps the player's. [labels] are previewed behind the dialog. */
    data class SharedLabels(val labels: TileLabels) : WebDialog {
        val message: String get() = texts().dialogs.sharedLabelsMessage
    }

    /** The question before the tutorial replaces a game with unsaved progress (GH-289): Save, Don't save or Cancel, where focus starts. */
    data object ReplaySave : WebDialog {
        val message: String get() = texts().dialogs.replaySaveMessage
    }

    /** The question before a restart replaces a game with moves (GH-349): the same Cancel, Don't save and Save as [ReplaySave], worded for the restart. */
    data object RestartSave : WebDialog {
        val message: String get() = texts().dialogs.restartSaveMessage
    }

    /** The explanation of a speedrun in [variant] (GH-380, GH-381), every time the mode picker asks for it: Cancel or Start speedrun, where focus starts.
     *  A link's [shared] result adds the line naming it, for its [side] (GH-382). */
    data class Speedrun(val variant: SpeedrunVariant, val shared: SharedResult? = null, val side: Int = 0) : WebDialog {
        /** The line about a friend's result, above the explanation; `null` off a result link. */
        val friendLine: String? get() = shared?.let { texts().dialogs.speedrunSharedResult(side, it.time, it.moves) }
        val message: String get() = with(texts().dialogs) { if (variant == SpeedrunVariant.HIDDEN) speedrunHiddenMessage else speedrunMessage }
    }

    /** The question before a speedrun replaces a game the autosave could not keep (GH-380): Cancel, Don't save or Save, where focus starts. */
    data object SpeedrunSave : WebDialog {
        val message: String get() = texts().dialogs.speedrunSaveMessage
    }

    /** A solved speedrun's stats (GH-380): New, where focus starts, Share (GH-382) or Close. [cursorSteps] is `null` where there is no selection to step.
     *  Back from the Share dialog, focus starts on [focus]. */
    data class SpeedrunStats(val time: String, val moves: Int, val shifts: Int, val cursorSteps: Int?, val focus: Focus = Focus.DialogOk) : WebDialog {
        /** The dialog's rows, each a name and its value. */
        val rows: List<Pair<String, String>> get() = with(texts().dialogs) {
            listOfNotNull(speedrunTime to time, speedrunMoves to "$moves", speedrunShifts to "$shifts", cursorSteps?.let { speedrunCursorSteps to "$it" })
        }
    }

    /** The confirmation before updating with unsaved progress (GH-262): Cancel, where focus starts, or Update. */
    data object Update : WebDialog

    /** The Safari steps for installing the game (GH-360), worded for [device]; Close. */
    data class Install(val device: InstallDevice) : WebDialog

    /** The alphabet hint (GH-332): [hint]'s whole alphabet, the letters in use outlined and the rest greyed; OK. */
    data class AlphabetHint(val hint: application.viewmodel.AlphabetHint) : WebDialog {
        /** The alphabet's name, which titles the dialog. */
        val alphabetTitle: String get() = with(texts().dialogs) {
            when (hint.group) {
                TileLabelGroup.CYRILLIC -> alphabetCyrillic
                TileLabelGroup.GREEK -> alphabetGreek
                TileLabelGroup.PREREFORM -> alphabetPrereform
                else -> alphabetLatin
            }
        }

        /** Whether the letter at [index] is in use on the board. */
        fun inUse(index: Int): Boolean = index < hint.used

        /** The letter at [index] as a reader says it: as Read board does, and a greyed one marked as not on the board. */
        fun letterName(index: Int): String =
            Announcements.spoken(hint.letters[index]).let { if (inUse(index)) it else texts().reader.notOnBoard(it) }
    }
}

/** `[ Hint ]`'s state (GH-332): [DIMMED] is shown but does nothing. */
enum class AlphabetHintButton { HIDDEN, DIMMED, LIVE }

/** A save as a Load row: its [label] is `name (NxN)`, with the unsolvable mark when it applies. */
data class SaveEntry(val name: String, val label: String) {
    /** What its trash button is called (GH-251). */
    val deleteName: String get() = texts().dialogs.deleteName(name)
}

/** How many labels the Labels dialog's preview strip shows (GH-323). */
const val PREVIEW_LENGTH = 3

/** A Labels row: a scheme and its [title]; when it doesn't fit the board (GH-160) [limit] says the
 *  largest side it labels, and the row is not [available]. */
data class LabelOption(val labels: TileLabels, val title: String, val limit: String? = null) {
    val available: Boolean get() = limit == null
}

/** The answer to a solved speedrun's stats (GH-382): New opens the size picker, Share the result's Share dialog, Close leaves the board. */
enum class StatsChoice { NEW, SHARE, CLOSE }

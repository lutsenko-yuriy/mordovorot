package web.presentation

import application.viewmodel.BoardKey
import application.viewmodel.Direction
import application.viewmodel.KeyScheme
import application.viewmodel.KeyboardLayout
import application.viewmodel.SolutionKey

/** The toolbar's buttons and their digits (ADR-0003). A speedrun keeps only those [inSpeedrun] (GH-380), and Restart. */
enum class ToolbarButton(val digit: Int, val inSpeedrun: Boolean = false) {
    NEW(1, inSpeedrun = true), SAVE(2), LOAD(3), LABELS(4, inSpeedrun = true), GIVE_UP_ROW(5), CONTROLS(6), SHARE(7), ALPHABET_HINT(8), TUTORIAL(9)
}

/** The kind of control a key is pressed on, where it has its own use for keys: [BUTTON] is a button or a link. */
enum class KeyTarget { OTHER, BUTTON, SELECT }

/** A key pressed outside a dialog. [modified] is with Ctrl, Alt or Meta, or part of an IME composition. */
data class KeyPress(val key: String, val modified: Boolean = false, val repeat: Boolean = false, val code: String = "", val target: KeyTarget = KeyTarget.OTHER)

/** What a key does on the page (GH-171). */
sealed interface PageKey {
    data class Digit(val button: ToolbarButton) : PageKey
    data class Board(val key: BoardKey) : PageKey
    data class Solution(val key: SolutionKey) : PageKey
    data object ReadBoard : PageKey
    /** R (GH-349): the toolbar's Restart. */
    data object Restart : PageKey
}

internal object WebKeys {

    private val ARROWS = mapOf("ArrowUp" to Direction.UP, "ArrowDown" to Direction.DOWN, "ArrowLeft" to Direction.LEFT, "ArrowRight" to Direction.RIGHT)

    /** [onBoard]: the board is in play and has focus; [onSolution]: the solution screen's has. A held
     *  digit, Space or Enter is one press; a held board or solution direction repeats. */
    fun pageKey(press: KeyPress, computer: Boolean, layout: KeyboardLayout = KeyboardLayout.DEFAULT, onBoard: Boolean = false, onSolution: Boolean = false): PageKey? {
        if (press.modified) return null
        if (onBoard && computer) {
            KeyScheme.boardKey(letterOf(press), ARROWS[press.key], layout)?.let { return PageKey.Board(it) }
        }
        val enter = press.key == "Enter"
        if (onSolution && computer && !(press.repeat && (enter || press.key == " "))) {
            KeyScheme.solutionKey(letterOf(press), ARROWS[press.key], enter)?.let { return PageKey.Solution(it) }
        }
        if (press.repeat) return null
        if (press.key == "0" && computer) return PageKey.ReadBoard
        if (computer && letterOf(press)?.lowercaseChar() == KeyScheme.RESTART_LETTER) return PageKey.Restart
        return ToolbarButton.entries.firstOrNull { it.digit.toString() == press.key && live(it, computer) }?.let { PageKey.Digit(it) }
    }

    /** Whether [press] uncovers a hidden run's board (GH-381): any key but those the system, the browser or a focused control uses, and the
     *  digits of the buttons a speedrun keeps. A held key never does. */
    fun reveals(press: KeyPress): Boolean = !press.modified && !press.repeat && press.key !in KEPT_KEYS && !KEPT_FAMILIES.matches(press.key) &&
        ToolbarButton.entries.none { it.inSpeedrun && it.digit.toString() == press.key } && when (press.target) {
            KeyTarget.OTHER -> true
            KeyTarget.BUTTON -> press.key != "Enter" && press.key != " "
            KeyTarget.SELECT -> false
        }

    private val KEPT_KEYS = setOf("Tab", "Escape", "Shift", "Control", "Alt", "AltGraph", "Meta", "OS", "CapsLock", "NumLock", "ScrollLock", "Fn", "FnLock",
        "ContextMenu", "PrintScreen", "Unidentified")
    /** The function keys, and the volume, media, browser and launch keys. */
    private val KEPT_FAMILIES = Regex("F\\d+|(Audio|Media|Browser|Launch)[A-Z0-9]\\w*")

    /** The letter [press] counts as: what it types, or on a non-Latin layout, the Latin letter at its
     *  position (GH-200). A key typing ASCII punctuation there, like Hebrew's W, can't be told from Dvorak's. */
    private fun letterOf(press: KeyPress): Char? {
        val nonLatin = press.key.firstOrNull()?.let { it.code >= 0x250 && it.code !in 0x1E00..0x1EFF } ?: false
        val position = press.code.takeIf { it.length == 4 && it.startsWith("Key") }?.last()
        return if (nonLatin && position != null) position else press.key.singleOrNull()
    }

    /** Whether [button]'s digit works, and so shows: every one on a computer, none on touch (GH-287). */
    @Suppress("UNUSED_PARAMETER")
    fun live(button: ToolbarButton, computer: Boolean): Boolean = computer
}

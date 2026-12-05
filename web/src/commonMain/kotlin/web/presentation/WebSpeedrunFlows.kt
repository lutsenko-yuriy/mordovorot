package web.presentation

import infrastructure.analytics.contracts.AnalyticsService
import application.viewmodel.GameViewModel
import application.viewmodel.ReturnPoint
import web.application.SpeedrunPreference
import web.presentation.a11y.Announcements

/** [WebGame]'s switching of Speedrun mode (GH-380). On: the explanation, then the normal game is kept (asking about a save when it
 *  can't be autosaved), then the size picker; a Cancel anywhere leaves the mode off. Off: no question, the kept game comes back, or a
 *  fresh one of the same size. [enabled] is the `speedrun` kill switch. */
internal class WebSpeedrunFlows(
    private val game: WebGame,
    private val viewModel: GameViewModel,
    private val analytics: AnalyticsService,
    private val modal: WebModal,
    private val preference: SpeedrunPreference,
    private val enabled: Boolean,
) {

    /** The save the normal game comes back from, `null` for none, and the save name it had; held here too, as the store may be refusing writes. */
    private var returnName = preference.returnName()
    private var returnSaveName = preference.returnSaveName()

    val on: Boolean get() = viewModel.speedrun() != null

    /** Whether the toggle is on; `null` hides it: the kill switch is off, or the tutorial is yet to end. */
    fun toggle(): Boolean? = on.takeIf { enabled && game.tutorial.done && !game.tutorial.running }

    /** A flip of the toggle, by a click if [byPointer]. */
    fun onToggle(byPointer: Boolean = false) {
        if (!game.idle || toggle() == null) return
        game.runFlow(Focus.SpeedrunToggle) { if (on) switchOff(byPointer) else switchOn() }
    }

    /** The explanation's answer: `true` is Start speedrun. */
    fun onStartAnswered(start: Boolean) = modal.answer<WebDialog.Speedrun, Boolean>(start)

    /** The save question's answer. */
    fun onSaveAnswered(choice: ReplaySaveChoice) = modal.answer<WebDialog.SpeedrunSave, ReplaySaveChoice>(choice)

    /** A launch in the mode: the size picker, and no restore offer. */
    suspend fun startup() {
        game.dialogs.chooseNewGameSize("startup")?.let { viewModel.newGame(it, trigger = "startup_prompt") }
    }

    /** A share link's board is about to open: it is a normal game. The kept game stays where it is. */
    fun leaveForLink() {
        if (on) leave("shared_link")
    }

    private suspend fun switchOn() {
        analytics.track("screen_speedrun_dialog", mapOf("board_size" to viewModel.squareSide(), "move_count" to viewModel.moveCount()))
        if (!modal.ask<Boolean>(WebDialog.Speedrun, leadsOn = { it })) return game.cancelled("speedrun")
        val kept = when (val point = viewModel.keepReturnPoint()) {
            is ReturnPoint.Saved -> point.name
            ReturnPoint.None -> null
            ReturnPoint.Failed -> when (askToSave()) {
                ReplaySaveChoice.CANCEL -> return
                ReplaySaveChoice.SAVE -> if (game.saveFlow("speedrun")) viewModel.currentSaveName() else return
                ReplaySaveChoice.DONT_SAVE -> null
            }
        }
        val size = game.dialogs.chooseSize("speedrun_toggle", speedrun = true)
        if (size == null) {
            // A save just made moved it to the board.
            game.closing = Focus.SpeedrunToggle
            return
        }
        // The name the game has now, a save just made included.
        keep(kept, viewModel.currentSaveName())
        preference.rememberOn(true)
        viewModel.switchSpeedrun(true, "toggle")
        newGame(size, "speedrun_toggle")
        game.closing = game.onBoard ?: Focus.PageStart
    }

    private suspend fun askToSave(): ReplaySaveChoice {
        analytics.track("screen_speedrun_save_dialog", mapOf("move_count" to viewModel.moveCount()))
        val choice = modal.ask<ReplaySaveChoice>(WebDialog.SpeedrunSave) { it != ReplaySaveChoice.CANCEL }
        if (choice == ReplaySaveChoice.CANCEL) {
            game.cancelled("speedrun_save")
        } else {
            analytics.track("speedrun_save_decision", mapOf("decision" to if (choice == ReplaySaveChoice.SAVE) "save" else "dont_save"))
        }
        return choice
    }

    private suspend fun switchOff(byPointer: Boolean) {
        leave("toggle")
        val kept = returnName
        val saveName = returnSaveName
        keep(null, null)
        if (kept == null || !viewModel.returnFromSpeedrun(kept, saveName)) newGame(viewModel.squareSide(), "speedrun_off")
        // A click goes on to the board on a computer, as the language picker's does; a key press stays, to be pressed again.
        game.closing = game.onBoard.takeIf { byPointer } ?: Focus.SpeedrunToggle
    }

    private fun leave(trigger: String) {
        viewModel.switchSpeedrun(false, trigger)
        preference.rememberOn(false)
    }

    private fun keep(name: String?, saveName: String?) {
        returnName = name
        returnSaveName = saveName
        preference.rememberReturn(name, saveName)
    }

    private fun newGame(size: Int, trigger: String) {
        viewModel.newGame(size, trigger)
        game.saying = Announcements.newGame(size)
    }
}

package web.presentation

import infrastructure.analytics.contracts.AnalyticsService
import application.viewmodel.SpeedrunVariant
import application.viewmodel.GameViewModel
import application.viewmodel.ReturnPoint
import application.viewmodel.SpeedrunTime
import application.viewmodel.SharedResult
import texts.texts
import web.application.LinkBoard
import web.application.SpeedrunPreference
import web.presentation.a11y.Announcements

/** [WebGame]'s Speedrun mode (GH-380, GH-381): switching it, and a solved run's stats. To either variant: its explanation, then, from Normal,
 *  the game is kept (asking about a save when it can't be autosaved), then the size picker; a Cancel anywhere leaves the mode as it was.
 *  Between variants an unfinished run is dropped without asking. To Normal: no question, the kept game comes back, or a fresh one of the
 *  same size. [enabled] is the `speedrun` kill switch. */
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

    /** Whether the `speedrun` kill switch is on (GH-382). */
    val available: Boolean get() = enabled

    /** The mode the picker shows; `null` hides it: the kill switch is off, or the tutorial is yet to end. */
    fun picker(): GameMode? = GameMode.of(viewModel.speedrun()?.variant).takeIf { enabled && game.tutorial.done && !game.tutorial.running }

    /** A pick of [mode] on [control], by a click if [byPointer]. */
    fun onMode(mode: GameMode, control: PickerControl = PickerControl.TOGGLES, byPointer: Boolean = false) {
        val current = picker() ?: return
        if (!game.idle || mode == current) return
        val used = Focus.ModePicker(control, mode)
        game.runFlow(used) {
            val variant = mode.variant
            if (variant == null) switchOff(used, byPointer) else switchTo(variant, used)
        }
    }

    /** Uncovers a hidden run's board, which starts its clock (GH-381): by a click or tap on the cover, or by a key with focus on the
     *  control keyed [from]. On a computer focus goes to the board, unless another control has it. */
    fun onReveal(from: String? = Focus.Board.key) {
        if (!game.idle || viewModel.speedrun()?.covered != true) return
        game.status = null
        viewModel.revealSpeedrun()
        game.render(focus = game.onBoard.takeIf { from == null || from == Focus.Board.key })
    }

    /** The explanation's answer: `true` is Start speedrun. */
    fun onStartAnswered(start: Boolean) = modal.answer<WebDialog.Speedrun, Boolean>(start)

    /** The save question's answer. */
    fun onSaveAnswered(choice: ReplaySaveChoice) = modal.answer<WebDialog.SpeedrunSave, ReplaySaveChoice>(choice)

    /** A shift solved the run: its stats, and New's size picker. Close leaves focus on Restart, or on New in a hidden run, which has none (GH-381). */
    fun onSolved() = game.runFlow(if (viewModel.speedrun()?.variant == SpeedrunVariant.HIDDEN) Focus.NewButton else Focus.RestartButton) { showStats() }

    /** The stats' answer. */
    fun onStatsAnswered(choice: StatsChoice) = modal.answer<WebDialog.SpeedrunStats, StatsChoice>(choice)

    /** A launch in the mode: the size picker, and no restore offer. */
    suspend fun startup() {
        game.dialogs.chooseNewGameSize("startup")?.let { viewModel.newGame(it, trigger = "startup_prompt") }
    }

    /** A share link's board is about to open: it is a normal game. The kept game stays where it is. */
    fun leaveForLink() {
        if (on) leave("shared_link")
    }

    private suspend fun switchTo(variant: SpeedrunVariant, used: Focus) {
        val fromNormal = !on
        val side = viewModel.squareSide()
        val named = mapOf("speedrun_variant" to variant.wire)
        // The moves a speedrun would put away are the normal game's (GH-381).
        val moves = if (fromNormal) mapOf("move_count" to viewModel.moveCount()) else emptyMap()
        analytics.track("screen_speedrun_dialog", mapOf("board_size" to side) + moves + named + SHARED_NO)
        if (!modal.ask<Boolean>(WebDialog.Speedrun(variant), leadsOn = { it })) return game.cancelled("speedrun", named + SHARED_NO)
        // Only the normal game is kept: from a speedrun the one kept stays.
        val kept = if (fromNormal) (keepNormalGame() ?: return) else null
        val size = game.dialogs.chooseSize("mode_picker", variant)
        if (size == null) {
            // A save just made moved it to the board.
            game.closing = used
            return
        }
        // The name the game has now, a save just made included.
        if (kept != null) keep(kept.name, viewModel.currentSaveName())
        preference.rememberVariant(variant)
        viewModel.switchSpeedrun(variant, "mode_picker")
        newGame(size, "mode_picker")
        if (fromNormal) game.gliding = Glide.SPEEDRUN_ON else game.glideFrom(side)
        game.closing = game.onBoard ?: Focus.PageStart
    }

    /** A share link with a result is about to open (GH-382): the explanation of its variant, naming the result, and Start speedrun
     *  begins the link's board in that variant, with no size picker. Whether it began; a Cancel leaves everything as it was. */
    suspend fun openShared(link: LinkBoard.Playable, result: SharedResult): Boolean {
        val variant = result.variant
        val side = link.side
        val fromNormal = !on
        val named = mapOf("speedrun_variant" to variant.wire, "from_shared_result" to true)
        val moves = if (fromNormal) mapOf("move_count" to viewModel.moveCount()) else emptyMap()
        analytics.track("screen_speedrun_dialog", mapOf("board_size" to side) + moves + named)
        if (!modal.ask<Boolean>(WebDialog.Speedrun(variant, result, side), leadsOn = { it })) {
            game.cancelled("speedrun", named)
            return false
        }
        val kept = if (fromNormal) (keepNormalGame() ?: return false) else null
        if (kept != null) keep(kept.name, viewModel.currentSaveName())
        val from = viewModel.squareSide()
        preference.rememberVariant(variant)
        viewModel.startSharedSpeedrun(link.tiles, variant)
        analytics.track("shared_board_opened", mapOf("result" to "started", "board_size" to side, "labels" to "none", "progress" to "none", "result_shared" to variant.wire))
        game.showStatus(texts().status.startedShared(side))
        if (fromNormal) game.gliding = Glide.SPEEDRUN_ON else game.glideFrom(from)
        // The control that opened a dialog the link waited for may not be drawn in the mode.
        game.closing = game.onBoard ?: Focus.PageStart
        return true
    }

    /** The normal game kept before a speedrun replaces it, asking about a save when it can't be autosaved; `null` when the player cancelled. */
    private suspend fun keepNormalGame(): Kept? = when (val point = viewModel.keepReturnPoint()) {
        is ReturnPoint.Saved -> Kept(point.name)
        ReturnPoint.None -> Kept(null)
        ReturnPoint.Failed -> when (askToSave()) {
            ReplaySaveChoice.CANCEL -> null
            ReplaySaveChoice.SAVE -> if (game.saveFlow("speedrun")) Kept(viewModel.currentSaveName()) else null
            ReplaySaveChoice.DONT_SAVE -> Kept(null)
        }
    }

    /** The save the normal game was kept as, `null` for none. */
    private class Kept(val name: String?)

    private suspend fun showStats() {
        val run = viewModel.speedrun() ?: return
        analytics.track("screen_speedrun_stats_dialog", mapOf("board_size" to viewModel.squareSide(), "speedrun_variant" to run.variant.wire))
        var stats = WebDialog.SpeedrunStats(SpeedrunTime.format(run.solvedMs ?: 0), run.moves, run.shifts, run.cursorSteps)
        while (true) {
            when (modal.ask<StatsChoice>(stats, leadsOn = { it != StatsChoice.CLOSE })) {
                StatsChoice.NEW -> break
                StatsChoice.CLOSE -> return game.cancelled("speedrun_stats")
                // The Share dialog's Close comes back here, with focus on Share (GH-382).
                StatsChoice.SHARE -> {
                    game.share.askResult(viewModel.solvedRun() ?: return game.cancelled("speedrun_stats"))
                    stats = stats.copy(focus = Focus.StatsShare)
                }
            }
        }
        // Cancel in the picker leaves the solved board, as Close does.
        val size = game.dialogs.chooseSize("speedrun_stats") ?: return
        val from = viewModel.squareSide()
        newGame(size, "toolbar")
        game.glideFrom(from)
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

    private suspend fun switchOff(used: Focus, byPointer: Boolean) {
        // Before leaving: the return's message draws the first frame out of the mode.
        game.gliding = Glide.SPEEDRUN_OFF
        leave("mode_picker")
        val kept = returnName
        val saveName = returnSaveName
        keep(null, null)
        if (kept == null || !viewModel.returnFromSpeedrun(kept, saveName)) newGame(viewModel.squareSide(), "speedrun_off")
        // A click goes on to the board on a computer, as the language picker's does; a key press stays, to be pressed again.
        game.closing = game.onBoard.takeIf { byPointer } ?: used
    }

    private fun leave(trigger: String) {
        viewModel.switchSpeedrun(null, trigger)
        preference.rememberVariant(null)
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

    private companion object {
        val SHARED_NO = mapOf("from_shared_result" to false)
    }
}

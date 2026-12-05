package application.viewmodel.usecase

import infrastructure.analytics.contracts.AnalyticsService
import domain.board_model.BoardModel
import application.viewmodel.CurrentSaveName
import application.viewmodel.GameStart
import application.viewmodel.Speedrun
import application.viewmodel.SpeedrunRun
import application.viewmodel.SpeedrunState
import application.viewmodel.SpeedrunTime

/** Speedrun mode (GH-380): switching it, the current run's clock and counts, and its analytics. [clock] is in
 *  milliseconds. Outside the mode everything here does nothing. */
internal class SpeedrunUseCase(
    private val speedrun: Speedrun,
    private val board: BoardModel,
    private val analytics: AnalyticsService,
    private val gameStart: GameStart,
    private val currentSaveName: CurrentSaveName,
    private val clock: () -> Long,
) {

    val on: Boolean get() = speedrun.on

    /** The current save name of the game the mode was switched on from. */
    val saveNameLeft: String? get() = speedrun.saveNameLeft

    /** Whether the run is over, so the board takes no more shifts. */
    val solved: Boolean get() = on && speedrun.run.solved

    fun state(): SpeedrunState? {
        if (!on) return null
        val run = speedrun.run
        return SpeedrunState(
            startedAt = run.startedAt,
            solvedMs = if (run.solved) run.elapsedMs(clock()) else null,
            moves = board.moveCount - gameStart.moves,
            shifts = run.shifts,
            cursorSteps = run.cursorSteps.takeIf { speedrun.countsCursorSteps },
        )
    }

    fun switch(enabled: Boolean, trigger: String) {
        if (enabled == on) return
        if (enabled) speedrun.saveNameLeft = currentSaveName.name
        if (!enabled) trackAbandoned(abandonment(if (trigger == "toggle") "toggle_off" else trigger))
        speedrun.on = enabled
        reset()
        analytics.track("speedrun_mode_changed", mapOf("enabled" to enabled, "trigger" to trigger))
    }

    /** An input: the first one starts the clock. */
    fun input() {
        if (!on || board.isCorrect()) return
        if (speedrun.run.start(clock())) {
            analytics.track("speedrun_started", mapOf("board_size" to board.squareSide, "restart_count" to gameStart.restarts))
        }
    }

    fun cursorStep() {
        input()
        if (speedrun.run.running) speedrun.run.cursorSteps++
    }

    /** Call before the board shifts [count] times. */
    fun shifting(count: Int) {
        input()
        if (speedrun.run.running) speedrun.run.shifts += count
    }

    /** Stops the clock; returns `board_solved`'s speedrun properties. */
    fun solve(): Map<String, Any> {
        if (!on) return mapOf("speedrun" to false)
        val run = speedrun.run
        val now = clock()
        run.solve(now)
        return mapOf("speedrun" to true, "duration_seconds" to SpeedrunTime.seconds(run.elapsedMs(now)), "shift_count" to run.shifts) +
            if (speedrun.countsCursorSteps) mapOf("cursor_steps" to run.cursorSteps) else emptyMap()
    }

    /** `speedrun_abandoned`'s properties if dropping the run now abandons it, for [trackAbandoned]; taken before the board changes. */
    fun abandonment(trigger: String): Map<String, Any>? {
        val run = speedrun.run
        if (!on || !run.running) return null
        return mapOf(
            "trigger" to trigger,
            "board_size" to board.squareSide,
            "duration_seconds" to SpeedrunTime.seconds(run.elapsedMs(clock())),
            "move_count" to board.moveCount - gameStart.moves,
            "shift_count" to run.shifts,
        )
    }

    fun trackAbandoned(properties: Map<String, Any>?) {
        if (properties != null) analytics.track("speedrun_abandoned", properties)
    }

    /** A fresh run, its clock waiting. */
    fun reset() {
        speedrun.run = SpeedrunRun()
    }
}

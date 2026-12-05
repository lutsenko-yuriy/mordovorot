package application.viewmodel.usecase

import infrastructure.analytics.contracts.AnalyticsService
import domain.board_model.BoardModel
import application.viewmodel.GameStart
import application.viewmodel.Speedrun
import application.viewmodel.SpeedrunRun
import application.viewmodel.SpeedrunState
import application.viewmodel.SpeedrunTime
import application.viewmodel.SpeedrunVariant

/** Speedrun mode (GH-380): switching it, the current run's clock and counts, and its analytics. [clock] is in
 *  milliseconds. Outside the mode everything here does nothing. */
internal class SpeedrunUseCase(
    private val speedrun: Speedrun,
    private val board: BoardModel,
    private val analytics: AnalyticsService,
    private val gameStart: GameStart,
    private val clock: () -> Long,
) {

    val on: Boolean get() = speedrun.on

    /** Whether a run's clock is going: started and not yet solved. */
    val running: Boolean get() = on && speedrun.run.running

    /** Whether the run is over, so the board takes no more shifts. */
    val solved: Boolean get() = on && speedrun.run.solved

    val hidden: Boolean get() = on && speedrun.variant == SpeedrunVariant.HIDDEN

    /** Whether the board is a hidden run's, not yet revealed (GH-381): it takes no input. */
    val covered: Boolean get() = hidden && speedrun.run.startedAt == null && !speedrun.run.solved

    fun state(): SpeedrunState? {
        if (!on) return null
        val run = speedrun.run
        return SpeedrunState(
            startedAt = run.startedAt,
            solvedMs = if (run.solved) run.elapsedMs(clock()) else null,
            moves = board.moveCount - gameStart.moves,
            shifts = run.shifts,
            cursorSteps = run.cursorSteps.takeIf { speedrun.countsCursorSteps },
            variant = speedrun.variant,
            covered = covered,
        )
    }

    /** [variant] `null` is Normal. */
    fun switch(variant: SpeedrunVariant?, trigger: String) {
        if (variant == speedrun.variant.takeIf { on }) return
        val reason = when {
            variant != null -> "variant_switch"
            trigger == "mode_picker" -> "toggle_off"
            else -> trigger
        }
        trackAbandoned(abandonment(reason))
        speedrun.on = variant != null
        if (variant != null) speedrun.variant = variant
        reset()
        analytics.track("speedrun_mode_changed", mapOf("enabled" to on, "trigger" to trigger) + variantProperty())
    }

    /** `speedrun_variant`, in a speedrun only (GH-381). */
    fun variantProperty(): Map<String, Any> = if (on) mapOf("speedrun_variant" to speedrun.variant.wire) else emptyMap()

    /** An input: the first one starts the clock. */
    fun input() {
        if (!on || covered || board.isCorrect()) return
        start()
    }

    /** Uncovers a hidden run's board, which starts its clock and counts nothing (GH-381). */
    fun reveal() {
        if (covered) start()
    }

    private fun start() {
        if (speedrun.run.start(clock())) {
            analytics.track("speedrun_started", mapOf("board_size" to board.squareSide, "restart_count" to gameStart.restarts) + variantProperty())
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
            variantProperty() +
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
        ) + variantProperty()
    }

    fun trackAbandoned(properties: Map<String, Any>?) {
        if (properties != null) analytics.track("speedrun_abandoned", properties)
    }

    /** A fresh run, its clock waiting. */
    fun reset() {
        speedrun.run = SpeedrunRun()
    }
}

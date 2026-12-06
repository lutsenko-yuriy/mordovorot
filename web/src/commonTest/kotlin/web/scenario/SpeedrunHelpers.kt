package web.scenario

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import application.viewmodel.SpeedrunTime
import web.presentation.Arrow
import web.presentation.Focus
import web.presentation.GameMode
import web.presentation.PickerControl

/** A pick on the mode picker's toggles, with a key unless [byPointer]. */
internal fun WebHarness.pickMode(mode: GameMode, byPointer: Boolean = false) = game.speedrun.onMode(mode, byPointer = byPointer)

/** The mode picker's [mode] button, as focus. */
internal fun modeButton(mode: GameMode) = Focus.ModePicker(PickerControl.TOGGLES, mode)

/** The speedrun switched on at [size] x [size] from the mode picker: the explanation, Start speedrun and the size picker (GH-380). */
internal fun WebHarness.switchSpeedrunOn(size: Int = 5, mode: GameMode = GameMode.SPEEDRUN) {
    pickMode(mode)
    game.speedrun.onStartAnswered(true)
    game.onSizeChosen(size)
}

/** A 4x4 speedrun one shift from solved: [solveByArrow] ends it. */
internal fun WebHarness.speedrunOneShiftFromSolved() {
    switchSpeedrunOn(4)
    board.restoreState(ONE_SHIFT_FROM_SOLVED, 0)
}

internal fun WebHarness.solveByArrow() = game.onArrow(Arrow.LEFT, 0)

@OptIn(ExperimentalCoroutinesApi::class)
internal fun TestScope.wait(seconds: Int) = advanceTimeBy(seconds * 1000L)

/** The clock as the page's timer shows it now. */
@OptIn(ExperimentalCoroutinesApi::class)
internal fun TestScope.timer(page: WebHarness) = SpeedrunTime.format(page.state.speedrun!!.elapsedMs(currentTime))

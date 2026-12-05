package web.scenario

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import application.viewmodel.SpeedrunTime
import web.presentation.Arrow

/** The speedrun switched on at [size] x [size] from the toggle: the explanation, Start speedrun and the size picker (GH-380). */
internal fun WebHarness.switchSpeedrunOn(size: Int = 5) {
    game.speedrun.onToggle()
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

package application.viewmodel

import domain.board_model.BoardImpl
import testing.FakeSaveRepository
import testing.RecordingAnalyticsService
import testing.testViewModel
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** GH-381: the hidden start variant of Speedrun mode in the viewmodel. */
class ViewModelHiddenStartTest {

    private var now = 10_000L
    private val analytics = RecordingAnalyticsService()
    private val viewModel = testViewModel(BoardImpl(3), FakeSaveRepository(), analytics, clock = { now })

    private fun events(name: String) = analytics.events.filter { it.name == name }.map { it.properties }

    private fun switch(variant: SpeedrunVariant?, size: Int = 3) {
        viewModel.switchSpeedrun(variant, "mode_picker")
        if (variant != null) viewModel.newGame(size, "mode_picker")
    }

    @Test
    fun `a switch between the variants is a mode change naming the new one`() {
        switch(SpeedrunVariant.STANDARD)
        switch(SpeedrunVariant.HIDDEN)
        switch(SpeedrunVariant.HIDDEN)
        switch(null)

        assertEquals(
            listOf(
                mapOf<String, Any>("enabled" to true, "trigger" to "mode_picker", "from_shared_result" to false, "speedrun_variant" to "standard"),
                mapOf<String, Any>("enabled" to true, "trigger" to "mode_picker", "from_shared_result" to false, "speedrun_variant" to "hidden"),
                mapOf<String, Any>("enabled" to false, "trigger" to "mode_picker", "from_shared_result" to false),
            ),
            events("speedrun_mode_changed"),
        )
        assertNull(viewModel.speedrun())
    }

    @Test
    fun `a switch between the variants drops a started run, under its own variant`() {
        switch(SpeedrunVariant.STANDARD)
        viewModel.shiftLeft(0)
        now += 3_000

        viewModel.switchSpeedrun(SpeedrunVariant.HIDDEN, "mode_picker")

        assertEquals(
            listOf(mapOf<String, Any>("trigger" to "variant_switch", "board_size" to 3, "duration_seconds" to 3L, "move_count" to 1, "shift_count" to 1, "speedrun_variant" to "standard")),
            events("speedrun_abandoned"),
        )
        assertEquals(SpeedrunVariant.HIDDEN, viewModel.speedrun()!!.variant)
        assertNull(viewModel.speedrun()!!.startedAt)
        assertEquals(0, viewModel.speedrun()!!.shifts)
    }

    @Test
    fun `a switch to Normal still says toggle_off`() {
        switch(SpeedrunVariant.STANDARD)
        viewModel.shiftLeft(0)

        switch(null)

        assertEquals("toggle_off", events("speedrun_abandoned").single()["trigger"])
    }

    @Test
    fun `a hidden run is covered until it is revealed, which starts the clock and counts nothing`() {
        switch(SpeedrunVariant.HIDDEN)
        val start = viewModel.boardState()
        assertTrue(viewModel.speedrun()!!.covered)
        assertTrue(events("speedrun_started").isEmpty())

        viewModel.revealSpeedrun()
        now += 2_000
        viewModel.revealSpeedrun()

        val state = viewModel.speedrun()!!
        assertFalse(state.covered)
        assertEquals(10_000, state.startedAt)
        assertEquals(0, state.shifts)
        assertEquals(0, state.cursorSteps)
        assertEquals(0, state.moves)
        assertContentEquals(start, viewModel.boardState())
        assertEquals(listOf(mapOf<String, Any>("board_size" to 3, "restart_count" to 0, "speedrun_variant" to "hidden")), events("speedrun_started"))
    }

    @Test
    fun `a covered board takes no shift, cursor step or tile press`() {
        switch(SpeedrunVariant.HIDDEN)
        val start = viewModel.boardState()

        viewModel.shiftLeft(0)
        viewModel.shiftColumn(0, 2)
        viewModel.cursorStep()
        viewModel.tileSelected()

        assertContentEquals(start, viewModel.boardState())
        assertTrue(viewModel.speedrun()!!.covered)
        assertNull(viewModel.speedrun()!!.startedAt)
        assertTrue(events("speedrun_started").isEmpty())
    }

    @Test
    fun `only a hidden run is covered`() {
        switch(SpeedrunVariant.STANDARD)
        assertFalse(viewModel.speedrun()!!.covered)

        viewModel.revealSpeedrun()

        assertNull(viewModel.speedrun()!!.startedAt)
        switch(null)
        viewModel.revealSpeedrun()
        assertTrue(events("speedrun_started").isEmpty())
    }

    @Test
    fun `a hidden run has no Restart`() {
        switch(SpeedrunVariant.HIDDEN)
        assertEquals(RestartButton.HIDDEN, viewModel.restartButton())
        viewModel.revealSpeedrun()
        viewModel.shiftLeft(0)
        val shifted = viewModel.boardState()

        viewModel.restartGame("shortcut", "not_asked")

        assertEquals(RestartButton.HIDDEN, viewModel.restartButton())
        assertContentEquals(shifted, viewModel.boardState())
        assertEquals(10_000, viewModel.speedrun()!!.startedAt)
        assertTrue(events("speedrun_abandoned").isEmpty())
    }

    @Test
    fun `New gives another covered board and drops the revealed run`() {
        switch(SpeedrunVariant.HIDDEN)
        viewModel.revealSpeedrun()

        viewModel.newGame(4, "toolbar")

        assertTrue(viewModel.speedrun()!!.covered)
        assertEquals("new", events("speedrun_abandoned").single()["trigger"])
        assertEquals(listOf<Any?>("hidden", "hidden"), events("new_game_size_selected").map { it["speedrun_variant"] })
    }

    @Test
    fun `a solved hidden run stays uncovered, and board_solved names it`() {
        val solving = testViewModel(
            BoardImpl(3).apply { restoreState(intArrayOf(1, 2, 0, 3, 4, 5, 6, 7, 8)) }, FakeSaveRepository(), analytics,
            speedrun = Speedrun(on = true, variant = SpeedrunVariant.HIDDEN), clock = { now },
        )
        solving.revealSpeedrun()
        now += 4_000

        solving.shiftRight(0)

        val state = solving.speedrun()!!
        assertTrue(state.solved)
        assertFalse(state.covered)
        assertEquals("hidden", events("board_solved").single()["speedrun_variant"])
    }

    @Test
    fun `a launch with the hidden variant remembered is in it`() {
        val remembered = testViewModel(BoardImpl(3), speedrun = Speedrun(on = true, variant = SpeedrunVariant.HIDDEN))

        assertEquals(SpeedrunVariant.HIDDEN, remembered.speedrun()!!.variant)
        assertTrue(remembered.speedrun()!!.covered)
    }
}

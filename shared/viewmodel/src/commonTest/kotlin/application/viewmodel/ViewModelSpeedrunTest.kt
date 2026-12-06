package application.viewmodel

import domain.board_model.BoardImpl
import domain.mordie.Mordie
import testing.FakeMordieSearchFactory
import testing.FakeSaveRepository
import testing.RecordingAnalyticsService
import testing.testViewModel
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** GH-380: speedrun mode in the viewmodel. */
class ViewModelSpeedrunTest {

    private var now = 10_000L
    private val board = BoardImpl(3)
    private val saves = FakeSaveRepository()
    private val analytics = RecordingAnalyticsService()
    private val searches = FakeMordieSearchFactory()
    private val speedrun = Speedrun()
    private val viewModel = testViewModel(board, saves, analytics, Mordie(searches), speedrun = speedrun, clock = { now })

    private fun events(name: String) = analytics.events.filter { it.name == name }.map { it.properties }

    private fun switchOn(size: Int = 3) {
        viewModel.switchSpeedrun(SpeedrunVariant.STANDARD, "mode_picker")
        viewModel.newGame(size, "speedrun_toggle")
    }

    /** A speedrun one right shift of row 0 away from solved. */
    private fun almostSolved(speedrun: Speedrun = this.speedrun) = testViewModel(
        BoardImpl(3).apply { restoreState(intArrayOf(1, 2, 0, 3, 4, 5, 6, 7, 8)) }, saves, analytics,
        speedrun = speedrun, clock = { now },
    ).also { it.switchSpeedrun(SpeedrunVariant.STANDARD, "mode_picker") }

    @Test
    fun `there is no speedrun off the mode`() {
        viewModel.shiftLeft(0)
        viewModel.cursorStep()
        viewModel.tileSelected()

        assertNull(viewModel.speedrun())
        assertTrue(events("speedrun_started").isEmpty())
    }

    @Test
    fun `switching the mode is tracked once per change`() {
        viewModel.switchSpeedrun(SpeedrunVariant.STANDARD, "mode_picker")
        viewModel.switchSpeedrun(SpeedrunVariant.STANDARD, "mode_picker")
        viewModel.switchSpeedrun(null, "shared_link")
        viewModel.switchSpeedrun(null, "mode_picker")

        assertEquals(
            listOf(mapOf<String, Any>("enabled" to true, "trigger" to "mode_picker", "from_shared_result" to false, "speedrun_variant" to "standard"), mapOf("enabled" to false, "trigger" to "shared_link", "from_shared_result" to false)),
            events("speedrun_mode_changed"),
        )
    }

    @Test
    fun `Mordie sits a speedrun out`() {
        switchOn()
        viewModel.shiftLeft(0)

        assertTrue(searches.started.isEmpty())
        assertNull(viewModel.mordieLine())
        assertNull(viewModel.startingBoard())
    }

    @Test
    fun `Restart is live once the clock has started, though the board has not moved, and zeroes it`() {
        switchOn()
        val start = viewModel.boardState()
        assertEquals(RestartButton.DIMMED, viewModel.restartButton())

        viewModel.cursorStep()
        assertEquals(RestartButton.LIVE, viewModel.restartButton())
        now += 4_000
        viewModel.restartGame("shortcut", "not_asked")

        assertContentEquals(start, viewModel.boardState())
        assertEquals(RestartButton.DIMMED, viewModel.restartButton())
        assertNull(viewModel.speedrun()!!.startedAt)
        assertEquals(0, viewModel.speedrun()!!.cursorSteps)
        assertEquals(4L, events("speedrun_abandoned").single()["duration_seconds"])
        viewModel.tileSelected()
        assertEquals(1, events("speedrun_started").last()["restart_count"])
    }

    @Test
    fun `the first shift starts the clock`() {
        switchOn()
        assertNull(viewModel.speedrun()!!.startedAt)

        viewModel.shiftLeft(0)
        now += 2_000
        viewModel.shiftUp(0)

        val state = viewModel.speedrun()!!
        assertEquals(10_000, state.startedAt)
        assertEquals(2_000, state.elapsedMs(now))
        assertEquals(2, state.shifts)
        assertEquals(2, state.moves)
        assertEquals(listOf(mapOf<String, Any>("board_size" to 3, "restart_count" to 0, "speedrun_variant" to "standard")), events("speedrun_started"))
    }

    @Test
    fun `a drag counts each of its shifts, and a drag of none is no input`() {
        switchOn()
        viewModel.shiftRow(0, 0)
        assertNull(viewModel.speedrun()!!.startedAt)

        viewModel.shiftColumn(0, -2)

        assertEquals(2, viewModel.speedrun()!!.shifts)
    }

    @Test
    fun `a cursor step starts the clock and is counted, a tile press only starts it`() {
        switchOn()
        viewModel.tileSelected()
        assertEquals(10_000, viewModel.speedrun()!!.startedAt)
        assertEquals(0, viewModel.speedrun()!!.cursorSteps)

        viewModel.cursorStep()
        viewModel.cursorStep()

        assertEquals(2, viewModel.speedrun()!!.cursorSteps)
        assertEquals(1, events("speedrun_started").size)
    }

    @Test
    fun `without a keyboard no cursor steps are counted`() {
        val touch = almostSolved(Speedrun(countsCursorSteps = false))
        touch.shiftRight(0)

        assertNull(touch.speedrun()!!.cursorSteps)
        assertFalse("cursor_steps" in events("board_solved").single())
    }

    @Test
    fun `a solve stops the clock and the board, and board_solved carries the run`() {
        val solving = almostSolved()
        solving.cursorStep()
        now += 61_900
        solving.shiftRight(0)
        now += 5_000
        val solved = solving.boardState()
        solving.shiftRight(0)
        solving.cursorStep()

        assertContentEquals(solved, solving.boardState())
        val state = solving.speedrun()!!
        assertTrue(state.solved)
        assertEquals(61_900, state.elapsedMs(now))
        assertEquals(1, state.cursorSteps)
        val properties = events("board_solved").single()
        assertEquals(true, properties["speedrun"])
        assertEquals(61L, properties["duration_seconds"])
        assertEquals("standard", properties["speedrun_variant"])
        assertEquals(1, properties["shift_count"])
        assertEquals(1, properties["cursor_steps"])
        assertFalse("mordie_result" in properties)
    }

    @Test
    fun `a normal solve says it was no speedrun`() {
        val normal = testViewModel(BoardImpl(3).apply { restoreState(intArrayOf(1, 2, 0, 3, 4, 5, 6, 7, 8)) }, saves, analytics)
        normal.shiftRight(0)

        val properties = events("board_solved").single()
        assertEquals(false, properties["speedrun"])
        assertFalse("duration_seconds" in properties)
        assertFalse("speedrun_variant" in properties)
    }

    @Test
    fun `a speedrun is never unsaved nor autosaved`() {
        switchOn()
        viewModel.shiftLeft(0)

        assertFalse(viewModel.hasUnsavedProgress())
        assertEquals(AutosaveResult.SKIPPED, viewModel.autosave("page_left"))
        assertTrue(saves.saveCalls.isEmpty())
    }

    @Test
    fun `switching on does not stop the game left behind from being autosaved first`() {
        viewModel.shiftLeft(0)

        assertEquals(AutosaveResult.SAVED, viewModel.autosave("speedrun"))
    }

    @Test
    fun `Restart gives the same start with a fresh run, without game_restarted`() {
        switchOn()
        val start = viewModel.boardState()
        viewModel.shiftLeft(0)
        viewModel.shiftUp(1)
        now += 3_400

        viewModel.restartGame("button", "not_asked")

        assertContentEquals(start, viewModel.boardState())
        assertNull(viewModel.speedrun()!!.startedAt)
        assertEquals(0, viewModel.speedrun()!!.shifts)
        assertTrue(events("game_restarted").isEmpty())
        assertEquals(
            listOf(mapOf<String, Any>("trigger" to "restart", "board_size" to 3, "duration_seconds" to 3L, "move_count" to 2, "shift_count" to 2, "speedrun_variant" to "standard")),
            events("speedrun_abandoned"),
        )
        viewModel.shiftLeft(0)
        assertEquals(1, events("speedrun_started").last()["restart_count"])
    }

    @Test
    fun `New drops a started run, and a run not started drops silently`() {
        switchOn()
        viewModel.newGame(4, "toolbar")
        assertTrue(events("speedrun_abandoned").isEmpty())
        viewModel.shiftLeft(0)

        viewModel.newGame(5, "toolbar")

        assertEquals("new", events("speedrun_abandoned").single()["trigger"])
        assertEquals(4, events("speedrun_abandoned").single()["board_size"])
        assertNull(viewModel.speedrun()!!.startedAt)
    }

    @Test
    fun `switching off drops a started run`() {
        switchOn()
        viewModel.shiftLeft(0)
        viewModel.switchSpeedrun(null, "mode_picker")
        switchOn()
        viewModel.shiftLeft(0)
        viewModel.switchSpeedrun(null, "shared_link")

        assertEquals(listOf<Any?>("toggle_off", "shared_link"), events("speedrun_abandoned").map { it["trigger"] })
    }

    @Test
    fun `a solved run is not abandoned`() {
        val solving = almostSolved()
        solving.shiftRight(0)
        solving.restartGame("button", "not_asked")
        solving.switchSpeedrun(null, "mode_picker")

        assertTrue(events("speedrun_abandoned").isEmpty())
    }

    @Test
    fun `new_game_size_selected says whether it was a speedrun`() {
        viewModel.newGame(3, "toolbar")
        switchOn()

        assertEquals(listOf<Any?>(false, true), events("new_game_size_selected").map { it["speedrun"] })
        assertEquals(listOf<Any?>(null, "standard"), events("new_game_size_selected").map { it["speedrun_variant"] })
    }

    @Test
    fun `a launch with the mode remembered is in it from the start, and its board can restart`() {
        val remembered = testViewModel(BoardImpl(3), saves, analytics, speedrun = Speedrun(on = true), clock = { now })
        remembered.shiftLeft(0)

        assertTrue(events("speedrun_mode_changed").isEmpty())
        assertEquals(RestartButton.LIVE, remembered.restartButton())
    }
}

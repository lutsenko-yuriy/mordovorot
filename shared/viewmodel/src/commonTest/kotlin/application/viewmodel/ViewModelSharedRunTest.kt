package application.viewmodel

import domain.board_model.BoardImpl
import testing.FakeSaveRepository
import testing.RecordingAnalyticsService
import testing.testViewModel
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** GH-382: a solved speedrun as a result link names it, and the race a result link starts. */
class ViewModelSharedRunTest {

    private var now = 10_000L
    private val analytics = RecordingAnalyticsService()
    private val speedrun = Speedrun()
    private val viewModel = testViewModel(BoardImpl(3), FakeSaveRepository(), analytics, speedrun = speedrun, clock = { now })

    /** One right shift of row 0 from solved. */
    private val oneAway = intArrayOf(1, 2, 0, 3, 4, 5, 6, 7, 8)
    private val unsolvable = intArrayOf(1, 0, 2, 3, 4, 5, 6, 7, 8)

    private fun events(name: String) = analytics.events.filter { it.name == name }.map { it.properties }

    private fun solveFrom(variant: SpeedrunVariant = SpeedrunVariant.STANDARD, afterMs: Long = 61_900) {
        viewModel.startSharedSpeedrun(oneAway, variant)
        viewModel.revealSpeedrun()
        viewModel.cursorStep()
        now += afterMs
        viewModel.shiftRight(0)
    }

    @Test
    fun `there is no solved run before the solve or off the mode`() {
        assertNull(viewModel.solvedRun())

        viewModel.startSharedSpeedrun(oneAway, SpeedrunVariant.STANDARD)
        viewModel.shiftLeft(0)
        assertNull(viewModel.solvedRun())

        viewModel.switchSpeedrun(null, "mode_picker")
        assertNull(viewModel.solvedRun())
    }

    @Test
    fun `a solved run is the start it began from and its floored seconds and moves`() {
        solveFrom(afterMs = 61_900)

        val run = viewModel.solvedRun()!!
        assertContentEquals(oneAway, run.start)
        assertEquals(SharedResult(SpeedrunVariant.STANDARD, 61, 1), run.result)
        assertEquals("01:01", run.result.time)
    }

    @Test
    fun `a solved run keeps the start after the shifts of a restart`() {
        viewModel.startSharedSpeedrun(oneAway, SpeedrunVariant.STANDARD)
        viewModel.shiftLeft(1)
        viewModel.restartGame("button", "discard")
        viewModel.shiftRight(0)

        assertContentEquals(oneAway, viewModel.solvedRun()!!.start)
    }

    @Test
    fun `a hidden run is a hidden result`() {
        solveFrom(SpeedrunVariant.HIDDEN, afterMs = 5_000)

        assertEquals(SpeedrunVariant.HIDDEN, viewModel.solvedRun()!!.result.variant)
    }

    @Test
    fun `a shared race starts the link's board with nothing counted, the clock waiting`() {
        viewModel.startSharedSpeedrun(oneAway, SpeedrunVariant.STANDARD)

        assertContentEquals(oneAway, viewModel.boardState())
        val state = viewModel.speedrun()!!
        assertNull(state.startedAt)
        assertEquals(0, state.moves)
        assertFalse(state.covered)
        assertNull(viewModel.mordieLine())
    }

    @Test
    fun `a shared hidden race starts covered`() {
        viewModel.startSharedSpeedrun(oneAway, SpeedrunVariant.HIDDEN)

        assertTrue(viewModel.speedrun()!!.covered)
    }

    @Test
    fun `a shared race from Normal tracks the mode change from a shared result`() {
        viewModel.startSharedSpeedrun(oneAway, SpeedrunVariant.HIDDEN)

        assertEquals(
            listOf(mapOf<String, Any>("enabled" to true, "trigger" to "shared_link", "from_shared_result" to true, "speedrun_variant" to "hidden")),
            events("speedrun_mode_changed"),
        )
        assertTrue(events("speedrun_abandoned").isEmpty())
    }

    @Test
    fun `a shared race on a run in progress of the same variant abandons it and changes no mode`() {
        viewModel.startSharedSpeedrun(oneAway, SpeedrunVariant.STANDARD)
        viewModel.shiftLeft(1)
        now += 3_000

        viewModel.startSharedSpeedrun(oneAway, SpeedrunVariant.STANDARD)

        assertEquals(
            listOf(mapOf<String, Any>("trigger" to "shared_link", "board_size" to 3, "duration_seconds" to 3L, "move_count" to 1, "shift_count" to 1, "speedrun_variant" to "standard")),
            events("speedrun_abandoned"),
        )
        assertEquals(1, events("speedrun_mode_changed").size)
        assertEquals(0, viewModel.speedrun()!!.shifts)
        assertContentEquals(oneAway, viewModel.boardState())
    }

    @Test
    fun `a shared race on a run in progress of another variant abandons it and switches`() {
        viewModel.startSharedSpeedrun(oneAway, SpeedrunVariant.STANDARD)
        viewModel.shiftLeft(1)

        viewModel.startSharedSpeedrun(oneAway, SpeedrunVariant.HIDDEN)

        assertEquals("shared_link", events("speedrun_abandoned").single()["trigger"])
        assertEquals(SpeedrunVariant.HIDDEN, viewModel.speedrun()!!.variant)
        assertEquals(true, events("speedrun_mode_changed").last()["from_shared_result"])
    }

    @Test
    fun `a run that never started is not abandoned`() {
        viewModel.startSharedSpeedrun(oneAway, SpeedrunVariant.STANDARD)
        viewModel.startSharedSpeedrun(oneAway, SpeedrunVariant.HIDDEN)

        assertTrue(events("speedrun_abandoned").isEmpty())
    }

    @Test
    fun `an unsolvable board throws and changes nothing`() {
        viewModel.startSharedSpeedrun(oneAway, SpeedrunVariant.STANDARD)
        viewModel.shiftLeft(1)
        val before = viewModel.boardState()

        assertFailsWith<IllegalArgumentException> { viewModel.startSharedSpeedrun(unsolvable, SpeedrunVariant.HIDDEN) }

        assertContentEquals(before, viewModel.boardState())
        assertEquals(SpeedrunVariant.STANDARD, viewModel.speedrun()!!.variant)
        assertTrue(events("speedrun_abandoned").isEmpty())
        assertEquals(1, events("speedrun_mode_changed").size)
    }

    @Test
    fun `a board of no size the game offers, or no board, throws and changes nothing`() {
        viewModel.startSharedSpeedrun(oneAway, SpeedrunVariant.STANDARD)

        assertFailsWith<IllegalArgumentException> { viewModel.startSharedSpeedrun(intArrayOf(0, 1, 2, 3), SpeedrunVariant.HIDDEN) }
        assertFailsWith<IllegalArgumentException> { viewModel.startSharedSpeedrun(IntArray(100) { it }, SpeedrunVariant.HIDDEN) }
        assertFailsWith<IllegalArgumentException> { viewModel.startSharedSpeedrun(IntArray(9) { 0 }, SpeedrunVariant.HIDDEN) }

        assertEquals(SpeedrunVariant.STANDARD, viewModel.speedrun()!!.variant)
        assertEquals(1, events("speedrun_mode_changed").size)
    }

    @Test
    fun `a mode switch from the picker is not from a shared result`() {
        viewModel.switchSpeedrun(SpeedrunVariant.STANDARD, "mode_picker")
        viewModel.switchSpeedrun(null, "shared_link")

        assertEquals(listOf(false, false), events("speedrun_mode_changed").map { it["from_shared_result"] })
    }
}

package application.viewmodel

import domain.board_model.BoardImpl
import testing.FakeSaveRepository
import testing.RecordingAnalyticsService
import testing.testViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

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
                mapOf<String, Any>("enabled" to true, "trigger" to "mode_picker", "speedrun_variant" to "standard"),
                mapOf<String, Any>("enabled" to true, "trigger" to "mode_picker", "speedrun_variant" to "hidden"),
                mapOf<String, Any>("enabled" to false, "trigger" to "mode_picker"),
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
    fun `a launch with the hidden variant remembered is in it`() {
        val remembered = testViewModel(BoardImpl(3), speedrun = Speedrun(on = true, variant = SpeedrunVariant.HIDDEN))

        assertEquals(SpeedrunVariant.HIDDEN, remembered.speedrun()!!.variant)
    }
}

package application.viewmodel

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SpeedrunRunTest {

    private val run = SpeedrunRun()

    @Test
    fun `a new run waits for the first input`() {
        assertNull(run.startedAt)
        assertFalse(run.running)
        assertEquals(0, run.elapsedMs(5_000))
    }

    @Test
    fun `only the first input starts the clock`() {
        assertTrue(run.start(1_000))
        assertFalse(run.start(2_000))

        assertEquals(1_000, run.startedAt)
        assertEquals(4_000, run.elapsedMs(5_000))
    }

    @Test
    fun `a solve freezes the time`() {
        run.start(1_000)
        run.solve(3_500)

        assertFalse(run.running)
        assertEquals(2_500, run.elapsedMs(90_000))
        assertFalse(run.start(90_000))
    }

    @Test
    fun `a clock set back never gives a negative time`() {
        run.start(5_000)

        assertEquals(0, run.elapsedMs(1_000))
    }
}

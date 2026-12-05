package application.viewmodel

import kotlin.test.Test
import kotlin.test.assertEquals

class SpeedrunTimeTest {

    @Test
    fun `minutes and seconds take two digits`() {
        assertEquals("00:00", SpeedrunTime.format(0))
        assertEquals("00:59", SpeedrunTime.format(59_000))
        assertEquals("01:00", SpeedrunTime.format(60_000))
        assertEquals("59:59", SpeedrunTime.format(3_599_000))
    }

    @Test
    fun `minutes past 59 keep growing`() {
        assertEquals("75:03", SpeedrunTime.format(4_503_000))
        assertEquals("100:00", SpeedrunTime.format(6_000_000))
    }

    @Test
    fun `only whole seconds count`() {
        assertEquals("00:00", SpeedrunTime.format(999))
        assertEquals("00:01", SpeedrunTime.format(1_999))
        assertEquals(1, SpeedrunTime.seconds(1_999))
    }
}

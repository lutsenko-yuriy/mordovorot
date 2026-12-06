package web.application

import application.viewmodel.SharedProgress
import application.viewmodel.SharedResult
import application.viewmodel.SpeedrunVariant
import application.viewmodel.TileLabels
import infrastructure.storage.BoardLinkFormat
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

/** GH-382: the speedrun result a share link carries, `&r=<s|h><seconds>.<moves>`. */
class ShareLinkResultTest {

    private val base = "https://example.org/mordovorot/"
    private val shifted = intArrayOf(3, 0, 1, 2) + IntArray(12) { it + 4 }
    private val board = BoardLinkFormat.encode(4, shifted)
    private val standard = SharedResult(SpeedrunVariant.STANDARD, 83, 48)

    private fun playable(fragment: String) = assertIs<LinkBoard.Playable>(ShareLink.read(fragment))

    private fun resultOf(part: String) = playable("#b=$board&r=$part").result

    @Test
    fun `a result is a letter, the seconds, a dot and the moves after the board`() {
        assertEquals("${base}#b=$board&r=s83.48", ShareLink.of(base, 4, shifted, result = standard))
        assertEquals("${base}#b=$board&r=h83.48", ShareLink.of(base, 4, shifted, result = standard.copy(variant = SpeedrunVariant.HIDDEN)))
        assertEquals("${base}#b=$board&r=s0.1", ShareLink.of(base, 4, shifted, result = SharedResult(SpeedrunVariant.STANDARD, 0, 1)))
    }

    @Test
    fun `a result reads back as sent, for both variants`() {
        assertEquals(LinkResult.Sent(standard), resultOf("s83.48"))
        assertEquals(LinkResult.Sent(standard.copy(variant = SpeedrunVariant.HIDDEN)), resultOf("h83.48"))
        assertEquals(LinkResult.Sent(SharedResult(SpeedrunVariant.STANDARD, 9999999, 9999999)), resultOf("s9999999.9999999"))
        assertEquals(LinkResult.Sent(SharedResult(SpeedrunVariant.STANDARD, 0, 1)), resultOf("s0.1"))
    }

    @Test
    fun `a link without a result has none, and reads as before`() {
        val read = playable("#b=$board&l=pairs&p=n3")

        assertEquals(LinkResult.None, read.result)
        assertEquals(LinkLabels.Scheme(TileLabels.PAIRS), read.labels)
        assertEquals(LinkProgress.Sent(SharedProgress.Solving(3)), read.progress)
        assertEquals("${base}#b=$board", ShareLink.of(base, 4, shifted))
    }

    @Test
    fun `a result nobody can read is unreadable`() {
        listOf(
            "", "s", "h", "s83", "s83.", "s.48", "s083.48", "s83.048", "s83.0", "s-1.48", "s83.-1", "s83.4 8", "s8a.48",
            "s12345678.48", "s83.12345678", "S83.48", "x83.48", "83.48", "s83.48.1", "s83..48", "s 83.48", "s+83.48",
        ).forEach { assertEquals(LinkResult.Unreadable, resultOf(it), "r=$it") }
    }

    @Test
    fun `the first result part wins`() {
        assertEquals(LinkResult.Sent(standard), playable("#b=$board&r=s83.48&r=h1.2").result)
        assertEquals(LinkResult.Unreadable, playable("#b=$board&r=x&r=s83.48").result)
    }

    @Test
    fun `the order of the parts does not matter`() {
        assertEquals(LinkResult.Sent(standard), playable("#r=s83.48&b=$board").result)
    }

    @Test
    fun `a readable result makes the labels and the progress ignored`() {
        val read = playable("#b=$board&l=pairs&p=n3&r=s83.48")

        assertEquals(LinkLabels.None, read.labels)
        assertEquals(LinkProgress.None, read.progress)
        assertContentEquals(shifted, read.tiles)
    }

    @Test
    fun `an unreadable result leaves the labels and the progress as they are`() {
        val read = playable("#b=$board&l=pairs&p=n3&r=nonsense")

        assertEquals(LinkResult.Unreadable, read.result)
        assertEquals(LinkLabels.Scheme(TileLabels.PAIRS), read.labels)
        assertEquals(LinkProgress.Sent(SharedProgress.Solving(3)), read.progress)
    }

    @Test
    fun `a result never changes a board's rejection`() {
        assertEquals(LinkBoard.Rejected("invalid"), ShareLink.read("#b=!!!&r=s83.48"))
        assertEquals(LinkBoard.Rejected("unsolvable"), ShareLink.read("#b=" + BoardLinkFormat.encode(3, intArrayOf(1, 0) + IntArray(7) { it + 2 }) + "&r=s83.48"))
    }

    @Test
    fun `a link of a result alone is not a share link`() {
        assertEquals(null, ShareLink.read("#r=s83.48"))
    }

    @Test
    fun `a result a link cannot carry is left out`() {
        assertTrue(ShareLink.carries(SharedResult(SpeedrunVariant.STANDARD, 9999999, 9999999)))
        assertFalse(ShareLink.carries(SharedResult(SpeedrunVariant.STANDARD, 10_000_000, 48)))
        assertFalse(ShareLink.carries(SharedResult(SpeedrunVariant.STANDARD, 83, 10_000_000)))
        assertFalse(ShareLink.carries(SharedResult(SpeedrunVariant.STANDARD, 83, 0)))
        assertFalse(ShareLink.carries(SharedResult(SpeedrunVariant.STANDARD, -1, 48)))
        assertEquals("${base}#b=$board", ShareLink.of(base, 4, shifted, result = SharedResult(SpeedrunVariant.STANDARD, 83, 0)))
    }

    @Test
    fun `a result link still names its board to a reader of the board alone`() {
        // What an older build does with it: it takes the b= part and ignores the rest (ADR-0005, GH-382).
        val fragment = ShareLink.of(base, 4, shifted, result = standard).substringAfter('#')
        val boardOnly = fragment.split('&').first { it.startsWith("b=") }.removePrefix("b=")

        assertContentEquals(shifted, BoardLinkFormat.decode(boardOnly))
    }

    @Test
    fun `the longest result link, a 9x9 board with the largest result, still fits a QR code`() {
        val link = ShareLink.of(base, 9, IntArray(81) { 80 - it }, result = SharedResult(SpeedrunVariant.HIDDEN, 9999999, 9999999))

        assertTrue(link.endsWith("&r=h9999999.9999999"), link)
        web.presentation.qr.QrCode.encode(link)
    }
}

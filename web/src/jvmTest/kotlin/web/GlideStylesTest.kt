package web

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/** GH-380: the glide between two boards. Names are given only while it plays, so nothing else is captured. */
class GlideStylesTest {
    private val glide = File("src/jsMain/resources/glide.css").readText()

    private fun rule(selector: String): String =
        Regex("""(?m)^\s*${Regex.escape(selector)}(?:,\n[^{]*)? \{([^}]*)}""").findAll(glide).joinToString("") { it.groupValues[1] }

    @Test
    fun `the board, its cells, Moves and the kept buttons are named while a glide plays`() {
        assertTrue("view-transition-name: glide-board;" in rule("html.gliding .app .board"))
        assertTrue("view-transition-name: var(--cell, none);" in rule("html.gliding .app .tiles .tile"))
        assertTrue("view-transition-name: glide-moves;" in rule("html.gliding .app .moves .count"))
        assertTrue("view-transition-name: var(--glide, none);" in rule("html.gliding .app .toolbar button"))
        assertTrue(!Regex("""(?m)^\s*(?!html\.gliding)[^{}\n]+\{[^}]*view-transition-name""").containsMatchIn(glide), "no name outside a glide")
    }

    @Test
    fun `every cell the game offers can come in or go out each way`() {
        for (way in listOf("right", "below", "corner")) {
            assertTrue("@keyframes glide-in-$way " in glide && "@keyframes glide-out-$way " in glide, way)
        }
    }

    /** WebKit leaves a shrinking board's far cells undrawn until the end when a transform places them (seen on an iPhone). */
    @Test
    fun `while a glide plays the cells are placed without a transform`() {
        val tile = rule("html.gliding .app .tiles .tile")

        assertTrue("transform: none;" in tile, tile)
        assertTrue("left: calc(var(--x) * var(--pitch) + var(--gap) / 2);" in tile && "top: calc(var(--y) * var(--pitch) + var(--gap) / 2);" in tile, tile)
    }

    /** The board closes in over where they were, so they get out of its way. */
    @Test
    fun `leaving cells shrink away to nothing`() {
        for (way in listOf("right", "below", "corner")) {
            val keyframes = glide.substringAfter("@keyframes glide-out-$way {").substringBefore("\n}")
            assertTrue("scale(0)" in keyframes, "$way: $keyframes")
        }
    }

    @Test
    fun `the buttons' bent way takes half the glide`() {
        assertTrue("--glide-half: 0.3s;" in rule("html.gliding"))
        assertTrue("HALF_MS = 300" in File("src/jsMain/kotlin/web/presentation/DomGlide.kt").readText())
    }

    /** The buttons' way must not cross the board's, so on a computer they take turns. */
    @Test
    fun `staged, the buttons go first into a speedrun and last out of it`() {
        assertTrue("animation-delay: var(--glide-half);" in rule("html.glide-staged-in::view-transition-group(*)"))
        assertTrue("animation-delay: 0s;" in rule("html.glide-staged-in::view-transition-group(glide-moves)"))
        assertTrue("animation-delay: var(--glide-half);" in rule("html.glide-staged-out::view-transition-group(glide-moves)"))
    }
}

package web.presentation.a11y

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** GH-201: `web` depends on `web.presentation.a11y`, never the other way, and sets ARIA only through it, until a Gradle module enforces it. */
class A11yBoundaryTest {
    private val a11yFiles = listOf("commonMain", "jsMain").flatMap { source ->
        File("src/$source/kotlin/web/presentation/a11y").walkTopDown().filter { it.extension == "kt" }.toList()
    }

    @Test
    fun `web presentation a11y imports no other package of web`() {
        assertTrue(a11yFiles.isNotEmpty(), "no web.presentation.a11y sources found from ${File(".").absolutePath}")
        val imports = a11yFiles.flatMap { file ->
            file.readLines().filter { it.startsWith("import web.") && !it.startsWith("import web.presentation.a11y.") }.map { "${file.name}: $it" }
        }
        assertEquals(emptyList(), imports)
    }

    @Test
    fun `ARIA is set only in web presentation a11y`() {
        val outside = listOf("commonMain", "jsMain").flatMap { source ->
            File("src/$source/kotlin/web").walkTopDown()
                .filter { it.extension == "kt" && it !in a11yFiles }
                .filter { file -> file.readLines().any { it.contains("aria-") || it.contains("\"role\"") } }
                .map { it.name }
                .toList()
        }
        assertEquals(emptyList(), outside)
    }
}

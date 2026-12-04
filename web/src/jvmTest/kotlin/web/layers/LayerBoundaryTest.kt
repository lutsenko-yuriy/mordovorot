package web.layers

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** GH-369: the real sources keep the layers (ADR-0009): the rules of [LayerRules] over every main source set of the project. */
class LayerBoundaryTest {
    // The test runs in `web/`; the repository root is one up.
    private val repo = File("..")

    private fun mainSources(): List<Source> {
        val roots = listOf("shared", "web/worker/src", "web/offline/src", "web/src").map { File(repo, it) }
        return roots.flatMap { root ->
            root.walkTopDown().onEnter { it.name != "build" && it.name != "build-serve" && !it.name.startsWith(".") }
                .filter { it.extension == "kt" && "/src/" in it.invariantPath() }
                .map { Source(it.invariantPath(), it.readText()) }.toList()
        }
    }

    private fun File.invariantPath() = invariantSeparatorsPath

    @Test
    fun `the project's main sources keep the layers`() {
        val sources = mainSources()
        val main = sources.filter { Regex("/src/(commonMain|jsMain|jvmMain)/kotlin/").containsMatchIn(it.path) }
        assertTrue(main.size > 150, "found only ${main.size} main sources from ${repo.absoluteFile.normalize()}")
        for (package_ in listOf("domain/board_model", "domain/storage", "infrastructure/storage", "application/viewmodel", "web/presentation", "web/infrastructure", "web/application", "texts", "worker", "offline", "domain/mordie", "infrastructure/analytics", "infrastructure/mordie")) {
            assertTrue(main.any { "/kotlin/$package_/" in it.path }, "no main source under $package_")
        }
        assertEquals(emptyList(), LayerRules.violations(sources))
    }
}

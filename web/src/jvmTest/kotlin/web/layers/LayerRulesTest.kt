package web.layers

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** GH-369: each rule of [LayerRules] fails on a fixture that breaks it, and the allowed imports pass. */
class LayerRulesTest {
    /** A main source file in [pkg] (in the directory its package names) with these imports and this body. */
    private fun source(pkg: String, vararg imports: String, body: String = "", set: String = "commonMain", dir: String = pkg.replace('.', '/')) = Source(
        "module/src/$set/kotlin/$dir/File.kt",
        "package $pkg\n\n" + imports.joinToString("\n") { "import $it" } + "\n\n$body\n",
    )

    private fun violations(vararg sources: Source) = LayerRules.violations(sources.toList())

    private fun assertFails(source: Source, vararg words: String) {
        val found = violations(source)
        assertEquals(1, found.size, "expected exactly one violation, got $found")
        words.forEach { assertTrue(it in found.single(), "'$it' missing from ${found.single()}") }
    }

    @Test
    fun `domain may not import application`() =
        assertFails(source("domain.mordie", "application.viewmodel.GameViewModel"), "File.kt", "application.viewmodel.GameViewModel", "domain imports only domain")

    @Test
    fun `a star import is checked as its package`() =
        assertFails(source("web.presentation", "web.infrastructure.storage.*"), "web.infrastructure.storage", "contracts")

    @Test
    fun `an import with a trailing comment is checked`() =
        assertFails(source("web.presentation", "web.infrastructure.storage.LocalStorageStore // note"), "web.infrastructure.storage.LocalStorageStore")

    @Test
    fun `an import the check cannot read is a violation`() =
        assertFails(source("web.presentation", "web.infrastructure.storage.LocalStorageStore; val x = 1"), "unreadable import")

    @Test
    fun `a composition root name written out in presentation is a violation`() =
        assertFails(source("web.presentation", body = "val g = web.Launch"), "web", "composition root")

    @Test
    fun `a worker name written out in presentation is a violation`() =
        assertFails(source("web.presentation", body = "val w = worker.MordieWorker.start()"), "worker")

    @Test
    fun `domain may not import texts`() = assertFails(source("domain.mordie", "texts.Texts"), "texts.Texts")

    @Test
    fun `domain may not import infrastructure`() = assertFails(source("domain.storage", "infrastructure.storage.SaveBits"), "infrastructure.storage.SaveBits")

    @Test
    fun `domain may not import a library other than kotlin`() = assertFails(source("domain.mordie", "kotlinx.coroutines.delay"), "kotlinx.coroutines.delay")

    @Test
    fun `infrastructure may not import presentation`() =
        assertFails(source("web.infrastructure.browser", "web.presentation.Footer"), "web.presentation.Footer", "infrastructure imports only domain")

    @Test
    fun `infrastructure may not import application`() =
        assertFails(source("infrastructure.storage", "application.viewmodel.TileLabels"), "application.viewmodel.TileLabels")

    @Test
    fun `infrastructure may not import texts`() = assertFails(source("infrastructure.mordie", "texts.Texts"), "texts.Texts")

    @Test
    fun `application may not import presentation`() = assertFails(source("application.viewmodel", "web.presentation.WebGame"), "web.presentation.WebGame", "application never imports")

    @Test
    fun `application may not import the composition root`() = assertFails(source("web.application", "web.Layout"), "web.Layout", "composition root")

    @Test
    fun `presentation may not import an infrastructure implementation`() =
        assertFails(source("web.presentation", "web.infrastructure.browser.DomClipboard"), "web.infrastructure.browser.DomClipboard", "contracts")

    @Test
    fun `presentation may not import a storage implementation`() =
        assertFails(source("web.presentation.a11y", "infrastructure.storage.SaveFileCodec"), "infrastructure.storage.SaveFileCodec")

    @Test
    fun `presentation may not import the save contracts`() =
        assertFails(source("web.presentation", "domain.storage.SaveRepository"), "domain.storage.SaveRepository", "application")

    @Test
    fun `presentation may not import the composition root`() = assertFails(source("web.presentation", "web.startWebGame"), "web.startWebGame", "composition root")

    @Test
    fun `texts import only texts`() = assertFails(source("texts.en", "application.viewmodel.TileLabels"), "application.viewmodel.TileLabels", "texts import only texts")

    @Test
    fun `main code may not import test support`() = assertFails(source("application.viewmodel", "testing.FakeSaveRepository"), "testing.FakeSaveRepository")

    @Test
    fun `a name written out in code counts like an import`() =
        assertFails(source("web.presentation", body = "val labels = application.viewmodel.TileLabels.LETTERS\nval save = domain.storage.SavedBoard(4, IntArray(16))"), "reference to domain.storage")

    @Test
    fun `an unknown package belongs to no layer`() = assertFails(source("util.strings"), "util.strings", "no layer")

    @Test
    fun `an old unlayered web package belongs to no layer`() = assertFails(source("web.storage"), "web.storage", "no layer")

    @Test
    fun `a package that differs from its directory is a violation`() = assertFails(source("domain.mordie", dir = "mordie"), "is not its directory")

    @Test
    fun `presentation may use an infrastructure contract and the board`() {
        val file = source(
            "web.presentation", "infrastructure.analytics.contracts.AnalyticsService", "web.infrastructure.contracts.Clipboard",
            "domain.board_model.BoardSize", "application.viewmodel.GameViewModel", "texts.Texts", "kotlinx.coroutines.delay",
        )
        assertEquals(emptyList(), violations(file))
    }

    @Test
    fun `application may use the domain and infrastructure`() {
        val file = source("application.viewmodel.usecase", "domain.storage.SaveRepository", "infrastructure.storage.SaveFileCodec", "texts.Texts", "application.viewmodel.UiRequest")
        assertEquals(emptyList(), violations(file))
    }

    @Test
    fun `infrastructure may use the domain and its own contracts`() {
        val file = source("web.infrastructure.storage", "domain.storage.SaveRepository", "infrastructure.storage.SaveFileCodec", "web.infrastructure.contracts.PageAddress")
        assertEquals(emptyList(), violations(file))
    }

    @Test
    fun `domain may use kotlin and itself`() = assertEquals(emptyList(), violations(source("domain.mordie", "domain.board_model.BoardImpl", "kotlin.math.abs", "kotlin.time.TimeSource")))

    @Test
    fun `the composition root may import anything`() {
        val file = source(
            "web", "web.presentation.WebGame", "web.infrastructure.browser.DomClipboard", "infrastructure.storage.SaveFileCodec", "domain.storage.SaveRepository",
            "application.viewmodel.GameViewModel",
        )
        assertEquals(emptyList(), violations(file))
    }

    @Test
    fun `the worker module is infrastructure`() =
        assertEquals(emptyList(), violations(source("worker", "domain.mordie.Mordie", "infrastructure.mordie.SearchProtocol", "kotlinx.coroutines.delay")))

    @Test
    fun `test support is outside the layers`() = assertEquals(emptyList(), violations(source("testing", "application.viewmodel.GameViewModel", "web.presentation.Footer")))

    @Test
    fun `test source sets are not checked`() {
        val file = source("web.scenario", "web.presentation.WebGame", "web.infrastructure.browser.DomClipboard", set = "commonTest")
        assertEquals(emptyList(), violations(file))
    }

    @Test
    fun `names in comments and strings do not count`() {
        val file = source("web.presentation", body = "// application.viewmodel.TileLabels is fine; domain.storage.SavedBoard.x is not code\nval s = \"domain.storage.SavedBoard.x\"\n/* infrastructure.storage.SaveFileCodec.x */")
        assertEquals(emptyList(), violations(file))
    }
}

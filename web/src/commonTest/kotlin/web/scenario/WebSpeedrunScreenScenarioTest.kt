package web.scenario

import web.presentation.GameMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import texts.texts
import application.viewmodel.GiveUpButton
import application.viewmodel.RestartButton
import application.viewmodel.TileLabels
import web.presentation.AlphabetHintButton
import web.presentation.Focus
import web.presentation.KeyHint
import web.presentation.KeyHints
import web.presentation.ToolbarButton
import web.presentation.WebDialog

/** GH-380: Speedrun mode, what the page offers while the mode is on. */
class WebSpeedrunScreenScenarioTest {

    @Test
    fun onlyNewRestartAndLabelsRemain() = webTest {
        val page = WebHarness(backgroundScope).startOn()
        val searches = page.mordieSearches.started.size

        page.switchSpeedrunOn()

        assertEquals(listOf(ToolbarButton.NEW, ToolbarButton.LABELS), ToolbarButton.entries.filter(page.state::offers))
        assertEquals(listOf(1, null, null, 4, null, null, null, null, null), ToolbarButton.entries.sortedBy { it.digit }.map(page.state::digitOf))
        assertEquals(RestartButton.DIMMED, page.state.restart)
        assertEquals(GiveUpButton.HIDDEN, page.state.giveUp)
        assertEquals(AlphabetHintButton.HIDDEN, page.state.alphabetHint)
        assertFalse(page.state.tutorialButton)
        assertNull(page.state.mordie)
        assertEquals(searches, page.mordieSearches.started.size)

        page.pickMode(GameMode.NORMAL)
        assertEquals(ToolbarButton.entries.toList(), ToolbarButton.entries.filter(page.state::offers))
    }

    @Test
    fun theHiddenKeysDoNothing() = webTest {
        val page = WebHarness(backgroundScope).startOn()
        page.switchSpeedrunOn()
        val tiles = page.state.tiles

        for (digit in listOf("2", "3", "5", "6", "7", "8", "9")) {
            page.press(digit)
            assertNull(page.state.dialog, digit)
            assertNull(page.state.solution, digit)
            assertNull(page.state.guidance, digit)
        }
        assertEquals(tiles, page.state.tiles)

        page.press("4")
        assertIs<WebDialog.Labels>(page.state.dialog)
        page.game.onEscape()
        page.press("1")
        assertIs<WebDialog.Size>(page.state.dialog)
    }

    @Test
    fun theTutorialAndTheHintCannotBeOpened() = webTest {
        val page = WebHarness(backgroundScope).startOn()
        page.game.labels.open()
        page.game.labels.onSelected(TileLabels.LETTERS)
        page.game.labels.onAnswered(ok = true)
        page.switchSpeedrunOn()

        page.game.alphabetHint.open()
        assertNull(page.state.dialog)
        page.game.tutorial.onReplay("button")
        assertNull(page.state.dialog)
        assertNull(page.state.guidance)
        assertNotNull(page.state.speedrun)
    }

    @Test
    fun theKeyHintsListOnlyWhatWorks() = webTest {
        val page = WebHarness(backgroundScope).startOn()

        page.switchSpeedrunOn()

        val words = texts().page
        val buttons = listOf(KeyHint("1", texts().keys.hintNew), KeyHint("4", texts().keys.hintLabels), KeyHint("R", texts().keys.hintRestart))
        assertEquals(buttons + KeyHints.board(page.game.controls.layout), page.state.hints)
        assertEquals(words.toolbarNew.lowercase(), texts().keys.hintNew)
        page.press("d", from = Focus.Board)
        assertEquals(buttons + KeyHints.board(page.game.controls.layout), page.state.hints)
    }
}

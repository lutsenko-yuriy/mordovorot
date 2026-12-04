package web.infrastructure.storage

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import domain.storage.SaveFileFormatException
import domain.storage.SavedBoard
import domain.storage.SavedMordie
import domain.storage.SavedMove
import domain.storage.SavedPlayerResult

class BrowserSaveRepositoryTest {

    private val store = InMemoryKeyValueStore()
    private val repo = BrowserSaveRepository(store)

    @Test
    fun `a save is one entry in the packed format, GH-237`() {
        repo.save("foo", intArrayOf(1, 0, 2, 3), 2, moveCount = 4)

        assertEquals(mapOf("mordovorot.save.foo" to "~IACI"), store.entries)
    }

    @Test
    fun `an entry saved in the old text format still loads, GH-237`() {
        store.entries["mordovorot.save.old"] = "2\n1 0 2 3\n4\n1 0 3 2\n8 searching\n"

        assertEquals(SavedBoard(2, intArrayOf(1, 0, 2, 3), 4, SavedMordie(intArrayOf(1, 0, 3, 2), 8, found = false)), repo.load("old"))
    }

    @Test
    fun `load returns what save stored, Mordie data included`() {
        val mordie = SavedMordie(intArrayOf(2, 3, 0, 1), moves = 11, found = true)
        repo.save("m", intArrayOf(3, 0, 2, 1), 2, moveCount = 7, mordie = mordie)

        assertEquals(SavedBoard(2, intArrayOf(3, 0, 2, 1), 7, mordie), repo.load("m"))
    }

    @Test
    fun `load returns Mordie's solution and the solution-screen flag, GH-126`() {
        val path = listOf(SavedMove(isRow = false, index = 0, amount = 1), SavedMove(isRow = false, index = 1, amount = 1))
        val mordie = SavedMordie(intArrayOf(2, 3, 0, 1), moves = 2, found = true, solution = path, solutionScreen = true)
        repo.save("s", intArrayOf(2, 3, 0, 1), 2, moveCount = 0, mordie = mordie)

        assertEquals(SavedBoard(2, intArrayOf(2, 3, 0, 1), 0, mordie), repo.load("s"))
    }

    @Test
    fun `load returns the player result of a solution-screen save, GH-273`() {
        val path = listOf(SavedMove(isRow = false, index = 0, amount = 1), SavedMove(isRow = false, index = 1, amount = 1))
        val mordie = SavedMordie(intArrayOf(2, 3, 0, 1), moves = 2, found = true, solution = path, solutionScreen = true, playerResult = SavedPlayerResult(gaveUp = true, moves = 5))
        repo.save("r", intArrayOf(2, 3, 0, 1), 2, moveCount = 0, mordie = mordie)

        assertEquals(SavedBoard(2, intArrayOf(2, 3, 0, 1), 0, mordie), repo.load("r"))
    }

    @Test
    fun `load returns the unproven flag and R, GH-224`() {
        val path = listOf(SavedMove(isRow = false, index = 0, amount = 1), SavedMove(isRow = false, index = 1, amount = 1))
        val mordie = SavedMordie(intArrayOf(2, 3, 0, 1), moves = 2, found = true, solution = path, provenShortest = false, ruledOut = 0)
        repo.save("u", intArrayOf(2, 3, 0, 1), 2, moveCount = 0, mordie = mordie)

        assertEquals(SavedBoard(2, intArrayOf(2, 3, 0, 1), 0, mordie), repo.load("u"))
    }

    @Test
    fun `load returns the tile labels, GH-139`() {
        repo.save("l", intArrayOf(3, 0, 2, 1), 2, moveCount = 7, labels = "letter_pairs")

        assertEquals(SavedBoard(2, intArrayOf(3, 0, 2, 1), 7, labels = "letter_pairs"), repo.load("l"))
    }

    @Test
    fun `load of a missing save is null`() {
        assertNull(repo.load("nope"))
    }

    @Test
    fun `a corrupted entry fails to load with the save's name`() {
        store.entries["mordovorot.save.bad"] = "2x\n0 1 2 3\n"

        val e = assertFailsWith<SaveFileFormatException> { repo.load("bad") }
        assertEquals("Save 'bad' is corrupted: square side is not an integer", e.message)
    }

    @Test
    fun `listSaves is sorted, and ignores other keys and unsafe names`() {
        repo.save("b", intArrayOf(0, 1, 2, 3), 2)
        repo.save("a", intArrayOf(0, 1, 2, 3), 2)
        store.entries["other.app"] = "1"
        store.entries["mordovorot.save."] = "1"
        store.entries["mordovorot.save.x/y"] = "1"

        assertEquals(listOf("a", "b"), repo.listSaves())
    }

    @Test
    fun `exists follows save`() {
        assertFalse(repo.exists("foo"))
        repo.save("foo", intArrayOf(0, 1, 2, 3), 2)
        assertTrue(repo.exists("foo"))
    }

    @Test
    fun `unsafe names are rejected`() {
        for (name in listOf("", " ", "a/b", "a\\b", "..")) {
            assertFalse(repo.isValidName(name), name)
            assertFailsWith<IllegalArgumentException>(name) { repo.save(name, intArrayOf(0, 1, 2, 3), 2) }
            assertFailsWith<IllegalArgumentException>(name) { repo.load(name) }
            assertFailsWith<IllegalArgumentException>(name) { repo.exists(name) }
        }
        assertTrue(store.entries.isEmpty())
    }

    @Test
    fun `an invalid state is rejected and stores nothing`() {
        assertFailsWith<IllegalArgumentException> { repo.save("foo", intArrayOf(0, 0, 2, 3), 2) }
        assertTrue(store.entries.isEmpty())
    }

    @Test
    fun `delete removes a packed entry and an old-text entry, GH-251`() {
        repo.save("packed", intArrayOf(1, 0, 2, 3), 2)
        store.entries["mordovorot.save.old"] = "2\n1 0 2 3\n4\n1 0 3 2\n8 searching\n"

        assertTrue(repo.delete("packed"))
        assertTrue(repo.delete("old"))

        assertTrue(store.entries.isEmpty())
    }

    @Test
    fun `delete removes a corrupted entry without decoding it, GH-251`() {
        store.entries["mordovorot.save.bad"] = "not a save"

        assertTrue(repo.delete("bad"))

        assertTrue(store.entries.isEmpty())
    }

    @Test
    fun `delete leaves the other saves and the preferences alone, GH-251`() {
        repo.save("foo", intArrayOf(0, 1, 2, 3), 2)
        repo.save("bar", intArrayOf(0, 1, 2, 3), 2)
        store.entries["mordovorot.pref.labels"] = "letters"

        repo.delete("foo")

        assertEquals(listOf("bar"), repo.listSaves())
        assertEquals("letters", store.entries["mordovorot.pref.labels"])
    }

    @Test
    fun `delete returns false for a save that is not there, GH-251`() {
        assertFalse(repo.delete("missing"))
    }

    @Test
    fun `delete rejects an unsafe name and removes nothing, GH-251`() {
        repo.save("foo", intArrayOf(0, 1, 2, 3), 2)

        for (name in listOf("", " ", "a/b", "a\\b", "..")) {
            assertFailsWith<IllegalArgumentException>(name) { repo.delete(name) }
        }
        assertEquals(listOf("foo"), repo.listSaves())
    }

    @Test
    fun `delete lets a storage failure through and keeps the save, GH-251`() {
        repo.save("foo", intArrayOf(0, 1, 2, 3), 2)
        store.removeException = IllegalStateException("blocked")

        assertFailsWith<IllegalStateException> { repo.delete("foo") }

        assertTrue(repo.exists("foo"))
    }
}

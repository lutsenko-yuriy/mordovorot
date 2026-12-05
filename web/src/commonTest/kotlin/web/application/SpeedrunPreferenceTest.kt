package web.application

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import domain.storage.PreferenceRepository
import web.infrastructure.storage.BrowserPreferenceRepository
import web.infrastructure.storage.InMemoryKeyValueStore

/** GH-380: the remembered speedrun mode and the save the normal game comes back from. */
class SpeedrunPreferenceTest {

    private object Broken : PreferenceRepository {
        override fun get(key: String): String? = throw IllegalStateException()
        override fun set(key: String, value: String) = throw IllegalStateException()
    }

    private val store = BrowserPreferenceRepository(InMemoryKeyValueStore())

    @Test
    fun `is off with no return save until written`() {
        val preference = SpeedrunPreference(store)

        assertFalse(preference.on())
        assertNull(preference.returnName())
        assertNull(preference.returnSaveName())
    }

    @Test
    fun `keeps the mode and the return save`() {
        SpeedrunPreference(store).apply {
            rememberOn(true)
            rememberReturn("Autosave_numbers_4x4", "mine")
        }

        assertEquals("on", store.get("speedrun"))
        assertEquals("Autosave_numbers_4x4", store.get("speedrun_return"))
        assertEquals("mine", store.get("speedrun_return_name"))
        assertTrue(SpeedrunPreference(store).on())
        assertEquals("Autosave_numbers_4x4", SpeedrunPreference(store).returnName())
        assertEquals("mine", SpeedrunPreference(store).returnSaveName())
    }

    @Test
    fun `forgets both`() {
        val preference = SpeedrunPreference(store)
        preference.rememberOn(true)
        preference.rememberReturn("Autosave_numbers_4x4", "mine")

        preference.rememberOn(false)
        preference.rememberReturn(null, null)

        assertFalse(preference.on())
        assertNull(preference.returnName())
        assertNull(preference.returnSaveName())
    }

    @Test
    fun `a broken store reads as off and takes writes without failing`() {
        val preference = SpeedrunPreference(Broken)

        preference.rememberOn(true)
        preference.rememberReturn("Autosave_numbers_4x4", "mine")

        assertFalse(preference.on())
        assertNull(preference.returnName())
        assertNull(preference.returnSaveName())
    }
}

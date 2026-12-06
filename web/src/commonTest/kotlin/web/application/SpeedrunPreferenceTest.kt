package web.application

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import application.viewmodel.SpeedrunVariant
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

        assertNull(preference.variant())
        assertNull(preference.returnName())
        assertNull(preference.returnSaveName())
    }

    @Test
    fun `keeps the mode and the return save`() {
        SpeedrunPreference(store).apply {
            rememberVariant(SpeedrunVariant.STANDARD)
            rememberReturn("Autosave_numbers_4x4", "mine")
        }

        assertEquals("on", store.get("speedrun"))
        assertEquals("Autosave_numbers_4x4", store.get("speedrun_return"))
        assertEquals("mine", store.get("speedrun_return_name"))
        assertEquals(SpeedrunVariant.STANDARD, SpeedrunPreference(store).variant())
        assertEquals("Autosave_numbers_4x4", SpeedrunPreference(store).returnName())
        assertEquals("mine", SpeedrunPreference(store).returnSaveName())
    }

    @Test
    fun `keeps the hidden start under the same key`() {
        SpeedrunPreference(store).rememberVariant(SpeedrunVariant.HIDDEN)

        assertEquals("hidden", store.get("speedrun"))
        assertEquals(SpeedrunVariant.HIDDEN, SpeedrunPreference(store).variant())

        SpeedrunPreference(store).rememberVariant(null)

        assertEquals("off", store.get("speedrun"))
        assertNull(SpeedrunPreference(store).variant())
    }

    @Test
    fun `a value it does not know is Normal`() {
        store.set("speedrun", "blindfold")

        assertNull(SpeedrunPreference(store).variant())
    }

    @Test
    fun `forgets both`() {
        val preference = SpeedrunPreference(store)
        preference.rememberVariant(SpeedrunVariant.STANDARD)
        preference.rememberReturn("Autosave_numbers_4x4", "mine")

        preference.rememberVariant(null)
        preference.rememberReturn(null, null)

        assertNull(preference.variant())
        assertNull(preference.returnName())
        assertNull(preference.returnSaveName())
    }

    @Test
    fun `a broken store reads as off and takes writes without failing`() {
        val preference = SpeedrunPreference(Broken)

        preference.rememberVariant(SpeedrunVariant.STANDARD)
        preference.rememberReturn("Autosave_numbers_4x4", "mine")

        assertNull(preference.variant())
        assertNull(preference.returnName())
        assertNull(preference.returnSaveName())
    }
}

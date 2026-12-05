package web.application

import domain.storage.PreferenceRepository

/** The remembered speedrun mode (GH-380), kept under `speedrun` as `on` or `off`, and under `speedrun_return` the save the normal game
 *  comes back from, empty for none. A failed read is off with no save; a failed write isn't remembered past this visit. */
class SpeedrunPreference(private val store: PreferenceRepository) {

    fun on(): Boolean = read(MODE) == ON

    fun returnName(): String? = read(RETURN)?.takeIf { it.isNotEmpty() }

    fun rememberOn(on: Boolean) = write(MODE, if (on) ON else OFF)

    fun rememberReturnName(name: String?) = write(RETURN, name.orEmpty())

    private fun read(key: String): String? = try {
        store.get(key)
    } catch (e: Exception) {
        null
    }

    private fun write(key: String, value: String) {
        try {
            store.set(key, value)
        } catch (e: Exception) {
        }
    }

    private companion object {
        const val MODE = "speedrun"
        const val RETURN = "speedrun_return"
        const val ON = "on"
        const val OFF = "off"
    }
}

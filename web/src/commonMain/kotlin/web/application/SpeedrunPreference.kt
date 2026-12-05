package web.application

import application.viewmodel.SpeedrunVariant
import domain.storage.PreferenceRepository

/** The remembered mode (GH-380, GH-381), kept under `speedrun` as `off`, `on` (a standard speedrun) or `hidden`, under `speedrun_return` the save the normal game
 *  comes back from and under `speedrun_return_name` the save name it had, each empty for none. A failed read is Normal with no save; a failed write isn't remembered past this visit. */
class SpeedrunPreference(private val store: PreferenceRepository) {

    /** The remembered variant, `null` for Normal. */
    fun variant(): SpeedrunVariant? = when (read(MODE)) {
        ON -> SpeedrunVariant.STANDARD
        HIDDEN -> SpeedrunVariant.HIDDEN
        else -> null
    }

    fun returnName(): String? = read(RETURN)?.takeIf { it.isNotEmpty() }

    fun returnSaveName(): String? = read(RETURN_NAME)?.takeIf { it.isNotEmpty() }

    fun rememberVariant(variant: SpeedrunVariant?) = write(MODE, when (variant) {
        null -> OFF
        SpeedrunVariant.STANDARD -> ON
        SpeedrunVariant.HIDDEN -> HIDDEN
    })

    fun rememberReturn(name: String?, saveName: String?) {
        write(RETURN, name.orEmpty())
        write(RETURN_NAME, saveName.orEmpty())
    }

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
        const val RETURN_NAME = "speedrun_return_name"
        const val ON = "on"
        const val OFF = "off"
        const val HIDDEN = "hidden"
    }
}

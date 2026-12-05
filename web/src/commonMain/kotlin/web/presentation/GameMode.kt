package web.presentation

import application.viewmodel.SpeedrunVariant

/** What the mode picker shows and asks for (GH-381): the normal game, or a speedrun in [variant]. */
enum class GameMode(val variant: SpeedrunVariant?) {
    NORMAL(null),
    SPEEDRUN(SpeedrunVariant.STANDARD),
    HIDDEN(SpeedrunVariant.HIDDEN);

    companion object {
        fun of(variant: SpeedrunVariant?): GameMode = entries.single { it.variant == variant }
    }
}

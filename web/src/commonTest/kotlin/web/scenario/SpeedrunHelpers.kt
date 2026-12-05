package web.scenario

/** The speedrun switched on at [size] x [size] from the toggle: the explanation, Start speedrun and the size picker (GH-380). */
internal fun WebHarness.switchSpeedrunOn(size: Int = 5) {
    game.speedrun.onToggle()
    game.speedrun.onStartAnswered(true)
    game.onSizeChosen(size)
}

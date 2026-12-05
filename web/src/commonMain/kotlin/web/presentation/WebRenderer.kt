package web.presentation

/** Draws each [WebState] the game publishes - the DOM on the page, a recorder in tests. The page may draw one a moment after [render]
 *  returns: a frame with a [WebState.glide] waits for the browser to picture the old page (GH-380). */
fun interface WebRenderer {
    fun render(state: WebState)

    /** Scrolls the solution's steps by [lines], up when negative (GH-171). */
    fun scrollSteps(lines: Int) {}

    /** How long until the board's label wave is over, `null` when none runs (GH-343): a move waits for it. */
    fun waveRemainingMs(): Double? = null
}

package web.infrastructure.contracts

/** How the install entry installs the game (GH-360); [wire] is `method` in the install events. */
enum class InstallMethod(val wire: String) {
    /** Chrome, Edge and Android: a click opens the browser's own install prompt. */
    BROWSER_PROMPT("browser_prompt"),

    /** Safari: no install API, so a click opens the dialog with the steps. */
    SAFARI_STEPS("safari_steps"),
}

/** Which of Safari's two ways to install the steps dialog words; [wire] is `screen_install_dialog.device`. */
enum class InstallDevice(val wire: String) {
    /** Add to Home Screen, in the Share sheet or the ⋯ menu. */
    PHONE_OR_TABLET("phone_or_tablet"),

    /** Add to Dock, in the File menu. */
    MAC("mac"),
}

/** What the page knows about its browser, collected in the DOM layer so `safariDevice` (the rule, in `InstallEntry.kt`) stays pure (GH-360). */
data class InstallSignals(
    val userAgent: String,
    /** An iPhone or iPad's WebKit: touch points and `-webkit-touch-callout`, which an iPad in desktop mode shows as well. */
    val appleTouch: Boolean,
    /** The browser has `onbeforeinstallprompt`: it is Chromium, and the prompt path serves it. */
    val promptCapable: Boolean,
)

/** The page's seam to the browser's install support (GH-360), like [AppUpdates] (GH-262). */
interface AppInstall {
    /** What the browser is. */
    val signals: InstallSignals

    /** The page runs in the installed app's own window: `display-mode: standalone`, or Safari's `navigator.standalone`. */
    val standalone: Boolean

    /** Starts listening. [onPrompt] is called each time the browser offers its install prompt, at once for one it offered before the page was ready,
     *  [onInstalled] on an `appinstalled` event, which also comes from an install made in the browser's menu. */
    fun start(onPrompt: () -> Unit, onInstalled: () -> Unit)

    /** Opens the browser's prompt, spending the offer. [done] is `true` when accepted, `false` when dismissed, `null` when the prompt couldn't show. */
    fun prompt(done: (Boolean?) -> Unit)
}

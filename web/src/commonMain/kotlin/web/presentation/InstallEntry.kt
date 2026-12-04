package web.presentation

import web.infrastructure.contracts.InstallDevice
import web.infrastructure.contracts.InstallMethod
import web.infrastructure.contracts.InstallSignals

/** Browsers that wrap WebKit on iOS or look like Safari, and have no Add to Home Screen of their own the page could name: Chrome, Firefox, Edge, Opera,
 *  Google, Yandex and DuckDuckGo's. A Mac Safari user agent never carries them. */
private val OTHER_BROWSERS = listOf("CriOS", "FxiOS", "EdgiOS", "OPiOS", "OPT/", "GSA/", "YaBrowser", "DuckDuckGo", "Ddg/", "Chrome", "Chromium", "Edg/", "Firefox", "OPR/")

/** The Safari the steps dialog is for, `null` for any other browser (GH-360, decision 1).
 *  A browser with `onbeforeinstallprompt` is Chromium and gets the prompt instead. The platform comes from [InstallSignals.appleTouch]
 *  (an iPad in desktop mode says `Macintosh` in its user agent too); the user agent only excludes what features can't: other browsers
 *  on iOS, in-app views, which have no `Safari/` token, and on a Mac any Safari before 17, which has no Add to Dock. */
internal fun safariDevice(signals: InstallSignals): InstallDevice? {
    val agent = signals.userAgent
    if (signals.promptCapable || "Safari/" !in agent) return null
    if (OTHER_BROWSERS.any { it in agent }) return null
    return when {
        signals.appleTouch -> InstallDevice.PHONE_OR_TABLET
        "Macintosh" in agent && safariMajor(agent) >= MAC_ADD_TO_DOCK -> InstallDevice.MAC
        else -> null
    }
}

private const val MAC_ADD_TO_DOCK = 17

private fun safariMajor(agent: String): Int =
    Regex("Version/(\\d+)").find(agent)?.groupValues?.get(1)?.toIntOrNull() ?: 0

/** The entry the footer shows, `null` for none (GH-360): the browser's prompt is waiting, or this is a Safari that can add the game, and nothing
 *  rules it out: it is [enabled] (the kill switch), the page isn't the installed app's own window ([standalone]), the game isn't [installed]
 *  already, the tutorial is behind the player ([tutorialDone]) and none runs ([tutorialRunning], a replay too), and no new version is
 *  waiting ([updateReady]: its notice takes the entry's place). */
internal fun installEntry(
    promptWaiting: Boolean,
    safari: InstallDevice?,
    standalone: Boolean,
    installed: Boolean,
    tutorialDone: Boolean,
    tutorialRunning: Boolean,
    updateReady: Boolean,
    enabled: Boolean,
): InstallMethod? = when {
    !enabled || standalone || installed || !tutorialDone || tutorialRunning || updateReady -> null
    promptWaiting -> InstallMethod.BROWSER_PROMPT
    safari != null -> InstallMethod.SAFARI_STEPS
    else -> null
}

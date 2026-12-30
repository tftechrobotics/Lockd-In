// Stand-ins for the parts that talk to Android. Same names as the app's own, sample behaviour.
package app.lockdin.enforce
import android.content.Context
import android.content.Intent
import app.lockdin.engine.*
import app.lockdin.state.*
import preview.Demo
data class LaunchableApp(val packageName: String, val label: String)
object InstalledApps {
    val apps = listOf("com.google.android.youtube" to "YouTube", "com.instagram.android" to "Instagram", "com.zhiliaoapp.musically" to "TikTok", "com.snapchat.android" to "Snapchat", "com.reddit.frontpage" to "Reddit", "com.discord" to "Discord", "com.netflix.mediaclient" to "Netflix", "com.android.chrome" to "Chrome", "com.google.android.gm" to "Gmail", "com.google.android.apps.maps" to "Maps", "com.spotify.music" to "Spotify", "com.google.android.apps.youtube.music" to "YouTube Music")
    fun launchable(c: Context) = apps.map { LaunchableApp(it.first, it.second) }.sortedBy { it.label.lowercase() }
    fun label(c: Context, p: String) = apps.firstOrNull { it.first == p }?.second ?: p
    fun require(p: String) = label(Context(), p).also { if (it == p) error("not installed") }
    fun icon(c: Context, p: String, px: Int): android.graphics.Bitmap? = preview.letterIcon(label(c, p), px) }
object Capabilities {
    fun accessibility(c: Context) = Demo.accessibility; fun usageAccess(c: Context) = Demo.usage; fun displayOverApps(c: Context) = Demo.overlay
    fun notifications(c: Context) = Demo.notifications; fun batteryUnrestricted(c: Context) = Demo.battery
    fun detection(c: Context) = BlockPolicy.detection(accessibility(c), usageAccess(c), displayOverApps(c)); fun missing(c: Context) = detection(c).second
    fun accessibilitySettings() = Intent("accessibility"); fun usageAccessSettings(c: Context) = Intent("usage access"); fun displayOverAppsSettings(c: Context) = Intent("display over other apps"); fun batterySettings() = Intent("battery"); fun notificationSettings(c: Context) = Intent("notifications")
    fun open(c: Context, i: Intent) = Demo.openAndroid(i) }
object ShareWindow { fun allows(p: String, now: Long) = false; fun share(c: Context, text: String, title: String) { Demo.toast = "Android’s share sheet opens here: “$title”." } }
object FocusService { var isRunning = false
    fun evaluate(s: ActiveSession, now: Long): Snapshot = Session.evaluate(Session.occurrenceFrom(s.start, s.segments), s.controls, now)
    fun describe(m: Set<Capability>) = m.joinToString(" and ") { when (it) { Capability.USAGE_ACCESS -> "Usage access"; Capability.DISPLAY_OVER_APPS -> "Display over other apps"; Capability.ACCESSIBILITY -> "Accessibility" } }.ifEmpty { "a permission" } }

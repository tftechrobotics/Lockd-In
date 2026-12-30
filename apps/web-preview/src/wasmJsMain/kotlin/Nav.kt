// Keeps the preview on the page being reviewed: anything that would open another screen is held, and the
// reviewer is told which page it leads to. With "follow" on, it goes there and the reviewer follows along.
package preview
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.*
import app.lockdin.state.AppState
import app.lockdin.ui.*
import kotlinx.coroutines.delay

@JsFun("(id, stay) => globalThis.__nav && globalThis.__nav(id, stay)") external fun tellNav(id: String, stay: Boolean)
object Nav {
    var armed by mutableStateOf(false); var follow by mutableStateOf(false)
    /** True when a change that leads to page [id] may happen. */
    fun allow(id: String?): Boolean { if (!armed) return true; if (id != null) tellNav(id, !follow); return follow }
    fun route(r: Route) = when (r) { Route.FOCUS -> "home"; Route.SCHEDULE -> "schedule"; Route.PROFILES -> "profiles"; Route.HISTORY -> "history"; Route.DEVICES -> "settings-blocking"; Route.SETTINGS -> "settings" }
    fun settings(p: SettingsPage?) = when (p) { null -> "settings"; SettingsPage.ACCOUNT -> "settings-account"; SettingsPage.BLOCKING -> "settings-blocking"; SettingsPage.ENDING -> "settings-ending"; SettingsPage.NOTIFICATIONS -> "settings-notifications"; SettingsPage.SESSIONS -> "settings-sessions"; SettingsPage.LOOK -> "settings-look"; SettingsPage.CALENDAR -> "settings-calendar"; SettingsPage.DATA -> "settings-data"; SettingsPage.HELP -> "settings-help" }
    fun step(n: Int) = listOf("welcome-4", "account-create", "first-profile", "first-blocking", "first-partner").getOrElse(n + 1) { "home-first" }
}
class Guarded<T>(first: T, private val id: (T) -> String?) : MutableState<T> { private val s = mutableStateOf(first)
    override var value: T get() = s.value; set(v) { if (v != s.value && Nav.allow(id(v))) s.value = v }
    override fun component1() = value; override fun component2(): (T) -> Unit = { value = it } }
fun <T> guarded(first: T, id: (T) -> String?): MutableState<T> = Guarded(first, id)
/** The same for screens that follow from the saved state: a session starting or ending, setup, the tour, deletions. */
fun gate(old: AppState, new: AppState): AppState { if (!Nav.armed) return new; val a = old.active; val b = new.active; val at = b?.controls?.emergencyRecoveryAt
    val id = when { a?.id != b?.id -> if (b != null) "session" else "home"
        at != null && at != a?.controls?.emergencyRecoveryAt && at <= Demo.now() + 50 -> "recap"
        old.onboarded != new.onboarded -> "home-first"; old.tourStep != new.tourStep -> if (new.tourStep < 0) "home" else "tour-${new.tourStep + 1}"
        new.schedule.isEmpty() && new.presets.isEmpty() && old.account != null && new.account == null -> return new
        new.profiles.size < old.profiles.size || new.presets.size < old.presets.size -> "profiles"; else -> return new }
    return if (Nav.allow(id)) new else old }
/** Welcome slides: the slide plays, then comes back to the one being reviewed. */
@Composable fun PagerStay(p: PagerState) { LaunchedEffect(p) { var home = p.settledPage
    snapshotFlow { p.settledPage to Nav.armed }.collect { (at, armed) -> if (!armed || at == home) { if (!armed) home = at } else if (Nav.allow("welcome-${at + 1}")) home = at else { delay(700); p.animateScrollToPage(home) } } } }

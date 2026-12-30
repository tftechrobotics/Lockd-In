package preview
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.key.*
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.*
import app.lockdin.audio.*
import app.lockdin.enforce.*
import app.lockdin.engine.*
import app.lockdin.state.*
import app.lockdin.ui.*
import kotlinx.browser.document
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

/** What the page around the preview asks for; `n` changes on every request, so "Restart" works too. */
class Ask(val id: String, val dark: Boolean, val still: Boolean, val n: Int)
var ask by mutableStateOf<Ask?>(null)
var theme by mutableStateOf(false)
@OptIn(ExperimentalJsExport::class) @JsExport fun showPage(id: String, dark: Boolean, still: Boolean) { theme = dark; ask = Ask(id, dark, still, (ask?.n ?: 0) + 1) }
@OptIn(ExperimentalJsExport::class) @JsExport fun setFollow(on: Boolean) { Nav.follow = on }
@OptIn(ExperimentalJsExport::class) @JsExport fun goBack() { Demo.back.lastOrNull()?.invoke() }
@OptIn(ExperimentalJsExport::class) @JsExport fun screenText(): String = Driver.labels().joinToString("\n")
@JsFun("(id, missed) => globalThis.__shown && globalThis.__shown(id, missed)") external fun tellShown(id: String, missed: String)
@JsFun("() => globalThis.__ready && globalThis.__ready()") external fun tellReady()

@OptIn(ExperimentalComposeUiApi::class)
fun main() { ComposeViewport(document.getElementById("phone")!!) { val fonts = androidx.compose.ui.platform.LocalFontFamilyResolver.current; LaunchedEffect(Unit) { fonts.preload(androidx.compose.ui.text.font.FontFamily(androidx.compose.ui.text.platform.Font("symbols", Assets.bytes("symbols")))); tellReady() }; val d = androidx.compose.ui.platform.LocalDensity.current; val w = androidx.compose.ui.platform.LocalWindowInfo.current.containerSize.width
    // Drawn at the size it's shown, so text stays sharp: 412 dp always fill the width.
    CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides if (w > 0) Density(w / 412f, d.fontScale) else d) { ask?.let { a -> key(a.n) { Phone(a) } } } } }

@Composable private fun Phone(a: Ask) {
    val scene = remember { Nav.armed = false; Demo.reset(true); Demo.still = a.still; StudyPlayer.reset(); app.lockdin.partner.PartnerService.reset(); SettingsNav.page = null; Resumes.route = null; EnforcerStatus.clear(); Splash.played = true
        (Scenes.all[a.id] ?: Scenes.all["home"]!!)().also { if (!it.permissions) { Demo.accessibility = false; Demo.usage = false; Demo.overlay = false } } }
    val hist = remember { HistoryStore(emptyList()) {}.also { Scenes.pastDays(it, scene.history, scene.slips) } }
    // A session page starts its session once the page is visible, so the lock is seen closing.
    val opens = scene.steps.isEmpty() && a.id in setOf("session", "session-background", "session-timer-only")
    val store = remember { Store(scene.state.copy(active = scene.state.active.takeIf { !opens }, theme = if (a.dark) ThemeChoice.DARK else ThemeChoice.LIGHT)) {}.also { it.onLeft = { x, st, now -> hist.record(x, st, now) } } }
    val dark = when (store.state.theme) { ThemeChoice.DARK -> true; ThemeChoice.LIGHT -> false; else -> isSystemInDarkTheme() }
    // The blocking service's part: report protection shortly after a session starts, if permissions allow.
    LaunchedEffect(Unit) { while (true) { val s = store.state.active; if (s != null && s.rules.restrictsAnything && Capabilities.missing(android.content.Context()).isEmpty()) EnforcerStatus.publish(EnforcerStatus.Report(s.id, Protection.PROTECTING, emptySet())) else EnforcerStatus.clear(); delay(400) } }
    var covered by remember { mutableStateOf(scene.special) }
    var started by remember { mutableStateOf(false) } // the cover over the preview has lifted: opening animations may play
    // Everything up to the last tap happens behind the cover; the last one is seen, with its animation.
    LaunchedEffect(Unit) { delay(350); val last = scene.steps.indexOfLast { it[0] !in ">+" }.coerceAtLeast(0)
        val missed = Driver.run(scene.steps.take(last)); delay(80)
        if (opens) { StartIntro.request(scene.state.active!!.id); store.update { it.copy(active = scene.state.active) } }
        tellShown(a.id, missed ?: ""); delay(260); started = true
        if (missed == null) { if (scene.steps.isNotEmpty()) delay(160); Driver.run(scene.steps.drop(last))?.let { tellShown(a.id, it) } }
        delay(400); Nav.armed = true
        // A page that is itself a pop-up opens again a moment after it's closed.
        if (Popups.open > 0) while (true) { snapshotFlow { Popups.open }.first { it == 0 }; delay(650); if (Nav.follow) break; Nav.armed = false; Driver.run(scene.steps.drop(last)); delay(350); Nav.armed = true } }
    Box(Modifier.fillMaxSize().onGloballyPositioned { Driver.root = it }.onPreviewKeyEvent { if (it.key == Key.Escape && it.type == KeyEventType.KeyDown) { goBack(); true } else false }) {
        if (scene.state.active == null || scene.steps.isNotEmpty() || a.id != "recap" || started) LockdInApp(store, AppClock.System, java.time.ZoneId.systemDefault(), dark, history = hist)
        LockdInTheme(dark) { val c = LocalColors.current
            when (covered) { null -> {}
                "splash" -> Box(Modifier.fillMaxSize().background(c.ground)) { if (started) { var again by remember { mutableStateOf(0) }; key(again) { SplashScreen { if (Nav.follow) covered = null else again++ } } } }
                else -> { Store.shared = store; BlockScreen(if (covered == "site") "youtube.com" else "YouTube", covered == "site", "com.google.android.youtube", covered == "music", { if (Nav.allow("home")) covered = null }, { if (Nav.allow("session-details")) covered = null }, {}) } }
            Pickers()
            Row(Modifier.fillMaxWidth().padding(start = 26.dp, end = 22.dp, top = 13.dp), verticalAlignment = Alignment.CenterVertically) { Text(Fmt.clock(Demo.now()).substringBefore(' '), style = UiType.caption, color = c.ink); Spacer(Modifier.weight(1f)); Box(Modifier.size(22.dp, 11.dp).border(1.dp, c.ink, RoundedCornerShape(3.dp)).padding(2.dp)) { Box(Modifier.fillMaxHeight().width(13.dp).background(c.ink, RoundedCornerShape(1.dp))) } }
            Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp).size(118.dp, 4.dp).background(c.ink.copy(alpha = .8f), CircleShape))
            Demo.toast?.let { t -> LaunchedEffect(t) { delay(3_600); Demo.toast = null }; Box(Modifier.align(Alignment.BottomCenter).padding(horizontal = 26.dp, vertical = 104.dp).background(c.ink, RoundedCornerShape(14.dp)).padding(horizontal = 16.dp, vertical = 11.dp)) { Text(t, style = UiType.caption, color = c.onInk) } }
        }
    }
}

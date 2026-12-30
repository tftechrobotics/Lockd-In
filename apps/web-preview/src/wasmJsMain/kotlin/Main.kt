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

/** What the page around the preview asks for; `n` changes on every request, so "Restart" works too. */
class Ask(val id: String, val dark: Boolean, val still: Boolean, val n: Int)
var ask by mutableStateOf<Ask?>(null)
var theme by mutableStateOf(false)
@OptIn(ExperimentalJsExport::class) @JsExport fun showPage(id: String, dark: Boolean, still: Boolean) { theme = dark; ask = Ask(id, dark, still, (ask?.n ?: 0) + 1) }
@OptIn(ExperimentalJsExport::class) @JsExport fun goBack() { Demo.back.lastOrNull()?.invoke() }
@OptIn(ExperimentalJsExport::class) @JsExport fun screenText(): String = Driver.labels().joinToString("\n")
@JsFun("(id, missed) => globalThis.__shown && globalThis.__shown(id, missed)") external fun tellShown(id: String, missed: String)
@JsFun("() => globalThis.__ready && globalThis.__ready()") external fun tellReady()

@OptIn(ExperimentalComposeUiApi::class)
fun main() { ComposeViewport(document.getElementById("phone")!!) { val fonts = androidx.compose.ui.platform.LocalFontFamilyResolver.current; LaunchedEffect(Unit) { fonts.preload(androidx.compose.ui.text.font.FontFamily(androidx.compose.ui.text.platform.Font("symbols", Assets.bytes("symbols")))); tellReady() }; ask?.let { a -> key(a.n) { Phone(a) } } } }

@Composable private fun Phone(a: Ask) {
    val scene = remember { Demo.reset(true); Demo.still = a.still; StudyPlayer.reset(); app.lockdin.partner.PartnerService.reset(); SettingsNav.page = null; Resumes.route = null; EnforcerStatus.clear(); Splash.played = true
        (Scenes.all[a.id] ?: Scenes.all["home"]!!)().also { if (!it.permissions) { Demo.accessibility = false; Demo.usage = false; Demo.overlay = false } } }
    val hist = remember { HistoryStore(emptyList()) {}.also { Scenes.pastDays(it, scene.history, scene.slips) } }
    val store = remember { Store(scene.state.copy(theme = if (a.dark) ThemeChoice.DARK else ThemeChoice.LIGHT)) {}.also { it.onLeft = { x, st, now -> hist.record(x, st, now) } } }
    val dark = when (store.state.theme) { ThemeChoice.DARK -> true; ThemeChoice.LIGHT -> false; else -> isSystemInDarkTheme() }
    // The blocking service's part: report protection shortly after a session starts, if permissions allow.
    LaunchedEffect(Unit) { while (true) { val s = store.state.active; if (s != null && s.rules.restrictsAnything && Capabilities.missing(android.content.Context()).isEmpty()) EnforcerStatus.publish(EnforcerStatus.Report(s.id, Protection.PROTECTING, emptySet())) else EnforcerStatus.clear(); delay(400) } }
    var covered by remember { mutableStateOf(scene.special) }
    var started by remember { mutableStateOf(false) } // the cover over the preview has lifted: opening animations may play
    LaunchedEffect(Unit) { delay(350); val missed = Driver.run(scene.steps); delay(120); tellShown(a.id, missed ?: ""); delay(260); started = true }
    Box(Modifier.fillMaxSize().onGloballyPositioned { Driver.root = it }.onPreviewKeyEvent { if (it.key == Key.Escape && it.type == KeyEventType.KeyDown) { goBack(); true } else false }) {
        if (scene.state.active == null || scene.steps.isNotEmpty() || a.id != "recap" || started) LockdInApp(store, AppClock.System, java.time.ZoneId.systemDefault(), dark, history = hist)
        LockdInTheme(dark) { val c = LocalColors.current
            when (covered) { null -> {}
                "splash" -> Box(Modifier.fillMaxSize().background(c.ground)) { if (started) SplashScreen { covered = null } }
                else -> { Store.shared = store; BlockScreen(if (covered == "site") "youtube.com" else "YouTube", covered == "site", "com.google.android.youtube", covered == "music", { covered = null }, { covered = null }, { covered = null }) } }
            Pickers()
            Row(Modifier.fillMaxWidth().padding(start = 26.dp, end = 22.dp, top = 13.dp), verticalAlignment = Alignment.CenterVertically) { Text(Fmt.clock(Demo.now()).substringBefore(' '), style = UiType.caption, color = c.ink); Spacer(Modifier.weight(1f)); Box(Modifier.size(22.dp, 11.dp).border(1.dp, c.ink, RoundedCornerShape(3.dp)).padding(2.dp)) { Box(Modifier.fillMaxHeight().width(13.dp).background(c.ink, RoundedCornerShape(1.dp))) } }
            Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp).size(118.dp, 4.dp).background(c.ink.copy(alpha = .8f), CircleShape))
            Demo.toast?.let { t -> LaunchedEffect(t) { delay(3_600); Demo.toast = null }; Box(Modifier.align(Alignment.BottomCenter).padding(horizontal = 26.dp, vertical = 104.dp).background(c.ink, RoundedCornerShape(14.dp)).padding(horizontal = 16.dp, vertical = 11.dp)) { Text(t, style = UiType.caption, color = c.onInk) } }
        }
    }
}

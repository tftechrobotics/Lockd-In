package preview
import android.app.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.*
import app.lockdin.enforce.*
import kotlin.io.encoding.*

@JsFun("(n) => globalThis.__assets[n]") external fun jsAsset(n: String): String
@JsFun("() => performance.now()") external fun perf(): Double

object Assets { private val b = mutableMapOf<String, ByteArray>(); private val im = mutableMapOf<String, ImageBitmap>()
    @OptIn(ExperimentalEncodingApi::class) fun bytes(n: String) = b.getOrPut(n) { Base64.decode(jsAsset(n)) }
    fun image(n: String) = im.getOrPut(n) { org.jetbrains.skia.Image.makeFromEncoded(bytes(n)).toComposeImageBitmap() }
    fun typeface(n: String) = org.jetbrains.skia.FontMgr.default.makeFromData(org.jetbrains.skia.Data.makeFromBytes(bytes(n))) }

/** Everything the stand-ins share: the clock, the phone's permissions and notes about Android screens. */
object Demo {
    const val START = 1_793_750_400_000L // Tue 3 Nov 2026, 6:00 PM in the sample zone
    private var t0 = perf(); private var skip = 0L
    fun elapsed(): Long = 100_000 + (perf() - t0).toLong() + skip; fun now(): Long = START + (perf() - t0).toLong() + skip
    fun skipMinutes(m: Int) { skip += m * 60_000L }
    var still by mutableStateOf(false)
    val granted = mutableStateListOf<String>(); var accessibility by mutableStateOf(true); var usage by mutableStateOf(true); var overlay by mutableStateOf(true); var notifications by mutableStateOf(true); var battery by mutableStateOf(false); var exact by mutableStateOf(false)
    var picker by mutableStateOf<Any?>(null); var toast by mutableStateOf<String?>(null); val back = mutableStateListOf<() -> Unit>()
    val roots = mutableListOf<LayoutCoordinates>()
    fun reset(permissions: Boolean) { t0 = perf(); skip = 0; granted.clear(); accessibility = permissions; usage = permissions; overlay = permissions; notifications = true; battery = false; exact = false; picker = null; toast = null; roots.clear() }
    fun grant(p: String) { granted += p; if (p == "POST_NOTIFICATIONS") notifications = true; app.lockdin.ui.Resumes.bump() }
    /** Turns the permission on, as if the person had done it on Android's own screen. */
    fun openAndroid(i: android.content.Intent) { val a = i.action
        when (a) { "accessibility" -> accessibility = true; "usage access" -> usage = true; "display over other apps" -> overlay = true; "battery" -> battery = true; "alarms and reminders" -> exact = true }
        toast = if (a.startsWith("chooser:")) "Android’s share sheet opens here: “${a.drop(8)}”." else if (a == "app info" || a == "notifications") "Android’s $a screen opens here." else "Android’s $a screen opens here. The preview switched it on."
        app.lockdin.ui.Resumes.bump() }
}
/** Room for the status bar and the gesture bar, which the browser doesn't have. */
val WindowInsets.Companion.safeDrawing: WindowInsets get() = WindowInsets(top = 44.dp, bottom = 22.dp)

@Composable fun TrackedDialog(onDismissRequest: () -> Unit, properties: DialogProperties, content: @Composable () -> Unit) = Dialog(onDismissRequest, properties) { Box(Modifier.onGloballyPositioned { if (it !in Demo.roots) Demo.roots += it }.background(app.lockdin.ui.LocalColors.current.ground).padding(top = 34.dp)) { content() } }

private val iconColors = listOf(0xFFE53935, 0xFFD81B60, 0xFF222222, 0xFFFDD835, 0xFFFF7043, 0xFF5C6BC0, 0xFFB71C1C, 0xFF1E88E5, 0xFFEF5350, 0xFF43A047, 0xFF1DB954, 0xFFFF1744)
/** Sample app icons: a letter on a colour, not the real logos. */
fun letterIcon(label: String, px: Int): android.graphics.Bitmap { val n = px.coerceAtLeast(8); val bmp = ImageBitmap(n, n); val c = Canvas(bmp); val i = InstalledApps.apps.indexOfFirst { it.second == label }.coerceAtLeast(0)
    c.drawRoundRect(0f, 0f, n.toFloat(), n.toFloat(), n * .26f, n * .26f, Paint().apply { color = Color(iconColors[i % iconColors.size]); isAntiAlias = true })
    val f = org.jetbrains.skia.Font(Assets.typeface("source_sans_600"), n * .62f); val w = f.measureTextWidth(label.take(1))
    c.nativeCanvas.drawString(label.take(1), (n - w) / 2, n * .71f, f, org.jetbrains.skia.Paint().apply { color = if (label == "Snapchat") 0xFF222222.toInt() else -1; isAntiAlias = true }); return android.graphics.Bitmap(bmp) }

@OptIn(ExperimentalMaterial3Api::class) @Composable fun Pickers() { val c = app.lockdin.ui.LocalColors.current
    when (val p = Demo.picker) {
        is TimePickerDialog -> { val s = remember(p) { TimePickerState(p.h, p.m, false) }; AlertDialog({ Demo.picker = null }, { TextButton({ p.on(PickerView(), s.hour, s.minute); Demo.picker = null }) { Text("OK") } }, dismissButton = { TextButton({ Demo.picker = null }) { Text("Cancel") } }, text = { TimePicker(s) }, containerColor = c.surface) }
        is DatePickerDialog -> { val s = rememberDatePickerState(java.time.LocalDate.of(p.y, p.m + 1, p.d).toEpochDay() * 86_400_000L); DatePickerDialog({ Demo.picker = null }, { TextButton({ s.selectedDateMillis?.let { val d = java.time.LocalDate.ofEpochDay(it / 86_400_000L); p.on(PickerView(), d.year, d.monthValue - 1, d.dayOfMonth) }; Demo.picker = null }) { Text("OK") } }, dismissButton = { TextButton({ Demo.picker = null }) { Text("Cancel") } }) { DatePicker(s) } }
        else -> {} } }

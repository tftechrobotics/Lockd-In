package androidx.compose.ui.platform
import androidx.compose.runtime.staticCompositionLocalOf
class Configuration(val screenWidthDp: Int, val screenHeightDp: Int)
val LocalContext = staticCompositionLocalOf { android.content.Context() }
val LocalConfiguration = staticCompositionLocalOf { Configuration(412, 915) }
val LocalView = staticCompositionLocalOf { android.view.View() }

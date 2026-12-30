package androidx.compose.ui.text.font
import app.lockdin.ResNames
fun Font(resId: Int, weight: FontWeight = FontWeight.Normal, style: FontStyle = FontStyle.Normal): Font { val n = ResNames.names[resId]!!; return androidx.compose.ui.text.platform.Font(n, preview.Assets.bytes(n), weight, style) }

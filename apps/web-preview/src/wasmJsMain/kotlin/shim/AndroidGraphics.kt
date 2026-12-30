// Android's Paint and Path calls used by the lock and the word background, drawn with Skia.
package android.graphics
import org.jetbrains.skia.*
typealias Path = org.jetbrains.skia.Path
class Bitmap(val image: androidx.compose.ui.graphics.ImageBitmap) { fun compress(f: CompressFormat, q: Int, o: java.io.OutputStream) = true; enum class CompressFormat { JPEG, PNG } }
object BitmapFactory { class Options { var inJustDecodeBounds = false; var inSampleSize = 1; var outWidth = 0; var outHeight = 0 }; fun decodeFile(p: String): Bitmap? = null; fun decodeStream(i: java.io.InputStream, r: Any?, o: Options? = null): Bitmap? = null }
class Typeface(val bytes: String) { companion object { const val BOLD = 1; val SERIF = Typeface("literata_display_700"); fun create(t: Typeface, s: Int) = t } }
class Paint(flags: Int = 0) { var color = 0; var typeface: Typeface? = null; var textScaleX = 1f; var textSize = 12f; var textAlign = Align.LEFT; var shadow: FloatArray? = null; var shadowColor = 0
    fun setShadowLayer(r: Float, dx: Float, dy: Float, c: Int) { shadow = floatArrayOf(r, dx, dy); shadowColor = c }
    fun skia() = org.jetbrains.skia.Paint().also { it.color = color; it.isAntiAlias = true; shadow?.let { s -> it.imageFilter = ImageFilter.makeDropShadow(s[1], s[2], s[0] * 0.5f, s[0] * 0.5f, shadowColor) } }
    fun font() = Font(typeface?.let { preview.Assets.typeface(it.bytes) }, textSize).also { it.scaleX = textScaleX }
    fun measureText(t: String) = font().measureTextWidth(t)
    enum class Align { LEFT, CENTER }; companion object { const val ANTI_ALIAS_FLAG = 1 } }

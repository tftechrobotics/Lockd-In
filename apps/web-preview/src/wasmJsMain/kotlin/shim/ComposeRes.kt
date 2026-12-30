package androidx.compose.ui.res
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.painter.*
import androidx.compose.ui.graphics.vector.*
import androidx.compose.ui.unit.dp
import app.lockdin.ResNames
private val wordmark by lazy { ImageVector.Builder("wordmark", ResNames.wmW.dp, ResNames.wmH.dp, ResNames.wmW, ResNames.wmH).apply { ResNames.wordmark.forEach { addPath(addPathNodes(it), fill = SolidColor(Color.Black)) } }.build() }
@Composable fun painterResource(id: Int): Painter = if (id == 1) rememberVectorPainter(wordmark) else remember(id) { BitmapPainter(preview.Assets.image(ResNames.names[id]!!)) }

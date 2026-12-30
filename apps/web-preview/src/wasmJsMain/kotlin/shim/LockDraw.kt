package app.lockdin.ui
fun org.jetbrains.skia.Canvas.drawPath(p: org.jetbrains.skia.Path, a: android.graphics.Paint) { drawPath(p, a.skia()) }
fun org.jetbrains.skia.Canvas.drawCircle(x: Float, y: Float, r: Float, a: android.graphics.Paint) { drawCircle(x, y, r, a.skia()) }
fun org.jetbrains.skia.Canvas.drawText(t: String, x: Float, y: Float, a: android.graphics.Paint) { val f = a.font(); drawString(t, x - if (a.textAlign == android.graphics.Paint.Align.CENTER) f.measureTextWidth(t) / 2 else 0f, y, f, a.skia()) }

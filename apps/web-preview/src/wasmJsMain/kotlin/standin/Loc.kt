package app.lockdin.loc
import android.content.Context
object Geofences { fun foreground(c: Context) = "FINE" in preview.Demo.granted; fun background(c: Context) = "BACKGROUND" in preview.Demo.granted; fun ready(c: Context) = foreground(c) && background(c); fun current(c: Context, on: (Triple<Double, Double, Float>?) -> Unit) = on(Triple(40.1125, -88.2269, 12f)) }

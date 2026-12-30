package android.os
object Build { object VERSION { const val SDK_INT = 35 }; const val MANUFACTURER = "Preview"; const val MODEL = "Phone" }
object SystemClock { fun elapsedRealtime() = preview.Demo.elapsed(); fun uptimeMillis() = preview.Demo.elapsed() }

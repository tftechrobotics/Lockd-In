package android.view
object HapticFeedbackConstants { const val CLOCK_TICK = 1; const val CONFIRM = 2; const val VIRTUAL_KEY = 3 }
object SoundEffectConstants { const val CLICK = 1 }
class View { fun performHapticFeedback(c: Int) = true; fun playSoundEffect(c: Int) {} }

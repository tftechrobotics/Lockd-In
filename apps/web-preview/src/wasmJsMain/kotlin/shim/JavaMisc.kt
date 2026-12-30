package java.util
class Locale(val tag: String) { companion object { val US = Locale("en-US"); val ROOT = US; fun getDefault() = US } }
class Date(val time: Long)
class UUID(private val s: String) { override fun toString() = s; companion object { private var n = 0; fun randomUUID() = UUID("preview-${kotlin.random.Random.nextInt(1_000_000)}-${n++}") } }

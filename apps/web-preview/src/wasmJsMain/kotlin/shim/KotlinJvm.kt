// What Kotlin on Android gets from the JVM without an import.
@file:Suppress("INVISIBLE_REFERENCE")
package kotlin
typealias System = java.lang.System
object Math { const val PI = kotlin.math.PI; fun toRadians(d: Double) = d * PI / 180; fun toDegrees(r: Double) = r * 180 / PI; fun floorMod(a: Int, b: Int) = a.mod(b); fun abs(a: Int) = if (a < 0) -a else a }
@Target(AnnotationTarget.FIELD, AnnotationTarget.PROPERTY) annotation class Volatile
annotation class Synchronized
inline fun <T> synchronized(l: Any, b: () -> T): T = b()
fun String.format(vararg a: Any?): String { var i = 0; return Regex("%(0?)(\\d*)(?:\\.(\\d+))?([dsfx%])").replace(this) { m -> val (z, w, p, t) = m.destructured; if (t == "%") "%" else { val v = a[i++]
    val s = when (t) { "f" -> { val n = p.ifEmpty { "6" }.toInt(); var k = 1L; repeat(n) { k *= 10 }; val x = kotlin.math.round((v as Number).toDouble() * k).toLong(); val u = kotlin.math.abs(x); (if (x < 0) "-" else "") + (u / k) + if (n > 0) "." + (u % k).toString().padStart(n, '0') else "" }; else -> v.toString() }
    s.padStart(w.ifEmpty { "0" }.toInt(), if (z == "0") '0' else ' ') } } }
fun String.toByteArray() = encodeToByteArray()

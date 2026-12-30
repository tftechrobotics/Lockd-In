package java.time.format
import java.time.*
import java.util.Locale
enum class TextStyle { FULL, SHORT, NARROW }
enum class FormatStyle { FULL, LONG, MEDIUM, SHORT }
class DateTimeFormatter(private val pattern: String) {
    fun withLocale(l: Locale) = this; fun withZone(z: ZoneId) = this
    fun format(t: TemporalLike): String { val d = t.dateOrNull; val h = t.timeOrNull; val o = StringBuilder(); var i = 0
        while (i < pattern.length) { val c = pattern[i]
            if (c == '\'') { val e = pattern.indexOf('\'', i + 1); if (e == i + 1) o.append('\'') else o.append(pattern.substring(i + 1, e)); i = e + 1; continue }
            if (!c.isLetter()) { o.append(c); i++; continue }
            var n = 1; while (i + n < pattern.length && pattern[i + n] == c) n++
            fun p(v: Int) = v.toString().padStart(if (n >= 2) 2 else 1, '0')
            o.append(when (c) { 'E' -> d!!.dayOfWeek.getDisplayName(if (n == 4) TextStyle.FULL else if (n == 5) TextStyle.NARROW else TextStyle.SHORT, Locale.US)
                'M', 'L' -> if (n >= 4) d!!.month.getDisplayName(TextStyle.FULL, Locale.US) else if (n == 3) d!!.month.getDisplayName(TextStyle.SHORT, Locale.US) else p(d!!.monthValue)
                'd' -> p(d!!.dayOfMonth); 'y', 'u' -> if (n == 2) (d!!.year % 100).toString() else d!!.year.toString()
                'h' -> p((h!!.hour + 11) % 12 + 1); 'H' -> p(h!!.hour); 'm' -> p(h!!.minute); 's' -> p(h!!.second); 'a' -> if (h!!.hour < 12) "AM" else "PM"; else -> "" }); i += n }
        return o.toString() }
    companion object { fun ofPattern(p: String) = DateTimeFormatter(p); fun ofPattern(p: String, l: Locale) = DateTimeFormatter(p)
        fun ofLocalizedTime(s: FormatStyle) = DateTimeFormatter("h:mm a"); fun ofLocalizedDate(s: FormatStyle) = DateTimeFormatter(if (s == FormatStyle.FULL) "EEEE, MMMM d, yyyy" else "MMM d, yyyy")
        val ISO_LOCAL_DATE = DateTimeFormatter("yyyy-MM-dd"); val ISO_LOCAL_TIME = DateTimeFormatter("HH:mm") } }

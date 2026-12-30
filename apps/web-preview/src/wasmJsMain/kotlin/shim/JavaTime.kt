// The small part of java.time the app uses. The sample zone is a fixed UTC-6 (Chicago in November).
@file:Suppress("unused")
package java.time
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

enum class DayOfWeek { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY;
    val value get() = ordinal + 1
    fun plus(n: Long) = entries[(((ordinal + n) % 7 + 7) % 7).toInt()]
    fun minus(n: Long) = plus(-n)
    fun getDisplayName(s: TextStyle, l: Locale): String { val n = name.lowercase().replaceFirstChar { it.uppercase() }; return when (s) { TextStyle.FULL -> n; TextStyle.SHORT -> n.take(3); TextStyle.NARROW -> n.take(1) } }
    companion object { fun of(n: Int) = entries[n - 1] } }
enum class Month { JANUARY, FEBRUARY, MARCH, APRIL, MAY, JUNE, JULY, AUGUST, SEPTEMBER, OCTOBER, NOVEMBER, DECEMBER; val value get() = ordinal + 1
    fun getDisplayName(s: TextStyle, l: Locale): String { val n = name.lowercase().replaceFirstChar { it.uppercase() }; return if (s == TextStyle.FULL) n else n.take(3) } }

interface TemporalLike { val dateOrNull: LocalDate?; val timeOrNull: LocalTime? ; fun format(f: DateTimeFormatter) = f.format(this) }

class ZoneId(val offsetMs: Long) { override fun equals(other: Any?) = other is ZoneId; override fun hashCode() = 1; override fun toString() = "America/Chicago"; val id get() = "America/Chicago"
    companion object { private val z = ZoneId(-6 * 3_600_000L); fun systemDefault() = z; fun of(s: String) = z } }

data class LocalDate(val year: Int, val monthValue: Int, val dayOfMonth: Int) : Comparable<LocalDate>, TemporalLike {
    override val dateOrNull get() = this; override val timeOrNull: LocalTime? get() = null
    val month get() = Month.entries[monthValue - 1]
    fun toEpochDay(): Long { val y = (if (monthValue <= 2) year - 1 else year).toLong(); val era = y.floorDiv(400L); val yoe = y - era * 400; val mp = (monthValue + 9) % 12; val doy = (153 * mp + 2) / 5 + dayOfMonth - 1; val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy; return era * 146097 + doe - 719468 }
    val dayOfWeek get() = DayOfWeek.of(((toEpochDay() + 3).mod(7L) + 1).toInt())
    val dayOfYear get() = (toEpochDay() - of(year, 1, 1).toEpochDay() + 1).toInt()
    fun plusDays(n: Long) = ofEpochDay(toEpochDay() + n); fun minusDays(n: Long) = plusDays(-n)
    fun plusWeeks(n: Long) = plusDays(7 * n); fun minusWeeks(n: Long) = plusDays(-7 * n)
    fun withDayOfMonth(d: Int) = copy(dayOfMonth = d); fun lengthOfMonth() = YearMonth(year, monthValue).lengthOfMonth()
    fun isBefore(o: LocalDate) = this < o; fun isAfter(o: LocalDate) = this > o; fun isEqual(o: LocalDate) = this == o
    override fun compareTo(other: LocalDate) = toEpochDay().compareTo(other.toEpochDay())
    fun atTime(t: LocalTime) = LocalDateTime(this, t); fun atTime(h: Int, m: Int) = LocalDateTime(this, LocalTime.of(h, m)); fun atStartOfDay(z: ZoneId) = ZonedDateTime(atTime(LocalTime.of(0, 0)), z)
    fun with(a: java.time.temporal.TemporalAdjuster) = a.adjust(this)
    override fun toString() = "$year-${monthValue.toString().padStart(2, '0')}-${dayOfMonth.toString().padStart(2, '0')}"
    companion object { fun of(y: Int, m: Int, d: Int) = LocalDate(y, m, d)
        fun ofEpochDay(e: Long): LocalDate { val z = e + 719468; val era = z.floorDiv(146097L); val doe = z - era * 146097; val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365; val doy = doe - (365 * yoe + yoe / 4 - yoe / 100); val mp = (5 * doy + 2) / 153; val d = (doy - (153 * mp + 2) / 5 + 1).toInt(); val m = (if (mp < 10) mp + 3 else mp - 9).toInt(); return LocalDate((yoe + era * 400 + if (m <= 2) 1 else 0).toInt(), m, d) }
        fun parse(s: String): LocalDate { val (y, m, d) = s.split("-").map { it.toInt() }; return of(y, m, d) }
        fun now(z: ZoneId = ZoneId.systemDefault()) = Instant.ofEpochMilli(java.lang.System.currentTimeMillis()).atZone(z).toLocalDate() } }

data class LocalTime(val hour: Int, val minute: Int, val second: Int = 0) : Comparable<LocalTime>, TemporalLike {
    override val dateOrNull: LocalDate? get() = null; override val timeOrNull get() = this
    fun toSecondOfDay() = hour * 3600 + minute * 60 + second
    fun plusMinutes(n: Long): LocalTime = ofSecondOfDay((toSecondOfDay() + n * 60).mod(86400L)); fun minusMinutes(n: Long) = plusMinutes(-n); fun plusHours(n: Long) = plusMinutes(60 * n)
    fun withSecond(s: Int) = copy(second = s); fun withNano(n: Int) = this; fun withMinute(m: Int) = copy(minute = m)
    fun isBefore(o: LocalTime) = this < o; fun isAfter(o: LocalTime) = this > o
    override fun compareTo(other: LocalTime) = toSecondOfDay().compareTo(other.toSecondOfDay())
    override fun toString() = "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
    companion object { val MIDNIGHT = LocalTime(0, 0); fun of(h: Int, m: Int) = LocalTime(h, m); fun ofSecondOfDay(s: Long) = LocalTime((s / 3600).toInt(), (s / 60 % 60).toInt(), (s % 60).toInt()); fun parse(s: String) = s.split(":").let { LocalTime(it[0].toInt(), it[1].toInt()) } } }

data class LocalDateTime(val date: LocalDate, val time: LocalTime) : TemporalLike { fun withNano(n: Int) = this; override val dateOrNull get() = date; override val timeOrNull get() = time
    fun toLocalDate() = date; fun toLocalTime() = time; fun atZone(z: ZoneId) = ZonedDateTime(this, z); val dayOfWeek get() = date.dayOfWeek; val hour get() = time.hour; val minute get() = time.minute
    companion object { fun of(d: LocalDate, t: LocalTime) = LocalDateTime(d, t) } }

data class Instant(val ms: Long) : Comparable<Instant> { fun isAfter(o: Instant) = this > o; fun isBefore(o: Instant) = this < o; fun toEpochMilli() = ms; override fun compareTo(other: Instant) = ms.compareTo(other.ms)
    fun atZone(z: ZoneId): ZonedDateTime { val l = ms + z.offsetMs; return ZonedDateTime(LocalDateTime(LocalDate.ofEpochDay(l.floorDiv(86_400_000L)), LocalTime.ofSecondOfDay(l.mod(86_400_000L) / 1000)), z) }
    companion object { fun ofEpochMilli(ms: Long) = Instant(ms) } }

data class ZonedDateTime(val local: LocalDateTime, val zone: ZoneId) : TemporalLike, Comparable<ZonedDateTime> { override val dateOrNull get() = local.date; override val timeOrNull get() = local.time
    fun toLocalDateTime() = local; fun isAfter(o: ZonedDateTime) = this > o; fun isBefore(o: ZonedDateTime) = this < o; fun toLocalDate() = local.date; fun toLocalTime() = local.time; fun toInstant() = Instant(local.date.toEpochDay() * 86_400_000L + local.time.toSecondOfDay() * 1000L - zone.offsetMs)
    val dayOfWeek get() = local.date.dayOfWeek; val hour get() = local.time.hour; val minute get() = local.time.minute; val year get() = local.date.year; val dayOfMonth get() = local.date.dayOfMonth; val monthValue get() = local.date.monthValue
    fun plusMinutes(n: Long) = Instant(toInstant().ms + n * 60_000).atZone(zone); fun plusDays(n: Long) = local.date.plusDays(n).atTime(local.time).atZone(zone); fun toEpochSecond() = toInstant().ms / 1000
    override fun compareTo(other: ZonedDateTime) = toInstant().compareTo(other.toInstant())
    companion object { fun ofLocal(l: LocalDateTime, z: ZoneId, o: Any?) = ZonedDateTime(l, z); fun of(d: LocalDate, t: LocalTime, z: ZoneId) = ZonedDateTime(LocalDateTime(d, t), z); fun ofInstant(i: Instant, z: ZoneId) = i.atZone(z) } }

data class YearMonth(val year: Int, val monthValue: Int) : Comparable<YearMonth>, TemporalLike { override val dateOrNull get() = atDay(1); override val timeOrNull: LocalTime? get() = null
    fun atDay(d: Int) = LocalDate(year, monthValue, d); fun plusMonths(n: Long): YearMonth { val t = year * 12L + monthValue - 1 + n; return YearMonth(t.floorDiv(12L).toInt(), (t.mod(12L) + 1).toInt()) }; fun minusMonths(n: Long) = plusMonths(-n)
    fun lengthOfMonth() = (plusMonths(1).atDay(1).toEpochDay() - atDay(1).toEpochDay()).toInt(); fun atEndOfMonth() = atDay(lengthOfMonth())
    fun isBefore(o: YearMonth) = this < o; fun isAfter(o: YearMonth) = this > o
    override fun compareTo(other: YearMonth) = compareValuesBy(this, other, { it.year }, { it.monthValue })
    companion object { fun from(d: LocalDate) = YearMonth(d.year, d.monthValue); fun of(y: Int, m: Int) = YearMonth(y, m) } }
class DateTimeException(m: String) : RuntimeException(m)

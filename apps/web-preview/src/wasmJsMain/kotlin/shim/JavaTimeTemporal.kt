package java.time.temporal
import java.time.*
import java.util.Locale
fun interface TemporalAdjuster { fun adjust(d: LocalDate): LocalDate }
object TemporalAdjusters { fun previousOrSame(w: DayOfWeek) = TemporalAdjuster { d -> d.minusDays((d.dayOfWeek.value - w.value).mod(7).toLong()) }
    fun nextOrSame(w: DayOfWeek) = TemporalAdjuster { d -> d.plusDays((w.value - d.dayOfWeek.value).mod(7).toLong()) } }
class WeekFields(val firstDayOfWeek: DayOfWeek) { companion object { fun of(l: Locale) = WeekFields(DayOfWeek.SUNDAY) } }
enum class ChronoUnit(val days: Long) { DAYS(1), WEEKS(7); fun between(a: LocalDate, b: LocalDate) = (b.toEpochDay() - a.toEpochDay()) / days }

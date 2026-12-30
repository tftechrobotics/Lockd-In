package app.lockdin.cal
import android.content.Context
import app.lockdin.engine.CalEvent
data class DeviceCal(val id: Long, val name: String, val account: String, val isGoogle: Boolean)
object DeviceCalendar { fun permitted(c: Context) = "READ_CALENDAR" in preview.Demo.granted
  fun calendars(c: Context) = listOf(DeviceCal(1, "Classes", "tray@example.com", true), DeviceCal(2, "Personal", "tray@example.com", true))
  fun events(c: Context, from: Long, to: Long, hidden: Set<Long>): List<CalEvent> { val d = java.time.Instant.ofEpochMilli(from).atZone(java.time.ZoneId.systemDefault()).toLocalDate(); return (0L..7L).flatMap { i -> listOf(9 to 11, 13 to 15).mapIndexed { k, (a, b) -> val t = { h: Int -> d.plusDays(i).atTime(h, 0).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli() }; CalEvent(i * 2 + k, "Class", t(a), t(b), allDay = false, busy = true) } } } }

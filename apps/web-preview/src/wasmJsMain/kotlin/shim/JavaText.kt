package java.text
import java.time.*
class DateFormat { fun format(d: java.util.Date) = java.time.format.DateTimeFormatter("h:mm a").format(Instant.ofEpochMilli(d.time).atZone(ZoneId.systemDefault()))
    companion object { const val SHORT = 3; fun getTimeInstance(s: Int) = DateFormat() } }

// How each page of the reviewer is reached: a starting state, then the same taps a person would make.
package preview
import app.lockdin.audio.*
import app.lockdin.enforce.*
import app.lockdin.engine.*
import app.lockdin.state.*
import java.time.*
import app.lockdin.audio.ProfileAudio

class Scene(val state: AppState, val steps: List<String> = emptyList(), val permissions: Boolean = true, val history: Int = 0, val slips: Boolean = false, val special: String? = null)
/** Steps: "text" taps it · "#tag" taps a test tag · "@description" taps by spoken label · "=text" taps the last one with that text · ">text" scrolls to it · "+3" moves the clock 3 minutes. */
object Scenes {
    private val me = Account("u1", "tray@example.com", "Tray"); private val sam = Partner("Sam", "acct", "link", claimed = true)
    private val block = setOf("com.google.android.youtube", "com.instagram.android", "com.zhiliaoapp.musically", "com.snapchat.android")
    val rules = AppRules(packages = block, sites = setOf("youtube.com", "reddit.com", "instagram.com"))
    private val profiles = listOf(Profile("study", "Study", "", false, rules, ProfileAudio(builtIn = true, collection = AudioCollection.RAIN)), Profile("writing", "Writing", "", false, AppRules(packages = block.take(2).toSet())), Profile("lab", "Lab report", "", false, AppRules(sites = setOf("youtube.com"))))
    private val plans = listOf(
        ScheduledSession("s1", "Physics review", setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY), LocalTime.of(19, 0), 40, 10, 2, "study", autoStart = true),
        ScheduledSession("s2", "Essay draft", setOf(DayOfWeek.SATURDAY), LocalTime.of(10, 0), 60, 0, 1, "writing"),
        ScheduledSession("s3", "Lab write-up", emptySet(), LocalTime.of(20, 45), 25, 0, 1, "lab", date = LocalDate.of(2026, 11, 5)))
    private val preset = Preset("p1", "Problem set", 40, 10, 2, "study", task = "TAM 212 problem set", due = LocalDate.of(2026, 11, 6), steps = listOf("Read the questions", "Solve 1 to 4", "Check units"))
    private val lived = AppState(profiles = profiles, schedule = plans, presets = listOf(preset), account = me, last = LastChoice(40, 10, 2, "study"), recentStarts = listOf(Demo.START - 86_400_000L), startSound = false)
    private val fresh = AppState(onboarded = false, profiles = emptyList())
    fun session(min: Int, c: Commitment = Commitment.DELAYED) = ActiveSession("sess$min", Demo.START - min * 60_000L, Session.roundsPlan(2, 40, 10), "TAM 212 problem set", "study", SessionControls(), rules = rules, commitment = c)
    private fun on(min: Int = 16, c: Commitment = Commitment.DELAYED) = lived.copy(active = session(min, c))
    private val withSam = lived.copy(partner = sam, commitment = Commitment.PARTNER, active = session(16, Commitment.PARTNER))
    private val details = "Details and options"
    private fun set(p: String, vararg more: String) = listOf("@Settings", "#settings-$p") + more
    private val go = listOf("#start-session"); private val opts = go + "Session options"
    private val editor = listOf("#tab-profiles", "Study", "Edit apps and sites")
    val all: Map<String, () -> Scene> = mapOf(
        "splash" to { Scene(lived, special = "splash") },
        "welcome-1" to { Scene(fresh) }, "welcome-2" to { Scene(fresh, listOf("Next")) }, "welcome-3" to { Scene(fresh, listOf("Next", "Next")) }, "welcome-4" to { Scene(fresh, listOf("Skip")) },
        "account-create" to { Scene(fresh, listOf("Skip", "Make my account")) }, "account-signin" to { Scene(fresh, listOf("Skip", "I already have an account")) },
        "first-profile" to { Scene(fresh, listOf("Skip", "Make my account", "Not now, use Lockd In on this phone only")) },
        "first-blocking" to { Scene(fresh, listOf("Skip", "Make my account", "Not now, use Lockd In on this phone only", "Continue"), permissions = false) },
        "first-partner" to { Scene(fresh, listOf("Skip", "Make my account", "Not now, use Lockd In on this phone only", "Continue", "Continue")) },
        "home-first" to { Scene(AppState(profiles = listOf(profiles[0]), last = LastChoice(40, 10, 1, "study"))) },
        "home" to { Scene(lived) }, "home-last-session" to { Scene(lived.copy(lastSession = session(200).copy(blocked = mapOf("site:youtube.com" to 3))), listOf(">Last session")) },
        "home-background" to { Scene(lived.copy(backdrop = "LIBRARY")) }, "home-no-permission" to { Scene(lived, permissions = false) },
        "setup" to { Scene(lived, go) }, "setup-custom" to { Scene(lived, go + "@Custom minutes") }, "setup-options" to { Scene(lived, opts + ">Save as preset") }, "setup-rounds" to { Scene(lived, opts + "@Change rounds and breaks" + ">Ending early") },
        "setup-ending-early" to { Scene(lived.copy(partner = sam), opts + ">Save as preset" + "=Change") }, "setup-music" to { Scene(lived, opts + "Choose music") }, "setup-save-preset" to { Scene(lived, opts + "Save as preset") },
        "setup-no-permission" to { Scene(lived, go, permissions = false) }, "setup-unlocked" to { Scene(lived, listOf("#tab-history", ">Try an unlocked session", "Try an unlocked session"), history = 30) },
        "session" to { Scene(on()) }, "session-background" to { Scene(on().copy(backdrop = "LIBRARY", quotesOn = true)) }, "session-timer-only" to { Scene(lived.copy(active = session(16).copy(rules = AppRules()))) },
        "session-details" to { Scene(on(), listOf(details, ">Need out?")) }, "session-audio" to { Scene(lived.copy(active = session(16).copy(audio = ProfileAudio(builtIn = true, collection = AudioCollection.PIANO))), listOf("@Play study audio", "@Show audio options")) },
        "session-questions" to { Scene(on(), listOf("Time questions", "+3", ">Finish")) }, "session-break" to { Scene(on(43)) },
        "session-need-out" to { Scene(on(), listOf(details, "Need out?", ">Start unlock")) }, "session-unlocking" to { Scene(on(), listOf(details, "Need out?", "Start unlock", ">Cancel unlock")) },
        "session-locked" to { Scene(on(16, Commitment.LOCKED), listOf(details, ">Emergency recovery")) }, "session-emergency" to { Scene(on(16, Commitment.LOCKED), listOf(details, ">Emergency recovery", "Emergency recovery")) },
        "recap" to { Scene(lived.copy(active = session(95).copy(blocked = mapOf("site:youtube.com" to 3, "site:reddit.com" to 1)))) },
        "session-partner" to { Scene(withSam, listOf(details, ">End early")) }, "partner-end-early" to { Scene(withSam, listOf(details, ">End early", "End early")) },
        "partner-code" to { Scene(withSam, listOf(details, ">End early", "End early", "Sam is with you? Use their code")) }, "partner-emergency" to { Scene(withSam, listOf(details, ">End early", "End early", "Emergency end without Sam")) }, "admin-messages" to { Scene(withSam, listOf(details, ">End early", "End early", "Message admin")) },
        "block-app" to { Scene(on(), special = "block") }, "block-site" to { Scene(on(), special = "site") }, "block-music" to { Scene(on(), special = "music") },
        "schedule-empty" to { Scene(lived.copy(schedule = emptyList()), listOf("#tab-schedule")) }, "schedule" to { Scene(lived, listOf("#tab-schedule")) }, "schedule-new" to { Scene(lived, listOf("#tab-schedule", "Add session")) }, "schedule-one-time" to { Scene(lived, listOf("#tab-schedule", "Add session", "One time")) },
        "schedule-auto-start" to { Scene(lived, listOf("#tab-schedule", "Add session", ">Start automatically", "Start automatically")) }, "schedule-edit" to { Scene(lived, listOf("#tab-schedule", "Physics review")) }, "schedule-delete" to { Scene(lived, listOf("#tab-schedule", "Physics review", "Delete")) },
        "profiles-empty" to { Scene(lived.copy(profiles = emptyList(), presets = emptyList(), schedule = emptyList()), listOf("#tab-profiles")) }, "profiles" to { Scene(lived, listOf("#tab-profiles")) }, "profile-new" to { Scene(lived, listOf("#tab-profiles", "New profile")) },
        "profile-summary" to { Scene(lived, listOf("#tab-profiles", "Study")) }, "profile-apps" to { Scene(lived, editor) }, "profile-apps-help" to { Scene(lived, editor + "How blocking works") }, "profile-websites" to { Scene(lived, editor + "Websites") }, "profile-audio" to { Scene(lived, editor + "Audio") },
        "profile-audio-limited" to { Scene(lived, editor + "Audio" + ">Limited browsing" + "Limited browsing" + ">Always allow") }, "profile-delete" to { Scene(lived, editor + "Delete") }, "preset-edit" to { Scene(lived, listOf("#tab-profiles", "Problem set")) }, "preset-delete" to { Scene(lived, listOf("#tab-profiles", "Problem set", "Delete")) },
        "history-empty" to { Scene(lived, listOf("#tab-history")) }, "history" to { Scene(lived, listOf("#tab-history"), history = 5, slips = true) }, "history-streak-rules" to { Scene(lived, listOf("#tab-history", "How streaks work"), history = 5, slips = true) }, "history-goal" to { Scene(lived, listOf("#tab-history"), history = 30) },
        "history-entry" to { Scene(lived, listOf("#tab-history", ">Essay draft", "Essay draft"), history = 5, slips = true) }, "history-delete" to { Scene(lived, listOf("#tab-history", ">Essay draft", "Essay draft", "Delete this session"), history = 5, slips = true) },
        "settings" to { Scene(lived, listOf("@Settings")) }, "settings-background" to { Scene(lived.copy(backdrop = "LIBRARY"), listOf("@Settings")) }, "settings-account" to { Scene(lived, set("Account")) }, "settings-account-out" to { Scene(lived.copy(account = null), set("Account")) }, "settings-account-delete" to { Scene(lived, set("Account", "Delete account")) },
        "settings-blocking" to { Scene(lived, set("Blocking")) }, "settings-blocking-off" to { Scene(lived, set("Blocking"), permissions = false) }, "settings-accessibility" to { Scene(lived, set("Blocking", "Turn on Accessibility"), permissions = false) },
        "settings-ending" to { Scene(lived, set("Ending early")) }, "settings-partner-new" to { Scene(lived, set("Ending early", "Partner: someone you trust approves")) }, "settings-partner" to { Scene(lived.copy(partner = sam, commitment = Commitment.PARTNER), set("Ending early")) }, "settings-partner-remove" to { Scene(lived.copy(partner = sam, commitment = Commitment.PARTNER), set("Ending early", "Remove partner")) },
        "settings-notifications" to { Scene(lived, set("Notifications")) }, "settings-sessions" to { Scene(lived, set("Sessions")) }, "settings-look" to { Scene(lived.copy(tone = Tone.CUSTOM, customMessages = listOf("Problem set first, then rest.")), set("Look and messages")) },
        "settings-app-message" to { Scene(lived, set("Look and messages", "Add a message for an app")) }, "settings-calendar" to { Scene(lived.copy(places = listOf(Place("pl", "Grainger Library", 40.1, -88.2, profileId = "study"))), set("Calendar and places")) }, "place-edit" to { Scene(lived, set("Calendar and places", "Add a place")) },
        "settings-data" to { Scene(lived, set("History and data"), history = 5) }, "settings-delete-history" to { Scene(lived, set("History and data", "Delete all history"), history = 5) }, "settings-delete-data" to { Scene(lived, set("History and data", "Delete Lockd In data"), history = 5) }, "settings-help" to { Scene(lived, set("Help and tour")) },
    ) + (1..6).associate { i -> "tour-$i" to { Scene(lived.copy(tourStep = i - 1)) } }
    fun pastDays(h: HistoryStore, days: Int, slips: Boolean) { for (i in 1..days) { val st = Demo.START - i * 86_400_000L; val early = slips && i == days
        h.add(HistoryEntry("d$i", st, st + 90 * 60_000L, st + 90 * 60_000L, (if (early) 25 else 80) * 60_000L, 80 * 60_000L, if (early) 1 else 2, 2, listOf("Physics review", "Essay draft", "TAM 212 problem set")[i % 3], "study", "Study", if (early) Outcome.ENDED_EARLY else Outcome.COMPLETED, blocked = if (early) mapOf("site:youtube.com" to 3) else emptyMap()), 365, Demo.START) } }
}

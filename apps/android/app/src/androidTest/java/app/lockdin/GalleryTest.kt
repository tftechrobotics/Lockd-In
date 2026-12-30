package app.lockdin

import android.graphics.Bitmap
import android.os.ParcelFileDescriptor
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.geometry.Offset
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.lockdin.audio.AudioCollection
import app.lockdin.audio.MusicAccess
import app.lockdin.enforce.AppRules
import app.lockdin.enforce.BlockActivity
import app.lockdin.enforce.Commitment
import app.lockdin.enforce.EnforcerStatus
import app.lockdin.enforce.InstalledApps
import app.lockdin.enforce.Protection
import app.lockdin.engine.HistoryEntry
import app.lockdin.engine.Outcome
import app.lockdin.engine.Place
import app.lockdin.engine.ScheduledSession
import app.lockdin.engine.Session
import app.lockdin.engine.SessionControls
import app.lockdin.state.Account
import app.lockdin.state.ActiveSession
import app.lockdin.state.AppState
import app.lockdin.state.HistoryStore
import app.lockdin.state.LastChoice
import app.lockdin.state.Partner
import app.lockdin.state.Preset
import app.lockdin.state.Profile
import app.lockdin.state.ProfileAudio
import app.lockdin.state.Store
import app.lockdin.state.ThemeChoice
import app.lockdin.state.Tone
import app.lockdin.ui.LockdInApp
import app.lockdin.ui.SettingsNav
import org.junit.After
import org.junit.Assume
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Photographs every page of the app, light and dark, for the page reviewer. Not assertions.
 * Runs only with `-e gallery true` (see .github/workflows/page-gallery.yml), so the normal UI suite skips it.
 *
 * The data is made up, permissions are switched on through the test shell, and "Blocking active" comes from
 * a stand-in report: these pictures show what pages look like, not that blocking works.
 * Files: gallery/<page>.<light|dark>.<part>.png, where part 1, 2, … are the page scrolled down.
 */
@RunWith(AndroidJUnit4::class)
class GalleryTest {
    @get:Rule val rule = createComposeRule()
    private val inst = InstrumentationRegistry.getInstrumentation()
    private val ctx = inst.targetContext
    private val zone = ZoneId.of("America/Chicago")
    private val clock = FakeClock(ZonedDateTime.of(2026, 11, 3, 18, 0, 0, 0, zone).toInstant().toEpochMilli())
    private val dark = mutableStateOf(false)
    private lateinit var store: Store
    private var hist = HistoryStore(emptyList()) {}
    @Volatile private var reporting: String? = null
    private var reporter: Thread? = null

    private fun sh(cmd: String) {
        ParcelFileDescriptor.AutoCloseInputStream(inst.uiAutomation.executeShellCommand(cmd)).use { it.readBytes() }
    }
    private fun permissions(on: Boolean) {
        val m = if (on) "allow" else "ignore"
        sh("appops set ${ctx.packageName} GET_USAGE_STATS $m"); sh("appops set ${ctx.packageName} SYSTEM_ALERT_WINDOW $m")
        if (on) sh("pm grant ${ctx.packageName} android.permission.POST_NOTIFICATIONS")
        if (on) sh("settings put secure enabled_accessibility_services ${ctx.packageName}/app.lockdin.enforce.FocusAccessibilityService")
        else sh("settings delete secure enabled_accessibility_services")
    }

    @Before fun setUp() {
        Assume.assumeTrue(InstrumentationRegistry.getArguments().getString("gallery") == "true")
        permissions(true)
        reporter = Thread {
            while (!Thread.currentThread().isInterrupted) {
                reporting?.let { EnforcerStatus.publish(EnforcerStatus.Report(it, Protection.PROTECTING, emptySet())) }
                try { Thread.sleep(700) } catch (_: InterruptedException) { return@Thread }
            }
        }.also { it.start() }
    }
    @After fun tearDown() { reporter?.interrupt(); EnforcerStatus.clear(); SettingsNav.page = null }

    // ---- Sample data ----
    private val apps by lazy {
        val all = InstalledApps.launchable(ctx)
        val want = listOf("youtube", "chrome", "photos", "maps", "gm", "messaging", "calendar")
        (want.mapNotNull { w -> all.firstOrNull { it.packageName.contains(w) } } + all).distinctBy { it.packageName }.map { it.packageName }
    }
    private val me = Account("u1", "tray@example.com", "Tray")
    private val sam = Partner("Sam", "acct_gallery_1", "link_gallery_1", claimed = true)
    private val studyRules by lazy { AppRules(packages = apps.take(4).toSet(), sites = setOf("youtube.com", "reddit.com", "instagram.com")) }
    private val profiles by lazy {
        listOf(
            Profile("study", "Study", "", false, studyRules, ProfileAudio(builtIn = true, collection = AudioCollection.RAIN)),
            Profile("writing", "Writing", "", false, AppRules(packages = apps.take(2).toSet())),
            Profile("lab", "Lab report", "", false, AppRules(sites = setOf("youtube.com"))),
        )
    }
    private val weekdays = setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY)
    private val plans = listOf(
        ScheduledSession("s1", "Physics review", weekdays, LocalTime.of(19, 0), 40, 10, 2, "study", autoStart = true),
        ScheduledSession("s2", "Essay draft", setOf(DayOfWeek.SATURDAY), LocalTime.of(10, 0), 60, 0, 1, "writing"),
        ScheduledSession("s3", "Lab write-up", emptySet(), LocalTime.of(20, 45), 25, 0, 1, "lab", date = LocalDate.of(2026, 11, 5)),
    )
    private val preset = Preset("p1", "Problem set", 40, 10, 2, "study", task = "TAM 212 problem set", due = LocalDate.of(2026, 11, 6),
        steps = listOf("Read the questions", "Solve 1 to 4", "Check units"))
    private val lived by lazy {
        AppState(profiles = profiles, schedule = plans, presets = listOf(preset), account = me, last = LastChoice(40, 10, 2, "study"),
            recentStarts = listOf(clock.now() - 86_400_000L))
    }
    private fun session(minutesIn: Int, commitment: Commitment = Commitment.DELAYED, rounds: Int = 2) = ActiveSession(
        "sess_gallery", clock.now() - minutesIn * 60_000L, Session.roundsPlan(rounds, 40, 10), "TAM 212 problem set", "study", SessionControls(),
        rules = studyRules, commitment = commitment)
    private fun pastDays(days: Int, slips: Boolean = false) {
        for (i in 1..days) {
            val st = clock.now() - i * 86_400_000L
            val early = slips && i == days
            hist.add(HistoryEntry("d$i", st, st + 90 * 60_000L, st + 90 * 60_000L, (if (early) 25 else 80) * 60_000L, 80 * 60_000L, if (early) 1 else 2, 2,
                listOf("Physics review", "Essay draft", "TAM 212 problem set")[i % 3], "study", "Study", if (early) Outcome.ENDED_EARLY else Outcome.COMPLETED,
                blocked = if (early) mapOf("site:youtube.com" to 3, "site:reddit.com" to 1) else emptyMap()), 365, clock.now())
        }
    }

    // ---- Harness ----
    private fun launch(state: AppState) {
        store = Store(state) {}
        SettingsNav.page = null
        store.clock = { clock.now() }
        store.onLeft = { a, st, now -> hist.record(a, st, now) }
        reporting = state.active?.id
        rule.setContent { LockdInApp(store, clock, zone, dark.value, history = hist) }
        rule.waitForIdle()
        // The lock closes with a short animation once blocking is confirmed; photograph it after that.
        if (state.active != null) { Thread.sleep(1_600); rule.waitForIdle(); Thread.sleep(900); rule.waitForIdle() }
    }
    private fun save(bmp: Bitmap, file: String) {
        val dir = File(ctx.filesDir, "gallery").apply { mkdirs() }
        File(dir, "$file.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
    private fun theme(d: Boolean) {
        rule.runOnIdle { dark.value = d; store.update { it.copy(theme = if (d) ThemeChoice.DARK else ThemeChoice.LIGHT) } }
        rule.waitForIdle(); Thread.sleep(250); rule.waitForIdle()
    }
    private fun root(): Bitmap {
        rule.waitForIdle()
        return runCatching { rule.onRoot().captureToImage() }.getOrElse { Thread.sleep(300); rule.waitForIdle(); rule.onRoot().captureToImage() }.asAndroidBitmap()
    }
    private fun drag(from: Float, to: Float) {
        rule.onRoot().performTouchInput { swipe(Offset(width * 0.97f, height * from), Offset(width * 0.97f, height * to), 900) }
        rule.waitForIdle(); Thread.sleep(150)
    }
    /** One page, light then dark. With [scroll], also the parts below the fold. */
    private fun page(name: String, scroll: Boolean = false, max: Int = 6) {
        for (d in listOf(false, true)) {
            theme(d)
            val t = if (d) "dark" else "light"
            var prev = root(); save(prev, "$name.$t.1")
            var n = 1
            while (scroll && n < max) {
                drag(0.68f, 0.22f)
                val next = root()
                if (next.sameAs(prev)) break
                n++; save(next, "$name.$t.$n"); prev = next
            }
            repeat(if (n > 1) n + 2 else 0) { drag(0.25f, 0.7f) }
        }
        theme(false)
    }
    /** Dialogs and full-screen dialogs have their own window: photograph the device screen instead. */
    private fun dialog(name: String) {
        for (d in listOf(false, true)) {
            theme(d); Thread.sleep(450)
            inst.uiAutomation.takeScreenshot()?.let { save(it, "$name.${if (d) "dark" else "light"}.1") }
        }
        theme(false)
    }
    private fun tap(text: String, sub: Boolean = false) { runCatching { rule.onAllNodesWithText(text, substring = sub).onFirst().performScrollTo() }; rule.onAllNodesWithText(text, substring = sub).onFirst().performClick(); rule.waitForIdle() }
    private fun tag(t: String) { runCatching { rule.onNodeWithTag(t).performScrollTo() }; rule.onNodeWithTag(t).performClick(); rule.waitForIdle() }
    private fun desc(t: String) { rule.onNodeWithContentDescription(t).performClick(); rule.waitForIdle() }
    private fun settings(p: String) { desc("Settings"); tag("settings-$p") }

    // ---- First run ----
    @Test fun firstRun() {
        launch(AppState(onboarded = false, profiles = emptyList()))
        page("welcome-1"); tap("Next"); page("welcome-2"); tap("Next"); page("welcome-3"); tap("Next"); page("welcome-4")
        tap("Make my account"); page("account-create")
        tap("Not now", sub = true); page("first-profile", true)
        tap("Continue"); page("first-blocking", true)
        tap("Continue"); page("first-partner", true)
        tap("Skip and finish"); page("home-first")
    }
    @Test fun firstRunSignIn() {
        launch(AppState(onboarded = false, profiles = emptyList()))
        tap("Skip"); tap("I already have an account"); page("account-signin")
    }
    @Test fun splash() {
        sh("settings put global animator_duration_scale 1")
        try {
            store = Store(AppState()) {}
            rule.mainClock.autoAdvance = false
            rule.setContent { app.lockdin.ui.LockdInTheme(dark.value) { app.lockdin.ui.SplashScreen {} } }
            rule.mainClock.advanceTimeBy(1_650)
            save(rule.onRoot().captureToImage().asAndroidBitmap(), "splash.light.1")
        } finally { sh("settings put global animator_duration_scale 0") }
    }
    @Test fun tour() {
        launch(lived.copy(tourStep = 0))
        for (i in 1..6) { page("tour-$i"); if (i < 6) tap("Next") }
    }

    // ---- Focus ----
    @Test fun home() { launch(lived); page("home") }
    @Test fun homeLastSession() { launch(lived.copy(lastSession = session(200).copy(blocked = mapOf("site:youtube.com" to 3)))); page("home-last-session", true) }
    @Test fun homeBackground() { launch(lived.copy(backdrop = "LIBRARY")); page("home-background") }
    @Test fun homeNoPermissions() { permissions(false); launch(lived); page("home-no-permission"); tag("start-session"); page("setup-no-permission") }
    @Test fun setup() {
        launch(lived); tag("start-session"); page("setup", true)
        tap("Session options"); page("setup-options", true)
        rule.onNodeWithContentDescription("Change rounds and breaks").performScrollTo().performClick(); page("setup-rounds", true)
    }
    @Test fun setupCustomLength() { launch(lived); tag("start-session"); desc("Custom minutes"); page("setup-custom") }
    @Test fun setupEndingMenu() { launch(lived.copy(partner = sam)); tag("start-session"); tap("Session options"); tap("Change"); dialog("setup-ending-early") }
    @Test fun setupMusic() { launch(lived); tag("start-session"); tap("Session options"); tap("Choose music"); dialog("setup-music") }
    @Test fun setupPreset() { launch(lived); tag("start-session"); tap("Session options"); tap("Save as preset"); dialog("setup-save-preset") }
    @Test fun unlockedSetup() {
        launch(lived); pastDays(30); tag("tab-history"); page("history-goal", true, max = 2)
        rule.onNodeWithTag("history-list").performScrollToNode(hasText("Try an unlocked session"))
        tap("Try an unlocked session"); page("setup-unlocked")
    }

    // ---- During a session ----
    @Test fun running() {
        launch(lived.copy(active = session(16))); page("session")
        tap("Details and options"); page("session-details", true)
        tap("Need out?"); page("session-need-out", true)
        tap("Start unlock"); page("session-unlocking", true)
    }
    @Test fun runningBackground() { launch(lived.copy(active = session(16), backdrop = "LIBRARY", quotesOn = true)); page("session-background") }
    @Test fun timerOnly() { launch(lived.copy(active = session(16).copy(rules = AppRules()))); reporting = null; EnforcerStatus.clear(); page("session-timer-only") }
    @Test fun onBreak() { launch(lived.copy(active = session(43))); page("session-break") }
    @Test fun audioAndQuestions() {
        launch(lived.copy(active = session(16).copy(audio = ProfileAudio(builtIn = true, collection = AudioCollection.RAIN))))
        runCatching { desc("Show audio options"); page("session-audio", true) }
        tap("Time questions"); clock.advanceMinutes(3); page("session-questions", true)
    }
    @Test fun lockedSession() {
        launch(lived.copy(active = session(16, Commitment.LOCKED))); tap("Details and options"); page("session-locked", true)
        tap("Emergency recovery"); dialog("session-emergency")
    }
    @Test fun partnerSession() {
        launch(lived.copy(partner = sam, commitment = Commitment.PARTNER, active = session(16, Commitment.PARTNER)))
        tap("Details and options"); page("session-partner", true)
        tap("End early"); dialog("partner-end-early")
        tap("Sam is with you? Use their code"); dialog("partner-code")
        tap("Emergency end without Sam"); dialog("partner-emergency"); tap("Keep going")
    }
    @Test fun adminMessages() {
        launch(lived.copy(partner = sam, commitment = Commitment.PARTNER, active = session(16, Commitment.PARTNER)))
        tap("Details and options"); tap("End early"); tap("Message admin"); Thread.sleep(800); dialog("admin-messages")
    }
    @Test fun recap() { launch(lived.copy(active = session(95).copy(blocked = mapOf("site:youtube.com" to 3, "site:reddit.com" to 1)))); page("recap", true) }

    // ---- Block screen (a separate Android activity) ----
    private fun blockScreen(name: String, site: String?, audio: ProfileAudio = ProfileAudio(), usedMs: Long = 0) {
        val real = Store.get(ctx)
        val pkg = apps.first()
        val s = ActiveSession("sess_block", System.currentTimeMillis() - 16 * 60_000L, Session.roundsPlan(2, 40, 10), "TAM 212 problem set", "study", SessionControls(),
            rules = studyRules, audio = audio, musicUsedMs = usedMs)
        try {
            for (d in listOf(false, true)) {
                inst.runOnMainSync { real.update { it.copy(onboarded = true, theme = if (d) ThemeChoice.DARK else ThemeChoice.LIGHT, active = s) } }
                ctx.startActivity(BlockActivity.intent(ctx, pkg, site)); Thread.sleep(2_500)
                inst.uiAutomation.takeScreenshot()?.let { save(it, "$name.${if (d) "dark" else "light"}.1") }
                // Close it, so the next theme opens a fresh block screen.
                sh("input keyevent KEYCODE_BACK"); Thread.sleep(1_500)
            }
        } finally { inst.runOnMainSync { real.clearAll() }; Thread.sleep(1_500) }
    }
    @Test fun blockApp() = blockScreen("block-app", null)
    @Test fun blockSite() = blockScreen("block-site", "youtube.com")
    @Test fun blockMusic() = blockScreen("block-music", null, ProfileAudio(access = MusicAccess.LIMITED, musicApps = setOf(apps.first()), allowanceMin = 5), 6 * 60_000L)

    // ---- Schedule ----
    @Test fun scheduleEmpty() { launch(lived.copy(schedule = emptyList())); tag("tab-schedule"); page("schedule-empty", true) }
    @Test fun schedule() {
        launch(lived); tag("tab-schedule"); page("schedule", true)
        tap("Add session"); page("schedule-new", true)
        tap("One time"); page("schedule-one-time")
        tap("Start automatically"); dialog("schedule-auto-start")
    }
    @Test fun scheduleEdit() {
        launch(lived); tag("tab-schedule"); rule.onAllNodesWithText("Physics review").onFirst().performScrollTo().performClick(); page("schedule-edit", true)
        tap("Delete"); dialog("schedule-delete")
    }

    // ---- Profiles ----
    @Test fun profilesEmpty() { launch(lived.copy(profiles = emptyList(), presets = emptyList(), schedule = emptyList())); tag("tab-profiles"); page("profiles-empty") }
    @Test fun profilePages() {
        launch(lived); tag("tab-profiles"); page("profiles", true)
        tap("Study"); page("profile-summary", true)
        tap("Edit apps and sites"); rule.waitUntil(8_000) { rule.onAllNodesWithText("chosen", substring = true).fetchSemanticsNodes().isNotEmpty() }; Thread.sleep(1_200)
        page("profile-apps")
        tap("How blocking works"); page("profile-apps-help")
        tap("Websites"); page("profile-websites")
        tap("Audio"); page("profile-audio", true)
        tap("Limited browsing"); page("profile-audio-limited", true)
        tap("Delete"); dialog("profile-delete")
    }
    @Test fun newProfile() { launch(lived); tag("tab-profiles"); tap("New profile"); dialog("profile-new") }
    @Test fun presetEditor() {
        launch(lived); tag("tab-profiles"); tap("Problem set"); page("preset-edit", true); tap("Delete"); dialog("preset-delete")
    }

    // ---- History ----
    @Test fun historyEmpty() { launch(lived); tag("tab-history"); page("history-empty") }
    @Test fun history() {
        launch(lived); pastDays(5, slips = true); tag("tab-history"); page("history", true)
        rule.onNodeWithTag("history-list").performScrollToNode(hasText("How streaks work")); tap("How streaks work"); page("history-streak-rules")
        rule.onNodeWithTag("history-list").performScrollToNode(hasText("25 min focused", substring = true))
        rule.onAllNodesWithText("25 min focused", substring = true).onFirst().performClick(); page("history-entry", true)
        tap("Delete this session"); dialog("history-delete")
    }

    // ---- Settings ----
    @Test fun settingsHome() { launch(lived); desc("Settings"); page("settings", true) }
    @Test fun settingsBackground() { launch(lived.copy(backdrop = "LIBRARY")); desc("Settings"); page("settings-background") }
    @Test fun settingsAccount() { launch(lived); settings("Account"); page("settings-account"); tap("Delete account"); dialog("settings-account-delete") }
    @Test fun settingsSignedOut() { launch(lived.copy(account = null)); settings("Account"); page("settings-account-out", true) }
    @Test fun settingsBlocking() { launch(lived); settings("Blocking"); page("settings-blocking", true) }
    @Test fun settingsBlockingOff() {
        permissions(false); launch(lived); settings("Blocking"); page("settings-blocking-off", true)
        tap("Turn on Accessibility", sub = true); dialog("settings-accessibility")
    }
    @Test fun settingsEnding() { launch(lived); settings("Ending early"); page("settings-ending"); tap("Partner: someone", sub = true); page("settings-partner-new", true) }
    @Test fun settingsPartner() { launch(lived.copy(partner = sam, commitment = Commitment.PARTNER)); settings("Ending early"); page("settings-partner", true); tap("Remove partner"); dialog("settings-partner-remove") }
    @Test fun settingsNotifications() { launch(lived); settings("Notifications"); page("settings-notifications", true) }
    @Test fun settingsSessions() { launch(lived); settings("Sessions"); page("settings-sessions", true) }
    @Test fun settingsLook() {
        launch(lived.copy(tone = Tone.CUSTOM, customMessages = listOf("Problem set first, then rest."))); settings("Look and messages"); page("settings-look", true)
        tap("Add a message for an app"); Thread.sleep(1_000); dialog("settings-app-message")
    }
    @Test fun settingsCalendar() {
        launch(lived.copy(places = listOf(Place("pl", "Grainger Library", 40.1, -88.2, profileId = "study")))); settings("Calendar and places"); page("settings-calendar", true)
        tap("Add a place"); page("place-edit", true)
    }
    @Test fun settingsData() {
        launch(lived); pastDays(5); settings("History and data"); page("settings-data", true)
        tap("Delete all history"); dialog("settings-delete-history"); tap("Cancel")
        tap("Delete Lockd In data"); dialog("settings-delete-data")
    }
    @Test fun settingsHelp() { launch(lived); settings("Help and tour"); page("settings-help") }
}

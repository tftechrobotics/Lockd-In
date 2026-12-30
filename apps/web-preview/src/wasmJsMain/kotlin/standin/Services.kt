package app.lockdin.partner
import android.content.Context
import app.lockdin.engine.SessionControls
import preview.Demo
data class AdminMessage(val id: Long, val fromAdmin: Boolean, val kind: String, val body: String, val sessionId: String?, val at: Long)
data class Thread(val messages: List<AdminMessage>, val partnerClaimed: Boolean)
data class PartnerRequest(val id: String, val url: String)
data class NewAccount(val accountId: String, val token: String, val linkId: String, val linkUrl: String)
class ServiceError(message: String) : Exception(message)
/** No network in the preview: requests are answered with sample data on the page. */
object PartnerService { private val sent = mutableListOf<AdminMessage>(); private var asked = 0L
    fun reset() { sent.clear(); asked = 0 }
    fun createAccount(key: ByteArray, partnerName: String, userToken: String? = null) = NewAccount("a", "t", "l", "https://example.com/p/l")
    fun thread(accountId: String, token: String, send: String? = null, sessionId: String? = null): Thread { if (send != null) { sent += AdminMessage(sent.size + 1L, false, "text", send, sessionId, Demo.now()); if (sent.size == 1) sent += AdminMessage(2, true, "text", "Got it. What’s going on? (sample reply)", sessionId, Demo.now()) }; return Thread(sent.toList(), true) }
    fun ask(accountId: String, token: String, sessionId: String, sessionEnd: Long): PartnerRequest { asked = Demo.elapsed(); return PartnerRequest("r$asked", "https://example.com/r/1") }
    fun answer(accountId: String, token: String, requestId: String): Pair<String, String?> = if (Demo.elapsed() - asked > 7_000) "allowed" to "ok" else "pending" to null
    fun deleteAccount(accountId: String, token: String) {} }
object PartnerVault { fun newKey() = ByteArray(32); fun save(c: Context, k: ByteArray, t: String) {}; fun key(c: Context): ByteArray? = ByteArray(32); fun token(c: Context): String? = "t"; fun clear(c: Context) {} }
object PartnerRules { fun emergencyWaitMs(sessionEnd: Long, now: Long): Long = ((sessionEnd - now).coerceAtLeast(0) * 3) / 4
    fun emergencyPending(controls: SessionControls, now: Long): Boolean = controls.emergencyRecoveryAt?.let { it > now } == true }
object PartnerCode { fun check(k: ByteArray, code: String, now: Long) = code == "123456"; fun checkGrant(k: ByteArray, s: String, g: String) = true }

package app.lockdin.account
import android.content.Context
import app.lockdin.state.Account
object AccountVault { fun save(c: Context, t: String) {}; fun token(c: Context): String? = "t"; fun clear(c: Context) {} }
object AccountRules { private val EMAIL = Regex("^[^\\s@]{1,64}@[^\\s@]{1,190}\\.[^\\s@]{2,}$")
    fun emailProblem(e: String): String? = if (EMAIL.matches(e.trim())) null else "That email doesn’t look right."
    fun passwordProblem(p: String): String? = if (p.length < 8) "Use at least 8 characters for your password." else null }
object AccountService { fun signUp(name: String, email: String, password: String) = Account("u1", email.trim(), name) to "t"; fun signIn(email: String, password: String) = Account("u1", email.trim(), "Tray") to "t"; fun signOut(t: String) {}; fun delete(t: String) {} }

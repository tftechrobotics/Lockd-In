// Just enough of Android for the app's screens. Anything that would open another Android screen shows a note instead.
package android.content
import preview.Demo
class ContentResolver { fun openInputStream(u: android.net.Uri): java.io.InputStream? = null }
open class Context { val packageName = "app.lockdin"; val applicationContext get() = this; val contentResolver = ContentResolver(); val packageManager = android.content.pm.PackageManager()
    val filesDir = java.io.File("files"); val cacheDir = filesDir; val noBackupFilesDir = filesDir
    fun checkSelfPermission(p: String) = if (p in Demo.granted) 0 else -1
    fun startActivity(i: Intent) = Demo.openAndroid(i)
    fun getSharedPreferences(n: String, m: Int) = Prefs()
    companion object { const val MODE_PRIVATE = 0 } }
class Prefs { fun getString(k: String, d: String?): String? = d; fun edit() = this; fun putString(k: String, v: String) = this; fun commit() = true }
class Intent(val action: String = "", val data: android.net.Uri? = null) { fun setType(t: String) = this; fun putExtra(k: String, v: Any?) = this; fun addFlags(f: Int) = this
    companion object { const val ACTION_SEND = "send"; const val EXTRA_STREAM = "stream"; const val EXTRA_TEXT = "text"; const val FLAG_GRANT_READ_URI_PERMISSION = 1; const val FLAG_ACTIVITY_NEW_TASK = 2; fun createChooser(i: Intent, t: String) = Intent("chooser:$t") } }

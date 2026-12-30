package android.content.pm
class PackageManager { fun getApplicationInfo(p: String, f: Int) = app.lockdin.enforce.InstalledApps.require(p); fun getInstallSourceInfo(p: String) = Src(); fun getInstallerPackageName(p: String): String? = "com.android.vending"; class Src { val installingPackageName: String? = "com.android.vending" }
    companion object { const val PERMISSION_GRANTED = 0 } }

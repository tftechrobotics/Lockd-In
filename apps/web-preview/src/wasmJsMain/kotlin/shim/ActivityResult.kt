package androidx.activity.result.contract
import preview.Demo
abstract class Contract<I, O> { abstract fun run(i: I, on: (O) -> Unit) }
object ActivityResultContracts {
    class RequestPermission : Contract<String, Boolean>() { override fun run(i: String, on: (Boolean) -> Unit) { Demo.grant(i); on(true) } }
    class RequestMultiplePermissions : Contract<Array<String>, Map<String, Boolean>>() { override fun run(i: Array<String>, on: (Map<String, Boolean>) -> Unit) { i.forEach { Demo.grant(it) }; on(i.associateWith { true }) } }
    class PickVisualMedia : Contract<androidx.activity.result.PickVisualMediaRequest, android.net.Uri?>() { override fun run(i: androidx.activity.result.PickVisualMediaRequest, on: (android.net.Uri?) -> Unit) { Demo.toast = "Android’s photo picker opens here."; on(null) }; object ImageOnly } }

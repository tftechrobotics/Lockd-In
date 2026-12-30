package androidx.activity.compose
import androidx.compose.runtime.*
import preview.Demo
@Composable fun BackHandler(enabled: Boolean = true, onBack: () -> Unit) { val f by rememberUpdatedState(onBack); DisposableEffect(enabled) { val h = { f() }; if (enabled) Demo.back += h; onDispose { Demo.back -= h } } }
class Launcher<I>(val go: (I) -> Unit) { fun launch(i: I) = go(i) }
@Composable fun <I, O> rememberLauncherForActivityResult(c: androidx.activity.result.contract.Contract<I, O>, on: (O) -> Unit): Launcher<I> { val f by rememberUpdatedState(on); return remember { Launcher { i -> c.run(i) { f(it) } } } }

package preview
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
/** How many pop-ups are open. */
object Popups { var open by mutableStateOf(0) }
@Composable private fun Counted() = DisposableEffect(Unit) { Popups.open++; onDispose { Popups.open-- } }
@Composable fun AlertDialog(onDismissRequest: () -> Unit, confirmButton: @Composable () -> Unit, modifier: Modifier = Modifier, dismissButton: (@Composable () -> Unit)? = null, icon: (@Composable () -> Unit)? = null, title: (@Composable () -> Unit)? = null, text: (@Composable () -> Unit)? = null,
    shape: Shape = AlertDialogDefaults.shape, containerColor: Color = AlertDialogDefaults.containerColor) { Counted(); androidx.compose.material3.AlertDialog(onDismissRequest, confirmButton, modifier, dismissButton, icon, title, text, shape, containerColor) }
@Composable fun DropdownMenu(expanded: Boolean, onDismissRequest: () -> Unit, modifier: Modifier = Modifier, containerColor: Color = androidx.compose.material3.MenuDefaults.containerColor, content: @Composable ColumnScope.() -> Unit) { if (expanded) Counted(); androidx.compose.material3.DropdownMenu(expanded, onDismissRequest, modifier, containerColor = containerColor, content = content) }

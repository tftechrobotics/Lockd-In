// Finds things on screen by their text or label, taps them and scrolls to them, so a page can be opened by itself.
@file:Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE", "CANNOT_OVERRIDE_INVISIBLE_MEMBER")
package preview
import androidx.compose.ui.geometry.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.node.*
import androidx.compose.ui.semantics.*
import kotlinx.coroutines.delay
object Driver {
    var root: LayoutCoordinates? = null
    private fun owner(c: LayoutCoordinates): SemanticsOwner? = runCatching { (c as NodeCoordinator).layoutNode.requireOwner().semanticsOwner }.getOrNull()
    private fun nodes(): List<SemanticsNode> = (Demo.roots.asReversed().filter { it.isAttached } + listOfNotNull(root)).mapNotNull(::owner).flatMap { o -> val l = mutableListOf<SemanticsNode>(); fun walk(n: SemanticsNode) { l += n; n.children.forEach(::walk) }; walk(o.unmergedRootSemanticsNode); l }
    private fun match(n: SemanticsNode, q: String): Boolean { val c = n.config; return when (q[0]) { '#' -> c.getOrNull(SemanticsProperties.TestTag) == q.drop(1); '@' -> c.getOrNull(SemanticsProperties.ContentDescription)?.any { it == q.drop(1) } == true; else -> c.getOrNull(SemanticsProperties.Text)?.any { it.text == q } == true } }
    private fun find(q: String) = if (q[0] == '=') nodes().lastOrNull { match(it, q.drop(1)) } else nodes().let { l -> l.firstOrNull { match(it, q) } ?: l.firstOrNull { q[0] !in "#@" && it.config.getOrNull(SemanticsProperties.Text)?.any { t -> t.text.startsWith(q) } == true } }
    private fun tap(n: SemanticsNode): Boolean { fun down(x: SemanticsNode): Boolean { x.config.getOrNull(SemanticsActions.OnClick)?.action?.let { it(); return true }; return x.children.any(::down) }
        var p: SemanticsNode? = n; while (p != null) { val a = p.config.getOrNull(SemanticsActions.OnClick)?.action; if (a != null) { a(); return true }; p = p.parent }; return down(n) }
    /** Brings something into view, a little above the bottom edge, by scrolling the list it's in. */
    private suspend fun reveal(q: String) { repeat(14) { val n = find(q); if (n != null) { var p = n.parent; while (p != null && p.config.getOrNull(SemanticsActions.ScrollBy) == null) p = p.parent; p ?: return
                val box = p.boundsInRoot; val y = n.positionInRoot.y + n.size.height; val limit = box.bottom - box.height * .16f; if (y <= limit && n.positionInRoot.y >= box.top) return; val by = y - limit; p.config[SemanticsActions.ScrollBy].action?.invoke(0f, by); delay(420); return }
            val s = nodes().firstOrNull { it.config.getOrNull(SemanticsActions.ScrollBy) != null && it.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null } ?: return; s.config[SemanticsActions.ScrollBy].action?.invoke(0f, s.size.height * .7f); delay(350) } }
    suspend fun run(steps: List<String>): String? { for (s in steps) { if (s[0] == '+') { Demo.skipMinutes(s.drop(1).toInt()); delay(300); continue }; if (s[0] == '>') { delay(150); reveal(s.drop(1)); continue }
            var ok = false; for (t in 0 until 40) { val n = find(s); if (n != null && tap(n)) { ok = true; break }; delay(60) }; if (!ok) return s; delay(260) }; return null }
    fun labels() = nodes().mapNotNull { it.config.getOrNull(SemanticsProperties.Text)?.joinToString("|") { t -> t.text } }
}

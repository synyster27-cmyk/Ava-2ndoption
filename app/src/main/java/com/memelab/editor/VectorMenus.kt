package com.memelab.editor

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.*

// Sizes are pixels on the 720 px wide ibis reference screenshots, scaled to the device.
@Composable private fun d(px: Int) = (px * LocalConfiguration.current.screenWidthDp / 720f).dp
@Composable private fun f(px: Int) = with(LocalDensity.current) { d(px).toSp() }

private val Blue = Color(0xFF5AAAE6)

/** Line icons on a 24x24 grid: each list is one polyline (x,y pairs). */
@Composable
private fun LineIcon(name: String, color: Color, size: Dp) = Canvas(Modifier.size(size)) {
    val u = this.size.width / 24f
    fun l(vararg v: Int, w: Float = 1.8f) {
        for (i in 0 until v.size - 2 step 2) drawLine(color, Offset(v[i] * u, v[i + 1] * u), Offset(v[i + 2] * u, v[i + 3] * u), w * u)
    }
    fun r(x: Int, y: Int, w: Int, h: Int, fill: Boolean = false) =
        if (fill) drawRect(color, Offset(x * u, y * u), Size(w * u, h * u))
        else drawRect(color, Offset(x * u, y * u), Size(w * u, h * u), style = Stroke(1.6f * u))
    when (name) {
        "edit" -> l(3, 21, 20, 4, w = 4f)
        "front" -> { r(3, 3, 11, 11); r(9, 9, 12, 12, true) }
        "back" -> { r(3, 3, 11, 11, true); r(10, 10, 11, 11) }
        "order" -> { l(8, 3, 8, 21); l(4, 17, 8, 21, 12, 17); l(17, 21, 17, 3); l(13, 7, 17, 3, 21, 7) }
        "fliph" -> { l(2, 8, 9, 14, 2, 20, 2, 8); l(22, 8, 15, 14, 22, 20, 22, 8); l(12, 6, 12, 22); l(7, 5, 12, 2, 17, 5) }
        "flipv" -> { l(4, 2, 16, 2, 10, 9, 4, 2); l(4, 22, 16, 22, 10, 15, 4, 22); l(2, 12, 18, 12); l(19, 7, 22, 12, 19, 17) }
        "deselect" -> { r(3, 3, 18, 18); l(3, 3, 21, 21) }
        "trash" -> { l(3, 6, 21, 6); l(9, 6, 9, 3, 15, 3, 15, 6); l(5, 6, 6, 21, 18, 21, 19, 6); l(10, 9, 10, 18); l(14, 9, 14, 18) }
        "style" -> { r(3, 3, 18, 7); r(3, 14, 7, 7); r(14, 14, 7, 7) }
    }
}

/** The command list under the ⋮ button. kind -1 = Reorder Shapes, otherwise a vectorAttrAction kind. */
@Composable
internal fun VectorCommandMenu(x: Float, y: Float, canReorder: Boolean, onDismiss: () -> Unit, onPick: (Int) -> Unit) {
    val density = LocalDensity.current
    val cfg = LocalConfiguration.current
    val screen = with(density) { cfg.screenWidthDp.dp.toPx() }
    val k = screen / 720f
    val left = (x - 300 * k).coerceIn(0f, (screen - 394 * k).coerceAtLeast(0f))
    val top = y + 30 * k
    Box(Modifier.fillMaxSize().pointerInput(Unit) { awaitPointerEventScope { while (true) { val e = awaitPointerEvent(); if (e.changes.any { it.pressed }) { e.changes.forEach { it.consume() }; onDismiss() } } } })
    Column(Modifier.offset { IntOffset(left.toInt(), top.toInt()) }.width(d(394))) {
        val tip = (x - left).coerceIn(30 * k, 364 * k)
        Canvas(Modifier.fillMaxWidth().height(d(24))) {
            val h = size.height
            drawPath(Path().apply { moveTo(tip, 0f); lineTo(tip + h, h); lineTo(tip - h, h); close() }, Color(0xF26E6E6E))
        }
        Column(Modifier.clip(RoundedCornerShape(d(12))).background(Color(0xF26E6E6E)).padding(d(17)).background(Color(0xFFEFEFEF))) {
            listOf(Triple("edit", "Edit Vertices", 10), Triple("front", "Bring to Front", 4), Triple("back", "Send to Back", 5),
                Triple("order", "Reorder Shapes", -1), Triple("fliph", "Flip Horizontal", 12), Triple("flipv", "Flip Vertical", 13),
                Triple("deselect", "Deselect Shapes", 7), Triple("trash", "Delete Shapes", 6)).forEach { (icon, label, kind) ->
                val on = canReorder || kind !in listOf(4, 5, -1)
                val ink = if (on) Color(0xFF222222) else Color(0xFF999999)
                Row(Modifier.fillMaxWidth().height(d(64)).clickable(enabled = on) { onPick(kind) }.padding(start = d(18)), verticalAlignment = Alignment.CenterVertically) {
                    LineIcon(icon, ink, d(38))
                    Spacer(Modifier.width(d(20)))
                    Text(label, color = ink, fontSize = f(27), maxLines = 1)
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFBDBDBD)))
            }
        }
    }
}

@Composable
internal fun VectorShapeAttributes(s: EditorUiState, cb: EditorShellCallbacks, tab: Int, onTab: (Int) -> Unit, onClose: () -> Unit) {
    var info by remember { mutableStateOf(cb.vectorSelectionInfo()) }
    LaunchedEffect(s.activeTool) { while (true) { info = cb.vectorSelectionInfo(); kotlinx.coroutines.delay(250) } }
    if (info[0] <= 0) return
    var width by remember(info[0]) { mutableFloatStateOf(info[1] / 10f) }
    fun setWidth(w: Float) { width = w.coerceIn(1f, 128f); cb.vectorAttrAction(0, (width * 10).toInt()) }
    @Composable fun label(text: String) = Text(text, color = Color.White, fontSize = f(28), maxLines = 1)
    @Composable fun swatch(color: Color?, onClick: () -> Unit) = Canvas(Modifier.size(d(66)).border(d(3), Color(0xFFD0D0D0)).clickable { onClick() }) {
        if (color != null) drawRect(color) else {
            drawRect(Color.White)
            drawPath(Path().apply { moveTo(size.width, 0f); lineTo(size.width, size.height); lineTo(0f, size.height); close() }, Color(0xFF9E9E9E))
        }
    }
    @Composable fun round(sign: String, step: Float) = Box(Modifier.size(d(46)).clip(CircleShape).background(Color.Black).clickable { setWidth(width + step) }, contentAlignment = Alignment.Center) {
        Text(sign, color = Color.White, fontSize = f(32))
    }
    @Composable fun action(text: String, kind: Int) = Box(Modifier.fillMaxWidth().height(d(72)).clip(RoundedCornerShape(d(12))).background(Color(0xFF4A4A4A)).clickable { cb.vectorAttrAction(kind, 0) }, contentAlignment = Alignment.Center) { label(text) }
    Column(Modifier.width(d(574)).clip(RoundedCornerShape(d(28))).background(Color(0xF2666666)).pointerInput(Unit) {}) {
        Row(Modifier.fillMaxWidth().height(d(70)).background(Color(0xFF7D7D7D)).padding(horizontal = d(14)), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { label("Shape Attributes Style") }
            Box(Modifier.size(d(60)).clickable { onClose() }, contentAlignment = Alignment.Center) { Text("✓", color = Color(0xFF35A853), fontSize = f(52)) }
        }
        Column(Modifier.fillMaxWidth().height(d(306)).padding(horizontal = d(14)), verticalArrangement = Arrangement.SpaceEvenly) {
            when (tab) {
                0 -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(d(175))) { label("Line Color") }
                        swatch(Color(info[2])) { cb.vectorAttrAction(1, 0) }
                    }
                    Column {
                        Row { Box(Modifier.width(d(278))) { label("Line Thickness") }; label(String.format(java.util.Locale.US, "%.1fpx", width)) }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            round("−", -1f)
                            Box(Modifier.weight(1f).padding(horizontal = d(10))) { IbisSlider(width, 1f..128f) { setWidth(it) } }
                            round("+", 1f)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(d(175))) { label("Fill Color") }
                        swatch(if (info[4] == 1) Color(info[3]) else null) { cb.vectorAttrAction(2, 0) }
                        if (info[4] == 1) Text("✕", color = Color.White, fontSize = f(32), modifier = Modifier.padding(start = d(24)).clickable { cb.vectorAttrAction(3, 0) })
                    }
                }
                1 -> { action("Bring to Front", 4); action("Send to Back", 5) }
                else -> action("Delete Shapes", 6)
            }
        }
        Box(Modifier.fillMaxWidth().padding(horizontal = d(14)).height(1.dp).background(Color(0xFFA0A0A0)))
        Row(Modifier.fillMaxWidth().height(d(88))) {
            listOf("style" to "Style", "order" to "Order", "trash" to "Delete").forEachIndexed { i, (icon, text) ->
                val ink = if (tab == i) Blue else Color.White
                Column(Modifier.weight(1f).fillMaxHeight().clickable { onTab(i) }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    LineIcon(icon, ink, d(40))
                    Text(text, color = ink, fontSize = f(24))
                }
            }
        }
    }
}

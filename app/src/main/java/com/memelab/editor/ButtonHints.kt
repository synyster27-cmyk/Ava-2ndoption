package com.memelab.editor

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull

/*
 * Button name hints.
 * Hold any button for a moment and a small label with its name pops up next to it, stays briefly, then fades away.
 * The button's own action does NOT fire when the hold turns into a hint, so it is safe on buttons like Delete or Clear.
 * Tweak the look or timing with the constants below.
 */
private const val HINT_HOLD_MS = 1100L        // how long the label stays fully visible
private const val HINT_FADE_IN_MS = 110
private const val HINT_FADE_OUT_MS = 380
private val HINT_BG = Color(0xF2202124)
private val HINT_BORDER = Color(0x33FFFFFF)
private val HINT_TEXT = Color.White

class ButtonHintState {
    var text by mutableStateOf<String?>(null); private set
    var anchor by mutableStateOf(Rect.Zero); private set
    var token by mutableIntStateOf(0); private set
    fun show(label: String, bounds: Rect) { text = label; anchor = bounds; token++ }
    fun clear(forToken: Int) { if (token == forToken) text = null }
}

val LocalButtonHints = staticCompositionLocalOf<ButtonHintState?> { null }

/** Wrap the editor once; every [buttonHint] inside can then show its label on a long press. */
@Composable
fun ProvideButtonHints(content: @Composable () -> Unit) {
    val state = remember { ButtonHintState() }
    var origin by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    Box(Modifier.fillMaxSize().onGloballyPositioned { origin = it.positionInRoot() }) {
        CompositionLocalProvider(LocalButtonHints provides state) { content() }
        ButtonHintOverlay(state, origin)
    }
}

@Composable
private fun ButtonHintOverlay(state: ButtonHintState, origin: androidx.compose.ui.geometry.Offset) {
    val label = state.text ?: return
    val token = state.token
    val alpha = remember(token) { Animatable(0f) }
    LaunchedEffect(token) {
        alpha.animateTo(1f, tween(HINT_FADE_IN_MS))
        delay(HINT_HOLD_MS)
        alpha.animateTo(0f, tween(HINT_FADE_OUT_MS))
        state.clear(token)
    }
    val anchor = state.anchor
    val gap = 10
    Box(
        Modifier.fillMaxSize().layout { measurable, constraints ->
            val p = measurable.measure(Constraints())
            layout(constraints.maxWidth, constraints.maxHeight) {
                val g = (gap * density).toInt()
                val margin = (8 * density).toInt()
                val left = anchor.left - origin.x; val right = anchor.right - origin.x
                val top = anchor.top - origin.y; val bottom = anchor.bottom - origin.y
                val x = ((left + right) / 2f - p.width / 2f).toInt().coerceIn(margin, (constraints.maxWidth - p.width - margin).coerceAtLeast(margin))
                // Prefer above the button; flip below when it would run off the top of the screen.
                val above = top.toInt() - p.height - g
                val y = if (above >= margin) above else bottom.toInt() + g
                p.place(IntOffset(x, y))
            }
        }
    ) {
        Text(
            label, color = HINT_TEXT, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false,
            modifier = Modifier.alpha(alpha.value).background(HINT_BG, RoundedCornerShape(10.dp))
                .border(1.dp, HINT_BORDER, RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

/** "undo_step" / "alpha lock" -> "Undo step" / "Alpha lock". */
internal fun hintLabel(raw: String): String = raw.replace('_', ' ').trim().replaceFirstChar { it.uppercase() }

/**
 * Long-press (hold) shows [label] in a small popup that fades away. Place it BEFORE `.clickable`
 * in the modifier chain so it can swallow the release and the button's click does not fire.
 */
fun Modifier.buttonHint(label: String?): Modifier = composed {
    val hints = LocalButtonHints.current
    var bounds by remember { mutableStateOf<Rect?>(null) }
    val currentLabel by rememberUpdatedState(label)
    this.onGloballyPositioned { bounds = it.boundsInRoot() }.pointerInput(hints) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            var held = true
            withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                waitForUpOrCancellation(PointerEventPass.Initial)
                held = false
            }
            val text = currentLabel; val b = bounds
            if (held && hints != null && !text.isNullOrBlank() && b != null) {
                hints.show(hintLabel(text), b)
                // Swallow everything until the finger lifts so the button underneath does not fire.
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    event.changes.forEach { if (it.id == down.id) it.consume() }
                    if (event.changes.none { it.pressed }) break
                }
            }
        }
    }
}

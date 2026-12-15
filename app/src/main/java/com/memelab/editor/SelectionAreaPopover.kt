package com.memelab.editor

import com.memelab.editor.ui.Studio

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

/** Compact three-column Selection Area menu inspired by the supplied ibisPaint reference. */
class SelectionAreaPopover(
    context: Context,
    private val state: SelectionState,
    private val actions: Actions,
    private val dp: (Int) -> Int
) : LinearLayout(context) {
    interface Actions {
        fun clearSelection(); fun invertSelection(); fun cutSelection(); fun copySelection()
        fun pasteSelection(); fun removeSelectedArea(); fun adjustSelectionBounds(px: Int)
        fun changeSelectionMode(mode: String)
        fun clearLayer()
        fun selectOpacity()
        fun colorRange(tolerancePct: Int)
    }

    // ibis Selection Area panel: dark grey at ~67% opacity (lets the canvas show through), 16dp corners, ~268dp wide, 75dp rows.
    private val panel = 0xAB3A3A3A.toInt()
    private val disabled = 0xFF9A9A9A.toInt()
    private val tileViews = mutableListOf<View>()
    private val clipboardViews = mutableListOf<TextView>()
    private val body = LinearLayout(context)

    init {
        orientation = VERTICAL
        build()
    }

    private fun build() {
        // Small pointer centered over the selected toolbar button (sits above the rounded body, same colour).
        addView(object : View(context) {
            private val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { color = panel }
            override fun onDraw(canvas: android.graphics.Canvas) {
                val x = width / 2f
                val path = android.graphics.Path().apply {
                    moveTo(x - dp(12), height.toFloat()); lineTo(x, 0f); lineTo(x + dp(12), height.toFloat()); close()
                }
                canvas.drawPath(path, paint)
            }
        }, LayoutParams(LayoutParams.MATCH_PARENT, dp(12)))

        body.apply {
            orientation = VERTICAL
            setPadding(dp(10), dp(8), dp(10), dp(8))
            background = GradientDrawable().apply { setColor(panel); cornerRadius = dp(16).toFloat() }
        }
        addView(body, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))

        body.addView(row(
            item(SelectionIcon.REMOVE, "Remove\nSelection Area", true) { actions.removeSelectedArea(); refresh() },
            item(SelectionIcon.INVERT, "Invert\nSelection Area", true) { actions.invertSelection(); refresh() },
            item(SelectionIcon.CLEAR, "Clear Layer", false) { actions.clearLayer(); refresh() }
        ))
        body.addView(row(
            item(SelectionIcon.OPACITY, "Select Opacity", false) { actions.selectOpacity(); refresh() },
            item(SelectionIcon.RANGE, "Color Range", false) { showColorRangeDialog() },
            item(SelectionIcon.EXPAND, "Expand /\nContract", true) { showExpandContract() }
        ))
        body.addView(row(
            item(SelectionIcon.CUT, "Cut", true, true) { actions.cutSelection(); refresh() },
            item(SelectionIcon.COPY, "Copy", true, true) { actions.copySelection(); refresh() },
            item(SelectionIcon.PASTE, "Paste", false, true) { actions.pasteSelection(); refresh() }
        ))
        refresh()
    }

    private fun row(vararg cells: LinearLayout): LinearLayout = LinearLayout(context).apply {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER
        cells.forEach { addView(it, LayoutParams(0, dp(75), 1f)) }
    }

    private fun item(icon: Int, title: String, requiresSelection: Boolean, clipboard: Boolean = false, run: () -> Unit): LinearLayout {
        val cell = LinearLayout(context).apply {
            orientation = VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(2), dp(4), dp(2), dp(4))
            isClickable = true
            isFocusable = true
            setOnClickListener { if (isEnabled) run() }
        }
        val glyph = SelectionIcon(context, icon)
        val label = TextView(context).apply {
            text = title
            gravity = Gravity.CENTER
            textSize = 11f
            setTextColor(Color.WHITE)
            maxLines = 2
        }
        cell.addView(glyph, LayoutParams(dp(28), dp(28)).apply { bottomMargin = dp(5) })
        cell.addView(label, LayoutParams(LayoutParams.MATCH_PARENT, dp(30)))
        cell.tag = requiresSelection
        if (clipboard) clipboardViews.add(label) else tileViews.add(cell)
        return cell
    }

    fun refresh() {
        val enabled = state.hasSelection
        tileViews.forEach { v ->
            val requires = v.tag as? Boolean ?: false
            v.isEnabled = !requires || enabled
            v.alpha = if (requires && !enabled) .38f else 1f
        }
        // Cut and Copy require a selection; Paste requires copied pixels.
        clipboardViews.forEachIndexed { index, label ->
            val ok = when (index) { 0, 1 -> enabled; else -> state.hasClipboardContent }
            label.setTextColor(if (ok) Color.WHITE else disabled)
            label.parent?.let { parent -> (parent as? View)?.let { cell -> cell.isEnabled = ok; cell.alpha = if (ok) 1f else .38f } }
        }
    }


    /** Opens the existing canvas color-sampling workflow with an explicit range control. */
    private fun showColorRangeDialog() {
        val dialog = android.app.Dialog(context)
        val content = LinearLayout(context).apply {
            orientation = VERTICAL
            setPadding(dp(18), dp(14), dp(18), dp(12))
            background = GradientDrawable().apply {
                setColor(0xFF424242.toInt())
                cornerRadius = dp(14).toFloat()
                setStroke(dp(1), 0xFF777777.toInt())
            }
        }
        val title = TextView(context).apply {
            text = "Color Range"
            textSize = 17f
            setTextColor(Color.WHITE)
        }
        val explanation = TextView(context).apply {
            text = "Choose how broadly colors should match. Then tap a color on the canvas to create the selection."
            textSize = 12f
            setTextColor(0xFFD5D5D5.toInt())
            setPadding(0, dp(8), 0, dp(8))
        }
        val value = TextView(context).apply {
            text = "Fuzziness: ${state.colorRangeTolerancePct}%"
            textSize = 13f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL
        }
        val seek = SeekBar(context).apply {
            max = 100
            progress = state.colorRangeTolerancePct
            Studio.styleSeekBar(this)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) {
                    state.colorRangeTolerancePct = progress
                    value.text = "Fuzziness: $progress%"
                }
                override fun onStartTrackingTouch(bar: SeekBar?) = Unit
                override fun onStopTrackingTouch(bar: SeekBar?) = Unit
            })
        }
        val buttons = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.END
            setPadding(0, dp(10), 0, 0)
        }
        val cancel = TextView(context).apply {
            text = "Cancel"
            textSize = 14f
            setTextColor(0xFFD5D5D5.toInt())
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setOnClickListener { dialog.dismiss() }
        }
        val sample = TextView(context).apply {
            text = "Sample on Canvas"
            textSize = 14f
            setTextColor(0xFF8FC7FF.toInt())
            setPadding(dp(12), dp(10), dp(4), dp(10))
            setOnClickListener {
                actions.colorRange(seek.progress)
                dialog.dismiss()
            }
        }
        buttons.addView(cancel)
        buttons.addView(sample)
        content.addView(title)
        content.addView(explanation)
        content.addView(value)
        content.addView(seek)
        content.addView(buttons)
        AppUiNativeTheme.apply(content)
        dialog.setContentView(content)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(dp(300), -2)
    }

    private fun showExpandContract() {
        val dialog = android.app.Dialog(context)
        val content = AppUiNativeTheme.apply(LinearLayout(context).apply {
            orientation = VERTICAL; setPadding(dp(18), dp(14), dp(18), dp(12))
            background = GradientDrawable().apply { setColor(0xFF424242.toInt()); cornerRadius = dp(14).toFloat() }
        }) as LinearLayout
        val title = TextView(context).apply { text = "Expand / Contract"; textSize = 17f; setTextColor(Color.WHITE) }
        val value = TextView(context).apply { text = "${state.expandContractPx} px"; textSize = 14f; setTextColor(Color.WHITE); gravity = Gravity.CENTER }
        val seek = SeekBar(context).apply {
            max = 40; progress = state.expandContractPx + 20
            Studio.styleSeekBar(this)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) { if (fromUser) value.text = "${progress - 20} px" }
                override fun onStartTrackingTouch(bar: SeekBar?) = Unit
                override fun onStopTrackingTouch(bar: SeekBar?) {
                    val target = (bar?.progress ?: 20) - 20; val delta = target - state.expandContractPx
                    state.expandContractPx = target
                    if (delta != 0) actions.adjustSelectionBounds(delta)
                    refresh()
                }
            })
        }
        content.addView(title); content.addView(value); content.addView(seek)
        val close = TextView(context).apply { text = "Done"; gravity = Gravity.END; setTextColor(0xFF8FC7FF.toInt()); setPadding(0, dp(12), dp(4), 0); setOnClickListener { dialog.dismiss() } }
        content.addView(close)
        AppUiNativeTheme.apply(content)
        dialog.setContentView(content)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(dp(280), -2)
    }
}

/** Hand-drawn white line icons for the Selection Area panel (ibis look: dashed selection squares, checkerboard, clipboard...). */
private class SelectionIcon(context: Context, private val kind: Int) : View(context) {
    companion object { const val REMOVE = 0; const val INVERT = 1; const val CLEAR = 2; const val OPACITY = 3; const val RANGE = 4; const val EXPAND = 5; const val CUT = 6; const val COPY = 7; const val PASTE = 8 }
    private val line = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = android.graphics.Paint.Style.STROKE; strokeCap = android.graphics.Paint.Cap.ROUND; strokeJoin = android.graphics.Paint.Join.ROUND }
    private val fill = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = android.graphics.Paint.Style.FILL }
    override fun onDraw(c: android.graphics.Canvas) {
        val w = width.toFloat(); val h = height.toFloat(); val u = w / 28f
        line.strokeWidth = 1.5f * u * (w / (28f * u))
        val dash = android.graphics.DashPathEffect(floatArrayOf(2.2f * u, 1.8f * u), 0f)
        fun dashed(l: Float, t: Float, r: Float, b: Float) { line.pathEffect = dash; c.drawRect(l, t, r, b, line); line.pathEffect = null }
        val p = 1.5f * u
        when (kind) {
            REMOVE -> { dashed(p, p, w - p, h - p); c.drawLine(p, p, w - p, h - p, line) }
            INVERT -> { dashed(p, p, w - p, h - p); dashed(w * .3f, h * .3f, w * .7f, h * .7f) }
            CLEAR -> {
                val n = 4; val cell = (w - 2 * p) / n
                for (i in 0 until n) for (j in 0 until n) if ((i + j) % 2 == 0) c.drawRect(p + i * cell, p + j * cell, p + (i + 1) * cell, p + (j + 1) * cell, fill)
                else { fill.alpha = 90; c.drawRect(p + i * cell, p + j * cell, p + (i + 1) * cell, p + (j + 1) * cell, fill); fill.alpha = 255 }
            }
            OPACITY -> {
                dashed(p, p, w - p, h - p)
                fill.textSize = h * .62f; fill.textAlign = android.graphics.Paint.Align.CENTER
                c.drawText("α", w / 2f, h * .68f, fill)
            }
            RANGE -> {
                c.drawRect(p, p, w - p, h - p, line)
                val path = android.graphics.Path().apply { moveTo(p, h - p); lineTo(w * .4f, h * .42f); lineTo(w * .62f, h * .68f); lineTo(w * .74f, h * .55f); lineTo(w - p, h - p); close() }
                c.drawPath(path, fill)
                c.drawCircle(w * .72f, h * .3f, 2.2f * u, fill)
            }
            EXPAND -> { dashed(p, p, w - p, h - p); c.drawRect(w * .3f, h * .3f, w * .7f, h * .7f, fill) }
            CUT -> {
                c.drawCircle(w * .28f, h * .78f, 3.4f * u, line); c.drawCircle(w * .72f, h * .78f, 3.4f * u, line)
                c.drawLine(w * .33f, h * .7f, w * .68f, h * .08f, line); c.drawLine(w * .67f, h * .7f, w * .32f, h * .08f, line)
            }
            COPY -> { c.drawRect(p, p, w * .68f, h * .68f, line); c.drawRect(w * .32f, h * .32f, w - p, h - p, line) }
            PASTE -> {
                c.drawRect(w * .12f, h * .14f, w * .88f, h - p, line)
                c.drawRoundRect(w * .34f, p, w * .66f, h * .26f, 2f * u, 2f * u, fill)
            }
        }
    }
}

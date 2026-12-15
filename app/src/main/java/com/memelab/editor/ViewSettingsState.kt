package com.memelab.editor

import android.graphics.Color

/** Central state for non-destructive canvas display options. */
class ViewSettingsState {
    data class GridConfig(var spacingPx: Int = 32, var color: Int = Color.GRAY, var opacity: Int = 55, var offsetX: Int = 0, var offsetY: Int = 0,
        /** Second, usually coarser grid. 0 = off. */
        var spacing2Px: Int = 0, var color2: Int = Color.DKGRAY, var opacity2: Int = 70)
    var isReferenceWindowOpen: Boolean = false
    var isGridVisible: Boolean = false
    val gridConfig = GridConfig()
    var zoomInterpolation: Boolean = true
    var displayWhenZoomed: DisplayWhenZoomed = DisplayWhenZoomed.NONE
    enum class DisplayWhenZoomed { NONE, GRID, DOT }
}

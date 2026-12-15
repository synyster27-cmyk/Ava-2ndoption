package com.memelab.editor

import android.content.Context
import android.graphics.*
import android.view.View

/** Non-destructive grid and optional pixel-boundary overlay. */
class GridOverlayView(context: Context, private val canvasView: MemeCanvasView, private val state: ViewSettingsState) : View(context) {
    private val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply { style=Paint.Style.STROKE }
    init { isClickable=false; importantForAccessibility=IMPORTANT_FOR_ACCESSIBILITY_NO }
    private fun drawGridLines(c: Canvas, w: Int, h: Int, scale: Float, spacing: Int, offsetX: Int, offsetY: Int, color: Int, opacity: Int) {
        paint.color=color; paint.alpha=(opacity.coerceIn(0,100)*255/100); paint.strokeWidth=1f/scale.coerceAtLeast(.01f)
        val step=spacing.coerceIn(1,512)
        // Lines closer than ~3 screen pixels would just turn the canvas grey, so they are skipped until you zoom in.
        if(step*scale<3f) return
        // Only visit the lines that are on screen (a 1px grid on a 2048px canvas has thousands of lines).
        val vis=Rect(); c.getClipBounds(vis)
        val x0=maxOf(0,vis.left-1); val x1=minOf(w,vis.right+1); val y0=maxOf(0,vis.top-1); val y1=minOf(h,vis.bottom+1)
        val offX=((offsetX%step)+step)%step; val offY=((offsetY%step)+step)%step
        var x=offX+((maxOf(0,x0-offX))/step)*step; while(x<=x1){ if(x>=x0) c.drawLine(x.toFloat(),y0.toFloat(),x.toFloat(),y1.toFloat(),paint); x+=step }
        var y=offY+((maxOf(0,y0-offY))/step)*step; while(y<=y1){ if(y>=y0) c.drawLine(x0.toFloat(),y.toFloat(),x1.toFloat(),y.toFloat(),paint); y+=step }
    }
    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val w=canvasView.documentWidth(); val h=canvasView.documentHeight(); if(w<=0||h<=0) return
        val scale=canvasView.viewportScale(); val ox=canvasView.viewportOffsetX(); val oy=canvasView.viewportOffsetY()
        val save=c.save(); c.translate(ox,oy); c.scale(scale,scale)
        if(state.isGridVisible) {
            val g=state.gridConfig
            // Grid 2 first so Grid 1 stays on top where they overlap.
            if(g.spacing2Px>0) drawGridLines(c,w,h,scale,g.spacing2Px,g.offsetX,g.offsetY,g.color2,g.opacity2)
            drawGridLines(c,w,h,scale,g.spacingPx,g.offsetX,g.offsetY,g.color,g.opacity)
        }
        // Pixel markers appear only when the effective viewport scale reaches 400%.
        if(scale>=4f && state.displayWhenZoomed!=ViewSettingsState.DisplayWhenZoomed.NONE) {
            paint.color=0x55707070; paint.alpha=85; paint.strokeWidth=1f/scale
            if(state.displayWhenZoomed==ViewSettingsState.DisplayWhenZoomed.GRID) {
                for(x in 0..w) c.drawLine(x.toFloat(),0f,x.toFloat(),h.toFloat(),paint)
                for(y in 0..h) c.drawLine(0f,y.toFloat(),w.toFloat(),y.toFloat(),paint)
            } else {
                paint.style=Paint.Style.FILL
                val stride=maxOf(1, maxOf(w,h)/220)
                var y=0; while(y<h){ var x=0; while(x<w){ c.drawCircle(x+.5f,y+.5f,.10f,paint); x+=stride }; y+=stride }
                paint.style=Paint.Style.STROKE
            }
        }
        c.restoreToCount(save)
    }
}

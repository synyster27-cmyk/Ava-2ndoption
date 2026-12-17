# v4_44 - Selection release, vector colours, vector lasso

- MemeCanvasView.endSelectionLift: tapping the check after a Translate/Scale move now clears the selection (ants stop, drawing is no longer clipped to the old area).
- Shape Attributes: Line Color and Fill Color swatches open a colour wheel and apply the pick to the selected shape(s). They no longer just re-apply the brush colour.
- Vector Select: new "Select mode: Rectangle / Lasso" button in the Vector Select properties panel (like ibis 14.0). Both modes select only shapes whose actual line crosses the dragged area, not shapes whose bounding box overlaps it.
- Not compiled or run (no Android SDK here). Build and test on a device.
- Vertex Edit: orange Bezier handles now show only for the tapped node (and the curve ends touching it). Hidden handles can't be grabbed.
- Layer panel: the Selection Layer thumbnail now shows the active selection area in light blue (ibis-style), updating as the selection changes.
- Brush with an active selection: after the stroke is committed all canvas tiles are redrawn, so unclipped live-preview ink outside the selection no longer lingers.
- Header sparkle: replaced the pulsing emoji with three four-point stars that swap sizes (big shrinks while small grows) and drift in rotation. Tap still fires the confetti.
- Selection ants: continuous smooth flow (time-based phase, ~30 fps) instead of 12 jumping steps at 11 fps; redraws only the selection's screen box, so it is smoother and lighter.
- Gallery: pressing Edit lifts the selected paper, then the editor zooms out of that thumbnail to full screen (ActivityOptions.makeScaleUpAnimation). Falls back to the old fade/zoom if the thumbnail isn't on screen.
- Editor opened from a gallery paper shrinks back into that paper when you leave (back / Back to Gallery), then the gallery fades in. New canvases keep the old transition.
- Filters: the busy Lottie now sits in the centre of the photo while a filter renders (was a small corner icon). Drop a dotLottie at app/src/main/assets/busy.lottie to replace the built-in animation.

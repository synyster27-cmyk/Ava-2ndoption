# v4_6 - Perspective Form now follows ibis Paint X

NOT COMPILED OR RUN (no Android SDK here). Build once and test on the device.

## Perspective Form tab (IbisTransformPanel.kt + MemeCanvasView.kt)
- 8 handles: 4 corners + 4 edge midpoints (dragging a midpoint slides that whole edge).
- Perspective switch: on = true perspective, off = flat quad warp (no foreshortening).
- Repeat: Off / Inner / Horizon / Full.
  - Inner = tiles only inside the quad.
  - Horizon = tiles continue sideways beyond the quad (one row band). (my reading of ibis - tell me if it differs)
  - Full = tiles fill the whole canvas.
- Repeat X / Repeat Y (0.10-10.00 copies across the quad), Phase X / Phase Y (-100..100 %).
- Interpolation (shared with Translate tab).
- Works like Mesh Form now: layer is hidden while editing, warped preview is drawn live, result is baked into the layer on tick (undo checkpoint "Perspective Form"). Tile count is capped (12 per axis) for speed.

## Mesh Form
- Added Interpolation; changing it updates the live mesh preview.

## Not done
- Target (Current Layer / Canvas) on Perspective and Mesh tabs - only on Translate.
- Perspective/Mesh results convert an image layer into a raster layer (same as Mesh did before).

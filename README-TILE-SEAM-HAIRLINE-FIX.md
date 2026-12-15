# v4_2 - Tile seam hairline fix

Changed files:
- `app/src/main/java/com/memelab/editor/LayerTree.kt`  (renderCachedRegion + new `ViewSnap`)
- `app/src/main/java/com/memelab/editor/MemeCanvasView.kt`  (drawVisibleTreeTiles passes the view transform)

## Symptom
Thin light horizontal lines across the canvas, repeating every 256 document pixels
(90.0 screen px at 35% zoom on a 2048 canvas). Vertical seams did not show.

## Root cause
The viewport is drawn from cached 256x256 tiles. When a tile edge falls BETWEEN two device pixels the
edge pixel is only partly covered by each neighbouring tile. Two partial coverages do not add up to a
full pixel (e.g. 0.5 and 0.5 -> 75%), so the white paper shows through.
- The canvas fits the screen width exactly, so vertical tile edges land on whole pixels (no seam).
- The vertical offset is not a whole pixel (canvas top ~ y=342.5), so every horizontal edge lands mid-pixel.
- Every seam has the same sub-pixel phase, which is why all lines look identical.

The previous "overlap" fix computed `0.6 / zoom` document px but clamped it with `coerceIn(0.05f, 1f)`.
At 35% zoom that is 1 doc px = 0.35 screen px (not 0.6), too small to cover the pixel, and any overlap
also double-blends translucent pixels.

## Fix
- Unrotated view: every shared tile edge is snapped to the same whole device pixel and tiles are drawn in
  view space. Adjacent tiles meet on an exact pixel boundary, so there is no partial coverage, no overlap,
  and no double blending. Region/document outer edges round outward; the document clip trims them.
- Rotated view (tile edges can't be pixel aligned): overlap raised to a full 1.0 device px
  (`1.0 / zoom`, cap 32 doc px) instead of the clamped value.
- `renderCachedRegion(..., snap: ViewSnap? = null)`: the new parameter is optional, so tests and
  `validateRegionAgainstFullFrame` are unchanged (identity matrix, no snapping).

## Verification done
- Pixel measurement of the screenshot: seams exactly 90.0 px apart, 1 px tall, ~7% lighter than the fill.
- Skia-based simulation (Chromium canvas with feathered edges, same geometry: scale 720/2048, top 342.5):
  old 0.35px overlap leaves a one-row leak at y=432 (same row as the screenshot); 1px overlap or
  pixel snapping removes it; snapping also leaves 50%-alpha content unchanged, overlap does not.

## Not verified
- Not compiled or run: no Android SDK or Gradle dependencies in this environment. Brackets balance and
  every edit was applied against exact text. Please build and check on the device at several zoom levels
  (also pinch-zoom while the seam is visible, and a rotated canvas).
- If a faint line remains only while the canvas is rotated, that is the overlap fallback; tell me and
  the next step is padded tiles.

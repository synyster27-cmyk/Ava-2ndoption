# v4_3 - Adaptive tile cache + allocation-free onDraw (includes the v4_2 seam fix)

Changed files:
- `app/src/main/java/com/memelab/editor/LayerTree.kt`
- `app/src/main/java/com/memelab/editor/MemeCanvasView.kt`

## 1. Tile cache no longer thrashes on big canvases
Before: the tile LRU was fixed at 128 tiles / 32 MiB. A zoomed-out view that needs more than 128 tiles
(e.g. a 3072 px canvas = 144 tiles, an 8192 px canvas up to 1024) evicted the tiles the next frame needed,
so every frame re-rasterized them (0% hit rate).
Now: `renderCachedRegion` counts the tiles the frame draws and raises the entry/byte limits to fit them
(+16 spare), up to a ceiling of 1/8 of the app heap clamped to 32..128 MiB. Limits fall back to the
128 / 32 MiB defaults as soon as fewer tiles are needed. `trimMemory()` (onTrimMemory/onLowMemory) resets to
the defaults and blocks growth for 30 s, so low-memory handling still works.
Canvases up to ~2900 px are unaffected (they already fit).
Limit: a canvas so large that even the ceiling cannot hold one frame's tiles (very large canvas, fully zoomed
out) still evicts as before; that needs a lower-resolution preview level, which is a separate change.

## 2. onDraw no longer allocates per frame
Removed from `onDraw` (and the ruler overlay): ~15 `Paint(...)` objects, 4 `setOf(...)` sets, a `Path` + list
copy for the lasso preview, a `Matrix`, and 3 `DashPathEffect`s. They are now reused fields
(`overlayPaintA/B/C` scratch paints re-configured per draw call, cached dash effects rebuilt only when the
zoom changes, pre-built tool sets, a reusable lasso Path). A hardware canvas copies a Paint's state when a
draw is recorded, so re-configuring one scratch paint between draws is safe (onDraw already did this with
its text paint). Visual output is unchanged.
Not touched: per-frame allocations in other draw helpers (selection boundary, transform frame, mesh overlay,
vector render). Worth a second pass if hitches remain.

## Validation
- Not compiled or run: no Android SDK or Gradle dependencies here. Brackets balance and every edit was
  applied against exact text. Build and test on a device: draw with each tool (brush/smudge/soften/
  liquify/copy/gradation/lasso), zoom out on a large canvas, and watch for stutter.
- No unit tests added on purpose: `assembleDebug` is gated on the test suite and I cannot run it here,
  so an unrun test could block your build.

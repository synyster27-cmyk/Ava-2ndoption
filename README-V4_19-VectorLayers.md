# v4_19 — Vector layers in the Layers panel
- Layers panel now has a "Vector layers" section above the raster layers (vector is always drawn on top).
- Per vector layer: tap = select (switches to Vector Pen), eye = show/hide, ↑/↓ = reorder among vector layers,
  ⋮ = Lock/Unlock, Rasterize, Delete. "＋ Add" creates a new vector layer.
- MemeCanvasView: selectVectorLayer, toggleVectorLayerVisible/Locked, deleteVectorLayer, moveVectorLayer (all undoable).
- rasterizeVectorLayer now also registers the new layer in the layer tree.
- Limitation: vector layers can't be interleaved between raster layers yet.
- NOT compiled or run.

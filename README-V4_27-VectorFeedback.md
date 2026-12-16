# v4_27 — Vector pen feedback
- Live preview of the vector pen stroke while dragging (before: appeared only after lifting the finger).
- Toast on pen touch-down if there is no vector layer, or it is locked/hidden.
- Root cause of "Vector does nothing" NOT found by code reading: pen -> addVectorPath -> VectorDocument.render path looks connected.
- NOT compiled or run.

# v4_22 — Selection now limits painting like ibis
- selectionRestriction defaults to true (MemeCanvasView, MainActivity): when a Lasso/Wand/other selection exists, Brush/Fill/Eraser only affect inside it. No selection = no limit. The only previous toggle ("Restrict") lived in the legacy UI and was unreachable in the Compose UI.
- Clear the selection from Selection panel > Clear (or the Selection Layer menu) to paint everywhere again.
- NOT compiled or run.

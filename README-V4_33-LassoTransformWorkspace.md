# v4_33 - Lasso -> Transform workspace (selected pixels only)
- Lasso bar "Transform" now opens the full Transform workspace (Translate Scale / Perspective Form / Mesh Form) instead of the plain frame.
- With a selection, only the selected pixels are lifted into a temporary layer for the workspace; the rest stays put.
- Tick merges them back and clears the selection; X / back restores everything.
- Files: MemeCanvasView.kt (beginSelectionLift / endSelectionLift), IbisTransformPanel.kt (lastClosedApplied), MainActivity.kt (showIbisTransformPanel, lassoAction 3).
Not compiled or run.

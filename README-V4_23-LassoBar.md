# v4_23 — Lasso fixed + ibis-style Lasso bar
- BUG FIX (MemeCanvasView.ensureSelectionMask): the selection mask was sized to the on-screen VIEW instead of the DOCUMENT.
  It was therefore clipped/misplaced on large canvases, wiped on view-size changes, and Move/Cut/selection-restricted painting
  silently failed (size mismatch with the layer bitmap). It is now document-sized.
- New floating Lasso bar (EditorComposeShell: LassoBar/LassoGlyph) replaces the old Lasso properties popover:
  [New | Add | Subtract] mode, Move, Cut, Deselect; while moving: Cancel / Apply.
- Callbacks lassoInfo/lassoAction wired in MainActivity. Selecting Lasso no longer opens the old panel.
- Note: icon meanings in the ibis screenshot are interpreted, not verified.
- NOT compiled or run.

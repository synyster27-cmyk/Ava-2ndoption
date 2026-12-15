# v4_10 - View panel rebuilt like ibis (the panel that is actually shown)
NOT COMPILED OR RUN. Build and test on device.
Note: earlier Smooth/Pixelated edits (v4_7) went into an old popup that the app no longer shows; this version puts them in the real View panel.
- Narrow 290dp panel anchored top-left. Rows: Reference Window switch, Grid switch, Grid Settings button (opens the grid dialog), Display When Zoomed Smooth/Pixelated.
- Existing actions kept as compact chips: Flip, -15, +15, Reset Rotation, Reset View.
- Workspace Background: 6 small square swatches in one row; Custom Color removed.
- Manga Manuscript not included (feature does not exist in Ava).
Files: EditorComposeShell (IbisViewPanel, state, callbacks), WorkspaceBackground (WorkspaceColorSwatches), MainActivity (wiring).

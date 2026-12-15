# v4_14 - "Albarr" header (replaces the old fullscreen behaviour)
NOT COMPILED OR RUN.
- New slim dark header (56dp) under the status bar, above the toolbar, in the slot where ibis shows its banner. Text: "Alb" white + "arr" muted slate, bold-ish sans-serif, wide letter spacing (EditorComposeShell.AlbarrHeader).
- The bottom-bar arrow button no longer hides the toolbars. It collapses / shows the header (animated); icon is ↑ when the header is open, ↓ when collapsed. The editor underneath is unchanged either way.
- Popovers and the rotation HUD that anchor under the top toolbar move down by the header height while it is visible.
- To change the look: AlbarrHeader() (colours, size, text split).

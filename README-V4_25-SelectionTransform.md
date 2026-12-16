# v4_25 — Transform moves only the selection
- With an active selection, entering Transform lifts the selected pixels into a temporary "Selection" layer above the source layer (source pixels erased). Apply merges it back and clears the selection; Cancel restores the source from a backup.
- No selection: Transform behaves as before (whole layer).
- Needs: unlocked paint layer, identity layer transform, selection mask same size as layer (fixed in v4_23).
- NOT compiled or run.

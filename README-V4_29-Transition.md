# v4_29 — Gallery <-> editor transition
- Opening an artwork / new canvas: editor fades + zooms in (0.92->1), gallery fades out (res/anim/editor_enter, gallery_exit).
- Leaving the editor: reverse (gallery_enter, editor_exit) via MainActivity.finish().
- NOT compiled or run.

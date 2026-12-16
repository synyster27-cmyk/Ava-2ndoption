# v4_37 - Color blast: app opening + filter busy indicator
- Removed the gallery->editor loading overlay (too big, cut short).
- App opening: plays once per app start over the Gallery, fitted (86% of screen width, not cropped), ~3.8 s, tap to skip.
- Filters: the small spinner is replaced by a 72dp looping color blast while a filter renders.
- New ColorBlast.kt; edits in GalleryActivity, IbisFilterPanel, MainActivity. Not compiled or run.

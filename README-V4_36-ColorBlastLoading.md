# v4_36 - Color blast as the gallery -> editor loading screen
- Replaces v4_35's overlay: full-screen dark loading screen with the looping Lottie, shown as soon as the editor opens.
- The project loads after the first frames; the screen stays at least 1.5 s, then fades out into the editor.
- MainActivity.kt only (+ Lottie dependency/res from v4_35). Not compiled or run.

# v4_4 - Back handling made Android 16 (targetSdk 36) safe. targetSdk is still 35.

Changed files:
- `GalleryActivity.kt` - Gallery select mode: back now also works through an OnBackInvokedCallback
- `MainActivity.kt` - Materials browser dialog: back (go up one folder, else close) also works through an OnBackInvokedCallback

## Why
Apps targeting Android 16 (API 36) on Android 16 devices no longer get `onBackPressed()` or `KEYCODE_BACK`
(predictive back is on by default). Source: developer.android.com/about/versions/16/behavior-changes-16.
Without this change, after the bump:
- Gallery: pressing Back in select mode would close the launcher activity instead of leaving select mode
  (GalleryActivity is a plain `Activity`, so it has no AndroidX back dispatcher).
- Materials browser: Back inside a folder would close the dialog instead of going up one folder.

## What changed
- Both keep their old route (onBackPressed / setOnKeyListener) for Android < 13 and for apps that have not
  turned predictive back on, and add the new route for Android 13+ (API 33). Only one route fires per back press.
- Gallery registers its callback only while select mode is on, so normal Back still leaves the screen.
- This change is inert at targetSdk 35 on devices where predictive back is off, so it is safe to ship now.

## Still to do before raising targetSdk to 36 (one line in app/build.gradle.kts)
1. Test Back/gesture: Gallery select mode, Materials browser in/out of a folder, editor transform-mode back.
2. Tablets/foldables (sw >= 600dp): `screenOrientation="portrait"` is ignored at targetSdk 36, so the portrait-only
   programmatic layouts will rotate and resize. Either test landscape, or add as a temporary opt-out (works until
   targetSdk 37) inside <application>:
   `<property android:name="android.window.PROPERTY_COMPAT_ALLOW_RESTRICTED_RESIZABILITY" android:value="true" />`
3. Edge-to-edge opt-out attribute is disabled at 36; the project does not use it (checked), so nothing to remove.
4. Google Play: since 2026-08-31 new apps and updates must target API 36 (the extension ended 2026-11-01).
   If this app is distributed through Play, updates at targetSdk 35 can't be submitted. Sideloaded/personal
   builds are not affected.
5. Separate Play rule: from 2027-02-01 updates must support 16 KB memory pages. Native libraries here
   (onnxruntime-android 1.20.0, ML Kit text recognition) must be checked with Google's `check_elf_alignment.sh` or
   `zipalign -c -P 16 4 app.apk`. I could not confirm which ONNX Runtime version first ships 16 KB-aligned libs;
   add the zipalign check to CI and bump ONNX Runtime if it reports UNALIGNED.

## Stroke worker (audit item 3): reviewed, no code change
My first audit said finger-up / undo / save could freeze the UI behind a big smudge. After reading the code that
risk is much smaller: `queueStrokeMove` coalesces moves and never lets the worker fall more than two tasks behind,
so `drainStrokeWorker()` waits for at most one running stamp plus one queued stamp. Adding a timeout would be worse
than the wait, because continuing while the worker still writes to the layer bitmap risks corrupting it. The only
real fix would be to commit strokes asynchronously, which is a larger change that needs on-device testing.

## Validation
Not compiled or run (no Android SDK / Gradle dependencies here). Braces and parentheses are balanced relative to
the originals; edits applied against exact text. Test on an Android 13+ phone, ideally an Android 16 one.

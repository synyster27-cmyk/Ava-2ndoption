# v4_5 - Installable release build (personal use)

Changed: `app/build.gradle.kts`, `app/proguard-rules.pro`. No app source code changed.

## What was missing
The release build type already had R8 minify + resource shrinking, but without the four signing secrets Gradle
produces an UNSIGNED APK, which Android refuses to install. Also the build only read `AVA_RELEASE_*` variables
while the CI named in STAGE8-RELEASE-READINESS.md (Codemagic) provides `CM_KEYSTORE_*`.

## What changed
1. Signing variables: `AVA_RELEASE_*` or Codemagic's `CM_KEYSTORE_PATH / CM_KEYSTORE_PASSWORD / CM_KEY_ALIAS /
   CM_KEY_PASSWORD` are both accepted. With none set the release is still unsigned (no silent debug signing).
2. Quick-test switch: `AVA_RELEASE_SIGN_WITH_DEBUG_KEY=true` signs the release with the debug key so it installs.
   Fine for one try-out; do not keep it: the debug key differs on every fresh CI machine, so such a build can never
   be updated in place.
3. `versionCode` follows `AVA_VERSION_CODE`, Codemagic's `BUILD_NUMBER` or `GITHUB_RUN_NUMBER` (never below 2).
4. ABIs limited to arm64-v8a + armeabi-v7a (x86 copies of the ONNX Runtime native libs were dead weight on phones).
5. `proguard-rules.pro`: keep file names/line numbers in release crash traces.

## One-time setup for a build you keep (needs a permanent keystore)
Pick ONE:
- Codemagic: Teams > Code signing identities > Android keystores > generate one (e.g. reference name `ava_release`),
  attach it to the workflow (`android_signing: [ava_release]` in codemagic.yaml). Build script: `./gradlew assembleRelease`.
  APK appears at `app/build/outputs/apk/release/`. (Menu names may differ slightly; Codemagic docs: "Android code signing".)
- Any other CI / your own PC:
  `keytool -genkeypair -v -keystore ava-release.jks -alias ava -keyalg RSA -keysize 4096 -validity 36500`
  then provide `AVA_RELEASE_STORE_FILE` (path), `AVA_RELEASE_STORE_PASSWORD`, `AVA_RELEASE_KEY_ALIAS`,
  `AVA_RELEASE_KEY_PASSWORD` as protected secrets (on GitHub: store the keystore as a base64 secret and decode it
  into the runner's temp folder before building).
- NEVER commit the keystore or passwords. BACK UP the keystore: if you lose it, the next release can only be
  installed by uninstalling the old one (and its data).

## Installing the first release on a phone that has a debug build
Same package name, different signature -> Android says "App not installed / conflicts with an existing package".
Uninstall the old one first. App data (gallery) is deleted on uninstall and `allowBackup` is off, so export/save
what you need first. After that, every release signed with the same keystore updates in place.

## R8 check (important, not verified)
R8 renames and removes code in release only. I found no reflection in the app source (the one `javaClass.name` use,
LayerTree.kt:874, only feeds an in-memory cache hash) and no `getIdentifier` resource lookups, so the default rules
should be enough, and the ONNX Runtime / ML Kit libraries ship their own keep rules. But nobody has run this release
build yet. Please test the INSTALLED release build: new canvas, every brush, undo/redo, layers + folders, save and
reopen a project, gallery edit/duplicate/delete, filters, selection/transform, export PNG. If something works in
debug but not release, send me the Logcat stack trace (line numbers are kept) and I will add a targeted keep rule.

## Not changed
- `targetSdk` stays 35 (no Play requirement for personal use). See README-V4_4 for the checklist if you raise it.
- ONNX Runtime and ML Kit are still bundled although no source uses them (Stage 8 note). Removing them would shrink
  the APK a lot; say so if you want that.
- The release build still runs the unit-test suite first (`assembleRelease` depends on `testDebugUnitTest`).

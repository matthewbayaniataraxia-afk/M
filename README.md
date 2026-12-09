# Pool Coach — Android practice overlay

Native Android Java project, minimum Android 8. No external libraries, internet permissions, screen capture, game process access or automated input. This is not an APK: the Android SDK and Gradle were unavailable in the authoring environment, so the build and on-device behavior are unverified.

## Build on a computer
Open this folder in Android Studio (JDK 17, Android SDK 35, Gradle 8.9). Sync and select Build > Build Bundle(s) / APK(s) > Build APK(s), or run `gradle :app:assembleDebug` with Gradle 8.9 installed. Output: `app/build/outputs/apk/debug/app-debug.apk` (debug signed).

## Build from a phone using GitHub Actions
1. Extract this ZIP. Create a GitHub repository and upload its contents at the repository root, preserving directories including `.github/workflows/build.yml`. A mobile Git client or GitHub browser desktop mode may help.
2. Open the repository Actions tab, select Build Android APK, then Run workflow (a push also starts the workflow). Check build logs if it fails.
3. When successful, open the run and download `Pool-Coach-debug` from Artifacts. Extract the artifact ZIP to get `app-debug.apk`. Android may request permission to install unknown apps from your browser or file manager.

## Use
Launch Pool Coach and allow display over other apps. Tap Start floating coach. Open a billiards practice table. Drag the control bar using its title. Tap SET and mark the cue ball, target ball and pocket centers, in that order. After the third tap the overlay returns to pass-through mode. Adjust the radius with +/− until it matches the visible ball. The ghost ball center indicates the ideal collision position. White line is cue approach; green is target-to-pocket. HIDE removes lines, × closes the overlay. Re-mark all points after each shot. Rotation resets marks. PLAY restores existing marks after hiding.

The guide assumes equal ball radii and ideal straight-line motion. It does not model spin, cushions, other balls, friction or force. The game may block overlays or touches; use HIDE/close if needed. Some Android builds may restrict overlays. Use only for permitted practice; third-party assistance may violate game rules in competitive play. No affiliation with Miniclip.

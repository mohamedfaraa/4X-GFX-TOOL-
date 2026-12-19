4X GFX TOOL v2.0 - SOURCE PROJECT

Minimum Android: Android 7.0 (API 24)
Build target: Android 15 / API 35
Application ID: com.fourx.gfxtool

FEATURES
- Original 4X GFX TOOL dark-blue interface retained.
- Native device scan: manufacturer, model, Android version, RAM, free/total storage,
  reported display refresh rate, current density and battery percentage.
- Launch installed Free Fire and Free Fire MAX (where package names match).
- Save sensitivity, preferred DPI target and optimization checklist locally.
- Open Android Display Settings.
- FPS panel measures this app's WebView animation only, NOT in-game FPS.

IMPORTANT LIMITATIONS
An ordinary Android app cannot universally force a game's graphics/FPS, change system DPI,
kill background apps, read another app's live FPS, or edit Free Fire game files. These
operations are restricted by Android, device manufacturers and game security. This app
therefore provides safe device information, saved profiles, game launching and settings
shortcuts. It does not root the phone, bypass anti-cheat or modify game files.

BUILD APK USING GITHUB ACTIONS
1. Upload/replace the repository files with this project.
2. Push to the main branch, or open GitHub -> Actions.
3. Select "Build 4X GFX TOOL APK" -> Run workflow.
4. Open the completed workflow run and download artifact:
   4X-GFX-TOOL-v2.0-APKs
5. Debug APK is for testing. Release APK from this workflow is unsigned and must be signed
   with your own release key before Play Store distribution.

COMPATIBILITY
The project is configured for Android 7.0+ (API 24+). Actual support still depends on
manufacturer firmware, available memory, installed game package and device testing.
"All devices" cannot be guaranteed without testing on those devices.

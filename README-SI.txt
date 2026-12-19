4X GFX TOOL Android project

Original HTML design is included at:
app/src/main/assets/index.html

Android wrapper:
- Minimum Android 7.0 (API 24)
- Reads device model, Android version, RAM and storage.
- Can launch installed Free Fire / Free Fire MAX packages.
- Sensitivity and DPI preview values are saved locally by the WebView.
- FPS monitor measures WebView/browser animation FPS only, not actual game FPS.
- Boost switches are interface selections only; they do not change protected Android system settings.

IMPORTANT: The project source is ready, but an APK is not built yet.
A Gradle wrapper (gradlew, gradlew.bat and gradle/wrapper files) is needed for GitHub Actions.
The easiest way to generate wrapper files is Android Studio > Gradle > wrapper, or use a standard Gradle wrapper.
After pushing to GitHub, open Actions and run the workflow. Download the APK from the workflow artifact.

The app does not bypass game protections or modify game memory. Device-level graphics/DPI controls are not universally available to ordinary Android apps.

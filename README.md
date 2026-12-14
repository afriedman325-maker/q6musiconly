# Q6 Music-only launcher (Android source project)

This is a starter Android Studio project for the Samvix Q6. It implements:

- A startup screen with three randomly selected multiple-choice trivia questions.
- Correctly answering all three opens the music library.
- Secret access gesture: tap the `Q6 • MUSIC ACCESS` heading seven times quickly, then enter `1325` for the regular Android home screen or `143858` for music mode.
- A basic local audio library/player using Android's MediaStore.
- Home/launcher intent filters and a best-effort boot receiver.

## Important limitations

This is **not a fully enforced kiosk lock**. An ordinary APK cannot reliably disable Android Settings, Wi-Fi controls, notifications, recovery, or system navigation. Android versions may also block an app from launching its activity directly after boot. The boot receiver is best-effort only. To make this the normal Home screen, select **Music** as the default Home app when Android asks, or in the device's Home-app settings.

The project does not factory-reset or erase the MP3. It does not alter system apps. The `1325` route opens another installed Home app when one is available; it does not modify the device's default launcher setting.

## Build

Open this folder in Android Studio (with Android SDK platform 35 installed), let Gradle sync, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**. The APK will be placed under `app/build/outputs/apk/debug/`.

The current environment did not have Android SDK/Gradle build tools installed, so this package contains the complete project source, not a compiled APK.

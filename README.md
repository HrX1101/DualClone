# DualClone

A Kotlin + Jetpack Compose Android prototype that uses Android Managed/Work Profile APIs as an isolated app container.

## Project setup

- Application ID: `com.dualclone.app`
- Kotlin + Jetpack Compose Material 3
- Min SDK 28 (Android 9)
- Compile/Target SDK 35
- JDK 17, Android Gradle Plugin 8.7.3
- Bengali UI with light/dark system theme and teal accent

## Build APK

The GitHub Actions workflow at `.github/workflows/android.yml` builds a debug APK on pushes to `main`/ `master`, pull requests, or manual workflow dispatch.

1. Open the repository's **Actions** tab.
2. Open the latest **Build Android APK** run.
3. When it succeeds, download the `dual-clone-debug-apk` artifact.

The artifact is an unsigned debug APK, intended for testing. A release build needs a signing key and securely configured GitHub Actions secrets.

## Architecture

- `core/detect`: device and managed-profile capability detection
- `core/clone`: CloneEngine abstraction and Work Profile implementation
- `core/badge`: badge bitmap and pinned shortcut helper
- `admin`: profile-owner receiver, provisioning activities, and cross-profile command handler
- `ui`: Bengali Compose screens and system theme

## Important limitations

- Android generally allows one managed/work profile per device. This implementation therefore does not provide unlimited clones.
- App installation in the managed profile depends on Android/OEM policy and whether the app is available to that profile.
- Some apps detect or block managed profiles or parallel use.
- The current remove action hides the app in the work profile; it is not a secure data wipe.
- Launcher shortcut pinning is user-confirmed and launcher-dependent.
- Provisioning can be blocked if a work profile already exists or device policy/OEM restrictions apply.
- Uninstalling DualClone or deleting the work profile may remove the profile's apps and data.

Test on real devices before relying on the app. Review Android enterprise/device-policy and Google Play policies before distribution.

# Qat — قطع

Cut the internet for any app. Free.

- `android/` — Android app (Kotlin, Jetpack Compose). Local VPN service that drops traffic of the apps you pick.
- `desktop/` — Windows app (Electron). Windows Firewall outbound block rules named `Qat_…`.
- `docs/` — the project page (static, published with GitHub Pages).

## Download
See [Releases](../../releases/latest): `Qat-vX.Y.Z.apk` (Android) and `Qat-Setup-X.Y.Z.exe` (Windows).

## Release a new version
    git tag v1.0.1
    git push origin v1.0.1

GitHub Actions builds both files and publishes the release. The project page and the apps' update notices read it automatically.
The Android signing key is stored as repository secrets: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

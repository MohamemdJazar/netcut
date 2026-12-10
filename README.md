# NetCut — قطع نت

**Cut the internet for any app. Free, no root, no account.**
**اقطع الإنترنت عن أي تطبيق أو برنامج، ويبقى الباقي شغّالًا. مجاني وبدون روت وبدون حساب.**

Pick an app, cut its Wi-Fi or mobile data (or cable on Windows), or set a schedule such as bedtime or study hours. See how much internet you used over the last 7 days. Arabic and English.

اختر تطبيقًا واقطع عنه الواي فاي أو البيانات، أو حدّد جدولًا زمنيًا للنوم أو الدراسة، وتابع استهلاكك خلال آخر ٧ أيام. بالعربية والإنجليزية.

**Page and downloads / الصفحة والتحميل:** https://mohamemdjazar.github.io/netcut/

## How it works
- **Android** — a local VPN service on your phone sends only the apps you pick into a dead end. Nothing leaves the phone.
- **Windows** — outbound block rules in Windows Firewall (named `Qat_…`, needs administrator rights).
- No account, no tracking. The only network call the apps make is checking GitHub for a newer release.

## What is in this repository
- `android/` — Android app (Kotlin, Jetpack Compose).
- `desktop/` — Windows app (Electron).
- `docs/` — the project page (static, published with GitHub Pages).

## Download
See [Releases](../../releases/latest): `NetCut-vX.Y.Z.apk` (Android) and `NetCut-Setup-X.Y.Z.exe` (Windows).
The Windows installer is not code-signed, so SmartScreen may warn: choose "More info", then "Run anyway".

## Release a new version
    git tag v1.0.1
    git push origin v1.0.1

GitHub Actions builds both files and publishes the release. The project page and the apps' update notices read it automatically.
The Android signing key is stored as repository secrets: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

By Mohammed Abu Jazar · محمد أبو جزر

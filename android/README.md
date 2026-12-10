# Qat / قطع — per-app internet blocker for Android

Cuts the internet for any app you choose. Arabic and English (RTL), dark and light.

## How it works
`QatVpnService` opens a local VPN that routes **only the blocked apps** into the tunnel
(`addAllowedApplication`) and drops every packet it reads. Other apps keep their normal
connection. No root, and no data leaves the phone. Wi-Fi and mobile data are tracked separately:
the tunnel is rebuilt when the network type changes. Schedules are checked every 30 s by the
running service.

## Build
1. Install Android Studio (it brings the Android SDK and a JDK).
2. File > Open > this `Qat` folder, let Gradle sync.
3. Connect a phone (USB debugging) or start an emulator, then Run.
4. Open the app, cut an app, and accept the system VPN dialog once.

Command line, after Android Studio has created the Gradle wrapper (or with Gradle 8.7 installed):

    gradle assembleDebug        # app/build/outputs/apk/debug/app-debug.apk

## Not done yet
- Usage screen (needs the usage-access permission and NetworkStatsManager).
- "Cut in background" and "cut when screen is off" rules from the design.
- Readex Pro / IBM Plex Sans Arabic fonts from the design (the app uses the system font).
- Schedules only run while the service runs; the service stays alive whenever a rule or an enabled schedule exists.

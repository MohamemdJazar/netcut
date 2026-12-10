# Qat Desktop (قطع) — Windows

Cuts the internet for any program on Windows using **Windows Firewall outbound block rules**
(named `Qat|…`, group `Qat`). Arabic/English (RTL), dark/light/system.

## Run
    npm install
    npm run icon      # once: renders assets/icon.png and icon.ico
    npm start         # run as administrator to change firewall rules (the app offers a restart button)

## Build a portable app (asks for administrator rights on launch)
    npm run pack      # -> dist/Qat-win32-x64/Qat.exe

## Notes
- Per program: Wi-Fi and Ethernet are separate; both = full cut.
- Schedules create disabled block rules and turn them on/off every 30 s while the app is open.
  Close the app and a schedule's rules stay in whatever state they were in; use Settings > "Remove all Qat rules" to undo everything.
- Mobile-data and per-app usage stats are Android-only.

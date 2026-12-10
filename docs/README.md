# Mohammed Abu Jazar — portfolio site

Static page (no build step): `index.html`, `style.css`, `i18n.js`, `mocks.js`, `app.js`, `fonts/`.
Arabic first, English toggle, remembered in the browser.

## Open it
Double-click `index.html`.

## Connect it to GitHub Releases
1. Open `app.js` and set `const REPO = 'owner/name';`
2. Publish a Release in that repository with the files attached:
   - an `.apk` (Android)
   - a `Setup ... .exe` (Windows)
3. The page reads the newest release by itself: download links, version and file sizes.
   Visitors who saw an older version get a "new version available" note.

Until `REPO` is set, the download buttons read "Soon" and are disabled.

## Publish it (free)
GitHub Pages: push this folder to the repository, then Settings → Pages → deploy from branch.

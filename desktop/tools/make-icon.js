// Run with: npm run icon  — renders assets/icon.png (and icon.ico) from the logo using Electron itself.
const { app, BrowserWindow } = require('electron');
const fs = require('fs');
const path = require('path');
const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108" width="256" height="256"><rect width="108" height="108" rx="24" fill="#0C1412"/><circle cx="54" cy="54" r="30" fill="none" stroke="#4FE3A1" stroke-width="9"/><path d="M32 76L76 32" stroke="#0C1412" stroke-width="20" stroke-linecap="round"/><path d="M32 76L76 32" stroke="#FF6A4D" stroke-width="9" stroke-linecap="round"/></svg>`;
app.whenReady().then(async () => {
  const w = new BrowserWindow({ width: 256, height: 256, show: false, transparent: true, frame: false, webPreferences: { offscreen: true } });
  await w.loadURL('data:text/html,' + encodeURIComponent(`<body style="margin:0;background:transparent">${svg}</body>`));
  await new Promise((r) => setTimeout(r, 400));
  const img = await w.webContents.capturePage({ x: 0, y: 0, width: 256, height: 256 });
  const png = img.toPNG();
  fs.mkdirSync(path.join(__dirname, '..', 'assets'), { recursive: true });
  fs.writeFileSync(path.join(__dirname, '..', 'assets', 'icon.png'), png);
  // PNG-in-ICO container (valid for Windows Vista+)
  const hdr = Buffer.alloc(22);
  hdr.writeUInt16LE(0, 0); hdr.writeUInt16LE(1, 2); hdr.writeUInt16LE(1, 4);
  hdr.writeUInt8(0, 6); hdr.writeUInt8(0, 7); hdr.writeUInt8(0, 8); hdr.writeUInt8(0, 9);
  hdr.writeUInt16LE(1, 10); hdr.writeUInt16LE(32, 12); hdr.writeUInt32LE(png.length, 14); hdr.writeUInt32LE(22, 18);
  fs.writeFileSync(path.join(__dirname, '..', 'assets', 'icon.ico'), Buffer.concat([hdr, png]));
  app.quit();
});

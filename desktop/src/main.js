'use strict';
const { app, BrowserWindow, ipcMain, dialog, shell } = require('electron');
const { spawn } = require('child_process');
const { execFile } = require('child_process');
const path = require('path');
const fw = require('./fw');
const apps = require('./apps');
const store = require('./store');

let win;
let data;
let admin = false;
const lastActive = new Map();

function isActive(s, now = new Date()) {
  if (!s.enabled) return false;
  const m = now.getHours() * 60 + now.getMinutes();
  const today = (now.getDay() + 6) % 7;
  const yesterday = (today + 6) % 7;
  const on = (d) => ((s.days >> d) & 1) === 1;
  if (s.startMin <= s.endMin) return on(today) && m >= s.startMin && m < s.endMin;
  return (on(today) && m >= s.startMin) || (on(yesterday) && m < s.endMin);
}

async function tick(force = false) {
  if (!admin) return;
  for (const s of data.schedules) {
    const act = isActive(s);
    if (force || lastActive.get(s.id) !== act) {
      lastActive.set(s.id, act);
      try { await fw.enableSchedule(s.id, act); } catch (e) { console.error('schedule', e.message); }
    }
  }
}

function createWindow() {
  const icon = path.join(__dirname, '..', 'assets', 'icon.png');
  win = new BrowserWindow({
    width: 1120, height: 740, minWidth: 880, minHeight: 600,
    backgroundColor: '#0C1412', title: 'NetCut', icon, autoHideMenuBar: true,
    webPreferences: { preload: path.join(__dirname, 'preload.js'), contextIsolation: true, nodeIntegration: false },
  });
  win.removeMenu();
  win.loadFile(path.join(__dirname, 'renderer', 'index.html'));
  if (process.env.QAT_SMOKE) {
    win.webContents.on('console-message', (_e, lvl, msg, line, src) => console.log('[renderer]', lvl, msg, src + ':' + line));
    win.webContents.on('render-process-gone', (_e, d) => console.log('[gone]', JSON.stringify(d)));
    if (process.env.QAT_VIEW) setTimeout(() => win.webContents.executeJavaScript(`document.querySelector('[data-view=${process.env.QAT_VIEW}]').click()`), 5000);
    setTimeout(async () => {
      const img = await win.webContents.capturePage();
      require('fs').writeFileSync(process.env.QAT_SMOKE, img.toPNG());
      console.log('[smoke] saved');
      app.quit();
    }, 11000);
  }
}

app.whenReady().then(async () => {
  data = store.load();
  admin = await fw.isAdmin();

  ipcMain.handle('init', async () => {
    const [list, manual] = await Promise.all([apps.scan(), fw.readManual().catch(() => ({}))]);
    const known = new Set(list.map((a) => a.path.toLowerCase()));
    for (const p of data.extra) {
      if (!known.has(p.toLowerCase())) list.push(await apps.describe(p));
    }
    const rows = list.map((a) => ({ ...a, ...(manual[a.path.toLowerCase()] || { wifi: false, wired: false }) }));
    return { admin, apps: rows, schedules: data.schedules, version: app.getVersion() };
  });

  ipcMain.handle('set-rules', async (_e, items) => {
    if (!admin) throw new Error('admin');
    await fw.setMany(items.map((i) => ({ p: i.path, n: i.name, w: i.wifi, e: i.wired })));
    return true;
  });

  ipcMain.handle('add-program', async () => {
    const r = await dialog.showOpenDialog(win, { properties: ['openFile'], filters: [{ name: 'Programs', extensions: ['exe'] }] });
    if (r.canceled || !r.filePaths[0]) return null;
    const p = r.filePaths[0];
    if (!data.extra.some((x) => x.toLowerCase() === p.toLowerCase())) { data.extra.push(p); store.save(data); }
    return { ...(await apps.describe(p)), wifi: false, wired: false };
  });

  ipcMain.handle('save-schedule', async (_e, s) => {
    if (!admin) throw new Error('admin');
    await fw.syncSchedule(s);
    const i = data.schedules.findIndex((x) => x.id === s.id);
    if (i >= 0) data.schedules[i] = s; else data.schedules.push(s);
    store.save(data);
    lastActive.delete(s.id);
    await tick();
    return data.schedules;
  });

  ipcMain.handle('delete-schedule', async (_e, id) => {
    if (!admin) throw new Error('admin');
    await fw.removeSchedule(id);
    data.schedules = data.schedules.filter((x) => x.id !== id);
    store.save(data);
    lastActive.delete(id);
    return data.schedules;
  });

  ipcMain.handle('clear-all', async () => {
    if (!admin) throw new Error('admin');
    await fw.clearAll();
    return true;
  });

  ipcMain.handle('usage', () => fw.usage());

  ipcMain.handle('uninstall', async (_e, p, name) => {
    const winDir = (process.env.windir || 'C:\\Windows').toLowerCase();
    if (p.toLowerCase().startsWith(winDir)) return 'system';
    const entries = await fw.uninstallEntries().catch(() => []);
    const lp = p.toLowerCase();
    const ln = String(name).toLowerCase();
    const hit = entries.find((x) => x.l && lp.startsWith(String(x.l).toLowerCase().replace(/[\\/]+$/, '') + '\\'))
      || entries.find((x) => ln.length >= 4 && (String(x.d).toLowerCase().includes(ln) || ln.includes(String(x.d).toLowerCase())));
    if (!hit) { shell.openExternal('ms-settings:appsfeatures'); return 'settings'; }
    spawn('cmd.exe', ['/d', '/s', '/c', '"' + hit.u + '"'], { detached: true, windowsVerbatimArguments: true, stdio: 'ignore' }).unref();
    return 'started';
  });

  ipcMain.handle('relaunch-admin', () => {
    const exe = process.execPath;
    const args = app.isPackaged ? '' : `'${app.getAppPath().replace(/'/g, "''")}'`;
    const cmd = `Start-Process -FilePath '${exe.replace(/'/g, "''")}' ${args ? `-ArgumentList ${args}` : ''} -Verb RunAs`;
    execFile('powershell.exe', ['-NoProfile', '-Command', cmd], { windowsHide: true }, (err) => { if (!err) app.quit(); });
  });

  createWindow();
  if (app.isPackaged) {
    try {
      const { autoUpdater } = require('electron-updater');
      autoUpdater.checkForUpdatesAndNotify().catch(() => {});
    } catch (e) { /* updates are optional */ }
  }
  tick(true);
  setInterval(() => tick(), 30_000);
});

app.on('window-all-closed', () => app.quit());

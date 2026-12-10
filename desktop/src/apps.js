'use strict';
// Finds installed programs from Start Menu shortcuts.
const fs = require('fs');
const path = require('path');
const { app, shell } = require('electron');

function walk(dir, out) {
  let entries = [];
  try { entries = fs.readdirSync(dir, { withFileTypes: true }); } catch { return; }
  for (const e of entries) {
    const p = path.join(dir, e.name);
    if (e.isDirectory()) walk(p, out);
    else if (e.name.toLowerCase().endsWith('.lnk')) out.push(p);
  }
}

async function scan() {
  const roots = [
    path.join(process.env.ProgramData || 'C:\\ProgramData', 'Microsoft', 'Windows', 'Start Menu', 'Programs'),
    path.join(process.env.APPDATA || '', 'Microsoft', 'Windows', 'Start Menu', 'Programs'),
  ];
  const links = [];
  roots.forEach((r) => walk(r, links));
  const seen = new Map();
  for (const l of links) {
    let target = '';
    try { target = shell.readShortcutLink(l).target; } catch { continue; }
    if (!target || !target.toLowerCase().endsWith('.exe') || !fs.existsSync(target)) continue;
    const name = path.basename(l, '.lnk');
    if (/uninstall|setup|readme|help|release notes/i.test(name)) continue;
    if (target.toLowerCase() === process.execPath.toLowerCase()) continue;
    const key = target.toLowerCase();
    if (!seen.has(key)) seen.set(key, { path: target, name });
  }
  const list = [...seen.values()];
  await Promise.all(list.map(async (a) => {
    try { a.icon = (await app.getFileIcon(a.path, { size: 'large' })).toDataURL(); } catch { a.icon = ''; }
  }));
  return list.sort((x, y) => x.name.localeCompare(y.name));
}

async function describe(p) {
  let icon = '';
  try { icon = (await app.getFileIcon(p, { size: 'large' })).toDataURL(); } catch {}
  return { path: p, name: path.basename(p, path.extname(p)), icon };
}

module.exports = { scan, describe };

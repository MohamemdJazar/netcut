'use strict';
// Windows Firewall access through PowerShell. Rules are named "Qat_<kind>_<hash>" and grouped as "Qat".
const { execFile } = require('child_process');
const crypto = require('crypto');
const fs = require('fs');
const os = require('os');
const path = require('path');

const hash = (p) => crypto.createHash('sha1').update(p.toLowerCase()).digest('hex').slice(0, 10);

function ps(script, env = {}) {
  return new Promise((resolve, reject) => {
    execFile(
      'powershell.exe',
      ['-NoProfile', '-NonInteractive', '-ExecutionPolicy', 'Bypass', '-Command', "[Console]::OutputEncoding=[Text.Encoding]::UTF8; $ErrorActionPreference='Stop'; " + script],
      { env: { ...process.env, ...env }, windowsHide: true, maxBuffer: 20 * 1024 * 1024 },
      (err, stdout, stderr) => (err ? reject(new Error((stderr || err.message).trim())) : resolve(stdout)),
    );
  });
}

function withJson(items, script) {
  const f = path.join(os.tmpdir(), `qat-${process.pid}-${Date.now()}.json`);
  fs.writeFileSync(f, '\ufeff' + JSON.stringify(items), 'utf8');
  return ps(script, { QAT_F: f }).finally(() => fs.rm(f, { force: true }, () => {}));
}

const LOAD = '$items = @(Get-Content -Raw -LiteralPath $env:QAT_F -Encoding UTF8 | ConvertFrom-Json)\n';

async function isAdmin() {
  try {
    const out = await ps('([Security.Principal.WindowsPrincipal][Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)');
    return out.trim().toLowerCase() === 'true';
  } catch { return false; }
}

/** Reads manual rules: { [lowercase program path]: { wifi, wired } } */
async function readManual() {
  const out = await ps(
    "$r = @(Get-NetFirewallRule -DisplayName 'Qat_*' -ErrorAction SilentlyContinue | ForEach-Object { " +
    "$a = $_ | Get-NetFirewallApplicationFilter; $i = $_ | Get-NetFirewallInterfaceTypeFilter; " +
    "[pscustomobject]@{ n = $_.DisplayName; p = $a.Program; e = [string]$_.Enabled } }); " +
    "ConvertTo-Json -InputObject $r -Compress",
  );
  const txt = out.trim();
  const rows = txt ? JSON.parse(txt) : [];
  const map = {};
  for (const r of Array.isArray(rows) ? rows : [rows]) {
    if (!r || !r.n || String(r.e).toLowerCase() !== 'true') continue;
    const kind = r.n.split('_')[1];
    if (kind !== 'all' && kind !== 'wifi' && kind !== 'wired') continue;
    const key = String(r.p || '').toLowerCase();
    const cur = (map[key] = map[key] || { wifi: false, wired: false });
    if (kind === 'all') { cur.wifi = true; cur.wired = true; }
    if (kind === 'wifi') cur.wifi = true;
    if (kind === 'wired') cur.wired = true;
  }
  return map;
}

/** items: [{ p: programPath, n: name, w: blockWifi, e: blockWired }] */
function setMany(items) {
  const list = items.map((i) => ({ p: i.p, n: i.n, h: hash(i.p), w: !!i.w, e: !!i.e }));
  return withJson(list, LOAD + `
foreach ($i in $items) {
  $h = $i.h
  Remove-NetFirewallRule -DisplayName "Qat_all_$h","Qat_wifi_$h","Qat_wired_$h" -ErrorAction SilentlyContinue
  $d = "Qat: " + $i.n
  if ($i.w -and $i.e) {
    New-NetFirewallRule -DisplayName "Qat_all_$h" -Description $d -Group 'Qat' -Direction Outbound -Program $i.p -Action Block -Profile Any | Out-Null
  } elseif ($i.w) {
    New-NetFirewallRule -DisplayName "Qat_wifi_$h" -Description $d -Group 'Qat' -Direction Outbound -Program $i.p -Action Block -Profile Any -InterfaceType Wireless | Out-Null
  } elseif ($i.e) {
    New-NetFirewallRule -DisplayName "Qat_wired_$h" -Description $d -Group 'Qat' -Direction Outbound -Program $i.p -Action Block -Profile Any -InterfaceType Wired | Out-Null
  }
}`);
}

/** Creates (disabled) block rules for a schedule; the scheduler turns them on and off. */
function syncSchedule(s) {
  const list = (s.apps || []).map((p) => ({ p, h: hash(p) }));
  return withJson({ id: s.id, apps: list }, `
$o = Get-Content -Raw -LiteralPath $env:QAT_F -Encoding UTF8 | ConvertFrom-Json
Remove-NetFirewallRule -DisplayName ("Qat_sch_" + $o.id + "_*") -ErrorAction SilentlyContinue
foreach ($a in @($o.apps)) {
  New-NetFirewallRule -DisplayName ("Qat_sch_" + $o.id + "_" + $a.h) -Group 'Qat' -Direction Outbound -Program $a.p -Action Block -Profile Any -Enabled False | Out-Null
}`);
}

function removeSchedule(id) {
  return ps('Remove-NetFirewallRule -DisplayName ("Qat_sch_" + $env:QAT_ID + "_*") -ErrorAction SilentlyContinue', { QAT_ID: id });
}

function enableSchedule(id, on) {
  return ps('Set-NetFirewallRule -DisplayName ("Qat_sch_" + $env:QAT_ID + "_*") -Enabled $env:QAT_ON -ErrorAction SilentlyContinue', {
    QAT_ID: id, QAT_ON: on ? 'True' : 'False',
  });
}

function clearAll() {
  return ps("Remove-NetFirewallRule -DisplayName 'Qat_*' -ErrorAction SilentlyContinue");
}

async function usage() {
  const out = await ps(`
$c = @(Get-NetTCPConnection -State Established -ErrorAction SilentlyContinue | Where-Object { $_.RemoteAddress -notin '127.0.0.1','::1' })
$procs = @{}
Get-Process -ErrorAction SilentlyContinue | ForEach-Object { if ($_.Path) { $procs[[int]$_.Id] = $_.Path } }
$list = @($c | Group-Object OwningProcess | ForEach-Object { $p = $procs[[int]$_.Name]; if ($p) { [pscustomobject]@{ p = $p; n = $_.Count } } })
$a = @(Get-NetAdapterStatistics -ErrorAction SilentlyContinue)
$rx = ($a | Measure-Object -Property ReceivedBytes -Sum).Sum
$tx = ($a | Measure-Object -Property SentBytes -Sum).Sum
ConvertTo-Json -InputObject ([pscustomobject]@{ rx = [int64]$rx; tx = [int64]$tx; c = $list }) -Depth 4 -Compress`);
  const o = JSON.parse(out.trim() || '{}');
  return { rx: o.rx || 0, tx: o.tx || 0, c: Array.isArray(o.c) ? o.c : o.c ? [o.c] : [] };
}

async function uninstallEntries() {
  const out = await ps(`
$k = 'HKLM:\\SOFTWARE\\Microsoft\\Windows\\CurrentVersion\\Uninstall\\*','HKLM:\\SOFTWARE\\WOW6432Node\\Microsoft\\Windows\\CurrentVersion\\Uninstall\\*','HKCU:\\SOFTWARE\\Microsoft\\Windows\\CurrentVersion\\Uninstall\\*'
$r = @(Get-ItemProperty $k -ErrorAction SilentlyContinue | Where-Object { $_.DisplayName -and $_.UninstallString } | ForEach-Object { [pscustomobject]@{ d = $_.DisplayName; u = $_.UninstallString; l = $_.InstallLocation } })
ConvertTo-Json -InputObject $r -Compress`);
  const o = JSON.parse(out.trim() || '[]');
  return Array.isArray(o) ? o : [o];
}

module.exports = { usage, uninstallEntries, isAdmin, readManual, setMany, syncSchedule, removeSchedule, enableSchedule, clearAll, hash };

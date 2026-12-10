'use strict';
// Dev preview outside Electron: fake data so the UI can be opened in a plain browser.
if (!window.qat) {
  const demo = ['Chrome', 'Spotify', 'Discord', 'Steam', 'VLC', 'Visual Studio Code', 'Zoom'].map((n, i) => ({
    name: n, path: 'C:\\Program Files\\' + n + '\\' + n.toLowerCase().replace(/ /g, '') + '.exe', icon: '', wifi: i === 1, wired: i === 1 || i === 3,
  }));
  window.qat = {
    init: async () => ({ admin: false, apps: demo, schedules: [], version: '1.0.0' }),
    setRules: async () => true, addProgram: async () => null, saveSchedule: async (s) => [s], deleteSchedule: async () => [],
    clearAll: async () => true, relaunchAdmin: async () => {},
    usage: async () => ({ rx: Date.now() % 1e9, tx: Date.now() % 1e8, c: demo.slice(0, 4).map((a, i) => ({ p: a.path, n: 8 - i })) }), uninstall: async () => 'settings',
  };
}

const $ = (s, r = document) => r.querySelector(s);
const esc = (s) => String(s).replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const S = {
  lang: localStorage.getItem('lang') || (navigator.language.startsWith('ar') ? 'ar' : 'en'),
  theme: localStorage.getItem('theme') || 'system',
  view: 'apps', filter: 'all', query: '', loading: true,
  admin: true, apps: [], schedules: [], version: '',
};
const t = (k, v = {}) => (I18N[S.lang][k] ?? k).replace(/\{(\w+)\}/g, (_, x) => v[x]);
const nf = (n) => new Intl.NumberFormat(S.lang === 'ar' ? 'ar-EG' : 'en').format(n);

const LOGO = `<svg viewBox="0 0 108 108" aria-hidden="true"><rect width="108" height="108" fill="#0C1412"/><circle cx="54" cy="54" r="30" fill="none" stroke="#4FE3A1" stroke-width="9"/><path d="M32 76L76 32" stroke="#0C1412" stroke-width="20" stroke-linecap="round"/><path d="M32 76L76 32" stroke="#FF6A4D" stroke-width="9" stroke-linecap="round"/></svg>`;
const ICON = {
  apps: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><rect x="4" y="4" width="7" height="7" rx="2"/><rect x="13" y="4" width="7" height="7" rx="2"/><rect x="4" y="13" width="7" height="7" rx="2"/><rect x="13" y="13" width="7" height="7" rx="2"/></svg>',
  schedules: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg>',
  usage: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M4 20V10M10 20V4M16 20v-7M22 20H2"/></svg>',
  settings: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M4 7h10M18 7h2M4 17h2M10 17h10"/><circle cx="16" cy="7" r="2"/><circle cx="8" cy="17" r="2"/></svg>',
};

function applyEnv() {
  const dark = S.theme === 'dark' || (S.theme === 'system' && matchMedia('(prefers-color-scheme: dark)').matches);
  document.documentElement.dataset.theme = dark ? 'dark' : 'light';
  document.documentElement.lang = S.lang;
  document.documentElement.dir = S.lang === 'ar' ? 'rtl' : 'ltr';
  document.title = S.lang === 'ar' ? 'قطع نت' : 'NetCut';
}

function renderChrome() {
  $('#brand').innerHTML = LOGO + `<span>${S.lang === 'ar' ? 'قطع نت' : 'NetCut'}</span>`;
  $('#nav').innerHTML = ['apps', 'schedules', 'usage', 'settings'].map((v) =>
    `<button data-view="${v}" ${S.view === v ? 'aria-current="page"' : ''}>${ICON[v]}<span>${t(v)}</span></button>`).join('');
  $('#langSeg').innerHTML = `<button data-lang="ar" aria-pressed="${S.lang === 'ar'}">عربي</button><button data-lang="en" aria-pressed="${S.lang === 'en'}">English</button>`;
}

function banner() {
  return S.admin ? '' : `<div class="banner" role="alert"><span>${t('needAdmin')}</span><button class="btn" id="relaunch">${t('restart')}</button></div>`;
}

const isCut = (a) => a.wifi && a.wired;
function rowStatus(a) {
  if (isCut(a)) return [t('cut'), true];
  if (a.wifi) return [t('wifiCut'), true];
  if (a.wired) return [t('wiredCut'), true];
  return [t('online'), false];
}

function viewApps() {
  $('#main').innerHTML = `<div class="wrap">${banner()}
    <div class="top"><h1>${t('apps')}</h1><button class="btn ghost" id="addProg">+ ${t('add')}</button></div>
    <div class="card hero" id="hero"></div>
    <div class="tools"><input class="search" id="q" type="search" placeholder="${esc(t('search'))}" value="${esc(S.query)}" aria-label="${esc(t('search'))}">
      <span id="chips" class="tools"></span></div>
    <div class="list" id="list"></div></div>`;
  updateApps();
}

function updateApps() {
  const total = S.apps.length, cut = S.apps.filter(isCut).length;
  const C = 2 * Math.PI * 40, frac = total ? cut / total : 0;
  const head = cut === 0 ? [t('heroAll'), t('heroAllS')] : cut === total ? [t('heroNone'), t('heroNoneS')] : [t('heroSome', { n: nf(cut), t: nf(total) }), t('heroSomeS')];
  const canCut = cut < total;
  $('#hero').innerHTML = `<div class="ring"><svg width="96" height="96" viewBox="0 0 96 96" aria-hidden="true"><circle cx="48" cy="48" r="40" fill="none" stroke="var(--s2)" stroke-width="9"/><circle cx="48" cy="48" r="40" fill="none" stroke="var(--coral)" stroke-width="9" stroke-dasharray="${(C * frac).toFixed(1)} ${C.toFixed(1)}"/></svg><div class="n"><b>${nf(cut)}</b><small>${t('ring')}</small></div></div>
    <div class="t"><b>${esc(head[0])}</b><span>${esc(head[1])}</span></div>
    <button class="btn ${canCut ? 'coral' : ''}" id="master" ${S.admin && total ? '' : 'disabled'}>${canCut ? t('cutAll') : t('restoreAll')}</button>`;
  const chip = (k, label, n) => `<button class="chip" data-filter="${k}" aria-pressed="${S.filter === k}">${label} ${nf(n)}</button>`;
  $('#chips').innerHTML = chip('all', t('all'), total) + chip('cut', t('chipCut'), cut) + chip('on', t('chipOn'), total - cut);
  const q = S.query.trim().toLowerCase();
  const rows = S.apps.map((a, i) => ({ a, i })).filter(({ a }) =>
    (S.filter === 'all' || (S.filter === 'cut') === isCut(a)) && (!q || a.name.toLowerCase().includes(q)));
  $('#list').innerHTML = S.loading ? `<div class="empty">${t('loading')}</div>` : rows.length ? rows.map(({ a, i }) => {
    const [st, bad] = rowStatus(a);
    return `<div class="card row" data-i="${i}">
      ${a.icon ? `<img src="${a.icon}" alt="">` : '<div class="ph"></div>'}
      <div class="nm"><b>${esc(a.name)}</b><small>${esc(a.path)}</small></div>
      <div class="st ${bad ? 'cut' : ''}">${esc(st)}</div>
      <div class="net"><button data-net="wifi" aria-pressed="${a.wifi}" ${S.admin ? '' : 'disabled'}>${t('wifi')}</button><button data-net="wired" aria-pressed="${a.wired}" ${S.admin ? '' : 'disabled'}>${t('wired')}</button></div>
      ${/^[a-z]:\\windows\\/i.test(a.path) ? '' : `<button class="un" data-un>${t('uninstall')}</button>`}
      <button class="sw" role="switch" aria-checked="${!isCut(a)}" aria-label="${esc(a.name)}" data-sw ${S.admin ? '' : 'disabled'}></button></div>`;
  }).join('') : `<div class="empty">${t('none')}</div>`;
}

async function apply(items) {
  try {
    await qat.setRules(items.map((a) => ({ path: a.path, name: a.name, wifi: a.wifi, wired: a.wired })));
    return true;
  } catch (e) { alert(t('err') + (e.message || e)); return false; }
}

const dayLetter = (i) => new Intl.DateTimeFormat(S.lang === 'ar' ? 'ar' : 'en', { weekday: 'narrow' }).format(new Date(2024, 0, 1 + i));
const fmtTime = (m) => new Intl.DateTimeFormat(S.lang === 'ar' ? 'ar' : 'en', { hour: 'numeric', minute: '2-digit' }).format(new Date(2024, 0, 1, Math.floor(m / 60), m % 60));
const hhmm = (m) => String(Math.floor(m / 60)).padStart(2, '0') + ':' + String(m % 60).padStart(2, '0');
const parseHm = (s) => { const [h, m] = s.split(':').map(Number); return h * 60 + m; };

function viewSchedules() {
  $('#main').innerHTML = `<div class="wrap">${banner()}<div class="top"><h1>${t('schedules')}</h1></div><p class="sub">${t('schedSub')}</p>
    ${S.schedules.map((s, i) => `<div class="card sch" data-s="${i}"><div class="h"><div><b>${esc(s.name)}</b><span>${fmtTime(s.startMin)} – ${fmtTime(s.endMin)}</span></div>
      <button class="sw" role="switch" aria-checked="${s.enabled}" aria-label="${esc(s.name)}" data-ssw ${S.admin ? '' : 'disabled'}></button></div>
      <div class="f"><div class="days">${[0, 1, 2, 3, 4, 5, 6].map((d) => `<span class="day ${(s.days >> d) & 1 ? 'on' : ''}">${dayLetter(d)}</span>`).join('')}</div><span>${t('n_apps', { n: nf(s.apps.length) })}</span></div></div>`).join('')}
    <button class="add" id="addSched" ${S.admin ? '' : 'disabled'}>+ ${t('addSched')}</button></div>`;
}

function schedDialog(s, isNew) {
  const d = $('#dlg');
  let days = s.days;
  const chosen = new Set(s.apps.map((p) => p.toLowerCase()));
  d.innerHTML = `<h2>${t('schedules')}</h2>
    <label class="fl">${t('name')}<input class="field" id="sn" value="${esc(s.name)}"></label>
    <div class="fgrid" style="margin-top:10px"><label class="fl">${t('from')}<input class="field" id="s1" type="time" value="${hhmm(s.startMin)}"></label><label class="fl">${t('to')}<input class="field" id="s2" type="time" value="${hhmm(s.endMin)}"></label></div>
    <div class="lab">${t('days')}</div><div class="dayp" id="dp">${[0, 1, 2, 3, 4, 5, 6].map((i) => `<button type="button" data-d="${i}" aria-pressed="${(days >> i) & 1}">${dayLetter(i)}</button>`).join('')}</div>
    <div class="lab">${t('programs')}</div><div class="pick">${S.apps.map((a, i) => `<label>${a.icon ? `<img src="${a.icon}" alt="">` : ''}<input type="checkbox" data-p="${i}" ${chosen.has(a.path.toLowerCase()) ? 'checked' : ''}><span>${esc(a.name)}</span></label>`).join('')}</div>
    <div class="acts">${isNew ? '' : `<button class="btn danger" id="sdel">${t('del')}</button>`}<button class="btn ghost" id="scan">${t('cancel')}</button><button class="btn" id="ssave">${t('save')}</button></div>`;
  d.showModal();
  $('#dp', d).onclick = (e) => { const b = e.target.closest('button'); if (!b) return; days ^= 1 << +b.dataset.d; b.setAttribute('aria-pressed', (days >> +b.dataset.d) & 1); };
  $('#scan', d).onclick = () => d.close();
  $('#ssave', d).onclick = async () => {
    const apps = [...d.querySelectorAll('[data-p]:checked')].map((c) => S.apps[+c.dataset.p].path);
    const sc = { ...s, name: $('#sn', d).value.trim() || t('newSched'), startMin: parseHm($('#s1', d).value), endMin: parseHm($('#s2', d).value), days, apps };
    try { S.schedules = await qat.saveSchedule(sc); d.close(); render(); } catch (e) { alert(t('err') + (e.message || e)); }
  };
  const del = $('#sdel', d);
  if (del) del.onclick = async () => { try { S.schedules = await qat.deleteSchedule(s.id); d.close(); render(); } catch (e) { alert(t('err') + (e.message || e)); } };
}

function viewSettings() {
  const seg = (name, opts, cur) => `<div class="seg" data-seg="${name}">${opts.map(([v, l]) => `<button data-v="${v}" aria-pressed="${cur === v}">${l}</button>`).join('')}</div>`;
  $('#main').innerHTML = `<div class="wrap">${banner()}<div class="top"><h1>${t('settings')}</h1></div>
    <div class="lab">${t('language')}</div><div class="card group" style="padding:12px">${seg('lang', [['ar', 'عربي'], ['en', 'English']], S.lang)}</div>
    <div class="lab">${t('appearance')}</div><div class="card group" style="padding:12px">${seg('theme', [['system', t('system')], ['dark', t('dark')], ['light', t('light')]], S.theme)}</div>
    <div class="lab">${t('maint')}</div><div class="card group"><div class="grow"><div><b>${t('clear')}</b><small>${t('clearS')}</small></div><button class="btn danger" id="clear" ${S.admin ? '' : 'disabled'}>${t('clear')}</button></div></div>
    <div class="lab">${t('about')}</div><div class="card group">
      <div class="grow"><span>${t('rights')}</span><b style="color:var(--${S.admin ? 'mint' : 'coral-t'})">${S.admin ? t('yes') : t('no')}</b></div>
      <div class="grow"><span>${t('version')}</span><span class="sub">${esc(S.version)}</span></div></div>
    <p class="sub">${t('note')}</p></div>`;
}

let usageTimer = null, usageHist = new Array(30).fill(0), lastUsage = null;
const fmtB = (n) => { const u = ['B', 'KB', 'MB', 'GB', 'TB']; let i = 0; while (n >= 1024 && i < 4) { n /= 1024; i++; } return '<bdi dir="ltr">' + (+n.toFixed(n < 10 && i ? 1 : 0)) + ' ' + u[i] + '</bdi>'; };

function viewUsage() {
  $('#main').innerHTML = `<div class="wrap">${banner()}<div class="top"><h1>${t('usage')}</h1></div>
    <div class="card" style="padding:20px" id="uCard"><div class="empty">${t('loading')}</div></div>
    <div class="lab">${t('activeConn')}</div><div class="list" id="uList"></div><p class="sub">${t('usageNote')}</p></div>`;
  pollUsage();
  usageTimer = setInterval(pollUsage, 3000);
}

async function pollUsage() {
  try {
    const u = await qat.usage();
    const now = Date.now();
    let down = 0, up = 0;
    if (lastUsage) {
      const dt = (now - lastUsage.t) / 1000;
      down = Math.max(0, (u.rx - lastUsage.rx) / dt); up = Math.max(0, (u.tx - lastUsage.tx) / dt);
    }
    lastUsage = { rx: u.rx, tx: u.tx, t: now };
    usageHist.push(down + up); if (usageHist.length > 30) usageHist.shift();
    if (S.view !== 'usage' || !$('#uCard')) return;
    const max = Math.max(...usageHist, 1);
    $('#uCard').innerHTML = `<div class="stats"><div><small>${t('live')} · ${t('down')}</small><b>${fmtB(down)}/s</b></div><div><small>${t('live')} · ${t('up')}</small><b>${fmtB(up)}/s</b></div><div><small>${t('sinceBoot')} · ${t('down')}</small><b>${fmtB(u.rx)}</b></div><div><small>${t('sinceBoot')} · ${t('up')}</small><b>${fmtB(u.tx)}</b></div></div>
      <div class="spark" aria-hidden="true">${usageHist.map((v) => `<i style="height:${Math.max(3, Math.round(56 * v / max))}px"></i>`).join('')}</div>`;
    const byPath = new Map();
    for (const c of u.c) { const k = c.p.toLowerCase(); byPath.set(k, (byPath.get(k) || 0) + c.n); }
    const rows = [...byPath.entries()].sort((a, b) => b[1] - a[1]).slice(0, 15);
    const top = rows[0] ? rows[0][1] : 1;
    $('#uList').innerHTML = rows.length ? rows.map(([p, n]) => {
      const a = S.apps.find((x) => x.path.toLowerCase() === p);
      const name = a ? a.name : p.split('\\').pop().replace(/\.exe$/i, '');
      return `<div class="card row">${a && a.icon ? `<img src="${a.icon}" alt="">` : '<div class="ph"></div>'}
        <div class="nm"><b>${esc(name)}${a && isCut(a) ? ` <span class="badge">${t('chipCut')}</span>` : ''}</b><div class="bar"><i style="width:${Math.max(4, Math.round(100 * n / top))}%"></i></div></div>
        <div class="st">${t('conns', { n: nf(n) })}</div></div>`;
    }).join('') : `<div class="empty">${t('noConn')}</div>`;
  } catch (e) { /* ignore a failed sample */ }
}

function render() {
  clearInterval(usageTimer); usageTimer = null;
  applyEnv(); renderChrome();
  ({ apps: viewApps, schedules: viewSchedules, usage: viewUsage, settings: viewSettings })[S.view]();
}

document.addEventListener('click', async (e) => {
  const g = (sel) => e.target.closest(sel);
  let el;
  if ((el = g('[data-view]'))) { S.view = el.dataset.view; render(); }
  else if ((el = g('[data-lang]'))) { S.lang = el.dataset.lang; localStorage.setItem('lang', S.lang); render(); }
  else if ((el = g('[data-seg] button'))) {
    const k = el.parentElement.dataset.seg;
    S[k] = el.dataset.v; localStorage.setItem(k, S[k]); render();
  }
  else if (g('#relaunch')) qat.relaunchAdmin();
  else if (g('#addProg')) { const a = await qat.addProgram(); if (a && !S.apps.some((x) => x.path.toLowerCase() === a.path.toLowerCase())) { S.apps.push(a); S.apps.sort((x, y) => x.name.localeCompare(y.name)); updateApps(); } }
  else if (g('#master')) {
    const cutting = S.apps.some((a) => !isCut(a));
    if (cutting && !confirm(t('confirmCut'))) return;
    const next = S.apps.map((a) => ({ ...a, wifi: cutting, wired: cutting }));
    if (await apply(next)) { S.apps = next; updateApps(); }
  }
  else if ((el = g('[data-filter]'))) { S.filter = el.dataset.filter; updateApps(); }
  else if ((el = g('.row'))) {
    const i = +el.dataset.i, a = S.apps[i];
    if (g('[data-un]')) {
      if (confirm(t('confirmUninstall', { name: a.name }))) await qat.uninstall(a.path, a.name);
      return;
    }
    const net = g('[data-net]'), sw = g('[data-sw]');
    let nxt = null;
    if (net) nxt = { ...a, [net.dataset.net]: !a[net.dataset.net] };
    else if (sw) nxt = { ...a, wifi: !isCut(a), wired: !isCut(a) };
    if (nxt && (await apply([nxt]))) { S.apps[i] = nxt; updateApps(); }
  }
  else if (g('#addSched')) schedDialog({ id: crypto.randomUUID().slice(0, 8), name: '', startMin: 23 * 60, endMin: 6 * 60, days: 127, apps: [], enabled: true }, true);
  else if ((el = g('.sch'))) {
    const s = S.schedules[+el.dataset.s];
    if (g('[data-ssw]')) {
      const nx = { ...s, enabled: !s.enabled };
      try { S.schedules = await qat.saveSchedule(nx); render(); } catch (err) { alert(t('err') + (err.message || err)); }
    } else schedDialog(s, false);
  }
  else if (g('#clear')) { try { await qat.clearAll(); S.apps = S.apps.map((a) => ({ ...a, wifi: false, wired: false })); alert(t('clearDone')); } catch (err) { alert(t('err') + (err.message || err)); } }
});
document.addEventListener('input', (e) => { if (e.target.id === 'q') { S.query = e.target.value; updateApps(); } });
matchMedia('(prefers-color-scheme: dark)').addEventListener('change', applyEnv);

(async () => {
  render();
  try {
    const r = await qat.init();
    Object.assign(S, { admin: r.admin, apps: r.apps, schedules: r.schedules, version: r.version, loading: false });
  } catch (e) { S.loading = false; }
  render();
})();

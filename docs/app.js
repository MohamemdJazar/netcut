'use strict';
/* ---- One setting to change: your GitHub repository, as "owner/name". ----
   While it is empty, the download buttons say "Soon". Once set, the page reads the newest
   GitHub Release by itself: version number, file sizes and download links update with every release. */
const REPO = 'MohamemdJazar/netcut';
const REPO2 = 'MohamemdJazar/video-downloader'; // second project: its release is read the same way

const $ = (s) => document.querySelector(s);
let lang = localStorage.getItem('lang') || (navigator.language.startsWith('en') ? 'en' : 'ar');
let release = null; // { tag, apk, exe }
let release2 = null;
let slide = 0, timer = null;
function show(k) {
  slide = k;
  document.querySelectorAll('.hs').forEach((e, i) => e.classList.toggle('on', i === k));
  document.querySelectorAll('#hdots button').forEach((b, i) => b.classList.toggle('on', i === k));
}
function play() {
  clearInterval(timer);
  if (matchMedia('(prefers-reduced-motion: reduce)').matches) return;
  timer = setInterval(() => show((slide + 1) % 3), 3000);
}

const fmt = (b) => (b / 1048576).toFixed(1) + ' MB';

function paint() {
  const t = T[lang];
  document.documentElement.lang = lang;
  document.documentElement.dir = lang === 'ar' ? 'rtl' : 'ltr';
  document.querySelectorAll('[data-t]').forEach((n) => { n.textContent = t[n.dataset.t]; });
  $('#lang').textContent = t.lang;
  $('#lang').setAttribute('aria-label', lang === 'ar' ? 'Switch to English' : 'التبديل إلى العربية');
  $('#chips').innerHTML = t.chips.map((c) => `<li>${c}</li>`).join('');
  document.querySelectorAll('[data-gh]').forEach((a) => { a.href = REPO ? `https://github.com/${REPO}` : '#'; });
  renderMocks(t);
  $('#hdots').innerHTML = [t.qat, t.vdName, t.sjName].map((n, k) => '<button type="button" data-k="' + k + '" class="' + (k === slide ? 'on' : '') + '">' + n + '</button>').join('');
  $('#sjchips').innerHTML = t.sjChips.map((c) => '<li>' + c + '</li>').join('');
  $('#vdchips').innerHTML = t.vdChips.map((c) => '<li>' + c + '</li>').join('');
  document.querySelectorAll('[data-gh2]').forEach((x) => { x.href = 'https://github.com/' + REPO2; });
  {
    const set2 = (el, small, asset, name) => {
      if (asset) { el.href = asset.browser_download_url; el.removeAttribute('aria-disabled'); small.textContent = name + ' · ' + fmt(asset.size); }
      else { el.href = '#'; el.setAttribute('aria-disabled', 'true'); small.textContent = t.unavailable; }
    };
    set2($('#vdA'), $('#vdAs'), release2 && release2.apk, 'APK');
    set2($('#vdW'), $('#vdWs'), release2 && release2.exe, 'Setup .exe');
  }

  const v = release ? release.tag : '1.0.0';
  $('#latest').textContent = t.latest.replace('{v}', v);
  const dlA = $('#dlA'), dlW = $('#dlW');
  const set = (a, small, asset, fallback) => {
    if (asset) { a.href = asset.browser_download_url; a.removeAttribute('aria-disabled'); small.textContent = `${fallback} · ${fmt(asset.size)}`; }
    else { a.href = '#'; small.textContent = REPO ? fallback : t.unavailable; if (!REPO) a.setAttribute('aria-disabled', 'true'); }
  };
  set(dlA, $('#dlAs'), release && release.apk, 'APK');
  set(dlW, $('#dlWs'), release && release.exe, 'Setup .exe');

  // "new version" note: shown when the release differs from the one this browser saw last time
  const seen = localStorage.getItem('seen');
  const upd = $('#upd'), box = upd.parentElement;
  if (release && seen && seen !== release.tag) { upd.removeAttribute('data-t'); upd.textContent = t.updNew.replace('{v}', release.tag); box.classList.add('new'); }
  else { upd.dataset.t = 'upd'; upd.textContent = t.upd; box.classList.remove('new'); }
}

async function loadRelease() {
  if (!REPO) return;
  try {
    const r = await fetch(`https://api.github.com/repos/${REPO}/releases/latest`, { headers: { Accept: 'application/vnd.github+json' } });
    if (!r.ok) return;
    const j = await r.json();
    const a = j.assets || [];
    release = { tag: String(j.tag_name || '').replace(/^v/i, ''), apk: a.find((x) => /\.apk$/i.test(x.name)), exe: a.find((x) => /setup.*\.exe$/i.test(x.name)) || a.find((x) => /\.exe$/i.test(x.name)) };
    paint();
    localStorage.setItem('seen', release.tag);
  } catch (e) { /* offline: keep the static page */ }
}

async function loadRelease2() {
  try {
    const r = await fetch(`https://api.github.com/repos/${REPO2}/releases/latest`, { headers: { Accept: 'application/vnd.github+json' } });
    if (!r.ok) return; // repository still private or no release yet: buttons keep saying Soon
    const j = await r.json(); const x = j.assets || [];
    release2 = { apk: x.find((f) => /\.apk$/i.test(f.name)), exe: x.find((f) => /setup.*\.exe$/i.test(f.name)) || x.find((f) => /\.exe$/i.test(f.name)) };
    paint();
  } catch (e) { /* offline */ }
}

$('#lang').addEventListener('click', () => { lang = lang === 'ar' ? 'en' : 'ar'; localStorage.setItem('lang', lang); paint(); });
$('#hdots').addEventListener('click', (e) => { const b = e.target.closest('button'); if (b) { show(+b.dataset.k); play(); } });
document.querySelector('.hv').addEventListener('mouseenter', () => clearInterval(timer));
document.querySelector('.hv').addEventListener('mouseleave', play);
paint();
play();
loadRelease();
loadRelease2();

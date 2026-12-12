// The app's real screens, drawn in HTML (no screenshots to maintain).
(function () {
  const IC = ['#3E9BF6', '#30A46C', '#F5A524', '#E5484D'];
  const logo = (z) => `<svg width="${z}" height="${z}" viewBox="0 0 108 108" aria-hidden="true"><rect width="108" height="108" rx="26" fill="#0C1412"/><circle cx="54" cy="54" r="30" fill="none" stroke="#4FE3A1" stroke-width="9"/><path d="M32 76L76 32" stroke="#0C1412" stroke-width="20" stroke-linecap="round"/><path d="M32 76L76 32" stroke="#FF6A4D" stroke-width="9" stroke-linecap="round"/></svg>`;
  const ring = (z) => { const C = 2 * Math.PI * 40; return `<svg width="${z}" height="${z}" viewBox="0 0 96 96" style="flex:none;transform:rotate(-90deg)"><circle cx="48" cy="48" r="40" fill="none" stroke="#E8EFEB" stroke-width="10"/><circle cx="48" cy="48" r="40" fill="none" stroke="#D13A1F" stroke-width="10" stroke-dasharray="${(C / 2).toFixed(1)} ${C.toFixed(1)}"/></svg>`; };
  const heroCard = (t, z) => `<div class="m-card m-hero">${ring(z)}<div><b>${t.cutN}</b><small>${t.cutS}</small></div></div>`;
  const rows = (t) => `<div class="m-rows">${t.apps.map((n, i) => `<div class="m-row"><i class="m-ic" style="background:${IC[i]}"></i><span>${n}</span><i class="tg${i > 1 ? ' on' : ''}"></i></div>`).join('')}</div>`;

  const apps = (t) => `<div class="phone"><div class="m-h">${logo(22)}${t.qat}</div>${heroCard(t, 40)}${rows(t)}<div class="m-bar"><i></i><i></i><i></i><i></i></div></div>`;
  const days = (n) => `<div class="m-days">${[0, 1, 2, 3, 4, 5, 6].map((i) => `<i class="${i < n ? 'on' : ''}"></i>`).join('')}</div>`;
  const sc = (name, time, on, d) => `<div class="m-card"><div class="m-sch"><b>${name}</b><i class="tg${on ? ' on' : ''}"></i></div><div class="m-mu">${time}</div>${days(d)}</div>`;
  const sched = (t) => `<div class="phone"><div class="m-t">${t.sch}</div>${sc(t.s1, t.s1t, true, 7)}${sc(t.s2, t.s2t, false, 5)}<div class="m-add">${t.add}</div></div>`;
  const usage = (t) => `<div class="phone"><div class="m-t">${t.use}</div><div class="m-big">${t.gb}</div><div class="m-mu">${t.wk}</div><div class="m-chart">${[40, 60, 35, 80, 55, 92, 48].map((h) => `<i style="height:${h}px"></i>`).join('')}</div><div class="m-use"><span>${t.apps[0]}</span><div><i style="width:82%"></i></div></div><div class="m-use"><span>${t.apps[1]}</span><div><i style="width:46%"></i></div></div></div>`;
  const win = (t) => `<div class="w"><div class="w-top"><i></i><i></i><i></i></div><div class="w-body"><div class="w-side"><div class="m-h">${logo(22)}${t.qat}</div><div class="w-nav on">${t.progs}</div><div class="w-nav">${t.sch}</div><div class="w-nav">${t.use}</div></div><div class="w-main"><div class="m-t">${t.progs}</div>${heroCard(t, 38)}${t.apps.map((n, i) => `<div class="m-row"><i class="m-ic" style="background:${IC[i]};width:22px;height:22px"></i><span>${n}</span><i class="chip${i < 2 ? ' on' : ''}">${t.wifi}</i><i class="chip${i < 2 ? ' on' : ''}">${t.eth}</i><i class="tg${i > 1 ? ' on' : ''}"></i></div>`).join('')}</div></div></div>`;

  // ---- Video Downloader (dark purple app) ----
  const vlogo = (z) => '<svg width="'+z+'" height="'+z+'" viewBox="0 0 108 108" aria-hidden="true"><defs><linearGradient id="vgm'+z+'" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#7C3AED"/><stop offset="1" stop-color="#F43F5E"/></linearGradient></defs><rect width="108" height="108" rx="26" fill="url(#vgm'+z+')"/><path d="M38 28 L38 80 L82 54 Z" fill="#fff" stroke="#fff" stroke-width="6" stroke-linejoin="round"/><path d="M52 40 V62 M43 54 L52 63 L61 54" fill="none" stroke="#F43F5E" stroke-width="5" stroke-linecap="round" stroke-linejoin="round"/></svg>';
  const vnav = (t, on) => '<div class="v-nav">' + [['vSet',0],['vDls',1],['vHome',2]].map(([k,i]) => '<span class="' + (on === i ? 'on' : '') + '">' + t[k] + '</span>').join('') + '</div>';
  const vhome = (t) => '<div class="phone dk"><div class="m-h v-h">' + vlogo(22) + t.vdName + '</div><div class="m-mu v-r">' + t.vPaste + '</div><div class="v-in"><span>https://…</span><i>' + t.vPasteBtn + '</i></div><div class="v-btn">' + t.vGo + '</div>' + vnav(t, 2) + '</div>';
  const vq = (t) => '<div class="phone dk"><div class="m-h v-h">' + vlogo(22) + t.vdName + '</div><div class="v-th"><i></i></div><b class="v-r v-b">' + t.vVidTitle + '</b><div class="m-mu v-r">' + t.vVidMeta + '</div><div class="v-qh v-r">' + t.vQ + '</div><div class="v-qs"><i>1080p</i><i class="on">720p</i><i>480p</i><i>' + t.vAudio + '</i></div><div class="v-btn">' + t.vStart + '</div>' + vnav(t, 2) + '</div>';
  const vjob = (t, pct) => '<div class="m-card v-job"><b class="v-r">' + t.vVidTitle + '</b>' + (pct ? '<div class="v-bar"><i style="width:' + pct + '%"></i></div><div class="m-mu v-r">' + t.vRun + ' · ' + pct + '%</div>' : '<div class="v-ok">' + t.vDone + '</div><div class="v-acts"><i class="p">' + t.vOpen + '</i><i>' + t.vDel + '</i></div>') + '</div>';
  const vdls = (t) => '<div class="phone dk"><div class="m-h v-h">' + vlogo(22) + t.vdName + '</div>' + vjob(t, 62) + vjob(t, 0) + vnav(t, 1) + '</div>';


  // ---- Sijill (burgundy, light) ----
  const slogo = (z) => '<svg width="'+z+'" height="'+z+'" viewBox="0 0 108 108" aria-hidden="true"><rect width="108" height="108" rx="26" fill="#7D1F48"/><rect x="30" y="26" width="48" height="56" rx="8" fill="none" stroke="#fff" stroke-width="7"/><path d="M42 46h24M42 60h16" stroke="#fff" stroke-width="7" stroke-linecap="round"/></svg>';
  const sh = (t) => '<div class="m-h">' + slogo(22) + t.sjName + '</div>';
  const sRow = (d, name, tag, col) => '<div class="s-row"><i class="s-d">' + d + '</i><span class="s-dot" style="background:' + col + '"></span><b>' + name + '</b><small>' + tag + '</small></div>';
  const stl = (t) => '<div class="phone sj">' + sh(t) + '<div class="m-t s-t">' + t.sjTl + '</div><div class="s-sum"><div><b>٣</b><small>' + t.sjSoon + '</small></div><div><b class="s-red">١</b><small>' + t.sjLate + '</small></div></div>' + sRow('٣', t.sjR2, t.sjLate, '#C0392B') + '<div class="s-today"><span>' + t.sjToday + '</span></div>' + sRow('٥', t.sjR1, '٢', '#2F7DD1') + sRow('٩', t.sjR3, '٦٠', '#B7791F') + sRow('١٤', t.sjR4, '١١', '#2F8F6B') + '</div>';
  const sgym = (t) => '<div class="phone sj">' + sh(t) + '<div class="m-t s-t">' + t.sjGym + '</div><div class="m-days">' + [1,1,0,1,0,0,0].map((x) => '<i class="' + (x ? 'on' : '') + '"></i>').join('') + '</div><div class="s-hero"><b>' + t.sjStartW + '</b><small>٤ · ٣٥</small></div>' + [t.sjW1, t.sjW2, t.sjW3].map((n, i) => '<div class="s-ex"><b>' + n + '</b><small>' + (i === 0 ? '٣×١٠ · ٤٠' : '٣×١٢') + '</small></div>').join('') + '</div>';
  const slock = (t) => '<div class="phone sj s-lk">' + slogo(54) + '<div class="m-t s-t">' + t.sjName + '</div><div class="m-mu">' + t.sjLock + '</div><div class="s-fp"></div><div class="s-btn">' + t.sjUnlock + '</div></div>';

  const stile = (n, c) => '<div class="s-tile"><i style="background:' + c + '"></i><b>' + n + '</b></div>';
  const shome = (t) => '<div class="phone sj">' + sh(t) + '<div class="m-mu s-t">' + t.sjHi + '</div><div class="s-sum"><div><b>٣</b><small>' + t.sjSoon + '</small></div><div><b>٢</b><small>' + t.sjStartW + '</small></div></div><div class="s-next"><small>' + t.sjNext + '</small><b>' + t.sjR1 + '</b><small>٢ · ٤:٣٠</small></div><div class="s-tiles">' + stile(t.sjTl, '#7D1F48') + stile(t.sjMoney, '#2F8F6B') + stile(t.sjGym, '#2F7DD1') + stile(t.sjHealth, '#C0392B') + '</div></div>';
  const stx = (n, v, pos) => '<div class="s-row"><b>' + n + '</b><span class="s-amt' + (pos ? ' pos' : '') + '">' + v + '</span></div>';
  const smoney = (t) => '<div class="phone sj">' + sh(t) + '<div class="m-t s-t">' + t.sjMoney + '</div><div class="m-mu">' + t.sjBal + '</div><div class="m-big">٤٬٢٥٠</div><div class="s-sum"><div><b class="s-gr">٦٬٠٠٠</b><small>' + t.sjIn + '</small></div><div><b class="s-red">١٬٧٥٠</b><small>' + t.sjOut + '</small></div></div><div class="m-chart s-ch">' + [18, 30, 22, 40, 25, 48, 28].map((x) => '<i style="height:' + x + 'px"></i>').join('') + '</div>' + stx(t.sjT2, '+٦٬٠٠٠', 1) + stx(t.sjT3, '−١٬٢٠٠') + stx(t.sjT1, '−٣٢٠') + '</div>';

  const wnav = (items, on) => items.map((n, i) => '<div class="w-nav' + (i === on ? ' on' : '') + '">' + n + '</div>').join('');
  const wframe = (cls, side, main) => '<div class="w ' + cls + '"><div class="w-top"><i></i><i></i><i></i></div><div class="w-body"><div class="w-side">' + side + '</div><div class="w-main">' + main + '</div></div></div>';
  const vwin = (t) => wframe('dk', '<div class="m-h">' + vlogo(22) + t.vdName + '</div>' + wnav([t.vHome, t.vDls, t.vSet], 0), '<div class="m-t">' + t.vPaste + '</div><div class="v-in"><span>https://…</span><i>' + t.vPasteBtn + '</i></div><div class="v-btn">' + t.vGo + '</div>' + vjob(t, 62) + vjob(t, 0));
  const swin = (t) => wframe('sj', '<div class="m-h">' + slogo(22) + t.sjName + '</div>' + wnav([t.sjToday, t.sjTl, t.sjMoney, t.sjGym], 1), '<div class="m-t">' + t.sjTl + '</div><div class="s-sum"><div><b>٣</b><small>' + t.sjSoon + '</small></div><div><b class="s-red">١</b><small>' + t.sjLate + '</small></div></div>' + sRow('٣', t.sjR2, t.sjLate, '#C0392B') + sRow('٥', t.sjR1, '٢', '#2F7DD1') + sRow('٩', t.sjR3, '٦٠', '#B7791F') + sRow('١٤', t.sjR4, '١١', '#2F8F6B'));

  window.renderMocks = (t) => {
    document.getElementById('vdphones').innerHTML = [vhome(t), vq(t), vdls(t)].map((p) => '<div class="ph">' + p + '</div>').join('');
    document.getElementById('sjphones').innerHTML = [shome(t), stl(t), smoney(t), sgym(t), slock(t)].map((p) => '<div class="ph">' + p + '</div>').join('');
    document.getElementById('hs1').innerHTML = '<div class="win">' + vwin(t) + '</div><div class="hphone2">' + vq(t) + '</div><div class="hphone">' + vhome(t) + '</div>';
    document.getElementById('hs2').innerHTML = '<div class="win">' + swin(t) + '</div><div class="hphone2">' + smoney(t) + '</div><div class="hphone">' + shome(t) + '</div>';
    document.getElementById('hphone2').innerHTML = sched(t);
    document.getElementById('win').innerHTML = win(t);
    document.getElementById('hphone').innerHTML = apps(t);
    document.getElementById('phones').innerHTML = [apps(t), sched(t), usage(t)].map((p) => `<div class="ph">${p}</div>`).join('');
  };
})();

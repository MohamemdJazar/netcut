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

  window.renderMocks = (t) => {
    document.getElementById('win').innerHTML = win(t);
    document.getElementById('hphone').innerHTML = apps(t);
    document.getElementById('s1').innerHTML = apps(t);
    document.getElementById('s2').innerHTML = sched(t);
    document.getElementById('s3').innerHTML = usage(t);
    document.getElementById('phones').innerHTML = [apps(t), sched(t), usage(t)].map((p) => `<div class="ph">${p}</div>`).join('');
  };
})();

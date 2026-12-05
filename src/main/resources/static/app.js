// src/main/resources/static/app.js
const tg = window.Telegram?.WebApp;
try { tg?.ready(); tg?.expand(); } catch {}

// Spring Security CSRF tokenini barcha HTMX POST/PUT/DELETE so'rovlariga qo'shish
document.body.addEventListener('htmx:configRequest', e => {
  const token = document.querySelector('meta[name="_csrf"]')?.content;
  const header = document.querySelector('meta[name="_csrf_header"]')?.content;
  if (token && header) {
    e.detail.headers[header] = token;
  }
});

// Server HX-Trigger: {"toast":{"msg":"..","type":"success"}} yuborganda ko'rsatiladi
document.body.addEventListener('toast', e => {
  const { msg, type } = e.detail, t = document.getElementById('toast');
  if (!t) return;
  t.textContent = msg;
  t.className = 'fixed top-4 left-1/2 -translate-x-1/2 z-[120] px-4 py-2.5 rounded-2xl text-xs font-bold border ' +
    ({ error: 'bg-rose-950 text-rose-200 border-rose-500/50', success: 'bg-emerald-950 text-emerald-200 border-emerald-500/50' }[type] || 'bg-slate-900 border-slate-700');
  clearTimeout(t._t);
  t._t = setTimeout(() => t.classList.add('hidden'), 2800);
});

// Xato bo'lsa ham ko'rsatish
document.body.addEventListener('htmx:responseError', e =>
  document.body.dispatchEvent(new CustomEvent('toast', {
    detail: { msg: 'Xatolik: ' + (e.detail.xhr.responseText || e.detail.xhr.status), type: 'error' }
  }))
);

// To'lov Click/Payme'ga yo'naltirilganda Telegram ichida ochish
document.body.addEventListener('htmx:beforeRedirect', e => {
  if (tg?.initData && tg?.openLink) {
    e.preventDefault();
    tg.openLink(e.detail.url);
  }
});

// Fragment almashganda xaritani ishga tushirish
document.body.addEventListener('htmx:afterSwap', () => {
  initOwnerMap();
});

// ---- Yandex xaritalar ----
const pin = (id, lat, lon, onMove) => {
  if (typeof ymaps === 'undefined') return;
  ymaps.ready(() => {
    const el = document.getElementById(id);
    if (!el || el.dataset.inited) return;
    el.dataset.inited = '1';
    const map = new ymaps.Map(id, { center: [lat, lon], zoom: 14, controls: ['zoomControl', 'geolocationControl'] });
    const pm = new ymaps.Placemark([lat, lon], {}, { draggable: true, preset: 'islands#emeraldDotIcon' });
    map.geoObjects.add(pm);
    const set = c => { pm.geometry.setCoordinates(c); onMove(c[0], c[1]); };
    pm.events.add('dragend', () => set(pm.geometry.getCoordinates()));
    map.events.add('click', e => set(e.get('coords')));
    window._pin = { map, set };
  });
};

const geocode = (lat, lon, cb) => {
  if (typeof ymaps === 'undefined') {
    cb(`${lat.toFixed(4)}, ${lon.toFixed(4)}`);
    return;
  }
  ymaps.geocode([lat, lon]).then(
    r => cb(r.geoObjects.get(0)?.getAddressLine() || `${lat.toFixed(4)}, ${lon.toFixed(4)}`),
    () => cb(`${lat.toFixed(4)}, ${lon.toFixed(4)}`)
  );
};

function initOwnerMap() {
  const el = document.getElementById('owner-map');
  if (!el || el.dataset.inited) return;
  pin('owner-map', 41.2825, 69.2135, (lat, lon) => {
    document.getElementById('lat').value = lat;
    document.getElementById('lon').value = lon;
    geocode(lat, lon, a => {
      const addr = document.getElementById('new-address');
      if (addr && !addr.value) addr.value = a;
    });
  });
}

function initUserMap() {
  const el = document.getElementById('user-map');
  if (!el || el.dataset.inited) return;
  const v = id => +document.getElementById(id).value;
  pin('user-map', v('u-lat'), v('u-lon'), (lat, lon) => {
    document.getElementById('u-lat').value = lat;
    document.getElementById('u-lon').value = lon;
    geocode(lat, lon, a => {
      const addr = document.getElementById('u-addr');
      if (addr) addr.value = a;
    });
  });
}

function pinGPS() {
  navigator.geolocation?.getCurrentPosition(
    p => {
      const c = [p.coords.latitude, p.coords.longitude];
      if (window._pin) {
        _pin.map.setCenter(c, 15);
        _pin.set(c);
      }
    },
    () => alert('GPS aniqlanmadi!')
  );
}

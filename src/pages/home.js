import {
  ETH_CITIES, ETH_MONTHS, GREG_MONTHS, WEEKDAYS_AM,
  fmtNum, getDayOrthodoxInfo, getEthHour12, getEthPeriod,
  getNextMajorFeast, getSunTimesEAT, getTimeInZone, gregToJdn
} from '../core/ethiopian.js';

function buildTicks(useGeez) {
  let out = '';
  for (let i = 0; i < 60; i++) {
    const a = (i * 6 - 90) * Math.PI / 180;
    const isH = i % 5 === 0;
    const r1 = isH ? 79 : 84, r2 = 88;
    out += `<line x1="${(100 + r1 * Math.cos(a)).toFixed(1)}" y1="${(100 + r1 * Math.sin(a)).toFixed(1)}" x2="${(100 + r2 * Math.cos(a)).toFixed(1)}" y2="${(100 + r2 * Math.sin(a)).toFixed(1)}" stroke="${isH ? 'var(--text)' : 'var(--text-muted)'}" stroke-width="${isH ? 2 : 1}" opacity="${isH ? 1 : 0.4}" stroke-linecap="round"/>`;
  }
  for (let h = 1; h <= 12; h++) {
    const a = (h * 30 - 90) * Math.PI / 180;
    out += `<text x="${(100 + 64 * Math.cos(a)).toFixed(1)}" y="${(100 + 64 * Math.sin(a) + 5.5).toFixed(1)}" text-anchor="middle" font-size="${useGeez ? 14 : 15}" font-weight="${h % 3 === 0 ? 600 : 400}" fill="var(--text)">${fmtNum(h, useGeez)}</text>`;
  }
  return out;
}

export function renderHome(container, ctx) {
  const { settings } = ctx;
  const city = ETH_CITIES.find(c => c.id === settings.cityId) || ETH_CITIES[0];
  const now = getTimeInZone('Africa/Addis_Ababa');
  const todayJdn = gregToJdn(now.year, now.month, now.day);
  const info = getDayOrthodoxInfo(todayJdn, settings.showEnglish);
  const sun = getSunTimesEAT(now.year, now.month, now.day, city.lat, city.lon);
  const nextFeast = getNextMajorFeast(todayJdn);
  const f = (n, pad = false) => fmtNum(n, settings.useGeez, pad);

  const fastBlock = info.fast ? `
    <div class="card">
      <div class="row">
        <div>
          <div class="small muted">የዛሬ ጾም</div>
          <div style="font-weight:600;font-size:15px;margin-top:2px;">${info.fast.name}</div>
        </div>
        ${info.fast.totalDays ? `<span class="pill pill-fast tabular">ቀን ${f(info.fast.dayNum)} / ${f(info.fast.totalDays)}</span>` : `<span class="pill pill-fast">ሳምንታዊ</span>`}
      </div>
      ${info.fast.totalDays ? `
        <div class="progress-track">
          <div class="progress-fill" style="width:${Math.round((info.fast.dayNum / info.fast.totalDays) * 100)}%"></div>
        </div>` : ''}
    </div>` : `
    <div class="card row">
      <div>
        <div class="small muted">ወርኃዊ መታሰቢያ</div>
        <div style="font-weight:600;font-size:15px;margin-top:2px;">${info.saintPrimary}</div>
      </div>
      <span class="pill">የፍሥክ ቀን</span>
    </div>`;

  const saintCard = info.fast ? `
    <div class="card row">
      <div>
        <div class="small muted">ወርኃዊ መታሰቢያ</div>
        <div style="font-weight:600;margin-top:2px;">${info.saintPrimary}</div>
      </div>
      ${info.annualFeasts.length > 0 ? `<span class="pill pill-feast">${info.annualFeasts[0]}</span>` : `<span class="small muted">ዘመነ ${info.bh.evangelist}</span>`}
    </div>` : (info.annualFeasts.length > 0 ? `
    <div class="card row">
      <div>
        <div class="small muted">የዛሬ ዓመታዊ በዓል</div>
        <div style="font-weight:600;margin-top:2px;">${info.annualFeasts.join(' · ')}</div>
      </div>
      <span class="pill pill-feast">በዓል</span>
    </div>` : '');

  container.innerHTML = `
    <div class="page-header">
      <div>
        <h1 class="page-title">${settings.showEnglish ? `${city.name} (${city.en})` : city.name}</h1>
        <p class="page-subtitle">የኢትዮጵያ ሰዓት · UTC+3</p>
      </div>
      <span class="pill pill-primary">ዘመነ ${info.bh.evangelist}</span>
    </div>

    <div class="stack">
      <section class="card home-hero">
        <svg class="analog-hero" viewBox="0 0 200 200" role="img" aria-label="የኢትዮጵያ አናሎግ ሰዓት">
          <circle cx="100" cy="100" r="94" fill="var(--bg)" stroke="var(--border)" stroke-width="2" />
          ${buildTicks(settings.useGeez)}
          <text id="hDialPeriod" x="100" y="138" text-anchor="middle" font-size="13" fill="var(--text-muted)">ጠዋት</text>
          <line id="hHour" x1="100" y1="100" x2="100" y2="52" stroke="var(--text)" stroke-width="4.5" stroke-linecap="round"/>
          <line id="hMin" x1="100" y1="100" x2="100" y2="30" stroke="var(--text)" stroke-width="3" stroke-linecap="round"/>
          <line id="hSec" x1="100" y1="115" x2="100" y2="26" stroke="var(--primary)" stroke-width="1.8" stroke-linecap="round"/>
          <circle cx="100" cy="100" r="4.5" fill="var(--primary)"/>
          <circle cx="100" cy="100" r="2" fill="var(--surface)"/>
        </svg>

        <div>
          <div style="display:flex;align-items:baseline;justify-content:center;gap:8px;">
            <span id="hTimeText" class="hero-time tabular">--:--:--</span>
            <span id="hPeriodText" class="hero-period"></span>
          </div>
          <div id="hIntlText" class="small muted tabular" style="margin-top:6px;"></div>
          <div class="hero-date">${WEEKDAYS_AM[info.wd]}፣ ${ETH_MONTHS[info.eth.month - 1]} ${f(info.eth.day)} ቀን ${f(info.eth.year)} ዓ.ም.</div>
          <div class="hero-subdate">${GREG_MONTHS[now.month - 1]} ${now.day}, ${now.year}</div>
        </div>
      </section>

      ${fastBlock}
      ${saintCard}

      <section class="card sun-strip">
        <div>
          <div class="sun-item-label">ፀሐይ መውጫ</div>
          <div class="sun-item-val tabular">${f(sun.sunrise.ethH)}:${f(sun.sunrise.mi, true)}</div>
        </div>
        <div>
          <div class="sun-item-label">ፀሐይ መጥለቂያ</div>
          <div class="sun-item-val tabular">${f(sun.sunset.ethH)}:${f(sun.sunset.mi, true)}</div>
        </div>
        <div>
          <div class="sun-item-label">${nextFeast ? nextFeast.name.split(' ')[0] : 'ቀጣይ በዓል'}</div>
          <div class="sun-item-val tabular">${nextFeast ? (nextFeast.diff === 0 ? 'ዛሬ!' : `በ${f(nextFeast.diff)} ቀን`) : '—'}</div>
        </div>
      </section>
    </div>
  `;

  function tick() {
    const t = getTimeInZone('Africa/Addis_Ababa');
    const ethH = getEthHour12(t.hour);
    const period = getEthPeriod(t.hour);
    const secDeg = (t.second + t.ms / 1000) * 6;
    const minDeg = (t.minute + t.second / 60) * 6;
    const hrDeg = ((ethH % 12) + t.minute / 60 + t.second / 3600) * 30;

    const hSec = document.getElementById('hSec');
    if (!hSec) return;
    hSec.setAttribute('transform', `rotate(${secDeg} 100 100)`);
    document.getElementById('hMin').setAttribute('transform', `rotate(${minDeg} 100 100)`);
    document.getElementById('hHour').setAttribute('transform', `rotate(${hrDeg} 100 100)`);
    document.getElementById('hDialPeriod').textContent = period;
    document.getElementById('hTimeText').textContent = `${f(ethH)}:${f(t.minute, true)}:${f(t.second, true)}`;
    document.getElementById('hPeriodText').textContent = period;

    const ampm = t.hour >= 12 ? 'PM' : 'AM';
    const ih = (t.hour % 12) || 12;
    document.getElementById('hIntlText').textContent =
      `ዓለም አቀፍ ሰዓት፡ ${String(ih).padStart(2, '0')}:${String(t.minute).padStart(2, '0')} ${ampm}`;
  }

  tick();
  const id = setInterval(tick, 250);
  return () => clearInterval(id);
}

import {
  ETH_MONTHS, GREG_SHORT, WORLD_CITIES, buildICS, downloadTextFile,
  ethMonthDays, ethToJdn, fmtNum, getEthHour12, getEthPeriod,
  getTimeInZone, gregToJdn, jdnToEth, jdnToGreg
} from '../core/ethiopian.js';

export function renderTools(container, ctx) {
  const { settings, events, saveAllEvents, state } = ctx;
  const f = (n, pad = false) => fmtNum(n, settings.useGeez, pad);
  const now = getTimeInZone('Africa/Addis_Ababa');
  const todayJdn = gregToJdn(now.year, now.month, now.day);
  const todayEth = jdnToEth(todayJdn);

  let activeSub = state.toolsSub || 'timer'; // 'timer' | 'events' | 'world'
  let rafId = null;
  let clockInt = null;

  // Timer state kept inside ctx.state so switching tabs won't reset awkwardly
  if (!state.timer) {
    state.timer = { mode: 'stopwatch', running: false, elapsed: 0, cdTotal: 300000, cdRem: 300000, last: 0, laps: [] };
  }

  function cleanup() {
    if (rafId) { cancelAnimationFrame(rafId); rafId = null; }
    if (clockInt) { clearInterval(clockInt); clockInt = null; }
  }

  function playChime() {
    try {
      const AC = window.AudioContext || window.webkitAudioContext;
      const ac = new AC();
      const o = ac.createOscillator(), g = ac.createGain();
      o.type = 'sine'; o.frequency.value = 660;
      g.gain.setValueAtTime(0.12, ac.currentTime);
      g.gain.exponentialRampToValueAtTime(0.001, ac.currentTime + 0.6);
      o.connect(g); g.connect(ac.destination);
      o.start(); o.stop(ac.currentTime + 0.6);
    } catch {}
  }

  function fmtDur(ms) {
    const c = Math.max(0, ms);
    const t = Math.floor((c % 1000) / 100);
    const s = Math.floor(c / 1000);
    return `${f(Math.floor(s / 3600), true)}:${f(Math.floor(s / 60) % 60, true)}:${f(s % 60, true)}.${f(t)}`;
  }

  function drawHeader() {
    return `
      <div class="page-header">
        <div>
          <h1 class="page-title">ተግባራት</h1>
          <p class="page-subtitle">መቁጠሪያ፣ የግል ማስታወሻ እና የዓለም ሰዓት</p>
        </div>
      </div>
      <div style="display:flex;justify-content:center;margin-bottom:16px;">
        <div class="segmented" role="tablist">
          <button type="button" data-sub="timer" class="${activeSub === 'timer' ? 'active' : ''}">መቁጠሪያ</button>
          <button type="button" data-sub="events" class="${activeSub === 'events' ? 'active' : ''}">ማስታወሻ</button>
          <button type="button" data-sub="world" class="${activeSub === 'world' ? 'active' : ''}">ዓለም ሰዓት</button>
        </div>
      </div>
    `;
  }

  function drawTimer() {
    const tm = state.timer;
    container.innerHTML = drawHeader() + `
      <div class="card stack" style="text-align:center;padding:24px 18px;">
        <div class="chips" style="justify-content:center;">
          <button type="button" id="tModeSw" class="btn btn-sm ${tm.mode === 'stopwatch' ? 'btn-primary' : 'btn-soft'}">ቆጣሪ (Stopwatch)</button>
          <button type="button" id="tModeCd" class="btn btn-sm ${tm.mode === 'countdown' ? 'btn-primary' : 'btn-soft'}">የጊዜ ቆጣሪ</button>
        </div>

        <div id="tDisp" class="hero-time tabular" style="padding:18px 0 8px;">${fmtDur(tm.mode === 'stopwatch' ? tm.elapsed : tm.cdRem)}</div>
        <div id="tStat" class="small muted">${tm.running ? 'በመቁጠር ላይ...' : 'ለመጀመር ዝግጁ ነው'}</div>

        ${tm.mode === 'countdown' ? `
          <div class="chips" style="justify-content:center;">
            ${[1,5,15,25].map(m => `<button type="button" class="btn btn-sm btn-soft" data-mins="${m}">${f(m)} ደቂቃ</button>`).join('')}
          </div>` : ''}

        <div class="chips" style="justify-content:center;margin-top:6px;">
          <button id="tStart" type="button" class="btn btn-primary" style="min-width:96px;">${tm.running ? 'አቁም' : 'ጀምር'}</button>
          ${tm.mode === 'stopwatch' ? `<button id="tLap" type="button" class="btn btn-soft">ዙር</button>` : ''}
          <button id="tReset" type="button" class="btn btn-soft">ዳግም</button>
        </div>

        <div id="tLaps" class="small muted tabular" style="display:flex;flex-wrap:wrap;justify-content:center;gap:10px;padding-top:6px;"></div>
      </div>
    `;

    function updateDisp() {
      const disp = document.getElementById('tDisp');
      const stat = document.getElementById('tStat');
      const lapsEl = document.getElementById('tLaps');
      if (!disp) return;
      disp.textContent = fmtDur(tm.mode === 'stopwatch' ? tm.elapsed : tm.cdRem);
      stat.textContent = tm.mode === 'countdown' && tm.cdRem === 0 && !tm.running
        ? 'ጊዜው አልቋል!'
        : (tm.running ? 'በመቁጠር ላይ...' : (tm.mode === 'stopwatch' && tm.elapsed > 0 ? 'ቆሟል' : 'ለመጀመር ዝግጁ ነው'));
      if (lapsEl && tm.mode === 'stopwatch') {
        lapsEl.innerHTML = tm.laps.slice(-6).map(l => `<span>ዙር ${f(l.i)}: ${fmtDur(l.t)}</span>`).join('');
      }
      const stBtn = document.getElementById('tStart');
      if (stBtn) stBtn.textContent = tm.running ? 'አቁም' : 'ጀምር';
    }

    function loop(ts) {
      if (tm.running) {
        const dt = ts - tm.last;
        tm.last = ts;
        if (tm.mode === 'stopwatch') tm.elapsed += dt;
        else {
          tm.cdRem = Math.max(0, tm.cdRem - dt);
          if (tm.cdRem === 0) { tm.running = false; playChime(); }
        }
        updateDisp();
      }
      rafId = requestAnimationFrame(loop);
    }

    document.getElementById('tModeSw').addEventListener('click', () => { tm.mode = 'stopwatch'; tm.running = false; draw(); });
    document.getElementById('tModeCd').addEventListener('click', () => { tm.mode = 'countdown'; tm.running = false; draw(); });
    document.getElementById('tStart').addEventListener('click', () => {
      if (tm.mode === 'countdown' && tm.cdRem === 0) tm.cdRem = tm.cdTotal;
      tm.running = !tm.running; tm.last = performance.now(); updateDisp();
    });
    document.getElementById('tLap')?.addEventListener('click', () => {
      if (tm.elapsed > 0) { tm.laps.push({ i: tm.laps.length + 1, t: tm.elapsed }); updateDisp(); }
    });
    document.getElementById('tReset').addEventListener('click', () => {
      tm.running = false;
      if (tm.mode === 'stopwatch') { tm.elapsed = 0; tm.laps = []; }
      else tm.cdRem = tm.cdTotal;
      updateDisp();
    });
    container.querySelectorAll('[data-mins]').forEach(b => {
      b.addEventListener('click', () => { tm.running = false; tm.cdTotal = Number(b.dataset.mins) * 60000; tm.cdRem = tm.cdTotal; updateDisp(); });
    });

    updateDisp();
    rafId = requestAnimationFrame(loop);
  }

  function nextOccurrenceJdn(ev) {
    if (!ev.yearly) return ethToJdn(ev.year, ev.month, ev.day);
    const d1 = Math.min(ev.day, ethMonthDays(todayEth.year, ev.month));
    const j1 = ethToJdn(todayEth.year, ev.month, d1);
    if (j1 >= todayJdn) return j1;
    const d2 = Math.min(ev.day, ethMonthDays(todayEth.year + 1, ev.month));
    return ethToJdn(todayEth.year + 1, ev.month, d2);
  }

  function drawEvents() {
    const pre = state.prefillEvent || { year: todayEth.year, month: todayEth.month, day: todayEth.day };
    state.prefillEvent = null;

    const sorted = events.map((ev, idx) => ({ ...ev, idx, nextJdn: nextOccurrenceJdn(ev) }))
      .sort((a, b) => a.nextJdn - b.nextJdn);

    container.innerHTML = drawHeader() + `
      <div class="stack">
        <form id="evForm" class="card stack">
          <div style="font-weight:600;font-size:14px;">አዲስ ማስታወሻ (EC)</div>
          <label class="field">
            <span>ርዕስ (ለምሳሌ፡ የልደት ቀን፣ ተስካር፣ ቀጠሮ)</span>
            <input id="evTitle" type="text" required placeholder="የማስታወሻ ስም..." class="input" />
          </label>
          <div class="grid-3">
            <label class="field">
              <span>ወር</span>
              <select id="evMonth" class="select">
                ${ETH_MONTHS.map((m, i) => `<option value="${i + 1}" ${pre.month === i + 1 ? 'selected' : ''}>${m}</option>`).join('')}
              </select>
            </label>
            <label class="field">
              <span>ቀን</span>
              <input id="evDay" type="number" min="1" max="30" value="${pre.day}" class="input tabular" />
            </label>
            <label class="field">
              <span>ዓመት</span>
              <input id="evYear" type="number" min="1900" max="2200" value="${pre.year}" class="input tabular" />
            </label>
          </div>
          <div class="row">
            <label class="small muted" style="display:flex;align-items:center;gap:6px;cursor:pointer;">
              <input id="evYearly" type="checkbox" checked style="accent-color:var(--primary);" /> በየዓመቱ ይደገም
            </label>
            <button type="submit" class="btn btn-primary btn-sm">አስቀምጥ</button>
          </div>
        </form>

        <div class="card stack">
          <div class="row">
            <span style="font-weight:600;font-size:14px;">የተመዘገቡ ማስታወሻዎች (${f(events.length)})</span>
            ${events.length > 0 ? `<button id="exportEvIcs" type="button" class="btn btn-sm btn-soft">.ics አውርድ</button>` : ''}
          </div>
          ${sorted.length === 0 ? `<p class="small muted" style="margin:6px 0;">እስካሁን ምንም ማስታወሻ አልተጨመረም</p>` : sorted.map(ev => {
            const g = jdnToGreg(ev.nextJdn);
            const diff = ev.nextJdn - todayJdn;
            const when = diff === 0 ? 'ዛሬ!' : diff > 0 ? `በ${f(diff)} ቀን` : `አልፏል`;
            return `
              <div class="setting-row">
                <div>
                  <div style="font-weight:600;">${ev.title}</div>
                  <div class="small muted tabular">${ETH_MONTHS[ev.month - 1]} ${f(ev.day)}${ev.yearly ? ' (ዓመታዊ)' : `፣ ${f(ev.year)}`} · ${GREG_SHORT[g.month - 1]} ${g.day}, ${g.year}</div>
                </div>
                <div style="display:flex;align-items:center;gap:8px;">
                  <span class="pill ${diff === 0 ? 'pill-primary' : ''} tabular">${when}</span>
                  <button type="button" class="btn btn-sm btn-soft btn-danger" data-del="${ev.idx}" aria-label="አጥፋ">✕</button>
                </div>
              </div>`;
          }).join('')}
        </div>
      </div>
    `;

    document.getElementById('evForm').addEventListener('submit', (e) => {
      e.preventDefault();
      const title = document.getElementById('evTitle').value.trim();
      if (!title) return;
      const year = Number(document.getElementById('evYear').value) || todayEth.year;
      const month = Math.max(1, Math.min(13, Number(document.getElementById('evMonth').value) || 1));
      const day = Math.max(1, Math.min(ethMonthDays(year, month), Number(document.getElementById('evDay').value) || 1));
      const yearly = document.getElementById('evYearly').checked;
      events.push({ title, year, month, day, yearly });
      saveAllEvents(events);
      draw();
    });

    container.querySelectorAll('[data-del]').forEach(btn => {
      btn.addEventListener('click', () => {
        events.splice(Number(btn.dataset.del), 1);
        saveAllEvents(events);
        draw();
      });
    });

    document.getElementById('exportEvIcs')?.addEventListener('click', () => {
      const ics = buildICS(sorted.map(ev => ({
        jdn: ev.nextJdn,
        title: ev.title,
        desc: `${ETH_MONTHS[ev.month - 1]} ${ev.day} (Ethiopian Calendar)`
      })), 'My Ethiopian Events');
      downloadTextFile('ethiopian-events.ics', ics);
    });
  }

  function drawWorld() {
    container.innerHTML = drawHeader() + `
      <div class="card">
        ${WORLD_CITIES.map((c, i) => `
          <div class="setting-row">
            <div>
              <div style="font-weight:600;">${c.name}</div>
              <div class="small muted">${c.en}</div>
            </div>
            <div style="text-align:right;">
              <div id="wc-t-${i}" style="font-size:18px;font-weight:650;" class="tabular">--:--</div>
              <div id="wc-d-${i}" class="small muted tabular">—</div>
            </div>
          </div>`).join('')}
      </div>
    `;

    function tickWorld() {
      WORLD_CITIES.forEach((c, i) => {
        const z = getTimeInZone(c.tz);
        const el = document.getElementById(`wc-t-${i}`);
        if (!el) return;
        if (i === 0) {
          el.textContent = `${f(getEthHour12(z.hour))}:${f(z.minute, true)} ${getEthPeriod(z.hour)}`;
          document.getElementById(`wc-d-${i}`).textContent = `የኢትዮጵያ ሰዓት · ${String(z.hour).padStart(2,'0')}:${String(z.minute).padStart(2,'0')}`;
        } else {
          const ap = z.hour >= 12 ? 'PM' : 'AM';
          const h12 = (z.hour % 12) || 12;
          el.textContent = `${String(h12).padStart(2,'0')}:${String(z.minute).padStart(2,'0')} ${ap}`;
          document.getElementById(`wc-d-${i}`).textContent = `${GREG_SHORT[z.month - 1]} ${z.day}`;
        }
      });
    }
    tickWorld();
    clockInt = setInterval(tickWorld, 1000);
  }

  function draw() {
    cleanup();
    if (activeSub === 'timer') drawTimer();
    else if (activeSub === 'events') drawEvents();
    else drawWorld();

    container.querySelectorAll('[data-sub]').forEach(b => {
      b.addEventListener('click', () => {
        activeSub = b.dataset.sub;
        state.toolsSub = activeSub;
        draw();
      });
    });
  }

  draw();
  return cleanup;
}

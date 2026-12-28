import {
  ETH_MONTHS, ETH_MONTHS_EN, GREG_MONTHS, GREG_SHORT, WEEKDAYS_AM, WEEKDAYS_SHORT,
  ethMonthDays, ethToJdn, fmtNum, getBahireHasab, getDayOrthodoxInfo,
  getTimeInZone, gregToJdn, jdnToEth, jdnToGreg, toGeez, weekdayFromJdn
} from '../core/ethiopian.js';

export function renderCalendar(container, ctx) {
  const { settings, events, openSheet, closeSheet, addEventOnDate, state } = ctx;
  const now = getTimeInZone('Africa/Addis_Ababa');
  const todayJdn = gregToJdn(now.year, now.month, now.day);
  const todayEth = jdnToEth(todayJdn);
  const f = (n) => fmtNum(n, settings.useGeez);

  if (state.calYear == null) {
    state.calYear = todayEth.year;
    state.calMonth = todayEth.month;
  }

  function eventCountForEth(y, m, d) {
    return events.filter(ev => ev.month === m && ev.day === d && (ev.yearly || ev.year === y)).length;
  }

  function openDaySheet(jdn) {
    const info = getDayOrthodoxInfo(jdn, settings.showEnglish);
    const greg = jdnToGreg(jdn);
    const dayEvents = events.filter(ev =>
      ev.month === info.eth.month && ev.day === info.eth.day && (ev.yearly || ev.year === info.eth.year)
    );

    openSheet(`
      <div class="stack">
        <div class="row" style="align-items:flex-start;">
          <div>
            <div class="small" style="color:var(--primary);font-weight:600;">${WEEKDAYS_AM[info.wd]}</div>
            <h2 style="margin:2px 0 0;font-size:19px;">${ETH_MONTHS[info.eth.month - 1]} ${f(info.eth.day)} ቀን ${f(info.eth.year)} ዓ.ም.</h2>
            <div class="small muted" style="margin-top:2px;">ግዕዝ፡ ${ETH_MONTHS[info.eth.month - 1]} ${toGeez(info.eth.day)}፣ ${toGeez(info.eth.year)} · ${GREG_MONTHS[greg.month - 1]} ${greg.day}, ${greg.year}</div>
          </div>
          <button id="sheetClose" type="button" class="btn btn-icon btn-soft" aria-label="ዝጋ">✕</button>
        </div>

        <div style="border-top:1px solid var(--border);padding-top:12px;">
          <div class="small muted">ወርኃዊ በዓል / መታሰቢያ</div>
          <div style="font-weight:600;font-size:15px;margin-top:2px;">${info.saintPrimary}</div>
          <div class="small muted" style="margin-top:2px;">${info.saintSecondary}</div>
        </div>

        ${info.annualFeasts.length > 0 ? `
        <div style="border-top:1px solid var(--border);padding-top:12px;">
          <div class="small muted">ዓመታዊ በዓል</div>
          <div style="font-weight:600;color:var(--accent-feast);margin-top:2px;">${info.annualFeasts.join(' · ')}</div>
        </div>` : ''}

        <div style="border-top:1px solid var(--border);padding-top:12px;" class="row">
          <span class="small muted">የጾም ሁኔታ</span>
          ${info.fast
            ? `<span class="pill pill-fast">${info.fast.name}${info.fast.totalDays ? ` (${f(info.fast.dayNum)}/${f(info.fast.totalDays)})` : ''}</span>`
            : `<span class="pill">የፍሥክ ቀን</span>`}
        </div>

        ${dayEvents.length > 0 ? `
        <div style="border-top:1px solid var(--border);padding-top:12px;">
          <div class="small muted" style="margin-bottom:6px;">የግል ማስታወሻዎች</div>
          ${dayEvents.map(ev => `<div class="small" style="padding:4px 0;">• <strong>${ev.title}</strong>${ev.yearly ? ' <span class="muted">(ዓመታዊ)</span>' : ''}</div>`).join('')}
        </div>` : ''}

        <div class="row" style="padding-top:6px;">
          <button id="sheetAddEv" type="button" class="btn btn-primary" style="flex:1;">+ በዚህ ቀን ማስታወሻ ጨምር</button>
        </div>
      </div>
    `);

    document.getElementById('sheetClose')?.addEventListener('click', closeSheet);
    document.getElementById('sheetAddEv')?.addEventListener('click', () => {
      closeSheet();
      addEventOnDate(info.eth.year, info.eth.month, info.eth.day);
    });
  }

  function openBahireSheet(year) {
    const bh = getBahireHasab(year);
    openSheet(`
      <div class="stack">
        <div class="row" style="align-items:flex-start;">
          <div>
            <h2 style="margin:0;font-size:18px;">ባሕረ ሐሳብ — ${f(year)} ዓ.ም.</h2>
            <p class="small muted" style="margin:2px 0 0;">ዓ.ዓ. ${f(bh.aa)} · ዘመነ ${bh.evangelist} · አበቅቴ ${f(bh.abekte)} · መጥቅዕ ${f(bh.metqie)}</p>
          </div>
          <button id="sheetClose" type="button" class="btn btn-icon btn-soft" aria-label="ዝጋ">✕</button>
        </div>

        <table class="clean-table tabular">
          <thead>
            <tr>
              <th>በዓል / ጾም</th>
              <th>EC</th>
              <th>GC</th>
            </tr>
          </thead>
          <tbody>
            ${bh.movable.map(m => `
              <tr>
                <td>
                  <span class="dot ${m.type === 'fast' ? 'dot-fast' : 'dot-feast'}" style="display:inline-block;margin-right:6px;"></span>
                  ${m.name}
                </td>
                <td>${ETH_MONTHS[m.eth.month - 1]} ${f(m.eth.day)}</td>
                <td class="muted">${GREG_SHORT[m.greg.month - 1]} ${m.greg.day}</td>
              </tr>`).join('')}
          </tbody>
        </table>
      </div>
    `);
    document.getElementById('sheetClose')?.addEventListener('click', closeSheet);
  }

  function draw() {
    const firstJdn = ethToJdn(state.calYear, state.calMonth, 1);
    const days = ethMonthDays(state.calYear, state.calMonth);
    const gStart = jdnToGreg(firstJdn);
    const gEnd = jdnToGreg(firstJdn + days - 1);
    const startWd = weekdayFromJdn(firstJdn);
    const bh = getBahireHasab(state.calYear);

    let cells = '';
    for (let i = 0; i < startWd; i++) cells += `<div></div>`;
    for (let d = 1; d <= days; d++) {
      const jdn = firstJdn + d - 1;
      const info = getDayOrthodoxInfo(jdn, false);
      const g = jdnToGreg(jdn);
      const evCount = eventCountForEth(state.calYear, state.calMonth, d);
      const isToday = jdn === todayJdn;
      cells += `
        <button type="button" class="cal-cell tabular ${isToday ? 'is-today' : ''}" data-jdn="${jdn}">
          <span class="eth-n">${f(d)}</span>
          <span class="gc-n">${g.day}</span>
          <span class="cal-dots">
            ${info.annualFeasts.length > 0 ? '<span class="dot dot-feast"></span>' : ''}
            ${info.fast ? '<span class="dot dot-fast"></span>' : ''}
            ${evCount > 0 ? '<span class="dot dot-event"></span>' : ''}
          </span>
        </button>`;
    }

    container.innerHTML = `
      <div class="page-header">
        <div>
          <h1 class="page-title">${ETH_MONTHS[state.calMonth - 1]} ${f(state.calYear)} ዓ.ም.</h1>
          <p class="page-subtitle">${settings.showEnglish ? `${ETH_MONTHS_EN[state.calMonth - 1]} · ` : ''}${GREG_SHORT[gStart.month - 1]} ${gStart.day} – ${GREG_SHORT[gEnd.month - 1]} ${gEnd.day}, ${gEnd.year} · ዘመነ ${bh.evangelist}</p>
        </div>
        <button id="openBahireBtn" type="button" class="btn btn-sm">ባሕረ ሐሳብ</button>
      </div>

      <div class="card stack">
        <div class="row">
          <div style="display:flex;gap:6px;">
            <button id="cPrevM" type="button" class="btn btn-icon btn-soft" aria-label="ያለፈው ወር">‹</button>
            <button id="cNextM" type="button" class="btn btn-icon btn-soft" aria-label="ቀጣዩ ወር">›</button>
          </div>
          <button id="cToday" type="button" class="btn btn-sm btn-soft">ዛሬ</button>
        </div>

        <div>
          <div class="cal-weekdays">${WEEKDAYS_SHORT.map(w => `<div>${w}</div>`).join('')}</div>
          <div class="cal-grid">${cells}</div>
        </div>

        <div class="row small muted" style="border-top:1px solid var(--border);padding-top:12px;justify-content:flex-start;flex-wrap:wrap;gap:14px;">
          <span style="display:flex;align-items:center;gap:5px;"><span class="dot dot-feast"></span>በዓል</span>
          <span style="display:flex;align-items:center;gap:5px;"><span class="dot dot-fast"></span>ጾም</span>
          <span style="display:flex;align-items:center;gap:5px;"><span class="dot dot-event"></span>ማስታወሻ</span>
        </div>
      </div>

      <p class="small muted" style="text-align:center;margin-top:14px;">ዝርዝር መታሰቢያና የጾም ሁኔታ ለማየት ማንኛውንም ቀን ይንኩ</p>
    `;

    document.getElementById('cPrevM').addEventListener('click', () => {
      state.calMonth--;
      if (state.calMonth < 1) { state.calMonth = 13; state.calYear--; }
      draw();
    });
    document.getElementById('cNextM').addEventListener('click', () => {
      state.calMonth++;
      if (state.calMonth > 13) { state.calMonth = 1; state.calYear++; }
      draw();
    });
    document.getElementById('cToday').addEventListener('click', () => {
      state.calYear = todayEth.year;
      state.calMonth = todayEth.month;
      draw();
    });
    document.getElementById('openBahireBtn').addEventListener('click', () => openBahireSheet(state.calYear));
    container.querySelectorAll('.cal-cell[data-jdn]').forEach(btn => {
      btn.addEventListener('click', () => openDaySheet(Number(btn.dataset.jdn)));
    });
  }

  draw();
  return null;
}

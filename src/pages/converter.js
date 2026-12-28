import {
  ETH_MONTHS, ETH_MONTHS_EN, GREG_MONTHS, WEEKDAYS_AM, WEEKDAYS_EN,
  ethMonthDays, ethToJdn, fmtNum, getBahireHasab, getDayOrthodoxInfo,
  getTimeInZone, gregToJdn, jdnToEth, jdnToGreg, toGeez
} from '../core/ethiopian.js';

export function renderConverter(container, ctx) {
  const { settings } = ctx;
  const now = getTimeInZone('Africa/Addis_Ababa');
  const todayJdn = gregToJdn(now.year, now.month, now.day);
  const todayEth = jdnToEth(todayJdn);
  const f = (n) => fmtNum(n, settings.useGeez);

  let mode = 'ec2gc'; // 'ec2gc' | 'gc2ec'
  let activeJdn = todayJdn;

  function renderResult() {
    const info = getDayOrthodoxInfo(activeJdn, settings.showEnglish);
    const greg = jdnToGreg(activeJdn);
    const diff = activeJdn - todayJdn;
    const diffText = diff === 0 ? 'ዛሬ' : diff > 0 ? `ከዛሬ በ${f(diff)} ቀናት ውስጥ` : `ከዛሬ ${f(-diff)} ቀናት በፊት`;

    const primaryOut = mode === 'ec2gc'
      ? `${WEEKDAYS_EN[info.wd]}, ${GREG_MONTHS[greg.month - 1]} ${greg.day}, ${greg.year}`
      : `${WEEKDAYS_AM[info.wd]}፣ ${ETH_MONTHS[info.eth.month - 1]} ${f(info.eth.day)} ቀን ${f(info.eth.year)} ዓ.ም.`;

    const secondaryOut = mode === 'ec2gc'
      ? `${ETH_MONTHS[info.eth.month - 1]} ${f(info.eth.day)}፣ ${f(info.eth.year)} ዓ.ም. (${greg.year}-${String(greg.month).padStart(2,'0')}-${String(greg.day).padStart(2,'0')})`
      : `ግዕዝ፡ ${ETH_MONTHS[info.eth.month - 1]} ${toGeez(info.eth.day)}፣ ${toGeez(info.eth.year)} ዓ.ም.`;

    const resEl = document.getElementById('convResult');
    if (!resEl) return;
    resEl.innerHTML = `
      <div class="row" style="margin-bottom:8px;">
        <span class="small muted">${mode === 'ec2gc' ? 'ውጤት (Gregorian)' : 'ውጤት (Ethiopian)'}</span>
        <span class="pill pill-primary tabular">${diffText}</span>
      </div>
      <div style="font-size:20px;font-weight:650;" class="tabular">${primaryOut}</div>
      <div class="small muted" style="margin-top:4px;">${secondaryOut}</div>

      <div style="border-top:1px solid var(--border);margin-top:14px;padding-top:12px;display:flex;flex-direction:column;gap:8px;" class="small">
        <div class="row"><span class="muted">ዘመነ ወንጌላዊ</span><span style="font-weight:550;">ዘመነ ${info.bh.evangelist}</span></div>
        <div class="row"><span class="muted">ወርኃዊ መታሰቢያ</span><span style="font-weight:550;">${info.saintPrimary}</span></div>
        <div class="row">
          <span class="muted">በዓል / ጾም</span>
          <span style="font-weight:550;">${[...info.annualFeasts, info.fast?.name].filter(Boolean).join(' · ') || 'የፍሥክ ቀን'}</span>
        </div>
      </div>
    `;
  }

  function draw() {
    const eth = jdnToEth(activeJdn);
    const greg = jdnToGreg(activeJdn);
    const maxD = ethMonthDays(eth.year, eth.month);

    container.innerHTML = `
      <div class="page-header">
        <div>
          <h1 class="page-title">ቀን መቀየሪያ</h1>
          <p class="page-subtitle">ከኢትዮጵያ (EC) ወደ ፈረንጆች (GC) እና በተገላቢጦሽ</p>
        </div>
      </div>

      <div class="stack">
        <div style="display:flex;justify-content:center;">
          <div class="segmented" role="tablist">
            <button type="button" data-mode="ec2gc" class="${mode === 'ec2gc' ? 'active' : ''}">EC → GC</button>
            <button type="button" data-mode="gc2ec" class="${mode === 'gc2ec' ? 'active' : ''}">GC → EC</button>
          </div>
        </div>

        <div class="card">
          ${mode === 'ec2gc' ? `
            <div class="grid-3">
              <label class="field">
                <span>ወር</span>
                <select id="cvMonth" class="select">
                  ${ETH_MONTHS.map((m, i) => `<option value="${i + 1}" ${eth.month === i + 1 ? 'selected' : ''}>${settings.showEnglish ? `${m} (${ETH_MONTHS_EN[i]})` : m}</option>`).join('')}
                </select>
              </label>
              <label class="field">
                <span>ቀን</span>
                <input id="cvDay" type="number" min="1" max="${maxD}" value="${eth.day}" class="input tabular" />
              </label>
              <label class="field">
                <span>ዓመት (ዓ.ም.)</span>
                <input id="cvYear" type="number" min="1800" max="2200" value="${eth.year}" class="input tabular" />
              </label>
            </div>
          ` : `
            <label class="field">
              <span>የፈረንጆች ቀን ይምረጡ (Gregorian)</span>
              <input id="cvGreg" type="date" value="${greg.year}-${String(greg.month).padStart(2,'0')}-${String(greg.day).padStart(2,'0')}" class="input tabular" />
            </label>
          `}
        </div>

        <div id="convResult" class="card"></div>

        <div class="chips" style="justify-content:center;">
          <button type="button" class="btn btn-sm btn-soft" data-pre="today">ዛሬ</button>
          <button type="button" class="btn btn-sm btn-soft" data-pre="enk">እንቁጣጣሽ</button>
          <button type="button" class="btn btn-sm btn-soft" data-pre="genna">ገና</button>
          <button type="button" class="btn btn-sm btn-soft" data-pre="timkat">ጥምቀት</button>
          <button type="button" class="btn btn-sm btn-soft" data-pre="fasika">ፋሲካ</button>
        </div>
      </div>
    `;

    renderResult();

    container.querySelectorAll('[data-mode]').forEach(btn => {
      btn.addEventListener('click', () => { mode = btn.dataset.mode; draw(); });
    });

    if (mode === 'ec2gc') {
      const updateEc = () => {
        const y = Number(document.getElementById('cvYear').value) || todayEth.year;
        const m = Math.max(1, Math.min(13, Number(document.getElementById('cvMonth').value) || 1));
        const md = ethMonthDays(y, m);
        const dayEl = document.getElementById('cvDay');
        dayEl.max = md;
        let d = Math.max(1, Math.min(md, Number(dayEl.value) || 1));
        if (Number(dayEl.value) > md) dayEl.value = md;
        activeJdn = ethToJdn(y, m, d);
        renderResult();
      };
      document.getElementById('cvYear').addEventListener('input', updateEc);
      document.getElementById('cvMonth').addEventListener('change', updateEc);
      document.getElementById('cvDay').addEventListener('input', updateEc);
    } else {
      document.getElementById('cvGreg').addEventListener('input', (e) => {
        if (!e.target.value) return;
        const [y, m, d] = e.target.value.split('-').map(Number);
        if (y && m && d) { activeJdn = gregToJdn(y, m, d); renderResult(); }
      });
    }

    container.querySelectorAll('[data-pre]').forEach(btn => {
      btn.addEventListener('click', () => {
        const p = btn.dataset.pre;
        const bh = getBahireHasab(todayEth.year);
        if (p === 'today') activeJdn = todayJdn;
        else if (p === 'enk') activeJdn = ethToJdn(todayEth.year, 1, 1);
        else if (p === 'genna') activeJdn = ethToJdn(todayEth.year, 4, todayEth.year % 4 === 0 ? 28 : 29);
        else if (p === 'timkat') activeJdn = ethToJdn(todayEth.year, 5, 11);
        else if (p === 'fasika') activeJdn = bh.fasikaJdn;
        draw();
      });
    });
  }

  draw();
  return null;
}

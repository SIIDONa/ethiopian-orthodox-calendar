import {
  ETH_CITIES, ETH_MONTHS, GREG_SHORT, WEEKDAYS_AM, buildICS, downloadTextFile,
  ethToJdn, fmtNum, getBahireHasab, getDayOrthodoxInfo, getEthHour12,
  getEthPeriod, getFixedAnnualFeasts, getTimeInZone, gregToJdn, jdnToGreg
} from '../core/ethiopian.js';

export function renderSettings(container, ctx) {
  const { settings, updateSettings, state } = ctx;
  const f = (n, pad = false) => fmtNum(n, settings.useGeez, pad);
  let activeSub = state.settingsSub || 'prefs'; // 'prefs' | 'widget'
  let ro = null;
  let tickInt = null;
  let wWidth = 340, wHeight = 160;

  function cleanup() {
    if (ro) { ro.disconnect(); ro = null; }
    if (tickInt) { clearInterval(tickInt); tickInt = null; }
  }

  function header() {
    return `
      <div class="page-header">
        <div>
          <h1 class="page-title">ቅንብር እና Widget</h1>
          <p class="page-subtitle">ምርጫዎች፣ .ics Export እና Resizable Widget</p>
        </div>
      </div>
      <div style="display:flex;justify-content:center;margin-bottom:16px;">
        <div class="segmented" role="tablist">
          <button type="button" data-ssub="prefs" class="${activeSub === 'prefs' ? 'active' : ''}">ምርጫዎች</button>
          <button type="button" data-ssub="widget" class="${activeSub === 'widget' ? 'active' : ''}">Widget Studio</button>
        </div>
      </div>
    `;
  }

  function drawPrefs() {
    const now = getTimeInZone('Africa/Addis_Ababa');
    const ethNow = getDayOrthodoxInfo(gregToJdn(now.year, now.month, now.day)).eth;

    container.innerHTML = header() + `
      <div class="stack">
        <div class="card">
          <div class="setting-row">
            <div>
              <div style="font-weight:600;">የቁጥር ዓይነት</div>
              <div class="small muted">ግዕዝ (፩፪፫) ወይም አረብኛ (123)</div>
            </div>
            <button id="sGeezBtn" type="button" class="btn btn-sm ${settings.useGeez ? 'btn-primary' : 'btn-soft'}">${settings.useGeez ? 'ግዕዝ ፩፪፫' : '123 አረብኛ'}</button>
          </div>

          <div class="setting-row">
            <div>
              <div style="font-weight:600;">ቋንቋ</div>
              <div class="small muted">የእንግሊዝኛ ስሞችን አብሮ አሳይ</div>
            </div>
            <button id="sLangBtn" type="button" class="btn btn-sm ${settings.showEnglish ? 'btn-primary' : 'btn-soft'}">${settings.showEnglish ? 'አማ + EN' : 'አማርኛ ብቻ'}</button>
          </div>

          <div class="setting-row">
            <div>
              <div style="font-weight:600;">ገጽታ (Theme)</div>
              <div class="small muted">ብርሃን ወይም ጨለማ</div>
            </div>
            <select id="sTheme" class="select" style="width:auto;padding:7px 10px;font-size:13px;">
              <option value="auto" ${settings.theme === 'auto' ? 'selected' : ''}>ራስ-ሰር</option>
              <option value="light" ${settings.theme === 'light' ? 'selected' : ''}>ብርሃን</option>
              <option value="dark" ${settings.theme === 'dark' ? 'selected' : ''}>ጨለማ</option>
            </select>
          </div>

          <div class="setting-row">
            <div>
              <div style="font-weight:600;">ከተማ (ለፀሐይ መውጫ/መጥለቂያ)</div>
              <div class="small muted">በመነሻ ገጹ ላይ የሚታይ</div>
            </div>
            <select id="sCity" class="select" style="width:auto;padding:7px 10px;font-size:13px;">
              ${ETH_CITIES.map(c => `<option value="${c.id}" ${settings.cityId === c.id ? 'selected' : ''}>${c.name}</option>`).join('')}
            </select>
          </div>
        </div>

        <div class="card row">
          <div>
            <div style="font-weight:600;">የ${f(ethNow.year)} ዓ.ም. በዓላት (.ics)</div>
            <div class="small muted">ወደ Google / Apple Calendar ያስገቡ</div>
          </div>
          <button id="sExportYear" type="button" class="btn btn-sm btn-primary">.ics አውርድ</button>
        </div>

        <div class="card stack" style="gap:6px;">
          <div style="font-weight:600;">ስለ Android Home-Screen Widget</div>
          <p class="small muted" style="margin:0;">ይህን መተግበሪያ በስልክዎ ላይ ከጫኑ በኋላ Home Screen ላይ በመጫን <strong>Widgets → የኢትዮጵያ ሰዓት</strong> በመምረጥ መጠኑ የሚስተካከል (Resizable) እውነተኛ Widget ማስቀመጥ ይችላሉ።</p>
        </div>
      </div>
    `;

    document.getElementById('sGeezBtn').addEventListener('click', () => {
      updateSettings({ useGeez: !settings.useGeez }); draw();
    });
    document.getElementById('sLangBtn').addEventListener('click', () => {
      updateSettings({ showEnglish: !settings.showEnglish }); draw();
    });
    document.getElementById('sTheme').addEventListener('change', (e) => {
      updateSettings({ theme: e.target.value });
    });
    document.getElementById('sCity').addEventListener('change', (e) => {
      updateSettings({ cityId: e.target.value });
    });
    document.getElementById('sExportYear').addEventListener('click', () => {
      const y = ethNow.year;
      const items = [];
      getFixedAnnualFeasts(y).forEach(fe => items.push({
        jdn: ethToJdn(y, fe.month, fe.day),
        title: fe.name,
        desc: `${fe.en} (${ETH_MONTHS[fe.month - 1]} ${fe.day}, ${y} E.C.)`
      }));
      getBahireHasab(y).movable.forEach(m => items.push({
        jdn: m.jdn,
        title: m.name,
        desc: `${m.en} (${ETH_MONTHS[m.eth.month - 1]} ${m.eth.day}, ${y} E.C.)`
      }));
      downloadTextFile(`ethiopian-orthodox-${y}.ics`, buildICS(items, `Ethiopian Orthodox ${y} E.C.`));
    });
  }

  function renderWidgetBody() {
    const body = document.getElementById('wBody');
    const ribbon = document.getElementById('wRibbon');
    if (!body) return;
    const showRibbon = document.getElementById('wOptRibbon')?.checked ?? true;
    const showGreg = document.getElementById('wOptGreg')?.checked ?? true;
    const showOrtho = document.getElementById('wOptOrtho')?.checked ?? true;
    if (ribbon) ribbon.style.display = showRibbon ? 'flex' : 'none';

    const t = getTimeInZone('Africa/Addis_Ababa');
    const ethH = getEthHour12(t.hour);
    const period = getEthPeriod(t.hour);
    const jdn = gregToJdn(t.year, t.month, t.day);
    const info = getDayOrthodoxInfo(jdn, false);
    const greg = jdnToGreg(jdn);
    const timeShort = `${f(ethH)}:${f(t.minute, true)}`;
    const timeFull = `${timeShort}:${f(t.second, true)}`;
    const dateShort = `${ETH_MONTHS[info.eth.month - 1]} ${f(info.eth.day)}`;
    const dateFull = `${WEEKDAYS_AM[info.wd]}፣ ${dateShort}፣ ${f(info.eth.year)} ዓ.ም.`;
    const gStr = `${GREG_SHORT[greg.month - 1]} ${greg.day}, ${greg.year}`;
    const badge = info.annualFeasts[0] || info.fast?.name || info.saintPrimary;

    if (wWidth < 235 || wHeight < 130) {
      body.innerHTML = `
        <div style="text-align:center;">
          <div style="font-size:26px;font-weight:700;line-height:1;" class="tabular">${timeShort}</div>
          <div style="font-size:12px;color:var(--primary);font-weight:600;margin-top:3px;">${period}</div>
          <div class="small muted" style="margin-top:3px;">${dateShort}</div>
        </div>`;
    } else if (wWidth < 390) {
      body.innerHTML = `
        <div style="width:100%;">
          <div style="display:flex;align-items:baseline;gap:6px;">
            <span style="font-size:32px;font-weight:700;line-height:1;" class="tabular">${timeShort}</span>
            <span style="font-size:13px;color:var(--primary);font-weight:600;">${period}</span>
          </div>
          <div style="font-size:14px;font-weight:600;margin-top:8px;">${dateFull}</div>
          <div class="small muted" style="margin-top:3px;">${[showGreg ? gStr : '', showOrtho ? badge : ''].filter(Boolean).join(' · ')}</div>
        </div>`;
    } else {
      body.innerHTML = `
        <div style="width:100%;display:flex;align-items:center;justify-content:space-between;gap:14px;">
          <div>
            <div style="display:flex;align-items:baseline;gap:8px;">
              <span style="font-size:38px;font-weight:700;line-height:1;" class="tabular">${timeFull}</span>
              <span style="font-size:14px;color:var(--primary);font-weight:600;">${period}</span>
            </div>
            <div style="font-size:15px;font-weight:600;margin-top:8px;">${dateFull}</div>
            ${showGreg ? `<div class="small muted" style="margin-top:2px;">${gStr} · ዘመነ ${info.bh.evangelist}</div>` : ''}
          </div>
          ${showOrtho ? `<span class="pill pill-primary">${badge}</span>` : ''}
        </div>`;
    }
  }

  function drawWidgetStudio() {
    container.innerHTML = header() + `
      <div class="stack">
        <div class="card stack">
          <div class="row">
            <span style="font-weight:600;">Resizable Widget ቅድመ-እይታ</span>
            <span id="wDims" class="pill tabular">${wWidth} × ${wHeight} px</span>
          </div>
          <div class="chips">
            <button type="button" class="btn btn-sm btn-soft" data-w="190" data-h="124">1×1</button>
            <button type="button" class="btn btn-sm btn-soft" data-w="320" data-h="148">2×1</button>
            <button type="button" class="btn btn-sm btn-soft" data-w="480" data-h="168">4×1</button>
            <button type="button" class="btn btn-sm btn-soft" data-w="540" data-h="210">ትልቅ</button>
          </div>
          <div class="chips small muted">
            <label style="display:flex;align-items:center;gap:5px;cursor:pointer;"><input id="wOptRibbon" type="checkbox" checked style="accent-color:var(--primary);" /> ቀለም መስመር</label>
            <label style="display:flex;align-items:center;gap:5px;cursor:pointer;"><input id="wOptGreg" type="checkbox" checked style="accent-color:var(--primary);" /> GC ቀን</label>
            <label style="display:flex;align-items:center;gap:5px;cursor:pointer;"><input id="wOptOrtho" type="checkbox" checked style="accent-color:var(--primary);" /> በዓል/ጾም</label>
          </div>
        </div>

        <div class="widget-stage">
          <div id="widgetFrame" style="width:${wWidth}px;height:${wHeight}px;">
            <div id="wRibbon" class="eth-ribbon">
              <div style="background:#078930"></div>
              <div style="background:#fcdd09"></div>
              <div style="background:#da121a"></div>
            </div>
            <div id="wBody" style="flex:1;padding:14px 16px;display:flex;align-items:center;justify-content:center;"></div>
            <div class="widget-grip">◢</div>
          </div>
        </div>

        <div class="card row">
          <span class="small muted">Standalone HTML Widget ኮድ</span>
          <button id="copyWBtn" type="button" class="btn btn-sm btn-primary">ኮድ ቅዳ</button>
        </div>
      </div>
    `;

    const frame = document.getElementById('widgetFrame');
    ro = new ResizeObserver(entries => {
      for (const e of entries) {
        wWidth = Math.round(e.contentRect.width);
        wHeight = Math.round(e.contentRect.height);
        const dims = document.getElementById('wDims');
        if (dims) dims.textContent = `${wWidth} × ${wHeight} px`;
        renderWidgetBody();
      }
    });
    ro.observe(frame);

    container.querySelectorAll('[data-w]').forEach(b => {
      b.addEventListener('click', () => {
        frame.style.width = `${b.dataset.w}px`;
        frame.style.height = `${b.dataset.h}px`;
      });
    });
    ['wOptRibbon', 'wOptGreg', 'wOptOrtho'].forEach(id => {
      document.getElementById(id).addEventListener('change', renderWidgetBody);
    });
    document.getElementById('copyWBtn').addEventListener('click', async (e) => {
      const btn = e.target;
      const showR = document.getElementById('wOptRibbon').checked;
      const showG = document.getElementById('wOptGreg').checked;
      const code = `<!DOCTYPE html><html lang="am"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Ethiopian Widget</title><style>body{margin:0;background:#101211;color:#f1f3f1;font-family:system-ui,sans-serif;display:grid;place-items:center;min-height:100vh}.w{width:${wWidth}px;min-height:${wHeight}px;background:#181b19;border:1px solid #2c332f;border-radius:18px;overflow:hidden}.r{display:${showR?'flex':'none'};height:4px}.r div{flex:1}.in{padding:16px}.t{font-size:34px;font-weight:700;font-variant-numeric:tabular-nums}.p{color:#34b383;font-size:13px;margin-left:6px}.d{margin-top:6px;font-size:14px}.g{margin-top:2px;font-size:12px;color:#9aa59d}</style></head><body><div class="w"><div class="r"><div style="background:#078930"></div><div style="background:#fcdd09"></div><div style="background:#da121a"></div></div><div class="in"><div><span class="t" id="t">--:--</span><span class="p" id="p"></span></div><div class="d" id="d"></div>${showG?'<div class="g" id="g"></div>':''}</div></div><script>const M=['መስከረም','ጥቅምት','ኅዳር','ታኅሣሥ','ጥር','የካቲት','መጋቢት','ሚያዝያ','ግንቦት','ሰኔ','ሐምሌ','ነሐሴ','ጳጉሜ'],W=['እሑድ','ሰኞ','ማክሰኞ','ረቡዕ','ሐሙስ','ዓርብ','ቅዳሜ'];function u(){const n=new Date(),ps=new Intl.DateTimeFormat('en-US',{timeZone:'Africa/Addis_Ababa',year:'numeric',month:'numeric',day:'numeric',hour:'numeric',minute:'numeric',second:'numeric',hourCycle:'h23'}).formatToParts(n),m={};ps.forEach(p=>{if(p.type!=='literal')m[p.type]=+p.value});document.getElementById('t').textContent=(((m.hour+6)%12)||12)+':'+String(m.minute).padStart(2,'0')+':'+String(m.second).padStart(2,'0');document.getElementById('p').textContent=m.hour>=6&&m.hour<12?'ጠዋት':m.hour<15?'ቀን':m.hour<18?'ከሰዓት':m.hour<24?'ማታ':'ሌሊት';const a=Math.floor((14-m.month)/12),y2=m.year+4800-a,m2=m.month+12*a-3,j=m.day+Math.floor((153*m2+2)/5)+365*y2+Math.floor(y2/4)-Math.floor(y2/100)+Math.floor(y2/400)-32045,r=((j-1723856)%1461+1461)%1461,dn=(r%365)+365*Math.floor(r/1460),ey=4*Math.floor((j-1723856)/1461)+Math.floor(r/365)-Math.floor(r/1460);document.getElementById('d').textContent=W[(j+1)%7]+'፣ '+M[Math.floor(dn/30)]+' '+(dn%30+1)+' ቀን '+ey+' ዓ.ም.';const g=document.getElementById('g');if(g)g.textContent=m.year+'-'+String(m.month).padStart(2,'0')+'-'+String(m.day).padStart(2,'0')}u();setInterval(u,1000);<\/script></body></html>`;
      try { await navigator.clipboard.writeText(code); btn.textContent = 'ተቀድቷል! ✓'; }
      catch { btn.textContent = 'ዝግጁ'; }
      setTimeout(() => { btn.textContent = 'ኮድ ቅዳ'; }, 1600);
    });

    renderWidgetBody();
    tickInt = setInterval(renderWidgetBody, 1000);
  }

  function draw() {
    cleanup();
    if (activeSub === 'prefs') drawPrefs();
    else drawWidgetStudio();
    container.querySelectorAll('[data-ssub]').forEach(b => {
      b.addEventListener('click', () => {
        activeSub = b.dataset.ssub;
        state.settingsSub = activeSub;
        draw();
      });
    });
  }

  draw();
  return cleanup;
}

// Core Ethiopian Calendar, Bahire Hasab, Orthodox Saints, Fasting Progress,
// Sunrise/Sunset Calculator, World Cities, and ICS Calendar Export.

export const ETH_EPOCH = 1723856;

export const ETH_MONTHS = [
  'መስከረም', 'ጥቅምት', 'ኅዳር', 'ታኅሣሥ', 'ጥር', 'የካቲት',
  'መጋቢት', 'ሚያዝያ', 'ግንቦት', 'ሰኔ', 'ሐምሌ', 'ነሐሴ', 'ጳጉሜ'
];
export const ETH_MONTHS_EN = [
  'Meskerem', 'Tikimt', 'Hidar', 'Tahsas', 'Tir', 'Yekatit',
  'Megabit', 'Miazia', 'Ginbot', 'Sene', 'Hamle', 'Nehase', 'Pagume'
];
export const WEEKDAYS_AM = ['እሑድ', 'ሰኞ', 'ማክሰኞ', 'ረቡዕ', 'ሐሙስ', 'ዓርብ', 'ቅዳሜ'];
export const WEEKDAYS_SHORT = ['እሑድ', 'ሰኞ', 'ማክ', 'ረቡ', 'ሐሙ', 'ዓር', 'ቅዳ'];
export const WEEKDAYS_EN = ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'];
export const GREG_MONTHS = [
  'January', 'February', 'March', 'April', 'May', 'June',
  'July', 'August', 'September', 'October', 'November', 'December'
];
export const GREG_SHORT = ['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'];
export const EVANGELISTS = ['ዮሐንስ', 'ማቴዎስ', 'ማርቆስ', 'ሉቃስ'];
export const EVANGELISTS_EN = ['John', 'Matthew', 'Mark', 'Luke'];

export const ETH_CITIES = [
  { id: 'addis', name: 'አዲስ አበባ', en: 'Addis Ababa', lat: 9.032, lon: 38.7469 },
  { id: 'bahirdar', name: 'ባሕር ዳር', en: 'Bahir Dar', lat: 11.5742, lon: 37.3614 },
  { id: 'hawassa', name: 'ሐዋሳ', en: 'Hawassa', lat: 7.0504, lon: 38.4955 },
  { id: 'mekelle', name: 'መቀሌ', en: 'Mekelle', lat: 13.4967, lon: 39.4753 },
  { id: 'gondar', name: 'ጎንደር', en: 'Gondar', lat: 12.6030, lon: 37.4521 },
  { id: 'diredawa', name: 'ድሬዳዋ', en: 'Dire Dawa', lat: 9.6009, lon: 41.8501 },
  { id: 'jimma', name: 'ጅማ', en: 'Jimma', lat: 7.6734, lon: 36.8344 },
  { id: 'adama', name: 'አዳማ', en: 'Adama', lat: 8.5400, lon: 39.2675 }
];

export const WORLD_CITIES = [
  { name: 'አዲስ አበባ', en: 'Addis Ababa', tz: 'Africa/Addis_Ababa' },
  { name: 'ዋሽንግተን ዲሲ', en: 'Washington DC', tz: 'America/New_York' },
  { name: 'ለንደን', en: 'London', tz: 'Europe/London' },
  { name: 'ዱባይ', en: 'Dubai', tz: 'Asia/Dubai' },
  { name: 'ናይሮቢ', en: 'Nairobi', tz: 'Africa/Nairobi' },
  { name: 'ቶሮንቶ', en: 'Toronto', tz: 'America/Toronto' }
];

export const MONTHLY_SAINTS = {
  1:  ['ልደታ (እመቤታችን)', 'ቅዱስ ራጉኤል፣ ነቢዩ ኤልያስ'],
  2:  ['ታዴዎስ ሐዋርያ', 'አባ ጉባ'],
  3:  ['ባዕታ (ለማርያም)', 'ቅዱስ ፋኑኤል፣ ነአኩቶ ለአብ'],
  4:  ['ዮሐንስ ወልደ ነጐድጓድ', 'እንስሳት ዘመርከብ'],
  5:  ['አቡነ ገብረ መንፈስ ቅዱስ (አቦ)', 'ጴጥሮስ ወጳውሎስ'],
  6:  ['ኢየሱስ (ቁስቋም)', 'ቅድስት አርሴማ'],
  7:  ['ቅድስት ሥላሴ', 'አባ ጊዮርጊስ ዘጋሥጫ'],
  8:  ['ማቴዎስ ወንጌላዊ', 'አባ ኪሮስ፣ አባ ባኑዳ'],
  9:  ['ቶማስ ሐዋርያ', 'አብርሃም ወይስሐቅ ወያዕቆብ'],
  10: ['መስቀለ ክርስቶስ', 'ቅዱስ መስቀል'],
  11: ['ሐና ወኢያቄም', 'ቅዱስ ፋሲለደስ'],
  12: ['ቅዱስ ሚካኤል', 'አባ ሳሙኤል ዘዋልድባ'],
  13: ['እግዚአብሔር አብ', 'ቅዱስ ሩፋኤል'],
  14: ['አቡነ አረጋዊ', 'ገብረ ክርስቶስ'],
  15: ['ቂርቆስ ወኢየሉጣ', 'ሰማዕታት'],
  16: ['ኪዳነ ምሕረት', 'ቅድስት ኤልሳቤጥ'],
  17: ['ቅዱስ እስጢፋኖስ', 'አባ ገሪማ'],
  18: ['አቡነ ኤዎስጣቴዎስ', 'ፊልጶስ ሐዋርያ'],
  19: ['ቅዱስ ገብርኤል', 'ሊቀ መላእክት'],
  20: ['ሕንጸተ ማርያም', 'አባ ሰላማ'],
  21: ['ቅድስት ማርያም', 'እመቤታችን ድንግል ማርያም'],
  22: ['ቅዱስ ዑራኤል', 'አባ ደቅስዮስ'],
  23: ['ቅዱስ ጊዮርጊስ', 'ሰማዕት'],
  24: ['አቡነ ተክለ ሃይማኖት', 'ሐዲስ ሐዋርያ'],
  25: ['ቅዱስ መርቆሬዎስ', 'ሰማዕት'],
  26: ['ዮሴፍ፣ ቶማስ', 'አቡነ ሀብተ ማርያም'],
  27: ['መድኃኔዓለም', 'መድኅነ ዓለም'],
  28: ['አማኑኤል', 'በዓለ እግዚአብሔር'],
  29: ['በዓለ ወልድ', 'በዓለ እግዚአብሔር'],
  30: ['ቅዱስ ማርቆስ', 'ወንጌላዊ']
};

const GEEZ_ONES = ['', '፩', '፪', '፫', '፬', '፭', '፮', '፯', '፰', '፱'];
const GEEZ_TENS = ['', '፲', '፳', '፴', '፵', '፶', '፷', '፸', '፹', '፺'];

export function toGeez(num) {
  if (num === 0) return '0';
  if (num < 0) return '-' + toGeez(-num);
  if (num < 10) return GEEZ_ONES[num];
  if (num < 100) return GEEZ_TENS[Math.floor(num / 10)] + GEEZ_ONES[num % 10];
  if (num < 10000) {
    const h = Math.floor(num / 100), r = num % 100;
    return (h === 1 ? '' : toGeez(h)) + '፻' + (r === 0 ? '' : toGeez(r));
  }
  const t = Math.floor(num / 10000), r = num % 10000;
  return (t === 1 ? '' : toGeez(t)) + '፼' + (r === 0 ? '' : toGeez(r));
}

export function fmtNum(n, useGeez = false, pad2 = false) {
  if (useGeez) return toGeez(n);
  return pad2 ? String(n).padStart(2, '0') : String(n);
}

const mod = (a, b) => ((a % b) + b) % b;

export function gregToJdn(y, m, d) {
  const a = Math.floor((14 - m) / 12);
  const y2 = y + 4800 - a;
  const m2 = m + 12 * a - 3;
  return d + Math.floor((153 * m2 + 2) / 5) + 365 * y2 + Math.floor(y2 / 4)
    - Math.floor(y2 / 100) + Math.floor(y2 / 400) - 32045;
}

export function jdnToEth(jdn) {
  const r = mod(jdn - ETH_EPOCH, 1461);
  const n = mod(r, 365) + 365 * Math.floor(r / 1460);
  const year = 4 * Math.floor((jdn - ETH_EPOCH) / 1461) + Math.floor(r / 365) - Math.floor(r / 1460);
  return { year, month: Math.floor(n / 30) + 1, day: mod(n, 30) + 1 };
}

export function ethToJdn(y, m, d) {
  return (ETH_EPOCH + 365) + 365 * (y - 1) + Math.floor(y / 4) + 30 * (m - 1) + (d - 1);
}

export function jdnToGreg(jdn) {
  let l = jdn + 68569;
  const n = Math.floor((4 * l) / 146097);
  l -= Math.floor((146097 * n + 3) / 4);
  const i = Math.floor((4000 * (l + 1)) / 1461001);
  l = l - Math.floor((1461 * i) / 4) + 31;
  const j = Math.floor((80 * l) / 2447);
  const d = l - Math.floor((2447 * j) / 80);
  l = Math.floor(j / 11);
  const m = j + 2 - 12 * l;
  const y = 100 * (n - 49) + i + l;
  return { year: y, month: m, day: d };
}

export const ethMonthDays = (y, m) => (m < 13 ? 30 : (y % 4 === 3 ? 6 : 5));
export const weekdayFromJdn = (jdn) => mod(jdn + 1, 7);

const bhCache = {};
export function getBahireHasab(ethYear) {
  if (bhCache[ethYear]) return bhCache[ethYear];
  const aa = ethYear + 5500;
  const evIdx = mod(aa, 4);
  const medeb = mod(aa, 19);
  const wenber = medeb === 0 ? 18 : medeb - 1;
  const abekte = mod(wenber * 11, 30);
  let metqie = mod(wenber * 19, 30);
  if (metqie === 0) metqie = 30;
  const metqieMonth = metqie > 14 ? 1 : 2;
  const metqieJdn = ethToJdn(ethYear, metqieMonth, metqie);
  const tewsak = { 0: 7, 1: 6, 2: 5, 3: 4, 4: 3, 5: 2, 6: 8 }[weekdayFromJdn(metqieJdn)];
  const mebaja = metqie + tewsak;
  const nMonth = metqieMonth === 1 ? (mebaja > 30 ? 6 : 5) : 6;
  const nDay = metqieMonth === 1 && mebaja > 30 ? mebaja - 30 : mebaja;
  const nJdn = ethToJdn(ethYear, nMonth, nDay);

  const movable = [
    { name: 'ጾመ ነነዌ', en: 'Fast of Nineveh', offset: 0, type: 'fast' },
    { name: 'ዐቢይ ጾም (ሁዳዴ)', en: 'Great Lent', offset: 14, type: 'fast' },
    { name: 'ደብረ ዘይት', en: 'Debre Zeit', offset: 41, type: 'feast' },
    { name: 'ሆሣዕና', en: 'Palm Sunday', offset: 62, type: 'feast' },
    { name: 'ስቅለት', en: 'Good Friday', offset: 67, type: 'feast' },
    { name: 'ትንሣኤ (ፋሲካ)', en: 'Easter / Fasika', offset: 69, type: 'feast' },
    { name: 'ርክበ ካህናት', en: 'Rikbe Kahnat', offset: 93, type: 'feast' },
    { name: 'ዕርገት', en: 'Ascension', offset: 108, type: 'feast' },
    { name: 'ጰራቅሊጦስ', en: 'Pentecost', offset: 118, type: 'feast' },
    { name: 'ጾመ ሐዋርያት', en: 'Apostles\' Fast', offset: 119, type: 'fast' },
    { name: 'ጾመ ድኅነት', en: 'Fast of Salvation', offset: 121, type: 'fast' }
  ].map(m => ({
    ...m,
    jdn: nJdn + m.offset,
    eth: jdnToEth(nJdn + m.offset),
    greg: jdnToGreg(nJdn + m.offset)
  }));

  return (bhCache[ethYear] = {
    ethYear, aa, evIdx,
    evangelist: EVANGELISTS[evIdx],
    evangelistEn: EVANGELISTS_EN[evIdx],
    abekte, metqie, metqieMonth, tewsak, mebaja,
    neneweJdn: nJdn,
    abiyTsomStart: nJdn + 14,
    fasikaJdn: nJdn + 69,
    pentecostJdn: nJdn + 118,
    apostlesStart: nJdn + 119,
    movable
  });
}

export function getFixedAnnualFeasts(ethYear) {
  const gennaDay = (ethYear % 4 === 0) ? 28 : 29;
  return [
    { month: 1, day: 1, name: 'እንቁጣጣሽ (አዲስ ዓመት)', en: 'Enkutatash' },
    { month: 1, day: 17, name: 'መስቀል', en: 'Meskel' },
    { month: 4, day: gennaDay, name: 'ገና (ልደት)', en: 'Genna' },
    { month: 5, day: 10, name: 'ከተራ (ጾመ ገሃድ)', en: 'Ketera' },
    { month: 5, day: 11, name: 'ጥምቀት', en: 'Timkat' },
    { month: 5, day: 12, name: 'ቃና ዘገሊላ', en: 'Kana Zegelila' },
    { month: 6, day: 23, name: 'የአድዋ ድል', en: 'Adwa Victory' },
    { month: 8, day: 23, name: 'የሠራተኞች ቀን', en: 'Workers\' Day' },
    { month: 8, day: 27, name: 'የአርበኞች ቀን', en: 'Patriots\' Day' },
    { month: 12, day: 13, name: 'ደብረ ታቦር (ቡሄ)', en: 'Buhe' },
    { month: 12, day: 16, name: 'ፍልሰታ', en: 'Filseta' }
  ];
}

export function getDayOrthodoxInfo(jdn, showEnglish = false) {
  const eth = jdnToEth(jdn);
  const bh = getBahireHasab(eth.year);
  const wd = weekdayFromJdn(jdn);
  const fixed = getFixedAnnualFeasts(eth.year).find(f => f.month === eth.month && f.day === eth.day) || null;
  const movable = bh.movable.find(m => m.jdn === jdn) || null;
  const annualFeasts = [];
  if (fixed) annualFeasts.push(showEnglish ? `${fixed.name} (${fixed.en})` : fixed.name);
  if (movable && movable.type === 'feast') annualFeasts.push(showEnglish ? `${movable.name} (${movable.en})` : movable.name);

  const gennaJdn = ethToJdn(eth.year, 4, eth.year % 4 === 0 ? 28 : 29);
  const timkatJdn = ethToJdn(eth.year, 5, 11);
  const nebiyatStart = ethToJdn(eth.year, 3, 15);
  const apostlesEnd = ethToJdn(eth.year, 11, 4);
  const filsetaStart = ethToJdn(eth.year, 12, 1);
  const filsetaEnd = ethToJdn(eth.year, 12, 15);
  const inBealeHamsa = jdn >= bh.fasikaJdn && jdn <= bh.pentecostJdn;

  let fast = null; // { name, dayNum?, totalDays? }
  if (jdn >= bh.neneweJdn && jdn <= bh.neneweJdn + 2) {
    fast = { name: 'ጾመ ነነዌ', dayNum: jdn - bh.neneweJdn + 1, totalDays: 3 };
  } else if (jdn >= bh.abiyTsomStart && jdn < bh.fasikaJdn) {
    fast = { name: 'ዐቢይ ጾም (ሁዳዴ)', dayNum: jdn - bh.abiyTsomStart + 1, totalDays: 55 };
  } else if (jdn === gennaJdn - 1 || jdn === timkatJdn - 1) {
    fast = { name: 'ጾመ ገሃድ', dayNum: 1, totalDays: 1 };
  } else if (jdn >= nebiyatStart && jdn < gennaJdn) {
    fast = { name: 'ጾመ ነቢያት (ገና)', dayNum: jdn - nebiyatStart + 1, totalDays: gennaJdn - nebiyatStart };
  } else if (jdn >= bh.apostlesStart && jdn <= apostlesEnd) {
    fast = { name: 'ጾመ ሐዋርያት (ሰኔ)', dayNum: jdn - bh.apostlesStart + 1, totalDays: apostlesEnd - bh.apostlesStart + 1 };
  } else if (jdn >= filsetaStart && jdn <= filsetaEnd) {
    fast = { name: 'ጾመ ፍልሰታ', dayNum: jdn - filsetaStart + 1, totalDays: 15 };
  } else if (!inBealeHamsa && jdn !== gennaJdn && jdn !== timkatJdn && (wd === 3 || wd === 5)) {
    fast = { name: wd === 3 ? 'የረቡዕ ጾም' : 'የዓርብ ጾም' };
  }

  const saint = eth.month <= 12
    ? (MONTHLY_SAINTS[eth.day] || ['—', ''])
    : ['ጳጉሜ (ሩፋኤል)', 'የ13ኛው ወር መታሰቢያ'];

  return { eth, bh, wd, annualFeasts, fast, saintPrimary: saint[0], saintSecondary: saint[1] };
}

export function getNextMajorFeast(todayJdn) {
  const eth = jdnToEth(todayJdn);
  const items = [];
  for (const y of [eth.year, eth.year + 1]) {
    getFixedAnnualFeasts(y).forEach(f => items.push({ name: f.name, en: f.en, jdn: ethToJdn(y, f.month, f.day) }));
    getBahireHasab(y).movable.filter(m => m.type === 'feast').forEach(m => items.push({ name: m.name, en: m.en, jdn: m.jdn }));
  }
  let best = null;
  for (const it of items) {
    const diff = it.jdn - todayJdn;
    if (diff >= 0 && (!best || diff < best.diff)) best = { ...it, diff };
  }
  return best;
}

export function getTimeInZone(tz = 'Africa/Addis_Ababa') {
  const now = new Date();
  const parts = new Intl.DateTimeFormat('en-US', {
    timeZone: tz,
    year: 'numeric', month: 'numeric', day: 'numeric',
    hour: 'numeric', minute: 'numeric', second: 'numeric',
    hourCycle: 'h23'
  }).formatToParts(now);
  const m = {};
  for (const p of parts) if (p.type !== 'literal') m[p.type] = Number(p.value);
  return { ...m, ms: now.getMilliseconds() };
}

export const getEthHour12 = (h24) => ((h24 + 6) % 12) || 12;
export function getEthPeriod(h24) {
  if (h24 >= 6 && h24 < 12) return 'ጠዋት';
  if (h24 >= 12 && h24 < 15) return 'ቀን';
  if (h24 >= 15 && h24 < 18) return 'ከሰዓት';
  if (h24 >= 18 && h24 < 24) return 'ማታ';
  return 'ሌሊት';
}

// Sunrise / Sunset for a Gregorian date in UTC+3 (EAT) using solar approximation
export function getSunTimesEAT(year, month, day, lat, lon) {
  const start = Date.UTC(year, 0, 0);
  const curr = Date.UTC(year, month - 1, day);
  const doy = Math.floor((curr - start) / 86400000);
  const rad = Math.PI / 180;
  const gamma = (2 * Math.PI / 365) * (doy - 1);
  const eqtime = 229.18 * (0.000075 + 0.001868 * Math.cos(gamma) - 0.032077 * Math.sin(gamma)
    - 0.014615 * Math.cos(2 * gamma) - 0.040849 * Math.sin(2 * gamma));
  const decl = 0.006918 - 0.399912 * Math.cos(gamma) + 0.070257 * Math.sin(gamma)
    - 0.006758 * Math.cos(2 * gamma) + 0.000907 * Math.sin(2 * gamma)
    - 0.002697 * Math.cos(3 * gamma) + 0.00148 * Math.sin(3 * gamma);
  const haRad = Math.acos(Math.max(-1, Math.min(1,
    Math.cos(90.833 * rad) / (Math.cos(lat * rad) * Math.cos(decl)) - Math.tan(lat * rad) * Math.tan(decl)
  )));
  const haDeg = haRad / rad;
  const tzOffset = 180; // UTC+3 in minutes
  const sunriseMin = 720 - 4 * (lon + haDeg) - eqtime + tzOffset;
  const sunsetMin = 720 - 4 * (lon - haDeg) - eqtime + tzOffset;
  const fmt = (mins) => {
    const t = mod(Math.round(mins), 1440);
    const h24 = Math.floor(t / 60), mi = t % 60;
    return { h24, mi, ethH: getEthHour12(h24), period: getEthPeriod(h24) };
  };
  return { sunrise: fmt(sunriseMin), sunset: fmt(sunsetMin) };
}

// Generate RFC 5545 .ics file content for Ethiopian holidays and/or personal events
export function buildICS(items, calName = 'Ethiopian Orthodox Calendar') {
  const esc = (s) => String(s).replace(/[,;\\]/g, '\\$&').replace(/\n/g, '\\n');
  const dStr = (g) => `${g.year}${String(g.month).padStart(2, '0')}${String(g.day).padStart(2, '0')}`;
  const lines = [
    'BEGIN:VCALENDAR',
    'VERSION:2.0',
    'PRODID:-//EthiopianOrthodoxCalendar//AM',
    `X-WR-CALNAME:${esc(calName)}`
  ];
  items.forEach((it, idx) => {
    const g = jdnToGreg(it.jdn);
    const gNext = jdnToGreg(it.jdn + 1);
    lines.push(
      'BEGIN:VEVENT',
      `UID:eth-${it.jdn}-${idx}@orthodoxclock.app`,
      `DTSTART;VALUE=DATE:${dStr(g)}`,
      `DTEND;VALUE=DATE:${dStr(gNext)}`,
      `SUMMARY:${esc(it.title)}`,
      `DESCRIPTION:${esc(it.desc || '')}`,
      'END:VEVENT'
    );
  });
  lines.push('END:VCALENDAR');
  return lines.join('\r\n');
}

export function downloadTextFile(filename, content, mime = 'text/calendar;charset=utf-8') {
  const blob = new Blob([content], { type: mime });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}

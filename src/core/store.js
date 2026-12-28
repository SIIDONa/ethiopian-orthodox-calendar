// Lightweight persistent state using localStorage

const SETTINGS_KEY = 'eth_ortho_settings_v1';
const EVENTS_KEY = 'eth_ortho_events_v1';

const defaultSettings = {
  useGeez: false,
  showEnglish: false,
  theme: 'auto', // 'auto' | 'light' | 'dark'
  cityId: 'addis'
};

export function loadSettings() {
  try {
    return { ...defaultSettings, ...JSON.parse(localStorage.getItem(SETTINGS_KEY) || '{}') };
  } catch {
    return { ...defaultSettings };
  }
}

export function saveSettings(s) {
  try { localStorage.setItem(SETTINGS_KEY, JSON.stringify(s)); } catch {}
}

export function applyTheme(theme) {
  if (theme === 'auto') document.documentElement.removeAttribute('data-theme');
  else document.documentElement.setAttribute('data-theme', theme);
}

export function loadEvents() {
  try {
    const arr = JSON.parse(localStorage.getItem(EVENTS_KEY) || '[]');
    return Array.isArray(arr) ? arr : [];
  } catch {
    return [];
  }
}

export function saveEvents(events) {
  try { localStorage.setItem(EVENTS_KEY, JSON.stringify(events)); } catch {}
}

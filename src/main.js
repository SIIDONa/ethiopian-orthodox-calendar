import './styles/app.css';
import { applyTheme, loadEvents, loadSettings, saveEvents, saveSettings } from './core/store.js';
import { renderHome } from './pages/home.js';
import { renderCalendar } from './pages/calendar.js';
import { renderConverter } from './pages/converter.js';
import { renderTools } from './pages/tools.js';
import { renderSettings } from './pages/settings.js';

const container = document.getElementById('pageContainer');
const sheetBackdrop = document.getElementById('sheetBackdrop');
const sheetPanel = document.getElementById('sheetPanel');

let settings = loadSettings();
let events = loadEvents();
applyTheme(settings.theme);

const state = {};
let activePage = 'home';
let cleanupFn = null;

function openSheet(html) {
  sheetPanel.innerHTML = html;
  sheetBackdrop.classList.remove('hidden');
}

function closeSheet() {
  sheetBackdrop.classList.add('hidden');
  sheetPanel.innerHTML = '';
}

sheetBackdrop.addEventListener('click', (e) => {
  if (e.target === sheetBackdrop) closeSheet();
});

const routes = {
  home: renderHome,
  calendar: renderCalendar,
  converter: renderConverter,
  tools: renderTools,
  settings: renderSettings
};

function navigate(page) {
  if (!routes[page]) page = 'home';
  if (typeof cleanupFn === 'function') { cleanupFn(); cleanupFn = null; }
  activePage = page;
  closeSheet();

  document.querySelectorAll('.nav-item').forEach(btn => {
    if (btn.dataset.page === page) btn.setAttribute('aria-current', 'page');
    else btn.removeAttribute('aria-current');
  });

  const ctx = {
    settings,
    events,
    state,
    openSheet,
    closeSheet,
    updateSettings(patch) {
      settings = { ...settings, ...patch };
      saveSettings(settings);
      applyTheme(settings.theme);
    },
    saveAllEvents(next) {
      events = next;
      saveEvents(events);
    },
    addEventOnDate(year, month, day) {
      state.toolsSub = 'events';
      state.prefillEvent = { year, month, day };
      navigate('tools');
    }
  };

  cleanupFn = routes[page](container, ctx) || null;
  window.scrollTo({ top: 0, behavior: 'instant' });
}

document.querySelectorAll('.nav-item').forEach(btn => {
  btn.addEventListener('click', () => navigate(btn.dataset.page));
});

// Register offline PWA service worker when running over http(s)
if ('serviceWorker' in navigator && /^https?:$/.test(location.protocol)) {
  navigator.serviceWorker.register('./sw.js').catch(() => {});
}

navigate(activePage);

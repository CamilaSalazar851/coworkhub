// Frontend de CoWorkHub: HTML, CSS y JavaScript puro
const $ = (id) => document.getElementById(id);
const state = { token: sessionStorage.getItem('token'), profile: null };
const isStaff = () => state.profile && state.profile.role !== 'MEMBER';

// Crea elementos sin usar innerHTML (evita inyectar HTML)
function el(tag, props = {}, ...children) {
  const node = Object.assign(document.createElement(tag), props);
  children.forEach((c) => node.append(c));
  return node;
}

function toast(message, ok = false) {
  const t = $('toast');
  t.textContent = message;
  t.className = ok ? 'ok' : '';
  t.hidden = false;
  setTimeout(() => (t.hidden = true), 4000);
}

async function api(path, options = {}) {
  const headers = { 'Content-Type': 'application/json' };
  if (state.token) headers.Authorization = 'Bearer ' + state.token;
  const res = await fetch(path, { ...options, headers });
  const text = await res.text();
  const data = text ? JSON.parse(text) : null;
  if (!res.ok) {
    if (res.status === 401 && state.token) logout();
    throw new Error((data && data.error) || 'Error ' + res.status);
  }
  return data;
}

const run = (fn) => async (...args) => {
  try { await fn(...args); } catch (e) { toast(e.message); }
};

// ---------- sesion ----------
async function showApp() {
  state.profile = await api('/auth/perfil');
  $('login-view').hidden = true;
  $('app-view').hidden = false;
  $('session').hidden = false;
  $('who').textContent = state.profile.username + ' (' + state.profile.role + ')';
  document.querySelectorAll('.staff').forEach((n) => (n.hidden = !isStaff()));
  const locations = await api('/api/sedes');
  $('b-location').replaceChildren(...locations.map((l) => el('option', { value: l.id, textContent: l.name })));
  const extras = await api('/api/servicios-adicionales');
  $('b-services').replaceChildren(...extras.map((s) =>
    el('label', {}, el('input', { type: 'checkbox', value: s.id }), s.name + ' ($' + s.unitPrice + ')')));
  $('b-date').value = new Date(Date.now() + 2 * 86400000).toISOString().slice(0, 10);
  openTab('book');
}

function logout() {
  sessionStorage.removeItem('token');
  state.token = null;
  state.profile = null;
  $('login-view').hidden = false;
  $('app-view').hidden = true;
  $('session').hidden = true;
}

$('login-form').addEventListener('submit', run(async (e) => {
  e.preventDefault();
  const body = JSON.stringify({ username: $('username').value, password: $('password').value });
  const { token } = await api('/auth/login', { method: 'POST', body });
  state.token = token;
  sessionStorage.setItem('token', token);
  await showApp();
}));
$('logout').addEventListener('click', logout);

// ---------- pestanas ----------
function openTab(name) {
  document.querySelectorAll('.tab').forEach((s) => (s.hidden = s.id !== 'tab-' + name));
  document.querySelectorAll('nav button').forEach((b) => b.classList.toggle('active', b.dataset.tab === name));
  if (name === 'bookings') run(loadBookings)();
  if (name === 'members') run(loadMembers)();
}
document.querySelectorAll('nav button').forEach((b) => b.addEventListener('click', () => openTab(b.dataset.tab)));

// ---------- reservar ----------
$('b-search').addEventListener('click', run(async () => {
  const q = new URLSearchParams({
    sedeId: $('b-location').value, fecha: $('b-date').value,
    horaInicio: $('b-start').value, horaFin: $('b-end').value, capacidadMinima: $('b-people').value,
  });
  const rooms = await api('/api/disponibilidad?' + q);
  if (!rooms.length) return $('b-results').replaceChildren(el('p', { textContent: 'No hay salas libres en ese horario.' }));
  const rows = rooms.map((r) => el('tr', {},
    el('td', { textContent: r.name }), el('td', { textContent: r.type }),
    el('td', { textContent: r.capacity + ' personas' }), el('td', { textContent: '$' + r.hourlyRate + '/h' }),
    el('td', {}, el('button', { textContent: 'Reservar', onclick: run(() => book(r.id)) }))));
  $('b-results').replaceChildren(el('table', {}, ...rows));
}));

async function book(roomId) {
  const memberId = isStaff() ? Number($('b-member').value) : state.profile.memberId;
  const services = [...document.querySelectorAll('#b-services input:checked')]
    .map((c) => ({ serviceId: Number(c.value), quantity: 1 }));
  const day = $('b-date').value;
  const b = await api('/api/reservas', { method: 'POST', body: JSON.stringify({
    roomId, memberId, attendees: Number($('b-people').value), services,
    startTime: day + 'T' + $('b-start').value + ':00', endTime: day + 'T' + $('b-end').value + ':00' }) });
  toast('Reserva creada. Total: $' + b.totalCost, true);
  $('b-results').replaceChildren();
}

// ---------- reservas ----------
async function loadBookings() {
  const query = isStaff() ? '' : '?miembroId=' + state.profile.memberId;
  const list = await api('/api/reservas' + query);
  const act = (label, path, secondary) => (id) =>
    el('button', { textContent: label, className: secondary ? 'secondary' : '', onclick: run(async () => {
      await api('/api/reservas/' + id + path, { method: 'POST' });
      toast(label + ': listo', true);
      await loadBookings();
    }) });
  const rows = list.map((b) => el('tr', {},
    el('td', { textContent: b.id }), el('td', { textContent: 'Sala ' + b.roomId }),
    el('td', { textContent: b.startTime.replace('T', ' ').slice(0, 16) }),
    el('td', { textContent: b.status }), el('td', { textContent: '$' + b.totalCost }),
    el('td', {},
      ...(['PENDING', 'CONFIRMED'].includes(b.status) ? [act('Cancelar', '/cancelar', true)(b.id)] : []),
      ...(isStaff() && b.status === 'PENDING' ? [act('Confirmar', '/confirmar')(b.id)] : []),
      ...(isStaff() && b.status === 'CONFIRMED' ? [act('Completar', '/completar')(b.id)] : []))));
  $('bk-list').replaceChildren(el('table', {},
    el('tr', {}, ...['#', 'Sala', 'Inicio', 'Estado', 'Total', ''].map((h) => el('th', { textContent: h }))), ...rows));
}

// ---------- miembros (personal) ----------
async function loadMembers() {
  const list = await api('/api/miembros');
  const plans = await api('/api/planes');
  $('m-plan').replaceChildren(...plans.map((p) => el('option', { value: p.id, textContent: p.name })));
  const btn = (label, fn) => el('button', { textContent: label, className: 'secondary', onclick: run(fn) });
  const rows = list.map((m) => el('tr', {},
    el('td', { textContent: m.id }), el('td', { textContent: m.fullName }), el('td', { textContent: m.email }),
    el('td', { textContent: m.status }),
    el('td', {},
      btn(m.status === 'ACTIVE' ? 'Suspender' : 'Activar', async () => {
        await api('/api/miembros/' + m.id + (m.status === 'ACTIVE' ? '/suspender' : '/activar'), { method: 'PATCH' });
        await loadMembers();
      }),
      btn('Consumo', async () => {
        const mes = new Date().toISOString().slice(0, 7);
        const c = await api('/api/miembros/' + m.id + '/consumo?mes=' + mes);
        $('m-consumption').textContent = m.fullName + ' (' + mes + '): usadas ' + c.usedHours + ' h, restantes '
          + c.remainingHours + ' h, excedentes ' + c.extraHours + ' h';
      }))));
  $('m-list').replaceChildren(el('table', {},
    el('tr', {}, ...['Id', 'Nombre', 'Email', 'Estado', ''].map((h) => el('th', { textContent: h }))), ...rows));
}

$('m-form').addEventListener('submit', run(async (e) => {
  e.preventDefault();
  const data = Object.fromEntries(new FormData(e.target));
  data.planId = Number(data.planId);
  await api('/api/miembros', { method: 'POST', body: JSON.stringify(data) });
  e.target.reset();
  toast('Miembro creado', true);
  await loadMembers();
}));

if (state.token) run(showApp)();

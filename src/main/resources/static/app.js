'use strict';

// ---------- settings ----------
const CURRENCY = 'USD';
const TOKEN_KEY = 'billtracker.token';

const money = new Intl.NumberFormat(undefined, { style: 'currency', currency: CURRENCY });

const STATUS_LABEL = {
  OVERDUE: 'Overdue',
  DUE_TODAY: 'Due today',
  DUE_SOON: 'Due soon',
  UPCOMING: 'Upcoming',
};

const REPEAT_LABEL = {
  NONE: 'One time',
  WEEKLY: 'Weekly',
  MONTHLY: 'Monthly',
  QUARTERLY: 'Every 3 months',
  YEARLY: 'Yearly',
};

// ---------- state ----------
let token = loadToken();
let bills = [];
let authMode = 'login'; // 'login' or 'register'

const app = document.getElementById('app');
const toastEl = document.getElementById('toast');
const dialog = document.getElementById('bill-dialog');
const billForm = document.getElementById('bill-form');
const billError = document.getElementById('bill-error');

// ---------- token storage ----------
// localStorage keeps you logged in after closing the page. Trade-off: any script on the page
// can read it, which is why this app never puts user text into the page as HTML (see el()).
function loadToken() {
  try {
    return localStorage.getItem(TOKEN_KEY);
  } catch (e) {
    return null;
  }
}

function saveToken(value) {
  token = value;
  try {
    if (value) {
      localStorage.setItem(TOKEN_KEY, value);
    } else {
      localStorage.removeItem(TOKEN_KEY);
    }
  } catch (e) {
    // storage blocked (e.g. private mode): the app still works until the page is closed
  }
}

// ---------- talking to the API ----------
async function api(path, { method = 'GET', body, auth = true } = {}) {
  const headers = {};
  if (body) headers['Content-Type'] = 'application/json';
  if (auth && token) headers['Authorization'] = 'Bearer ' + token;

  let response;
  try {
    response = await fetch(path, { method, headers, body: body ? JSON.stringify(body) : undefined });
  } catch (e) {
    throw new Error('Cannot reach the server. Is it running?');
  }

  if (response.status === 401 && auth) {
    logout(); // the token expired or is invalid
    throw new Error('Please log in again.');
  }
  if (response.status === 204) return null;

  let data = null;
  try {
    data = await response.json();
  } catch (e) {
    // no JSON body
  }
  if (!response.ok) throw new Error(errorMessage(data, response.status));
  return data;
}

// The API sends errors as { detail, errors: { field: message } }
function errorMessage(data, status) {
  if (data && data.errors) {
    return Object.entries(data.errors).map(([field, message]) => field + ': ' + message).join('; ');
  }
  if (data && data.detail) return data.detail;
  return 'Something went wrong (' + status + ').';
}

// ---------- tiny helpers ----------
// Builds an element safely. Text goes in as plain text, never as HTML,
// so a bill called "<script>..." can't run anything.
function el(tag, props = {}, ...children) {
  const node = document.createElement(tag);
  for (const [key, value] of Object.entries(props)) {
    if (key === 'class') node.className = value;
    else if (key === 'text') node.textContent = value;
    else if (key.startsWith('on')) node.addEventListener(key.slice(2), value);
    else node.setAttribute(key, value);
  }
  for (const child of children) {
    if (child) node.append(child);
  }
  return node;
}

function field(labelText, input) {
  return el('div', {}, el('label', { for: input.id, text: labelText }), input);
}

function formatDate(iso) {
  // Build the date from its parts: new Date("2027-01-31") would be read as UTC and can show the day before.
  const [year, month, day] = iso.split('-').map(Number);
  return new Date(year, month - 1, day).toLocaleDateString(undefined, {
    month: 'short', day: 'numeric', year: 'numeric',
  });
}

function toIsoDate(date) {
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return date.getFullYear() + '-' + month + '-' + day;
}

let toastTimer;
function toast(message) {
  toastEl.textContent = message;
  toastEl.classList.add('show');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => toastEl.classList.remove('show'), 3500);
}

// ---------- screens ----------
function render() {
  if (token) renderBills();
  else renderAuth();
}

function renderAuth() {
  const isLogin = authMode === 'login';

  const email = el('input', { id: 'email', type: 'email', required: '', autocomplete: 'email', inputmode: 'email' });
  const password = el('input', {
    id: 'password', type: 'password', required: '',
    minlength: isLogin ? '1' : '8',
    autocomplete: isLogin ? 'current-password' : 'new-password',
  });
  const error = el('p', { class: 'form-error', role: 'alert' });
  const submit = el('button', { type: 'submit', class: 'btn primary', text: isLogin ? 'Log in' : 'Create account' });

  const form = el('form', {
    class: 'card auth-card',
    onsubmit: async (event) => {
      event.preventDefault();
      error.textContent = '';
      submit.disabled = true;
      try {
        const credentials = { email: email.value, password: password.value };
        if (!isLogin) {
          await api('/api/auth/register', { method: 'POST', body: credentials, auth: false });
        }
        const result = await api('/api/auth/login', { method: 'POST', body: credentials, auth: false });
        saveToken(result.token);
        await refresh();
      } catch (err) {
        error.textContent = err.message;
        submit.disabled = false;
      }
    },
  },
    el('h1', { text: 'Bill Tracker' }),
    el('p', {
      class: 'muted',
      text: isLogin ? 'Log in to see your bills.' : 'Create an account. The password needs at least 8 characters.',
    }),
    field('Email', email),
    field('Password', password),
    error,
    submit,
    el('button', {
      type: 'button', class: 'link',
      text: isLogin ? 'Need an account? Register' : 'Have an account? Log in',
      onclick: () => { authMode = isLogin ? 'register' : 'login'; render(); },
    }),
  );

  app.replaceChildren(el('div', { class: 'auth-wrap' }, form));
}

function renderBills() {
  const needsAttention = bills.filter((b) => ['OVERDUE', 'DUE_TODAY', 'DUE_SOON'].includes(b.status));
  // add up in cents (whole numbers) to avoid floating point rounding
  const cents = needsAttention.reduce((sum, b) => sum + Math.round(b.amount * 100), 0);

  const header = el('header', { class: 'top' },
    el('h1', { text: 'My bills' }),
    el('button', { class: 'btn ghost small', text: 'Log out', onclick: logout }),
  );

  const summary = el('section', { class: 'card summary' },
    el('p', { class: 'muted', text: 'Needs attention (overdue or due within 7 days)' }),
    el('p', { class: 'big', text: money.format(cents / 100) }),
    el('p', {
      class: 'muted',
      text: needsAttention.length + (needsAttention.length === 1 ? ' bill' : ' bills'),
    }),
  );

  const list = bills.length === 0
    ? el('div', { class: 'card empty' },
        el('p', { text: 'No bills yet.' }),
        el('p', { class: 'muted', text: 'Tap + to add your first one.' }))
    : el('ul', { class: 'bill-list' }, ...bills.map(billCard));

  const addButton = el('button', { class: 'fab', 'aria-label': 'Add bill', text: '+', onclick: openDialog });

  app.replaceChildren(header, summary, list, addButton);
}

function billCard(bill) {
  const badgeClass = 'badge ' + bill.status.toLowerCase().replace('_', '-');

  return el('li', { class: 'card bill' },
    el('div', { class: 'bill-main' },
      el('h2', { text: bill.name }),
      el('p', { class: 'muted', text: formatDate(bill.dueDate) + ' \u00B7 ' + REPEAT_LABEL[bill.repeatRule] }),
      el('span', { class: badgeClass, text: STATUS_LABEL[bill.status] }),
    ),
    el('div', { class: 'bill-side' },
      el('p', { class: 'amount', text: money.format(bill.amount) }),
      el('div', { class: 'actions' },
        el('button', {
          class: 'btn primary small', text: 'Paid',
          onclick: (event) => payBill(bill, event.currentTarget),
        }),
        el('button', {
          class: 'btn ghost small', text: 'Delete', 'aria-label': 'Delete ' + bill.name,
          onclick: () => deleteBill(bill),
        }),
      ),
    ),
  );
}

// ---------- actions ----------
async function refresh() {
  try {
    bills = await api('/api/bills');
  } catch (err) {
    toast(err.message);
  }
  render();
}

async function payBill(bill, button) {
  button.disabled = true; // stops a double tap from paying twice
  try {
    const updated = await api('/api/bills/' + bill.id + '/pay', { method: 'POST' });
    toast(updated.active ? 'Paid. Next due ' + formatDate(updated.dueDate) + '.' : 'Paid. This bill is complete.');
    await refresh();
  } catch (err) {
    toast(err.message);
    button.disabled = false;
  }
}

async function deleteBill(bill) {
  if (!window.confirm('Delete "' + bill.name + '" and its payment history?')) return;
  try {
    await api('/api/bills/' + bill.id, { method: 'DELETE' });
    toast('Bill deleted.');
    await refresh();
  } catch (err) {
    toast(err.message);
  }
}

function logout() {
  saveToken(null);
  bills = [];
  authMode = 'login';
  render();
}

// ---------- add-bill sheet ----------
function openDialog() {
  billForm.reset();
  billError.textContent = '';
  const inOneWeek = new Date();
  inOneWeek.setDate(inOneWeek.getDate() + 7);
  document.getElementById('bill-due').value = toIsoDate(inOneWeek);
  dialog.showModal();
}

document.getElementById('bill-cancel').addEventListener('click', () => dialog.close());

billForm.addEventListener('submit', async (event) => {
  event.preventDefault();
  billError.textContent = '';
  const body = {
    name: document.getElementById('bill-name').value.trim(),
    amount: Number(document.getElementById('bill-amount').value),
    dueDate: document.getElementById('bill-due').value,
    repeatRule: document.getElementById('bill-repeat').value,
  };
  try {
    await api('/api/bills', { method: 'POST', body });
    dialog.close();
    toast('Bill added.');
    await refresh();
  } catch (err) {
    billError.textContent = err.message;
  }
});

// ---------- start ----------
if (token) {
  refresh();
} else {
  render();
}

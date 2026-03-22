// ── DATA STORE ────────────────────────────────────────────────────────────
const db = {
  users: [
    { userId: 1, username: 'demo', password: 'demo123', balance: 10000.00 }
  ],
  stocks: [
    { symbol: 'AAPL',  companyName: 'Apple Inc.',            price: 178.50, availableShares: 1000 },
    { symbol: 'GOOGL', companyName: 'Alphabet Inc.',         price: 140.25, availableShares: 500  },
    { symbol: 'MSFT',  companyName: 'Microsoft Corporation', price: 415.00, availableShares: 800  },
    { symbol: 'AMZN',  companyName: 'Amazon.com Inc.',       price: 185.75, availableShares: 600  },
    { symbol: 'TSLA',  companyName: 'Tesla Inc.',            price: 175.30, availableShares: 700  },
    { symbol: 'NFLX',  companyName: 'Netflix Inc.',          price: 630.00, availableShares: 300  },
  ],
  portfolios: { 1: {} },   // userId -> { symbol: qty }
  transactions: [],
  nextUserId: 2,
  nextTxId: 1
};

// Stock change indicators (simulated)
const stockChanges = {
  AAPL: +1.24, GOOGL: -0.87, MSFT: +2.10, AMZN: -1.35, TSLA: +3.45, NFLX: -0.62
};

let currentUser = null;
let tradeStock   = null;
let tradeMode    = 'buy';

// ── AUTH ──────────────────────────────────────────────────────────────────
function switchTab(tab) {
  document.querySelectorAll('.tab-btn').forEach((b, i) => {
    b.classList.toggle('active', (i === 0 && tab === 'login') || (i === 1 && tab === 'register'));
  });
  document.getElementById('login-form').classList.toggle('hidden', tab !== 'login');
  document.getElementById('register-form').classList.toggle('hidden', tab !== 'register');
}

function handleLogin(e) {
  e.preventDefault();
  const username = document.getElementById('login-user').value.trim();
  const password = document.getElementById('login-pass').value;
  const errEl    = document.getElementById('login-error');

  const user = db.users.find(u => u.username === username && u.password === password);
  if (!user) {
    showFormError(errEl, 'Invalid username or password.');
    return;
  }
  errEl.classList.add('hidden');
  currentUser = user;
  enterDashboard();
}

function handleRegister(e) {
  e.preventDefault();
  const username = document.getElementById('reg-user').value.trim();
  const password = document.getElementById('reg-pass').value;
  const pass2    = document.getElementById('reg-pass2').value;
  const balance  = parseFloat(document.getElementById('reg-balance').value);
  const errEl    = document.getElementById('reg-error');

  if (username.length < 3) { showFormError(errEl, 'Username must be at least 3 characters.'); return; }
  if (password.length < 4) { showFormError(errEl, 'Password must be at least 4 characters.'); return; }
  if (password !== pass2)  { showFormError(errEl, 'Passwords do not match.'); return; }
  if (isNaN(balance) || balance < 100) { showFormError(errEl, 'Minimum initial deposit is $100.'); return; }
  if (db.users.find(u => u.username === username)) { showFormError(errEl, 'Username already taken.'); return; }

  const newUser = { userId: db.nextUserId++, username, password, balance };
  db.users.push(newUser);
  db.portfolios[newUser.userId] = {};
  errEl.classList.add('hidden');
  currentUser = newUser;
  enterDashboard();
}

function showFormError(el, msg) {
  el.textContent = msg;
  el.classList.remove('hidden');
}

function handleLogout() {
  currentUser = null;
  document.getElementById('dashboard-screen').classList.add('hidden');
  document.getElementById('dashboard-screen').classList.remove('active');
  document.getElementById('auth-screen').classList.remove('hidden');
  document.getElementById('auth-screen').classList.add('active');
  document.getElementById('login-user').value = '';
  document.getElementById('login-pass').value = '';
  switchTab('login');
}

// ── DASHBOARD ─────────────────────────────────────────────────────────────
function enterDashboard() {
  document.getElementById('auth-screen').classList.remove('active');
  document.getElementById('auth-screen').classList.add('hidden');
  document.getElementById('dashboard-screen').classList.remove('hidden');
  document.getElementById('dashboard-screen').classList.add('active');
  document.getElementById('nav-username').textContent = currentUser.username;
  showSection('market');
  updateStatsBar();
}

function showSection(name) {
  document.querySelectorAll('.section').forEach(s => {
    s.classList.remove('active');
    s.classList.add('hidden');
  });
  document.querySelectorAll('.nav-btn').forEach((b, i) => {
    b.classList.toggle('active', ['market','portfolio','history'][i] === name);
  });
  const sec = document.getElementById('section-' + name);
  sec.classList.remove('hidden');
  sec.classList.add('active');

  if (name === 'market')    renderMarket();
  if (name === 'portfolio') renderPortfolio();
  if (name === 'history')   renderHistory();
}

function updateStatsBar() {
  const balance   = currentUser.balance;
  const portfolio = db.portfolios[currentUser.userId] || {};
  let portValue   = 0;
  let holdings    = 0;

  for (const [sym, qty] of Object.entries(portfolio)) {
    const stock = db.stocks.find(s => s.symbol === sym);
    if (stock && qty > 0) { portValue += stock.price * qty; holdings++; }
  }

  const total = balance + portValue;
  document.getElementById('nav-balance-val').textContent = fmt(balance);
  document.getElementById('stat-balance').textContent    = fmt(balance);
  document.getElementById('stat-portfolio').textContent  = fmt(portValue);
  document.getElementById('stat-total').textContent      = fmt(total);
  document.getElementById('stat-holdings').textContent   = holdings + ' stock' + (holdings !== 1 ? 's' : '');
}

// ── MARKET ────────────────────────────────────────────────────────────────
function renderMarket() {
  const grid = document.getElementById('stocks-grid');
  grid.innerHTML = db.stocks.map(stock => {
    const chg    = stockChanges[stock.symbol] || 0;
    const isUp   = chg >= 0;
    const chgStr = (isUp ? '+' : '') + chg.toFixed(2) + '%';
    return `
    <div class="stock-card" onclick="openTradeModal('${stock.symbol}')">
      <div class="stock-top">
        <div class="stock-symbol">${stock.symbol}</div>
        <div class="stock-badge ${isUp ? 'badge-up' : 'badge-down'}">${chgStr}</div>
      </div>
      <div class="stock-company">${stock.companyName}</div>
      <div class="stock-price">${fmt(stock.price)}</div>
      <div class="stock-meta">
        <span>Available: <strong>${stock.availableShares.toLocaleString()}</strong></span>
        <span>You own: <strong>${getOwned(stock.symbol)}</strong></span>
      </div>
      <button class="trade-btn">Trade Now →</button>
    </div>`;
  }).join('');
}

function getOwned(symbol) {
  const p = db.portfolios[currentUser.userId] || {};
  return (p[symbol] || 0);
}

// ── PORTFOLIO ─────────────────────────────────────────────────────────────
function renderPortfolio() {
  const container = document.getElementById('portfolio-content');
  const portfolio = db.portfolios[currentUser.userId] || {};
  const entries   = Object.entries(portfolio).filter(([, qty]) => qty > 0);

  if (entries.length === 0) {
    container.innerHTML = `
      <div class="table-wrap">
        <div class="empty-state">
          <div class="empty-icon">💼</div>
          <p>Your portfolio is empty. Head to the Market to buy your first stock.</p>
        </div>
      </div>`;
    return;
  }

  let total = 0;
  const rows = entries.map(([sym, qty]) => {
    const stock = db.stocks.find(s => s.symbol === sym);
    const value = stock ? stock.price * qty : 0;
    total += value;
    return `
    <tr>
      <td class="td-symbol">${sym}</td>
      <td>${stock ? stock.companyName : '-'}</td>
      <td>${qty}</td>
      <td>${stock ? fmt(stock.price) : '-'}</td>
      <td class="td-gold">${fmt(value)}</td>
      <td>
        <button class="trade-btn" style="width:auto;padding:6px 14px;" onclick="openTradeModal('${sym}')">Trade</button>
      </td>
    </tr>`;
  }).join('');

  container.innerHTML = `
    <div class="table-wrap">
      <table>
        <thead><tr>
          <th>Symbol</th><th>Company</th><th>Qty</th><th>Price</th><th>Market Value</th><th>Action</th>
        </tr></thead>
        <tbody>${rows}</tbody>
      </table>
      <div class="portfolio-total">
        <span>Total Portfolio Value:</span>
        <strong>${fmt(total)}</strong>
      </div>
    </div>`;
}

// ── HISTORY ───────────────────────────────────────────────────────────────
function renderHistory() {
  const container = document.getElementById('history-content');
  const txs = db.transactions.filter(t => t.userId === currentUser.userId).reverse();

  if (txs.length === 0) {
    container.innerHTML = `
      <div class="table-wrap">
        <div class="empty-state">
          <div class="empty-icon">📋</div>
          <p>No transactions yet. Start trading to see your history here.</p>
        </div>
      </div>`;
    return;
  }

  const rows = txs.map(t => `
    <tr>
      <td style="color:var(--text3);font-size:12px;">#${t.txId}</td>
      <td><span class="badge-${t.type.toLowerCase()}">${t.type}</span></td>
      <td class="td-symbol">${t.symbol}</td>
      <td>${t.quantity}</td>
      <td>${fmt(t.pricePerShare)}</td>
      <td class="${t.type === 'BUY' ? 'td-red' : 'td-green'}">${fmt(t.total)}</td>
      <td style="color:var(--text3);font-size:12px;">${t.timestamp}</td>
    </tr>`).join('');

  container.innerHTML = `
    <div class="table-wrap">
      <table>
        <thead><tr>
          <th>#</th><th>Type</th><th>Symbol</th><th>Qty</th><th>Price/Share</th><th>Total</th><th>Date</th>
        </tr></thead>
        <tbody>${rows}</tbody>
      </table>
    </div>`;
}

// ── TRADE MODAL ───────────────────────────────────────────────────────────
function openTradeModal(symbol) {
  tradeStock = db.stocks.find(s => s.symbol === symbol);
  if (!tradeStock) return;
  tradeMode = 'buy';

  document.getElementById('modal-symbol').textContent    = tradeStock.symbol;
  document.getElementById('modal-company').textContent   = tradeStock.companyName;
  document.getElementById('modal-price').textContent     = fmt(tradeStock.price);
  document.getElementById('modal-available').textContent = tradeStock.availableShares;
  document.getElementById('modal-owned').textContent     = getOwned(symbol) + ' shares';
  document.getElementById('trade-qty').value             = '';
  document.getElementById('trade-preview').textContent   = 'Enter a quantity to see the cost estimate.';
  document.getElementById('trade-error').classList.add('hidden');

  document.getElementById('tab-buy').classList.add('active');
  document.getElementById('tab-sell').classList.remove('active');
  document.getElementById('trade-submit-btn').textContent = 'Buy Shares';
  document.getElementById('trade-submit-btn').style.background = 'linear-gradient(135deg,#10b981,#059669)';

  document.getElementById('trade-modal').classList.remove('hidden');
}

function switchTradeTab(mode) {
  tradeMode = mode;
  document.getElementById('tab-buy').classList.toggle('active',  mode === 'buy');
  document.getElementById('tab-sell').classList.toggle('active', mode === 'sell');
  document.getElementById('trade-qty').value = '';
  document.getElementById('trade-preview').textContent = 'Enter a quantity to see the estimate.';
  document.getElementById('trade-error').classList.add('hidden');

  if (mode === 'buy') {
    document.getElementById('trade-submit-btn').textContent = 'Buy Shares';
    document.getElementById('trade-submit-btn').style.background = 'linear-gradient(135deg,#10b981,#059669)';
  } else {
    document.getElementById('trade-submit-btn').textContent = 'Sell Shares';
    document.getElementById('trade-submit-btn').style.background = 'linear-gradient(135deg,#ef4444,#dc2626)';
  }
}

function updateTradePreview() {
  const qty = parseInt(document.getElementById('trade-qty').value);
  const preview = document.getElementById('trade-preview');
  if (!qty || qty <= 0) { preview.textContent = 'Enter a quantity to see the estimate.'; return; }

  const total = qty * tradeStock.price;
  if (tradeMode === 'buy') {
    preview.innerHTML = `Buying <strong>${qty}</strong> shares × ${fmt(tradeStock.price)} = <strong style="color:var(--green)">${fmt(total)}</strong><br>
      Balance after: <strong>${fmt(currentUser.balance - total)}</strong>`;
  } else {
    preview.innerHTML = `Selling <strong>${qty}</strong> shares × ${fmt(tradeStock.price)} = <strong style="color:var(--green)">${fmt(total)}</strong><br>
      Balance after: <strong>${fmt(currentUser.balance + total)}</strong>`;
  }
}

function executeTrade() {
  const qty    = parseInt(document.getElementById('trade-qty').value);
  const errEl  = document.getElementById('trade-error');
  errEl.classList.add('hidden');

  if (!qty || qty <= 0) { showFormError(errEl, 'Please enter a valid quantity.'); return; }

  if (tradeMode === 'buy') {
    if (tradeStock.availableShares < qty) {
      showFormError(errEl, `Only ${tradeStock.availableShares} shares available.`); return;
    }
    const cost = tradeStock.price * qty;
    if (currentUser.balance < cost) {
      showFormError(errEl, `Insufficient funds. Need ${fmt(cost)}, have ${fmt(currentUser.balance)}.`); return;
    }
    currentUser.balance -= cost;
    tradeStock.availableShares -= qty;
    const p = db.portfolios[currentUser.userId];
    p[tradeStock.symbol] = (p[tradeStock.symbol] || 0) + qty;
    recordTx('BUY', qty);
    showToast(`Bought ${qty} shares of ${tradeStock.symbol} for ${fmt(cost)}`, 'success');
  } else {
    const owned = getOwned(tradeStock.symbol);
    if (owned < qty) { showFormError(errEl, `You only own ${owned} shares.`); return; }
    const proceeds = tradeStock.price * qty;
    currentUser.balance += proceeds;
    tradeStock.availableShares += qty;
    db.portfolios[currentUser.userId][tradeStock.symbol] -= qty;
    recordTx('SELL', qty);
    showToast(`Sold ${qty} shares of ${tradeStock.symbol} for ${fmt(proceeds)}`, 'success');
  }

  closeTradeModal();
  updateStatsBar();
}

function recordTx(type, qty) {
  const now = new Date();
  db.transactions.push({
    txId: db.nextTxId++,
    userId: currentUser.userId,
    symbol: tradeStock.symbol,
    type,
    quantity: qty,
    pricePerShare: tradeStock.price,
    total: tradeStock.price * qty,
    timestamp: now.toLocaleString()
  });
}

function closeTradeModal() {
  document.getElementById('trade-modal').classList.add('hidden');
}

function closeModal(e) {
  if (e.target === document.getElementById('trade-modal')) closeTradeModal();
}

// ── TOAST ─────────────────────────────────────────────────────────────────
function showToast(msg, type = 'success') {
  const t = document.getElementById('toast');
  t.textContent = (type === 'success' ? '✅ ' : '❌ ') + msg;
  t.className = 'toast ' + type;
  t.classList.remove('hidden');
  setTimeout(() => t.classList.add('hidden'), 3500);
}

// ── UTILS ─────────────────────────────────────────────────────────────────
function fmt(n) {
  return '$' + Number(n).toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

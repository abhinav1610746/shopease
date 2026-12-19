/* ShopEase Admin Console — Shares localStorage state (`shopease_web_state_v1`) live with the storefront */
(() => {
  const SEED = window.SHOPEASE_SEED;
  const STORE_KEY = 'shopease_web_state_v1';
  const ADMIN_SESSION_KEY = 'shopease_admin_logged_in';
  const ORDER_STATUSES = ['Placed', 'Confirmed', 'Shipped', 'Out for Delivery', 'Delivered', 'Cancelled', 'Return Requested'];

  const defaultState = () => ({
    users: [{ uid: 'demo-user-001', fullName: 'Rahul Sharma', email: 'demo@shopease.in', phone: '9876543210', password: 'shopease123' }],
    currentUid: null,
    products: JSON.parse(JSON.stringify(SEED.products)),
    categories: JSON.parse(JSON.stringify(SEED.categories)),
    coupons: JSON.parse(JSON.stringify(SEED.coupons)),
    reviews: JSON.parse(JSON.stringify(SEED.reviews)),
    cart: [],
    wishlist: [],
    addresses: [{
      id: 'addr-demo-1', userId: 'demo-user-001', fullName: 'Rahul Sharma', phone: '9876543210',
      line1: 'Flat 402, Sapphire Heights', line2: 'Sector 62, Near Tech Park',
      city: 'Noida', state: 'Uttar Pradesh', pincode: '201309', label: 'Home', isDefault: true
    }],
    orders: [{
      orderId: 'SE-2026-1042', userId: 'demo-user-001',
      items: [{ productId: 'el-01', productName: 'Sony WH-1000XM5 Wireless ANC Headphones', imageUrl: SEED.products[6].imageUrls[0], sellingPrice: 26990, originalPrice: 34990, quantity: 1 }],
      shippingAddress: { fullName: 'Rahul Sharma', phone: '9876543210', line1: 'Flat 402, Sapphire Heights', city: 'Noida', state: 'Uttar Pradesh', pincode: '201309' },
      subtotal: 26990, couponCode: 'WELCOME10', couponDiscount: 1000, deliveryCharge: 0, totalAmount: 25990,
      paymentMethod: 'UPI (Sandbox)', paymentStatus: 'Paid (Sandbox)', paymentRefId: 'UPI-SBX-849201',
      status: 'Delivered', placedAt: Date.now() - 5 * 86400000, estimatedDeliveryAt: Date.now() - 86400000
    }],
    settings: { storeName: 'ShopEase', freeDeliveryThreshold: 999, standardDeliveryFee: 49 },
    appliedCoupon: null
  });

  function loadState() {
    try {
      const raw = localStorage.getItem(STORE_KEY);
      if (raw) {
        const parsed = JSON.parse(raw);
        const base = defaultState();
        return Object.assign(base, parsed, {
          categories: parsed.categories && parsed.categories.length ? parsed.categories : base.categories,
          coupons: parsed.coupons && parsed.coupons.length ? parsed.coupons : base.coupons,
          settings: Object.assign(base.settings, parsed.settings || {})
        });
      }
    } catch (_) {}
    return defaultState();
  }

  let state = loadState();
  let tab = 'dashboard';
  let prodFilter = { q: '', cat: '', stock: '' };
  let orderFilter = { q: '', status: '' };

  function saveState() {
    try { localStorage.setItem(STORE_KEY, JSON.stringify(state)); } catch (_) {}
    updateSidebarBadges();
  }

  const inr = n => '₹' + Math.round(n || 0).toLocaleString('en-IN');
  const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  const fmtDate = ms => new Date(ms || Date.now()).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
  const discPct = p => p.originalPrice > p.sellingPrice ? Math.round(((p.originalPrice - p.sellingPrice) / p.originalPrice) * 100) : 0;

  function statusPill(status) {
    if (status === 'Delivered') return `<span class="pill pill-success">${esc(status)}</span>`;
    if (status === 'Cancelled') return `<span class="pill pill-danger">${esc(status)}</span>`;
    if (status === 'Return Requested') return `<span class="pill pill-warning">${esc(status)}</span>`;
    return `<span class="pill pill-info">${esc(status)}</span>`;
  }

  function toast(msg) {
    const el = document.getElementById('toast');
    el.textContent = msg;
    el.classList.add('show');
    clearTimeout(toast._t);
    toast._t = setTimeout(() => el.classList.remove('show'), 2600);
  }

  function updateSidebarBadges() {
    document.getElementById('sbProductCount').textContent = state.products.length;
    const activeOrders = state.orders.filter(o => o.status !== 'Delivered' && o.status !== 'Cancelled').length;
    document.getElementById('sbOrderCount').textContent = state.orders.length;
    document.getElementById('sbOrderCount').title = `${activeOrders} active`;
    const retCount = state.orders.filter(o => o.status === 'Return Requested').length;
    const retEl = document.getElementById('sbReturnCount');
    retEl.hidden = retCount === 0;
    retEl.textContent = retCount;
    const sync = document.getElementById('syncBadge');
    sync.textContent = window.SHOPEASE_FIREBASE_CONFIG?.enabled ? '● Cloud Mode (Firebase)' : '● Live Local Sync';
  }

  function openModal(title, bodyHtml) {
    document.getElementById('modalCard').innerHTML = `
      <div class="modal-head">
        <h3>${esc(title)}</h3>
        <button type="button" class="modal-close" id="btnCloseModal" aria-label="Close">×</button>
      </div>
      ${bodyHtml}`;
    document.getElementById('modalBackdrop').hidden = false;
    document.getElementById('btnCloseModal').onclick = closeModal;
  }
  function closeModal() { document.getElementById('modalBackdrop').hidden = true; }

  const TAB_META = {
    dashboard: ['Dashboard', 'Live snapshot of ShopEase store performance & alerts'],
    products: ['Product Catalog', 'Add, edit, price, and manage inventory synced to storefront'],
    categories: ['Categories', 'Organize product departments & storefront visuals'],
    orders: ['Order Management', 'Track fulfillment, update statuses, and inspect invoices'],
    customers: ['Customers', 'Registered ShopEase users and lifetime spend'],
    returns: ['Returns & Refunds', 'Approve or resolve customer return requests'],
    coupons: ['Coupons & Offers', 'Create discount codes and toggle live availability'],
    reviews: ['Ratings & Reviews', 'Monitor and moderate customer product reviews'],
    settings: ['Store Settings', 'Delivery policy, Firebase status, backup & demo reset']
  };

  function switchTab(next) {
    tab = next;
    state = loadState(); // Always pick up any new customer orders/users placed in another tab!
    document.querySelectorAll('.side-link').forEach(b => b.classList.toggle('active', b.dataset.tab === tab));
    const [title, sub] = TAB_META[tab] || ['Admin', ''];
    document.getElementById('pageTitle').textContent = title;
    document.getElementById('pageSub').textContent = sub;
    document.getElementById('sidebar').classList.remove('open');
    render();
    updateSidebarBadges();
  }

  function render() {
    const root = document.getElementById('adminRoot');
    if (tab === 'dashboard') root.innerHTML = renderDashboard();
    else if (tab === 'products') root.innerHTML = renderProducts();
    else if (tab === 'categories') root.innerHTML = renderCategories();
    else if (tab === 'orders') root.innerHTML = renderOrders();
    else if (tab === 'customers') root.innerHTML = renderCustomers();
    else if (tab === 'returns') root.innerHTML = renderReturns();
    else if (tab === 'coupons') root.innerHTML = renderCoupons();
    else if (tab === 'reviews') root.innerHTML = renderReviews();
    else if (tab === 'settings') root.innerHTML = renderSettings();
    bindEvents(root);
  }

  /* ================= DASHBOARD ================= */
  function renderDashboard() {
    const nonCancelled = state.orders.filter(o => o.status !== 'Cancelled');
    const revenue = nonCancelled.reduce((s, o) => s + (o.totalAmount || 0), 0);
    const lowStock = state.products.filter(p => p.stock > 0 && p.stock <= 10);
    const outStock = state.products.filter(p => p.stock <= 0);
    const pendingReturns = state.orders.filter(o => o.status === 'Return Requested').length;

    // 7-day synthetic baseline + real order revenue mapped to today
    const days = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Today'];
    const baseVals = [18400, 24200, 19800, 31500, 28900, 42100, Math.max(12000, revenue)];
    const maxBar = Math.max(...baseVals, 1);

    // Category breakdown
    const catCounts = state.categories.map(c => ({
      name: c.name,
      count: state.products.filter(p => p.categoryId === c.id).length,
      value: state.products.filter(p => p.categoryId === c.id).reduce((s, p) => s + p.sellingPrice * Math.min(p.stock, 5), 0)
    }));
    const maxCatCount = Math.max(...catCounts.map(c => c.count), 1);

    return `
      <div class="kpi-grid">
        <div class="kpi-card">
          <div>
            <div class="kpi-label">Total Revenue</div>
            <div class="kpi-val">${inr(revenue)}</div>
            <div class="kpi-delta up">↑ ${nonCancelled.length} valid orders</div>
          </div>
          <div class="kpi-icon" style="background:var(--primary-soft);color:var(--primary)">₹</div>
        </div>
        <div class="kpi-card">
          <div>
            <div class="kpi-label">Total Orders</div>
            <div class="kpi-val">${state.orders.length}</div>
            <div class="kpi-delta up">${state.orders.filter(o => o.status === 'Delivered').length} delivered • ${pendingReturns} returns</div>
          </div>
          <div class="kpi-icon" style="background:var(--info-bg);color:var(--info)">📦</div>
        </div>
        <div class="kpi-card">
          <div>
            <div class="kpi-label">Catalog Products</div>
            <div class="kpi-val">${state.products.length}</div>
            <div class="kpi-delta ${lowStock.length || outStock.length ? 'warn' : 'up'}">${lowStock.length} low stock • ${outStock.length} out</div>
          </div>
          <div class="kpi-icon" style="background:var(--success-bg);color:var(--success)">🛍️</div>
        </div>
        <div class="kpi-card">
          <div>
            <div class="kpi-label">Registered Customers</div>
            <div class="kpi-val">${state.users.length}</div>
            <div class="kpi-delta up">${state.reviews.length} customer reviews</div>
          </div>
          <div class="kpi-icon" style="background:var(--warning-bg);color:var(--warning)">👥</div>
        </div>
      </div>

      <div class="grid-2">
        <div class="panel">
          <div class="panel-head"><h3>Weekly Revenue Trend</h3><span class="pill pill-indigo">Last 7 Days</span></div>
          <div class="bar-chart">
            ${days.map((d, i) => `
              <div class="bar-col">
                <div class="bar-val">${Math.round(baseVals[i] / 1000)}k</div>
                <div class="bar-fill" style="height:${Math.max(12, Math.round((baseVals[i] / maxBar) * 140))}px"></div>
                <div class="bar-lbl">${d}</div>
              </div>`).join('')}
          </div>
        </div>
        <div class="panel">
          <div class="panel-head"><h3>Catalog by Category</h3><button class="link-btn" data-go-tab="categories" type="button">Manage →</button></div>
          ${catCounts.map(c => `
            <div class="cat-meter">
              <div class="cat-meter-top"><span>${esc(c.name)}</span><span>${c.count} products</span></div>
              <div class="meter-track"><div class="meter-fill" style="width:${Math.round((c.count / maxCatCount) * 100)}%"></div></div>
            </div>`).join('')}
        </div>
      </div>

      <div class="grid-equal">
        <div class="panel">
          <div class="panel-head"><h3>Recent Orders</h3><button class="link-btn" data-go-tab="orders" type="button">View All →</button></div>
          <div class="table-wrap">
            <table>
              <thead><tr><th>Order ID</th><th>Customer</th><th>Total</th><th>Status</th></tr></thead>
              <tbody>
                ${state.orders.slice(0, 5).map(o => `
                  <tr>
                    <td><strong>#${esc(o.orderId)}</strong></td>
                    <td>${esc(o.shippingAddress?.fullName || 'Guest')}</td>
                    <td><strong>${inr(o.totalAmount)}</strong></td>
                    <td>${statusPill(o.status)}</td>
                  </tr>`).join('') || '<tr><td colspan="4" class="empty-state">No orders yet.</td></tr>'}
              </tbody>
            </table>
          </div>
        </div>
        <div class="panel">
          <div class="panel-head"><h3>Low Stock Alerts (≤10)</h3><button class="link-btn" data-go-tab="products" type="button">Restock →</button></div>
          <div class="table-wrap">
            <table>
              <thead><tr><th>Product</th><th>Stock</th><th>Action</th></tr></thead>
              <tbody>
                ${[...outStock, ...lowStock].slice(0, 5).map(p => `
                  <tr>
                    <td><strong>${esc(p.name)}</strong><br/><span style="font-size:11px;color:var(--text-3)">${esc(p.brand)}</span></td>
                    <td><span class="pill ${p.stock === 0 ? 'pill-danger' : 'pill-warning'}">${p.stock} left</span></td>
                    <td><button class="btn btn-outline btn-xs" data-restock="${p.id}" type="button">+10</button></td>
                  </tr>`).join('') || '<tr><td colspan="3" class="empty-state">All products are well-stocked!</td></tr>'}
              </tbody>
            </table>
          </div>
        </div>
      </div>`;
  }

  /* ================= PRODUCTS ================= */
  function renderProducts() {
    const q = prodFilter.q.trim().toLowerCase();
    const list = state.products.filter(p => {
      if (prodFilter.cat && p.categoryId !== prodFilter.cat) return false;
      if (prodFilter.stock === 'low' && p.stock > 10) return false;
      if (prodFilter.stock === 'out' && p.stock > 0) return false;
      if (q && !(p.name.toLowerCase().includes(q) || p.brand.toLowerCase().includes(q) || p.id.toLowerCase().includes(q))) return false;
      return true;
    });

    return `
      <div class="panel">
        <div class="toolbar">
          <input class="search-input" id="prodSearch" placeholder="Search by name, brand, or ID..." value="${esc(prodFilter.q)}" />
          <select class="select-input" id="prodCatFilter">
            <option value="">All Categories</option>
            ${state.categories.map(c => `<option value="${c.id}" ${prodFilter.cat === c.id ? 'selected' : ''}>${esc(c.name)}</option>`).join('')}
          </select>
          <select class="select-input" id="prodStockFilter">
            <option value="">All Stock</option>
            <option value="low" ${prodFilter.stock === 'low' ? 'selected' : ''}>Low Stock (≤10)</option>
            <option value="out" ${prodFilter.stock === 'out' ? 'selected' : ''}>Out of Stock</option>
          </select>
          <button type="button" class="btn btn-primary btn-sm" id="btnAddProduct">+ New Product</button>
        </div>
        <div class="table-wrap">
          <table>
            <thead>
              <tr><th>Product</th><th>Category</th><th>Price / MRP</th><th>Stock</th><th>Flags</th><th>Actions</th></tr>
            </thead>
            <tbody>
              ${list.map(p => `
                <tr>
                  <td>
                    <div class="prod-cell">
                      <img src="${esc(p.imageUrls?.[0] || '')}" alt="" />
                      <div><strong>${esc(p.name)}</strong><span>${esc(p.brand)} • ID: ${esc(p.id)}</span></div>
                    </div>
                  </td>
                  <td><span class="pill pill-indigo">${esc(p.categoryName)}</span></td>
                  <td><strong>${inr(p.sellingPrice)}</strong><br/><span style="font-size:11px;color:var(--text-3);text-decoration:line-through">${inr(p.originalPrice)}</span> <span style="font-size:11px;color:var(--success);font-weight:700">${discPct(p)}% off</span></td>
                  <td><span class="pill ${p.stock <= 0 ? 'pill-danger' : p.stock <= 10 ? 'pill-warning' : 'pill-success'}">${p.stock} units</span></td>
                  <td>
                    <div class="flag-row">
                      ${p.featured ? '<span class="pill pill-indigo">Featured</span>' : ''}
                      ${p.trending ? '<span class="pill pill-warning">Trending</span>' : ''}
                      ${p.recommended ? '<span class="pill pill-success">Rec.</span>' : ''}
                    </div>
                  </td>
                  <td>
                    <div class="actions-cell">
                      <button type="button" class="btn btn-outline btn-xs" data-edit-prod="${p.id}">Edit</button>
                      <button type="button" class="btn btn-danger btn-xs" data-del-prod="${p.id}">Delete</button>
                    </div>
                  </td>
                </tr>`).join('') || '<tr><td colspan="6" class="empty-state">No products match your filters.</td></tr>'}
            </tbody>
          </table>
        </div>
      </div>`;
  }

  function openProductModal(productId = null) {
    const p = productId ? state.products.find(x => x.id === productId) : null;
    openModal(p ? `Edit Product — ${p.id}` : 'Add New Product', `
      <form id="prodForm">
        <div class="form-grid-2">
          <div class="field"><label>Product Name *</label><input id="pfName" required value="${esc(p?.name || '')}" placeholder="e.g. Sony WF-1000XM5 Earbuds" /></div>
          <div class="field"><label>Brand *</label><input id="pfBrand" required value="${esc(p?.brand || '')}" placeholder="e.g. Sony" /></div>
        </div>
        <div class="form-grid-3">
          <div class="field">
            <label>Category *</label>
            <select id="pfCat">
              ${state.categories.map(c => `<option value="${c.id}" ${p?.categoryId === c.id ? 'selected' : ''}>${esc(c.name)}</option>`).join('')}
            </select>
          </div>
          <div class="field"><label>MRP (₹) *</label><input id="pfMrp" type="number" min="1" required value="${p?.originalPrice || 2999}" /></div>
          <div class="field"><label>Selling Price (₹) *</label><input id="pfPrice" type="number" min="1" required value="${p?.sellingPrice || 1999}" /></div>
        </div>
        <div class="form-grid-3">
          <div class="field"><label>Stock Qty *</label><input id="pfStock" type="number" min="0" required value="${p?.stock ?? 20}" /></div>
          <div class="field"><label>Rating (1–5)</label><input id="pfRating" type="number" min="1" max="5" step="0.1" value="${p?.rating ?? 4.5}" /></div>
          <div class="field"><label>Review Count</label><input id="pfReviews" type="number" min="0" value="${p?.reviewCount ?? 12}" /></div>
        </div>
        <div class="field"><label>Image URL *</label><input id="pfImg" required value="${esc(p?.imageUrls?.[0] || 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=800&q=80')}" /></div>
        <div class="field"><label>Description</label><textarea id="pfDesc" rows="3">${esc(p?.description || '')}</textarea></div>
        <div class="field"><label>Key Highlights (one per line)</label><textarea id="pfHighlights" rows="3">${esc((p?.highlights || []).join('\n'))}</textarea></div>
        <div class="checks-row">
          <label><input type="checkbox" id="pfFeatured" ${p?.featured ? 'checked' : ''} /> Featured</label>
          <label><input type="checkbox" id="pfTrending" ${p?.trending ? 'checked' : ''} /> Trending</label>
          <label><input type="checkbox" id="pfRec" ${p ? (p.recommended ? 'checked' : '') : 'checked'} /> Recommended</label>
        </div>
        <div style="display:flex;justify-content:flex-end;gap:10px">
          <button type="button" class="btn btn-outline" id="pfCancel">Cancel</button>
          <button type="submit" class="btn btn-primary">${p ? 'Save Changes' : 'Create Product'}</button>
        </div>
      </form>`);
    document.getElementById('pfCancel').onclick = closeModal;
    document.getElementById('prodForm').onsubmit = e => {
      e.preventDefault();
      const catId = document.getElementById('pfCat').value;
      const catObj = state.categories.find(c => c.id === catId);
      const data = {
        id: p ? p.id : `${catId.slice(0, 2)}-${Math.floor(100 + Math.random() * 900)}`,
        name: document.getElementById('pfName').value.trim(),
        brand: document.getElementById('pfBrand').value.trim(),
        categoryId: catId,
        categoryName: catObj ? catObj.name : catId,
        originalPrice: Number(document.getElementById('pfMrp').value),
        sellingPrice: Number(document.getElementById('pfPrice').value),
        stock: Number(document.getElementById('pfStock').value),
        rating: Number(document.getElementById('pfRating').value),
        reviewCount: Number(document.getElementById('pfReviews').value),
        imageUrls: [document.getElementById('pfImg').value.trim()],
        description: document.getElementById('pfDesc').value.trim(),
        highlights: document.getElementById('pfHighlights').value.split('\n').map(s => s.trim()).filter(Boolean),
        featured: document.getElementById('pfFeatured').checked,
        trending: document.getElementById('pfTrending').checked,
        recommended: document.getElementById('pfRec').checked
      };
      if (data.sellingPrice > data.originalPrice) data.originalPrice = data.sellingPrice;
      if (p) Object.assign(p, data);
      else state.products.unshift(data);
      saveState(); closeModal(); render();
      toast(p ? 'Product updated & synced!' : 'New product published to storefront!');
    };
  }

  /* ================= CATEGORIES ================= */
  function renderCategories() {
    return `
      <div class="panel-head"><h3>Manage Departments (${state.categories.length})</h3><button class="btn btn-primary btn-sm" id="btnAddCat" type="button">+ Add Category</button></div>
      <div class="cards-grid">
        ${state.categories.map(c => {
          const count = state.products.filter(p => p.categoryId === c.id).length;
          return `
            <div class="mini-card">
              <img src="${esc(c.imageUrl)}" alt="${esc(c.name)}" />
              <div class="mini-card-body">
                <strong>${esc(c.name)}</strong>
                <span style="font-size:12.5px;color:var(--text-2)">${esc(c.subtitle)}</span>
                <span class="pill pill-indigo" style="align-self:flex-start">${count} products</span>
                <div class="actions-cell" style="margin-top:8px">
                  <button type="button" class="btn btn-outline btn-xs" data-edit-cat="${c.id}">Edit</button>
                  <button type="button" class="btn btn-danger btn-xs" data-del-cat="${c.id}">Delete</button>
                </div>
              </div>
            </div>`;
        }).join('')}
      </div>`;
  }

  function openCatModal(catId = null) {
    const c = catId ? state.categories.find(x => x.id === catId) : null;
    openModal(c ? `Edit Category — ${c.name}` : 'Add Category', `
      <form id="catForm">
        <div class="field"><label>Category Name *</label><input id="cfName" required value="${esc(c?.name || '')}" /></div>
        <div class="field"><label>Subtitle</label><input id="cfSub" value="${esc(c?.subtitle || '')}" placeholder="e.g. Latest Arrivals" /></div>
        <div class="field"><label>Image URL *</label><input id="cfImg" required value="${esc(c?.imageUrl || 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=600&q=80')}" /></div>
        <div style="display:flex;justify-content:flex-end;gap:10px">
          <button type="button" class="btn btn-outline" id="cfCancel">Cancel</button>
          <button type="submit" class="btn btn-primary">${c ? 'Save' : 'Create'}</button>
        </div>
      </form>`);
    document.getElementById('cfCancel').onclick = closeModal;
    document.getElementById('catForm').onsubmit = e => {
      e.preventDefault();
      const name = document.getElementById('cfName').value.trim();
      const payload = {
        id: c ? c.id : name.toLowerCase().replace(/[^a-z0-9]+/g, '-'),
        name,
        subtitle: document.getElementById('cfSub').value.trim(),
        imageUrl: document.getElementById('cfImg').value.trim(),
        accentHex: c?.accentHex || '#EEF2FF',
        productCount: c ? state.products.filter(p => p.categoryId === c.id).length : 0
      };
      if (c) Object.assign(c, payload);
      else state.categories.push(payload);
      saveState(); closeModal(); render();
      toast('Category saved!');
    };
  }

  /* ================= ORDERS ================= */
  function renderOrders() {
    const q = orderFilter.q.trim().toLowerCase();
    const list = state.orders.filter(o => {
      if (orderFilter.status && o.status !== orderFilter.status) return false;
      if (q && !(o.orderId.toLowerCase().includes(q) || (o.shippingAddress?.fullName || '').toLowerCase().includes(q))) return false;
      return true;
    });

    return `
      <div class="panel">
        <div class="toolbar">
          <input class="search-input" id="ordSearch" placeholder="Search Order ID or customer name..." value="${esc(orderFilter.q)}" />
          <select class="select-input" id="ordStatusFilter">
            <option value="">All Statuses</option>
            ${ORDER_STATUSES.map(s => `<option value="${s}" ${orderFilter.status === s ? 'selected' : ''}>${s}</option>`).join('')}
          </select>
          <button type="button" class="btn btn-outline btn-sm" id="btnExportOrdersCsv">Export CSV</button>
        </div>
        <div class="table-wrap">
          <table>
            <thead><tr><th>Order ID</th><th>Customer</th><th>Items</th><th>Payment</th><th>Total</th><th>Update Status</th><th>Details</th></tr></thead>
            <tbody>
              ${list.map(o => `
                <tr>
                  <td><strong>#${esc(o.orderId)}</strong><br/><span style="font-size:11px;color:var(--text-3)">${fmtDate(o.placedAt)}</span></td>
                  <td>${esc(o.shippingAddress?.fullName || 'Guest')}<br/><span style="font-size:11px;color:var(--text-3)">${esc(o.shippingAddress?.city || '')}</span></td>
                  <td>${(o.items || []).reduce((s, i) => s + i.quantity, 0)} item(s)</td>
                  <td>${esc(o.paymentMethod)}<br/><span style="font-size:11px;color:var(--text-3)">${esc(o.paymentRefId)}</span></td>
                  <td><strong>${inr(o.totalAmount)}</strong></td>
                  <td>
                    <select class="select-input" style="padding:6px 8px;font-size:12px" data-order-status="${o.orderId}">
                      ${ORDER_STATUSES.map(s => `<option value="${s}" ${o.status === s ? 'selected' : ''}>${s}</option>`).join('')}
                    </select>
                  </td>
                  <td><button type="button" class="btn btn-outline btn-xs" data-view-order="${o.orderId}">View</button></td>
                </tr>`).join('') || '<tr><td colspan="7" class="empty-state">No orders found.</td></tr>'}
            </tbody>
          </table>
        </div>
      </div>`;
  }

  function openOrderModal(orderId) {
    const o = state.orders.find(x => x.orderId === orderId);
    if (!o) return;
    openModal(`Order #${o.orderId}`, `
      <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:14px">
        <span>Placed on <strong>${fmtDate(o.placedAt)}</strong></span>
        ${statusPill(o.status)}
      </div>
      <div style="background:var(--surface-alt);border-radius:12px;padding:12px;font-size:13px;margin-bottom:14px">
        <strong>Shipping Address:</strong><br/>
        ${esc(o.shippingAddress?.fullName)} • +91 ${esc(o.shippingAddress?.phone)}<br/>
        ${esc(o.shippingAddress?.line1)}, ${esc(o.shippingAddress?.city)}, ${esc(o.shippingAddress?.state)} - ${esc(o.shippingAddress?.pincode)}
      </div>
      <table>
        <thead><tr><th>Product</th><th>Qty</th><th>Price</th><th>Total</th></tr></thead>
        <tbody>
          ${(o.items || []).map(i => `<tr><td>${esc(i.productName)}</td><td>${i.quantity}</td><td>${inr(i.sellingPrice)}</td><td><strong>${inr(i.sellingPrice * i.quantity)}</strong></td></tr>`).join('')}
        </tbody>
      </table>
      <div style="text-align:right;margin-top:14px;font-size:14px">
        <div>Subtotal: ${inr(o.subtotal)}</div>
        <div>Coupon (${esc(o.couponCode || 'None')}): −${inr(o.couponDiscount || 0)}</div>
        <div>Delivery: ${o.deliveryCharge === 0 ? 'FREE' : inr(o.deliveryCharge)}</div>
        <h3 style="color:var(--primary);margin-top:6px">Grand Total: ${inr(o.totalAmount)}</h3>
      </div>`);
  }

  /* ================= CUSTOMERS ================= */
  function renderCustomers() {
    return `
      <div class="panel">
        <div class="panel-head"><h3>Registered Customers (${state.users.length})</h3></div>
        <div class="table-wrap">
          <table>
            <thead><tr><th>Customer</th><th>Phone</th><th>Orders</th><th>Lifetime Spend</th><th>Saved Addresses</th></tr></thead>
            <tbody>
              ${state.users.map(u => {
                const uOrders = state.orders.filter(o => o.userId === u.uid && o.status !== 'Cancelled');
                const spend = uOrders.reduce((s, o) => s + (o.totalAmount || 0), 0);
                const addrs = state.addresses.filter(a => a.userId === u.uid).length;
                return `
                  <tr>
                    <td><strong>${esc(u.fullName)}</strong><br/><span style="font-size:11.5px;color:var(--text-3)">${esc(u.email)}</span></td>
                    <td>+91 ${esc(u.phone || '-')}</td>
                    <td>${uOrders.length}</td>
                    <td><strong>${inr(spend)}</strong></td>
                    <td>${addrs}</td>
                  </tr>`;
              }).join('')}
            </tbody>
          </table>
        </div>
      </div>`;
  }

  /* ================= RETURNS ================= */
  function renderReturns() {
    const reqs = state.orders.filter(o => o.status === 'Return Requested');
    return `
      <div class="panel">
        <div class="panel-head"><h3>Return & Refund Requests (${reqs.length})</h3></div>
        ${reqs.length ? `
          <div class="table-wrap">
            <table>
              <thead><tr><th>Order ID</th><th>Customer</th><th>Amount</th><th>Status</th><th>Action</th></tr></thead>
              <tbody>
                ${reqs.map(o => `
                  <tr>
                    <td><strong>#${esc(o.orderId)}</strong></td>
                    <td>${esc(o.shippingAddress?.fullName || 'Guest')}</td>
                    <td><strong>${inr(o.totalAmount)}</strong></td>
                    <td>${statusPill(o.status)}</td>
                    <td class="actions-cell">
                      <button class="btn btn-success btn-xs" data-resolve-return="${o.orderId}" data-next="Cancelled" type="button">Approve Refund</button>
                      <button class="btn btn-outline btn-xs" data-resolve-return="${o.orderId}" data-next="Delivered" type="button">Reject</button>
                    </td>
                  </tr>`).join('')}
              </tbody>
            </table>
          </div>` : `<div class="empty-state">🎉 Zero pending return requests right now.</div>`}
      </div>`;
  }

  /* ================= COUPONS ================= */
  function renderCoupons() {
    return `
      <div class="panel-head"><h3>Discount Coupons (${state.coupons.length})</h3><button class="btn btn-primary btn-sm" id="btnAddCoupon" type="button">+ Create Coupon</button></div>
      <div class="cards-grid">
        ${state.coupons.map(c => `
          <div class="mini-card">
            <div class="mini-card-body">
              <div style="display:flex;justify-content:space-between;align-items:center">
                <span class="pill pill-indigo" style="font-size:13px">${esc(c.code)}</span>
                <label class="toggle" title="Toggle Active">
                  <input type="checkbox" data-toggle-coupon="${c.code}" ${c.active !== false ? 'checked' : ''} />
                  <span class="slider"></span>
                </label>
              </div>
              <strong style="margin-top:6px">${esc(c.title)}</strong>
              <span style="font-size:12.5px;color:var(--text-2)">${esc(c.description)}</span>
              <span style="font-size:11.5px;color:var(--text-3)">Min Order: ${inr(c.minOrderAmount)} • Max Discount: ${inr(c.maxDiscount)}</span>
              <div class="actions-cell" style="margin-top:8px">
                <button class="btn btn-danger btn-xs" data-del-coupon="${c.code}" type="button">Delete</button>
              </div>
            </div>
          </div>`).join('')}
      </div>`;
  }

  function openCouponModal() {
    openModal('Create Discount Coupon', `
      <form id="couponForm">
        <div class="form-grid-2">
          <div class="field"><label>Coupon Code *</label><input id="cpCode" required placeholder="SUMMER25" style="text-transform:uppercase" /></div>
          <div class="field"><label>Discount Type</label><select id="cpType"><option value="PERCENT">Percentage (%)</option><option value="FLAT">Flat Amount (₹)</option><option value="FREE_SHIP">Free Delivery</option></select></div>
        </div>
        <div class="form-grid-3">
          <div class="field"><label>Value *</label><input id="cpVal" type="number" min="1" required value="15" /></div>
          <div class="field"><label>Min Order (₹)</label><input id="cpMin" type="number" min="0" value="999" /></div>
          <div class="field"><label>Max Discount (₹)</label><input id="cpMax" type="number" min="0" value="1000" /></div>
        </div>
        <div class="field"><label>Title *</label><input id="cpTitle" required placeholder="15% Summer Savings" /></div>
        <div class="field"><label>Description</label><input id="cpDesc" placeholder="Save 15% up to ₹1,000 on orders above ₹999" /></div>
        <div style="display:flex;justify-content:flex-end;gap:10px">
          <button type="button" class="btn btn-outline" id="cpCancel">Cancel</button>
          <button type="submit" class="btn btn-primary">Create Coupon</button>
        </div>
      </form>`);
    document.getElementById('cpCancel').onclick = closeModal;
    document.getElementById('couponForm').onsubmit = e => {
      e.preventDefault();
      const code = document.getElementById('cpCode').value.trim().toUpperCase();
      if (state.coupons.some(x => x.code === code)) { toast('Coupon code already exists'); return; }
      state.coupons.unshift({
        code,
        type: document.getElementById('cpType').value,
        value: Number(document.getElementById('cpVal').value),
        minOrderAmount: Number(document.getElementById('cpMin').value),
        maxDiscount: Number(document.getElementById('cpMax').value),
        title: document.getElementById('cpTitle').value.trim(),
        description: document.getElementById('cpDesc').value.trim(),
        active: true
      });
      saveState(); closeModal(); render();
      toast(`Coupon ${code} is now live!`);
    };
  }

  /* ================= REVIEWS ================= */
  function renderReviews() {
    return `
      <div class="panel">
        <div class="panel-head"><h3>Customer Reviews (${state.reviews.length})</h3></div>
        <div class="table-wrap">
          <table>
            <thead><tr><th>Product</th><th>Reviewer</th><th>Rating</th><th>Comment</th><th>Action</th></tr></thead>
            <tbody>
              ${state.reviews.map(r => {
                const p = state.products.find(x => x.id === r.productId);
                return `
                  <tr>
                    <td><strong>${esc(p?.name || r.productId)}</strong></td>
                    <td>${esc(r.userName)}</td>
                    <td><span class="pill pill-success">${Number(r.rating).toFixed(1)} ★</span></td>
                    <td style="max-width:340px">${esc(r.comment)}</td>
                    <td><button class="btn btn-danger btn-xs" data-del-rev="${r.id}" type="button">Remove</button></td>
                  </tr>`;
              }).join('') || '<tr><td colspan="5" class="empty-state">No reviews yet.</td></tr>'}
            </tbody>
          </table>
        </div>
      </div>`;
  }

  /* ================= SETTINGS ================= */
  function renderSettings() {
    return `
      <div class="grid-equal">
        <div class="panel">
          <h3 style="margin-bottom:14px">Storefront Configuration</h3>
          <form id="settingsForm">
            <div class="field"><label>Store Name</label><input id="stName" value="${esc(state.settings.storeName)}" /></div>
            <div class="form-grid-2">
              <div class="field"><label>Free Delivery Threshold (₹)</label><input id="stThresh" type="number" value="${state.settings.freeDeliveryThreshold}" /></div>
              <div class="field"><label>Standard Delivery Fee (₹)</label><input id="stFee" type="number" value="${state.settings.standardDeliveryFee}" /></div>
            </div>
            <button type="submit" class="btn btn-primary">Save Settings</button>
          </form>
        </div>
        <div class="panel">
          <h3 style="margin-bottom:10px">Backend & Data Maintenance</h3>
          <p style="font-size:13px;color:var(--text-2);line-height:1.6">
            <strong>Active Mode:</strong> ${window.SHOPEASE_FIREBASE_CONFIG?.enabled ? 'Cloud Mode (Firebase)' : 'Local Persistent Mode (localStorage)'}<br/>
            <strong>Shared Storage Key:</strong> <code>shopease_web_state_v1</code><br/>
            Every product, category, coupon, and order update here reflects instantly in the ShopEase customer website.
          </p>
          <div style="display:flex;gap:10px;flex-wrap:wrap;margin-top:14px">
            <button type="button" class="btn btn-outline btn-sm" id="btnExportJson2">Download JSON Backup</button>
            <button type="button" class="btn btn-danger btn-sm" id="btnResetDemo">Reset Demo Data</button>
          </div>
        </div>
      </div>`;
  }

  function exportJson() {
    const blob = new Blob([JSON.stringify(state, null, 2)], { type: 'application/json' });
    const a = document.createElement('a');
    a.href = URL.createObjectURL(blob);
    a.download = `shopease_store_backup_${new Date().toISOString().slice(0, 10)}.json`;
    a.click();
    toast('Store backup exported!');
  }

  function exportOrdersCsv() {
    const rows = [['OrderID', 'Date', 'Customer', 'City', 'Items', 'Payment', 'Total', 'Status']];
    state.orders.forEach(o => rows.push([
      o.orderId, fmtDate(o.placedAt), o.shippingAddress?.fullName || 'Guest',
      o.shippingAddress?.city || '', (o.items || []).reduce((s, i) => s + i.quantity, 0),
      o.paymentMethod, o.totalAmount, o.status
    ]));
    const csv = rows.map(r => r.map(v => `"${String(v).replace(/"/g, '""')}"`).join(',')).join('\n');
    const blob = new Blob([csv], { type: 'text/csv' });
    const a = document.createElement('a');
    a.href = URL.createObjectURL(blob);
    a.download = 'shopease_orders.csv';
    a.click();
    toast('Orders CSV exported!');
  }

  function bindEvents(root) {
    root.querySelectorAll('[data-go-tab]').forEach(b => b.onclick = () => switchTab(b.dataset.goTab));
    root.querySelectorAll('[data-restock]').forEach(b => b.onclick = () => {
      const p = state.products.find(x => x.id === b.dataset.restock);
      if (p) { p.stock += 10; saveState(); render(); toast(`Restocked +10 units for ${p.brand}`); }
    });

    // Products
    const ps = root.querySelector('#prodSearch');
    if (ps) ps.oninput = () => { prodFilter.q = ps.value; render(); root.querySelector('#prodSearch')?.focus(); };
    const pc = root.querySelector('#prodCatFilter');
    if (pc) pc.onchange = () => { prodFilter.cat = pc.value; render(); };
    const psk = root.querySelector('#prodStockFilter');
    if (psk) psk.onchange = () => { prodFilter.stock = psk.value; render(); };
    const addP = root.querySelector('#btnAddProduct');
    if (addP) addP.onclick = () => openProductModal();
    root.querySelectorAll('[data-edit-prod]').forEach(b => b.onclick = () => openProductModal(b.dataset.editProd));
    root.querySelectorAll('[data-del-prod]').forEach(b => b.onclick = () => {
      if (confirm('Delete this product from the live catalog?')) {
        state.products = state.products.filter(p => p.id !== b.dataset.delProd);
        saveState(); render(); toast('Product deleted');
      }
    });

    // Categories
    const addC = root.querySelector('#btnAddCat');
    if (addC) addC.onclick = () => openCatModal();
    root.querySelectorAll('[data-edit-cat]').forEach(b => b.onclick = () => openCatModal(b.dataset.editCat));
    root.querySelectorAll('[data-del-cat]').forEach(b => b.onclick = () => {
      if (confirm('Delete this category?')) {
        state.categories = state.categories.filter(c => c.id !== b.dataset.delCat);
        saveState(); render(); toast('Category deleted');
      }
    });

    // Orders
    const os = root.querySelector('#ordSearch');
    if (os) os.oninput = () => { orderFilter.q = os.value; render(); };
    const ost = root.querySelector('#ordStatusFilter');
    if (ost) ost.onchange = () => { orderFilter.status = ost.value; render(); };
    const expCsv = root.querySelector('#btnExportOrdersCsv');
    if (expCsv) expCsv.onclick = exportOrdersCsv;
    root.querySelectorAll('[data-order-status]').forEach(sel => sel.onchange = () => {
      const o = state.orders.find(x => x.orderId === sel.dataset.orderStatus);
      if (o) { o.status = sel.value; saveState(); toast(`Order #${o.orderId} → ${o.status}`); }
    });
    root.querySelectorAll('[data-view-order]').forEach(b => b.onclick = () => openOrderModal(b.dataset.viewOrder));

    // Returns
    root.querySelectorAll('[data-resolve-return]').forEach(b => b.onclick = () => {
      const o = state.orders.find(x => x.orderId === b.dataset.resolveReturn);
      if (o) {
        o.status = b.dataset.next;
        saveState(); render();
        toast(b.dataset.next === 'Cancelled' ? `Refund approved for #${o.orderId}` : `Return rejected for #${o.orderId}`);
      }
    });

    // Coupons
    const addCp = root.querySelector('#btnAddCoupon');
    if (addCp) addCp.onclick = openCouponModal;
    root.querySelectorAll('[data-toggle-coupon]').forEach(chk => chk.onchange = () => {
      const c = state.coupons.find(x => x.code === chk.dataset.toggleCoupon);
      if (c) { c.active = chk.checked; saveState(); toast(`${c.code} ${c.active ? 'activated' : 'paused'}`); }
    });
    root.querySelectorAll('[data-del-coupon]').forEach(b => b.onclick = () => {
      if (confirm('Delete coupon?')) {
        state.coupons = state.coupons.filter(c => c.code !== b.dataset.delCoupon);
        saveState(); render(); toast('Coupon removed');
      }
    });

    // Reviews
    root.querySelectorAll('[data-del-rev]').forEach(b => b.onclick = () => {
      if (confirm('Remove this review?')) {
        state.reviews = state.reviews.filter(r => r.id !== b.dataset.delRev);
        saveState(); render(); toast('Review removed');
      }
    });

    // Settings
    const stForm = root.querySelector('#settingsForm');
    if (stForm) stForm.onsubmit = e => {
      e.preventDefault();
      state.settings.storeName = root.querySelector('#stName').value.trim() || 'ShopEase';
      state.settings.freeDeliveryThreshold = Number(root.querySelector('#stThresh').value) || 999;
      state.settings.standardDeliveryFee = Number(root.querySelector('#stFee').value) || 49;
      saveState(); toast('Store settings saved!');
    };
    const ej2 = root.querySelector('#btnExportJson2');
    if (ej2) ej2.onclick = exportJson;
    const rd = root.querySelector('#btnResetDemo');
    if (rd) rd.onclick = () => {
      if (confirm('Reset all products, orders, and coupons back to default demo data?')) {
        state = defaultState(); saveState(); render(); toast('Demo data restored!');
      }
    };
  }

  /* ================= BOOT ================= */
  function showShell() {
    document.getElementById('authGate').hidden = true;
    document.getElementById('adminShell').hidden = false;
    switchTab(tab);
  }
  function showAuth() {
    document.getElementById('authGate').hidden = false;
    document.getElementById('adminShell').hidden = true;
  }

  document.getElementById('btnAutoFillAdmin').onclick = () => {
    document.getElementById('adminEmail').value = 'admin@shopease.in';
    document.getElementById('adminPassword').value = 'admin123';
  };
  document.getElementById('btnAdminLogin').onclick = () => {
    const email = document.getElementById('adminEmail').value.trim().toLowerCase();
    const pwd = document.getElementById('adminPassword').value;
    if (email === 'admin@shopease.in' && pwd === 'admin123') {
      localStorage.setItem(ADMIN_SESSION_KEY, '1');
      showShell();
      toast('Welcome to ShopEase Admin Console');
    } else {
      toast('Invalid admin credentials (demo: admin@shopease.in / admin123)');
    }
  };
  document.getElementById('btnAdminLogout').onclick = () => {
    localStorage.removeItem(ADMIN_SESSION_KEY);
    showAuth();
  };
  document.querySelectorAll('.side-link').forEach(b => b.onclick = () => switchTab(b.dataset.tab));
  document.getElementById('btnOpenSb').onclick = () => document.getElementById('sidebar').classList.add('open');
  document.getElementById('btnCloseSb').onclick = () => document.getElementById('sidebar').classList.remove('open');
  document.getElementById('btnExportJson').onclick = exportJson;
  document.getElementById('btnQuickAddProduct').onclick = () => { switchTab('products'); openProductModal(); };
  document.getElementById('modalBackdrop').onclick = e => { if (e.target.id === 'modalBackdrop') closeModal(); };

  if (localStorage.getItem(ADMIN_SESSION_KEY) === '1') showShell();
  else showAuth();
})();

/* ShopEase Web Storefront SPA — Shares exact catalog & flows with the Android app */
(() => {
  const SEED = window.SHOPEASE_SEED;
  const FREE_DELIVERY_THRESHOLD = 999;
  const STANDARD_DELIVERY = 49;
  const STORE_KEY = 'shopease_web_state_v1';

  const defaultState = () => ({
    users: [{ uid: 'demo-user-001', fullName: 'Rahul Sharma', email: 'demo@shopease.in', phone: '9876543210', password: 'shopease123' }],
    currentUid: null,
    products: JSON.parse(JSON.stringify(SEED.products)),
    categories: JSON.parse(JSON.stringify(SEED.categories)),
    coupons: JSON.parse(JSON.stringify(SEED.coupons)),
    reviews: JSON.parse(JSON.stringify(SEED.reviews)),
    settings: { storeName: 'ShopEase', freeDeliveryThreshold: FREE_DELIVERY_THRESHOLD, standardDeliveryFee: STANDARD_DELIVERY },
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
    appliedCoupon: null
  });

  let state = loadState();
  let view = 'home';
  let catalogFilter = { category: '', query: '', sort: 'relevance', maxPrice: Infinity, minRating: 0, inStock: false, section: '' };
  let bannerIdx = 0;
  let bannerTimer = null;
  let buyNowItem = null;

  const activeCategories = () => (state.categories && state.categories.length) ? state.categories : SEED.categories;
  const activeCoupons = () => ((state.coupons && state.coupons.length) ? state.coupons : SEED.coupons).filter(c => c.active !== false);

  function loadState() {
    try {
      const saved = localStorage.getItem(STORE_KEY);
      if (saved) {
        const base = defaultState();
        const parsed = JSON.parse(saved);
        return Object.assign(base, parsed, {
          categories: (parsed.categories && parsed.categories.length) ? parsed.categories : base.categories,
          coupons: (parsed.coupons && parsed.coupons.length) ? parsed.coupons : base.coupons,
          settings: Object.assign(base.settings, parsed.settings || {})
        });
      }
    } catch (_) {}
    return defaultState();
  }
  function saveState() {
    try { localStorage.setItem(STORE_KEY, JSON.stringify(state)); } catch (_) {}
    updateBadges();
  }

  const inr = n => '₹' + Math.round(n || 0).toLocaleString('en-IN');
  const discPct = p => (p.originalPrice > p.sellingPrice) ? Math.round(((p.originalPrice - p.sellingPrice) / p.originalPrice) * 100) : 0;
  const fmtDate = ms => new Date(ms).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
  const currentUser = () => state.users.find(u => u.uid === state.currentUid) || null;
  const esc = s => String(s || '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

  function toast(msg) {
    const el = document.getElementById('toast');
    el.textContent = msg;
    el.classList.add('show');
    clearTimeout(toast._t);
    toast._t = setTimeout(() => el.classList.remove('show'), 2400);
  }

  function updateBadges() {
    const cartCount = state.cart.reduce((s, i) => s + i.quantity, 0);
    const wishCount = state.wishlist.length;
    const cb = document.getElementById('cartBadge');
    const mb = document.getElementById('mobileCartBadge');
    const wb = document.getElementById('wishlistBadge');
    cb.hidden = mb.hidden = cartCount === 0;
    cb.textContent = mb.textContent = cartCount;
    wb.hidden = wishCount === 0;
    wb.textContent = wishCount;

    const profBtn = document.getElementById('btnProfileTop');
    const u = currentUser();
    profBtn.textContent = u ? u.fullName.split(' ')[0] : 'Sign In';

    document.querySelectorAll('.mobile-bottom-nav button').forEach(b => {
      b.classList.toggle('active', b.dataset.view === view);
    });
  }

  function navigate(nextView, opts = {}) {
    view = nextView;
    if (opts.category !== undefined) catalogFilter.category = opts.category;
    if (opts.section !== undefined) catalogFilter.section = opts.section;
    if (opts.query !== undefined) catalogFilter.query = opts.query;
    if (nextView === 'home') startBannerTimer(); else stopBannerTimer();
    render();
    updateBadges();
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  function startBannerTimer() {
    stopBannerTimer();
    bannerTimer = setInterval(() => {
      if (view !== 'home') return;
      bannerIdx = (bannerIdx + 1) % SEED.banners.length;
      document.querySelectorAll('.hero-slide').forEach((el, i) => el.classList.toggle('active', i === bannerIdx));
      document.querySelectorAll('.hero-dot').forEach((el, i) => el.classList.toggle('active', i === bannerIdx));
    }, 4000);
  }
  function stopBannerTimer() { if (bannerTimer) clearInterval(bannerTimer); }

  function toggleWishlist(productId) {
    const idx = state.wishlist.indexOf(productId);
    if (idx >= 0) {
      state.wishlist.splice(idx, 1);
      toast('Removed from Wishlist');
    } else {
      state.wishlist.unshift(productId);
      toast('Saved to Wishlist');
    }
    saveState();
    render();
  }

  function addToCart(productId, qty = 1) {
    const p = state.products.find(x => x.id === productId);
    if (!p || p.stock <= 0) { toast('Out of stock'); return; }
    const existing = state.cart.find(c => c.productId === productId);
    if (existing) {
      existing.quantity = Math.min(p.stock, existing.quantity + qty);
      existing.sellingPrice = p.sellingPrice;
    } else {
      state.cart.push({
        productId: p.id, productName: p.name, brand: p.brand, imageUrl: p.imageUrls[0],
        originalPrice: p.originalPrice, sellingPrice: p.sellingPrice, quantity: Math.min(qty, p.stock), maxStock: p.stock
      });
    }
    saveState();
    toast('Added to Cart!');
  }

  function calcTotals(items, couponCode) {
    const mrp = items.reduce((s, i) => s + i.originalPrice * i.quantity, 0);
    const subtotal = items.reduce((s, i) => s + i.sellingPrice * i.quantity, 0);
    const prodDiscount = Math.max(0, mrp - subtotal);
    const threshold = state.settings?.freeDeliveryThreshold ?? FREE_DELIVERY_THRESHOLD;
    const stdFee = state.settings?.standardDeliveryFee ?? STANDARD_DELIVERY;
    let delivery = (subtotal === 0 || subtotal >= threshold) ? 0 : stdFee;
    let couponDiscount = 0;
    const coupon = couponCode ? activeCoupons().find(c => c.code.toUpperCase() === couponCode.toUpperCase()) : null;
    if (coupon && subtotal >= coupon.minOrderAmount) {
      if (coupon.type === 'PERCENT') couponDiscount = Math.min(Math.round(subtotal * coupon.value / 100), coupon.maxDiscount || Infinity);
      else if (coupon.type === 'FLAT') couponDiscount = Math.min(coupon.value, subtotal);
      else if (coupon.type === 'FREE_SHIP') { couponDiscount = delivery; delivery = 0; }
    }
    const netCoupon = (coupon && coupon.type === 'FREE_SHIP') ? 0 : couponDiscount;
    const total = Math.max(0, subtotal - netCoupon + delivery);
    return { mrp, subtotal, prodDiscount, couponDiscount, delivery, total, coupon };
  }

  function productCardHTML(p) {
    const saved = state.wishlist.includes(p.id);
    const d = discPct(p);
    return `
      <article class="prod-card">
        <div class="prod-img-wrap" data-open-product="${p.id}">
          <img src="${esc(p.imageUrls[0])}" alt="${esc(p.name)}" loading="lazy" />
          ${d > 0 ? `<span class="disc-badge">${d}% OFF</span>` : ''}
          <button class="wish-btn ${saved ? 'saved' : ''}" data-wish="${p.id}" type="button" aria-label="Wishlist">${saved ? '♥' : '♡'}</button>
        </div>
        <div class="prod-body">
          <div class="prod-brand">${esc(p.brand)}</div>
          <div class="prod-title" data-open-product="${p.id}">${esc(p.name)}</div>
          <div class="rating-row"><span class="rating-pill">${p.rating.toFixed(1)} ★</span><span>(${p.reviewCount})</span></div>
          <div class="price-row"><span class="price-now">${inr(p.sellingPrice)}</span><span class="price-mrp">${inr(p.originalPrice)}</span></div>
          <button class="btn btn-primary btn-sm" data-add-cart="${p.id}" type="button" ${p.stock <= 0 ? 'disabled' : ''}>
            ${p.stock > 0 ? 'Add to Cart' : 'Out of Stock'}
          </button>
        </div>
      </article>`;
  }

  function render() {
    const root = document.getElementById('appRoot');
    if (view === 'home') root.innerHTML = renderHome();
    else if (view === 'categories') root.innerHTML = renderCategories();
    else if (view === 'catalog') root.innerHTML = renderCatalog();
    else if (view === 'wishlist') root.innerHTML = renderWishlist();
    else if (view === 'cart') root.innerHTML = renderCart();
    else if (view === 'checkout') root.innerHTML = renderCheckout();
    else if (view === 'orders') root.innerHTML = renderOrders();
    else if (view === 'profile') root.innerHTML = renderProfile();
    bindViewEvents(root);
  }

  function renderHome() {
    const featured = state.products.filter(p => p.featured).slice(0, 4);
    const trending = state.products.filter(p => p.trending).slice(0, 4);
    const recommended = state.products.filter(p => p.recommended).slice(0, 8);
    return `
      <section class="hero-wrap">
        ${SEED.banners.map((b, i) => `
          <div class="hero-slide ${i === bannerIdx ? 'active' : ''}" style="background:linear-gradient(135deg, ${b.startColor}, ${b.endColor})">
            <span class="hero-badge">${esc(b.badgeText)}</span>
            <h1>${esc(b.title)}</h1>
            <p>${esc(b.subtitle)}</p>
            <div class="hero-actions">
              <button class="hero-cta" data-banner-cat="${b.categoryId}" type="button">${esc(b.ctaText)} →</button>
              <span class="hero-code">Use Code: ${esc(b.couponCode)}</span>
            </div>
          </div>`).join('')}
        <div class="hero-dots">
          ${SEED.banners.map((_, i) => `<button class="hero-dot ${i === bannerIdx ? 'active' : ''}" data-dot="${i}" type="button"></button>`).join('')}
        </div>
      </section>

      <div class="section-head"><h2>Shop by Category</h2><button class="link-btn" data-go="categories" type="button">View All →</button></div>
      <div class="cat-grid">
        ${activeCategories().map(c => `
          <button class="cat-card" data-open-cat="${c.id}" type="button">
            <img src="${esc(c.imageUrl)}" alt="${esc(c.name)}" loading="lazy" />
            <div class="cat-card-body"><div class="cat-card-title">${esc(c.name)}</div><div class="cat-card-sub">${state.products.filter(p => p.categoryId === c.id).length} products</div></div>
          </button>`).join('')}
      </div>

      <div class="section-head"><h2>Featured Products</h2><button class="link-btn" data-open-section="featured" type="button">View All →</button></div>
      <div class="prod-grid">${featured.map(productCardHTML).join('')}</div>

      <div class="section-head"><h2>Trending Now</h2><button class="link-btn" data-open-section="trending" type="button">View All →</button></div>
      <div class="prod-grid">${trending.map(productCardHTML).join('')}</div>

      <section class="apk-strip">
        <div>
          <h3>Experience ShopEase on Android</h3>
          <p>Install the native Java + Material Design 3 APK with offline demo mode, live cart badge, order tracking timeline, and native PDF invoice generation.</p>
        </div>
        <button class="hero-cta" id="btnApkBanner" type="button">Download Android APK</button>
      </section>

      <div class="section-head"><h2>Recommended For You</h2><button class="link-btn" data-open-section="" type="button">See All 36 Products →</button></div>
      <div class="prod-grid">${recommended.map(productCardHTML).join('')}</div>`;
  }

  function renderCategories() {
    return `
      <div class="section-head" style="margin-top:4px"><h2>All Categories</h2><button class="link-btn" data-open-cat="" type="button">Browse All ${state.products.length} Products →</button></div>
      <div class="cat-grid cat-grid-lg">
        ${activeCategories().map(c => `
          <button class="cat-card" data-open-cat="${c.id}" type="button">
            <img src="${esc(c.imageUrl)}" alt="${esc(c.name)}" style="height:170px" />
            <div class="cat-card-body" style="padding:14px">
              <div class="cat-card-title" style="font-size:16px">${esc(c.name)}</div>
              <div class="cat-card-sub" style="margin-top:4px">${esc(c.subtitle)} • ${state.products.filter(p => p.categoryId === c.id).length} products</div>
            </div>
          </button>`).join('')}
      </div>`;
  }

  function renderCatalog() {
    const q = catalogFilter.query.trim().toLowerCase();
    let list = state.products.filter(p => {
      if (catalogFilter.category && p.categoryId !== catalogFilter.category) return false;
      if (catalogFilter.section === 'featured' && !p.featured) return false;
      if (catalogFilter.section === 'trending' && !p.trending) return false;
      if (q && !(p.name.toLowerCase().includes(q) || p.brand.toLowerCase().includes(q) || p.categoryName.toLowerCase().includes(q))) return false;
      if (p.sellingPrice > catalogFilter.maxPrice) return false;
      if (p.rating < catalogFilter.minRating) return false;
      if (catalogFilter.inStock && p.stock <= 0) return false;
      return true;
    });
    if (catalogFilter.sort === 'low') list.sort((a, b) => a.sellingPrice - b.sellingPrice);
    else if (catalogFilter.sort === 'high') list.sort((a, b) => b.sellingPrice - a.sellingPrice);
    else if (catalogFilter.sort === 'rating') list.sort((a, b) => b.rating - a.rating);
    else if (catalogFilter.sort === 'discount') list.sort((a, b) => discPct(b) - discPct(a));

    return `
      <div class="section-head" style="margin-top:4px">
        <h2>${catalogFilter.category ? esc(activeCategories().find(c => c.id === catalogFilter.category)?.name || 'Products') : (catalogFilter.section ? catalogFilter.section.toUpperCase() : 'All Products')} (${list.length})</h2>
        <button class="link-btn" id="btnResetFilters" type="button">Clear Filters</button>
      </div>
      <div class="filter-bar">
        <button class="chip ${!catalogFilter.category ? 'active' : ''}" data-cat-chip="">All</button>
        ${activeCategories().map(c => `<button class="chip ${catalogFilter.category === c.id ? 'active' : ''}" data-cat-chip="${c.id}">${esc(c.name)}</button>`).join('')}
        <button class="chip ${catalogFilter.maxPrice === 5000 ? 'active' : ''}" data-price-chip="5000">Under ₹5,000</button>
        <button class="chip ${catalogFilter.minRating === 4.5 ? 'active' : ''}" data-rating-chip="4.5">4.5★+</button>
        <select class="select-input" id="sortSelect">
          <option value="relevance" ${catalogFilter.sort === 'relevance' ? 'selected' : ''}>Sort: Relevance</option>
          <option value="low" ${catalogFilter.sort === 'low' ? 'selected' : ''}>Price: Low to High</option>
          <option value="high" ${catalogFilter.sort === 'high' ? 'selected' : ''}>Price: High to Low</option>
          <option value="rating" ${catalogFilter.sort === 'rating' ? 'selected' : ''}>Highest Rated</option>
          <option value="discount" ${catalogFilter.sort === 'discount' ? 'selected' : ''}>Biggest Discount</option>
        </select>
      </div>
      ${list.length ? `<div class="prod-grid">${list.map(productCardHTML).join('')}</div>` : `<div class="empty-box"><h3>No matching products</h3><p>Try clearing filters or searching another brand.</p><button class="btn btn-primary" id="btnResetFilters2" type="button">Show All Products</button></div>`}`;
  }

  function renderWishlist() {
    const items = state.wishlist.map(id => state.products.find(p => p.id === id)).filter(Boolean);
    if (!items.length) return `<div class="empty-box"><h3>Your wishlist is empty</h3><p>Tap the heart icon on any product to save it here.</p><button class="btn btn-primary" data-go="home">Explore Products</button></div>`;
    return `
      <div class="section-head" style="margin-top:4px"><h2>My Wishlist (${items.length})</h2></div>
      <div class="prod-grid">
        ${items.map(p => `
          <article class="prod-card">
            <div class="prod-img-wrap" data-open-product="${p.id}"><img src="${esc(p.imageUrls[0])}" alt="${esc(p.name)}" /></div>
            <div class="prod-body">
              <div class="prod-brand">${esc(p.brand)}</div>
              <div class="prod-title">${esc(p.name)}</div>
              <div class="price-row"><span class="price-now">${inr(p.sellingPrice)}</span><span class="price-mrp">${inr(p.originalPrice)}</span></div>
              <div style="display:flex;gap:8px;margin-top:10px">
                <button class="btn btn-primary btn-sm" style="flex:1;margin:0" data-move-cart="${p.id}">Move to Cart</button>
                <button class="btn btn-danger btn-sm" style="width:auto;margin:0" data-wish="${p.id}">✕</button>
              </div>
            </div>
          </article>`).join('')}
      </div>`;
  }

  function renderCart() {
    if (!state.cart.length) return `<div class="empty-box"><h3>Your cart is empty</h3><p>Add items you love and apply coupons for big savings.</p><button class="btn btn-primary" data-go="home">Start Shopping</button></div>`;
    const t = calcTotals(state.cart, state.appliedCoupon);
    return `
      <div class="section-head" style="margin-top:4px"><h2>My Cart (${state.cart.reduce((s, i) => s + i.quantity, 0)} items)</h2></div>
      <div class="split-layout">
        <div class="panel">
          ${state.cart.map(item => `
            <div class="line-item">
              <img src="${esc(item.imageUrl)}" alt="${esc(item.productName)}" />
              <div style="flex:1">
                <div class="prod-brand">${esc(item.brand)}</div>
                <div style="font-weight:700;font-size:14.5px;margin-top:2px">${esc(item.productName)}</div>
                <div class="price-row"><span class="price-now">${inr(item.sellingPrice * item.quantity)}</span><span class="price-mrp">${inr(item.originalPrice * item.quantity)}</span></div>
                <div style="display:flex;align-items:center;justify-content:space-between;flex-wrap:wrap;gap:8px">
                  <div class="qty-ctrl">
                    <button data-qty="${item.productId}" data-delta="-1" type="button">−</button>
                    <span>${item.quantity}</span>
                    <button data-qty="${item.productId}" data-delta="1" type="button">+</button>
                  </div>
                  <button class="btn btn-danger btn-sm" data-remove-cart="${item.productId}" type="button">Remove</button>
                </div>
              </div>
            </div>`).join('')}
        </div>
        <div>
          <div class="panel">
            <h3 style="font-size:16px;margin-bottom:10px">Apply Coupon</h3>
            <div style="display:flex;gap:8px">
              <input id="couponInput" type="text" placeholder="WELCOME10" value="${esc(state.appliedCoupon || '')}" style="flex:1;border:1px solid var(--border);border-radius:10px;padding:9px 12px;text-transform:uppercase" />
              <button class="btn btn-primary btn-sm" id="btnApplyCoupon" type="button">Apply</button>
            </div>
            <div style="display:flex;flex-wrap:wrap;gap:6px;margin-top:10px">
              ${activeCoupons().map(c => `<button class="chip ${state.appliedCoupon === c.code ? 'active' : ''}" data-pick-coupon="${c.code}" type="button">${c.code}</button>`).join('')}
            </div>
          </div>
          <div class="panel">
            <h3 style="font-size:16px;margin-bottom:10px">Price Details</h3>
            <div class="sum-row"><span>Total MRP</span><span>${inr(t.mrp)}</span></div>
            <div class="sum-row"><span>Product Discount</span><span class="green">−${inr(t.prodDiscount)}</span></div>
            <div class="sum-row"><span>Coupon Savings ${t.coupon ? `(${t.coupon.code})` : ''}</span><span class="green">−${inr(t.couponDiscount)}</span></div>
            <div class="sum-row"><span>Delivery Charge</span><span class="${t.delivery === 0 ? 'green' : ''}">${t.delivery === 0 ? 'FREE' : inr(t.delivery)}</span></div>
            <div class="sum-row total"><span>Total Amount</span><span style="color:var(--primary)">${inr(t.total)}</span></div>
            <button class="btn btn-primary" id="btnGoCheckout" style="width:100%;margin-top:12px" type="button">Proceed to Checkout →</button>
          </div>
        </div>
      </div>`;
  }

  function renderCheckout() {
    const items = buyNowItem ? [buyNowItem] : state.cart;
    if (!items.length) { navigate('cart'); return ''; }
    const t = calcTotals(items, state.appliedCoupon);
    const defaultAddr = state.addresses.find(a => a.isDefault) || state.addresses[0];
    return `
      <div class="section-head" style="margin-top:4px"><h2>Checkout</h2><button class="link-btn" data-go="cart" type="button">← Back to Cart</button></div>
      <div class="split-layout">
        <div>
          <div class="panel">
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px">
              <h3 style="font-size:16px">1. Delivery Address</h3>
              <button class="link-btn" id="btnAddAddrModal" type="button">+ Add Address</button>
            </div>
            ${state.addresses.length ? state.addresses.map((a, idx) => `
              <label style="display:flex;gap:10px;padding:12px;border:1.5px solid ${(defaultAddr && a.id === defaultAddr.id) ? 'var(--primary)' : 'var(--border)'};border-radius:12px;margin-bottom:8px;cursor:pointer">
                <input type="radio" name="addrPick" value="${a.id}" ${(defaultAddr && a.id === defaultAddr.id) ? 'checked' : ''} />
                <div><strong>${esc(a.fullName)}</strong> <span class="chip" style="padding:2px 8px;font-size:10px">${esc(a.label || 'Home')}</span>
                <div style="font-size:12.5px;color:var(--text-2);margin-top:3px">${esc(a.line1)}${a.line2 ? ', ' + esc(a.line2) : ''}, ${esc(a.city)}, ${esc(a.state)} - ${esc(a.pincode)}</div>
                <div style="font-size:12px;margin-top:2px">Phone: +91 ${esc(a.phone)}</div></div>
              </label>`).join('') : `<p style="color:var(--text-2);font-size:13.5px">No address saved yet. Click '+ Add Address' above.</p>`}
          </div>
          <div class="panel">
            <h3 style="font-size:16px;margin-bottom:10px">2. Payment Method (Sandbox Mode)</h3>
            <label style="display:block;margin-bottom:8px"><input type="radio" name="payMethod" value="COD" checked /> Cash on Delivery (Pay at doorstep)</label>
            <label style="display:block;margin-bottom:8px"><input type="radio" name="payMethod" value="UPI" /> UPI Payment (Sandbox Test Mode)</label>
            <label style="display:block;margin-bottom:10px"><input type="radio" name="payMethod" value="CARD" /> Credit / Debit Card (Sandbox Test Mode)</label>
            <div id="upiFields" hidden class="field"><label>UPI ID</label><input id="upiIdInput" value="shopease@okaxis" placeholder="name@okaxis" /></div>
            <div id="cardFields" hidden>
              <div class="field"><label>Test Card Number (never stored)</label><input id="cardNumInput" value="4111111111111234" maxlength="16" /></div>
              <div class="grid-2">
                <div class="field"><label>Expiry (MM/YY)</label><input id="cardExpInput" value="12/29" /></div>
                <div class="field"><label>CVV</label><input id="cardCvvInput" type="password" value="123" maxlength="4" /></div>
              </div>
            </div>
          </div>
        </div>
        <div class="panel">
          <h3 style="font-size:16px;margin-bottom:10px">Order Summary</h3>
          ${items.map(i => `<div class="sum-row"><span>${i.quantity}× ${esc(i.productName).slice(0, 26)}...</span><span>${inr(i.sellingPrice * i.quantity)}</span></div>`).join('')}
          <div class="sum-row" style="border-top:1px solid var(--border);padding-top:10px"><span>Coupon Savings</span><span class="green">−${inr(t.couponDiscount)}</span></div>
          <div class="sum-row"><span>Delivery</span><span class="${t.delivery === 0 ? 'green' : ''}">${t.delivery === 0 ? 'FREE' : inr(t.delivery)}</span></div>
          <div class="sum-row total"><span>Payable Total</span><span style="color:var(--primary)">${inr(t.total)}</span></div>
          <button class="btn btn-primary" id="btnPlaceOrder" style="width:100%;margin-top:14px" type="button">Place Order</button>
          <p style="font-size:11px;color:var(--text-3);margin:10px 0 0;text-align:center">Sandbox mode • Stock & price verified before order creation</p>
        </div>
      </div>`;
  }

  function renderOrders() {
    if (!state.orders.length) return `<div class="empty-box"><h3>No orders yet</h3><p>Orders you place will show tracking timelines and invoices here.</p><button class="btn btn-primary" data-go="home">Shop Now</button></div>`;
    const steps = ['Placed', 'Confirmed', 'Shipped', 'Out for Delivery', 'Delivered'];
    return `
      <div class="section-head" style="margin-top:4px"><h2>My Orders & Tracking (${state.orders.length})</h2></div>
      ${state.orders.map(o => {
        const sClass = o.status === 'Delivered' ? 'status-delivered' : o.status === 'Cancelled' ? 'status-cancelled' : o.status === 'Return Requested' ? 'status-return' : 'status-active';
        const stepIdx = o.status === 'Cancelled' ? -1 : (o.status === 'Return Requested' ? 4 : Math.max(0, steps.indexOf(o.status)));
        return `
          <div class="panel">
            <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px">
              <div><strong style="font-size:16px">Order #${esc(o.orderId)}</strong> <span style="color:var(--text-2);font-size:12.5px">• ${fmtDate(o.placedAt)}</span></div>
              <span class="status-pill ${sClass}">${esc(o.status)}</span>
            </div>
            <div class="timeline">
              ${steps.map((st, idx) => `<div class="t-step ${idx <= stepIdx ? 'done' : ''}"><div class="t-dot">${idx <= stepIdx ? '✓' : idx + 1}</div>${st}</div>`).join('')}
            </div>
            <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px;margin-top:12px;padding-top:12px;border-top:1px solid var(--border)">
              <div style="font-size:13px;color:var(--text-2)">
                ${o.items.map(i => `${i.quantity}× ${esc(i.productName)}`).join(', ')}<br/>
                <strong>Total: ${inr(o.totalAmount)}</strong> • ${esc(o.paymentMethod)} (${esc(o.paymentRefId)})
              </div>
              <div style="display:flex;gap:8px;flex-wrap:wrap">
                <button class="btn btn-primary btn-sm" data-invoice="${o.orderId}" type="button">Download Invoice</button>
                ${(o.status === 'Placed' || o.status === 'Confirmed') ? `<button class="btn btn-danger btn-sm" data-cancel-order="${o.orderId}" type="button">Cancel Order</button>` : ''}
                ${o.status === 'Delivered' ? `<button class="btn btn-outline btn-sm" data-return-order="${o.orderId}" type="button">Return / Refund</button>` : ''}
              </div>
            </div>
          </div>`;
      }).join('')}`;
  }

  function renderProfile() {
    const u = currentUser();
    if (!u) {
      return `
        <div class="panel" style="max-width:460px;margin:20px auto;padding:28px">
          <h2 style="font-size:24px">Welcome to ShopEase</h2>
          <p style="color:var(--text-2);font-size:13.5px;margin:6px 0 18px">Sign in or create an account to sync orders, wishlist & profile.</p>
          <div style="background:var(--primary-soft);border:1px solid var(--primary-light);border-radius:12px;padding:10px 12px;margin-bottom:16px;font-size:12.5px">
            <strong>Demo Account:</strong> demo@shopease.in / shopease123
            <button class="link-btn" id="btnFillDemo" type="button" style="float:right">Auto-fill</button>
          </div>
          <div class="field"><label>Email Address</label><input id="loginEmail" type="email" placeholder="you@example.com" /></div>
          <div class="field"><label>Password</label><input id="loginPwd" type="password" placeholder="••••••••" /></div>
          <button class="btn btn-primary" id="btnDoLogin" style="width:100%" type="button">Sign In</button>
          <div style="display:flex;justify-content:space-between;margin-top:14px;font-size:13px">
            <button class="link-btn" id="btnOpenSignUp" type="button">Create Account</button>
            <button class="link-btn" id="btnForgotPwd" type="button">Forgot Password?</button>
          </div>
        </div>`;
    }
    return `
      <div class="split-layout">
        <div class="panel">
          <div style="display:flex;align-items:center;gap:16px;margin-bottom:18px">
            <div style="width:60px;height:60px;border-radius:50%;background:linear-gradient(135deg,var(--primary),var(--primary-light));color:#fff;display:grid;place-items:center;font-weight:800;font-size:22px">${esc(u.fullName.split(' ').map(s => s[0]).join('').slice(0,2).toUpperCase())}</div>
            <div><h2 style="font-size:22px">${esc(u.fullName)}</h2><div style="color:var(--text-2);font-size:13.5px">${esc(u.email)}</div></div>
          </div>
          <div class="field"><label>Full Name</label><input id="profName" value="${esc(u.fullName)}" /></div>
          <div class="field"><label>Mobile Number</label><input id="profPhone" value="${esc(u.phone)}" maxlength="10" /></div>
          <div style="display:flex;gap:10px;margin-top:12px">
            <button class="btn btn-primary" id="btnSaveProfile" type="button">Save Changes</button>
            <button class="btn btn-danger" id="btnLogout" type="button">Sign Out</button>
          </div>
        </div>
        <div class="panel">
          <h3 style="font-size:16px;margin-bottom:8px">Backend & Project Status</h3>
          <p style="font-size:13px;color:var(--text-2);margin:0 0 12px">
            Active Mode: <strong>${window.SHOPEASE_FIREBASE_CONFIG?.enabled ? 'Cloud Mode (Firebase)' : 'Local Persistent Mode'}</strong><br/>
            Catalog: 36 Products • 6 Categories • 4 Coupons
          </p>
          <button class="btn btn-outline btn-sm" id="btnApkFromProf" style="width:100%" type="button">Download ShopEase Android APK</button>
        </div>
      </div>`;
  }

  function openModal(html) {
    document.getElementById('modalCard').innerHTML = `<button class="modal-close" id="modalCloseBtn" type="button" aria-label="Close">×</button>${html}`;
    document.getElementById('modalBackdrop').hidden = false;
    document.getElementById('modalCloseBtn').onclick = closeModal;
  }
  function closeModal() { document.getElementById('modalBackdrop').hidden = true; }

  function openProductModal(productId) {
    const p = state.products.find(x => x.id === productId);
    if (!p) return;
    const reviews = state.reviews.filter(r => r.productId === productId);
    openModal(`
      <div class="pd-grid">
        <div>
          <img class="pd-main-img" id="pdMainImg" src="${esc(p.imageUrls[0])}" alt="${esc(p.name)}" />
          <div class="pd-thumbs">${p.imageUrls.map((u, i) => `<img src="${esc(u)}" class="${i === 0 ? 'active' : ''}" data-thumb="${esc(u)}" />`).join('')}</div>
        </div>
        <div>
          <span class="chip active" style="padding:3px 10px;font-size:11px">${esc(p.brand)}</span>
          <span class="status-pill ${p.stock > 0 ? 'status-delivered' : 'status-cancelled'}" style="margin-left:6px">${p.stock > 0 ? `In Stock (${p.stock})` : 'Out of Stock'}</span>
          <h2 style="font-size:21px;margin:10px 0 8px">${esc(p.name)}</h2>
          <div class="rating-row"><span class="rating-pill">${p.rating.toFixed(1)} ★</span><span>${p.reviewCount} ratings & reviews</span></div>
          <div class="price-row" style="margin:12px 0"><span class="price-now" style="font-size:26px">${inr(p.sellingPrice)}</span><span class="price-mrp" style="font-size:15px">${inr(p.originalPrice)}</span><span class="green">${discPct(p)}% off</span></div>
          <p style="font-size:13.5px;color:var(--text-2);line-height:1.55">${esc(p.description)}</p>
          <ul style="padding-left:18px;font-size:13px;color:var(--text-2);margin:10px 0 16px">${p.highlights.map(h => `<li>${esc(h)}</li>`).join('')}</ul>
          <div style="display:flex;gap:10px">
            <button class="btn btn-outline" style="flex:1" id="pdAddCart" ${p.stock <= 0 ? 'disabled' : ''}>Add to Cart</button>
            <button class="btn btn-primary" style="flex:1" id="pdBuyNow" ${p.stock <= 0 ? 'disabled' : ''}>Buy Now</button>
          </div>
        </div>
      </div>
      <div style="margin-top:22px;padding-top:16px;border-top:1px solid var(--border)">
        <h3 style="font-size:16px;margin-bottom:10px">Customer Reviews (${reviews.length})</h3>
        ${reviews.map(r => `<div style="padding:8px 0;border-bottom:1px solid var(--border);font-size:13px"><span class="rating-pill">${r.rating.toFixed(1)} ★</span> <strong>${esc(r.userName)}</strong><p style="margin:4px 0 0;color:var(--text-2)">${esc(r.comment)}</p></div>`).join('') || '<p style="font-size:13px;color:var(--text-3)">No reviews yet. Add yours below!</p>'}
        <div style="display:flex;gap:8px;margin-top:12px;flex-wrap:wrap">
          <select id="revRating" style="border:1px solid var(--border);border-radius:10px;padding:8px"><option value="5">5 ★</option><option value="4.5">4.5 ★</option><option value="4">4 ★</option><option value="3">3 ★</option></select>
          <input id="revText" placeholder="Write a customer review..." style="flex:1;min-width:200px;border:1px solid var(--border);border-radius:10px;padding:8px 12px" />
          <button class="btn btn-primary btn-sm" id="btnSubmitRev" type="button">Post Review</button>
        </div>
      </div>`);

    document.querySelectorAll('[data-thumb]').forEach(img => {
      img.onclick = () => {
        document.getElementById('pdMainImg').src = img.dataset.thumb;
        document.querySelectorAll('[data-thumb]').forEach(x => x.classList.remove('active'));
        img.classList.add('active');
      };
    });
    document.getElementById('pdAddCart').onclick = () => { addToCart(p.id, 1); closeModal(); };
    document.getElementById('pdBuyNow').onclick = () => {
      buyNowItem = { productId: p.id, productName: p.name, brand: p.brand, imageUrl: p.imageUrls[0], originalPrice: p.originalPrice, sellingPrice: p.sellingPrice, quantity: 1 };
      closeModal(); navigate('checkout');
    };
    document.getElementById('btnSubmitRev').onclick = () => {
      const txt = document.getElementById('revText').value.trim();
      if (!txt) { toast('Enter a review comment'); return; }
      const u = currentUser();
      state.reviews.unshift({ id: 'rev-' + Date.now(), productId: p.id, userId: u?.uid || 'guest', userName: u?.fullName || 'ShopEase Customer', rating: parseFloat(document.getElementById('revRating').value), comment: txt, createdAt: Date.now() });
      p.reviewCount += 1;
      saveState();
      toast('Review posted!');
      openProductModal(p.id);
    };
  }

  function openApkModal() {
    openModal(`
      <div style="text-align:center;padding:10px">
        <div class="brand-icon" style="width:64px;height:64px;margin:0 auto 14px;border-radius:18px;font-size:26px">SE</div>
        <h2 style="font-size:24px">Download ShopEase Android APK</h2>
        <p style="color:var(--text-2);max-width:460px;margin:8px auto 18px;font-size:14px">Install the compiled debug APK directly on any Android 7.0+ phone or emulator. Includes offline persistent demo mode & Firebase Cloud Mode readiness.</p>
        <a class="btn btn-primary" href="../ShopEase-debug.apk" download="ShopEase-debug.apk">⬇ Download ShopEase-debug.apk</a>
        <div style="text-align:left;background:var(--surface-alt);border-radius:12px;padding:14px;margin-top:18px;font-size:12.5px;color:var(--text-2)">
          <strong>Package:</strong> com.shopease.app • <strong>Version:</strong> 1.0.0<br/>
          <strong>Demo Login:</strong> demo@shopease.in / shopease123<br/>
          <strong>Build Output Path:</strong> ShopEase/app/build/outputs/apk/debug/app-debug.apk
        </div>
      </div>`);
  }

  function downloadInvoice(orderId) {
    const o = state.orders.find(x => x.orderId === orderId);
    if (!o) return;
    const html = `<!DOCTYPE html><html><head><meta charset="utf-8"><title>Invoice ${o.orderId}</title><style>body{font-family:Arial,sans-serif;max-width:720px;margin:28px auto;color:#0F172A}.head{background:#4F46E5;color:#fff;padding:24px;border-radius:12px;display:flex;justify-content:space-between}table{width:100%;border-collapse:collapse;margin-top:20px}th,td{padding:10px;border-bottom:1px solid #E2E8F0;text-align:left}th{background:#EEF2FF;color:#312E81}.tot{margin-top:16px;text-align:right;font-size:16px}</style></head><body>
      <div class="head"><div><h1 style="margin:0">ShopEase</h1><div>Tax Invoice • Smart Shopping</div></div><div style="text-align:right"><strong>INVOICE</strong><div>#${o.orderId}</div><div>${fmtDate(o.placedAt)}</div></div></div>
      <p><strong>Ship To:</strong> ${esc(o.shippingAddress?.fullName)} • ${esc(o.shippingAddress?.line1)}, ${esc(o.shippingAddress?.city)} - ${esc(o.shippingAddress?.pincode)}</p>
      <p><strong>Payment:</strong> ${esc(o.paymentMethod)} • ${esc(o.paymentStatus)} • Ref: ${esc(o.paymentRefId)}</p>
      <table><thead><tr><th>Product</th><th>Qty</th><th>Unit Price</th><th>Amount</th></tr></thead><tbody>
        ${o.items.map(i => `<tr><td>${esc(i.productName)}</td><td>${i.quantity}</td><td>${inr(i.sellingPrice)}</td><td>${inr(i.sellingPrice * i.quantity)}</td></tr>`).join('')}
      </tbody></table>
      <div class="tot"><div>Subtotal: ${inr(o.subtotal)}</div><div>Coupon Savings: −${inr(o.couponDiscount)}</div><div>Delivery: ${o.deliveryCharge === 0 ? 'FREE' : inr(o.deliveryCharge)}</div><h2 style="color:#4F46E5">Total: ${inr(o.totalAmount)}</h2></div>
      <p style="font-size:12px;color:#64748B;margin-top:28px">Computer-generated invoice for ShopEase (B.Tech CSE Industrial Training Project).</p>
      </body></html>`;
    const win = window.open('', '_blank');
    if (win) { win.document.write(html); win.document.close(); setTimeout(() => win.print(), 300); }
    else {
      const blob = new Blob([html], { type: 'text/html' });
      const a = document.createElement('a');
      a.href = URL.createObjectURL(blob); a.download = `ShopEase_Invoice_${o.orderId}.html`; a.click();
    }
    toast('Invoice ready!');
  }

  function bindViewEvents(root) {
    root.querySelectorAll('[data-open-product]').forEach(el => el.onclick = () => openProductModal(el.dataset.openProduct));
    root.querySelectorAll('[data-wish]').forEach(el => el.onclick = e => { e.stopPropagation(); toggleWishlist(el.dataset.wish); });
    root.querySelectorAll('[data-add-cart]').forEach(el => el.onclick = e => { e.stopPropagation(); addToCart(el.dataset.addCart, 1); });
    root.querySelectorAll('[data-move-cart]').forEach(el => el.onclick = () => {
      addToCart(el.dataset.moveCart, 1);
      state.wishlist = state.wishlist.filter(id => id !== el.dataset.moveCart);
      saveState(); render();
    });
    root.querySelectorAll('[data-go]').forEach(el => el.onclick = () => navigate(el.dataset.go));
    root.querySelectorAll('[data-open-cat]').forEach(el => el.onclick = () => { catalogFilter = { category: el.dataset.openCat, query: '', sort: 'relevance', maxPrice: Infinity, minRating: 0, inStock: false, section: '' }; navigate('catalog'); });
    root.querySelectorAll('[data-open-section]').forEach(el => el.onclick = () => { catalogFilter = { category: '', query: '', sort: 'relevance', maxPrice: Infinity, minRating: 0, inStock: false, section: el.dataset.openSection }; navigate('catalog'); });
    root.querySelectorAll('[data-banner-cat]').forEach(el => el.onclick = () => { catalogFilter = { category: el.dataset.bannerCat, query: '', sort: 'relevance', maxPrice: Infinity, minRating: 0, inStock: false, section: '' }; navigate('catalog'); });
    root.querySelectorAll('[data-dot]').forEach(el => el.onclick = () => { bannerIdx = +el.dataset.dot; render(); startBannerTimer(); });
    root.querySelectorAll('[data-cat-chip]').forEach(el => el.onclick = () => { catalogFilter.category = el.dataset.catChip; render(); });
    root.querySelectorAll('[data-price-chip]').forEach(el => el.onclick = () => { catalogFilter.maxPrice = catalogFilter.maxPrice === 5000 ? Infinity : 5000; render(); });
    root.querySelectorAll('[data-rating-chip]').forEach(el => el.onclick = () => { catalogFilter.minRating = catalogFilter.minRating === 4.5 ? 0 : 4.5; render(); });
    const sortSel = root.querySelector('#sortSelect');
    if (sortSel) sortSel.onchange = () => { catalogFilter.sort = sortSel.value; render(); };
    ['#btnResetFilters', '#btnResetFilters2'].forEach(sel => {
      const b = root.querySelector(sel);
      if (b) b.onclick = () => { catalogFilter = { category: '', query: '', sort: 'relevance', maxPrice: Infinity, minRating: 0, inStock: false, section: '' }; document.getElementById('globalSearch').value = ''; render(); };
    });
    const apkB = root.querySelector('#btnApkBanner') || root.querySelector('#btnApkFromProf');
    if (apkB) apkB.onclick = openApkModal;

    // Cart
    root.querySelectorAll('[data-qty]').forEach(b => b.onclick = () => {
      const item = state.cart.find(c => c.productId === b.dataset.qty);
      if (!item) return;
      const next = item.quantity + parseInt(b.dataset.delta, 10);
      if (next <= 0) state.cart = state.cart.filter(c => c.productId !== item.productId);
      else item.quantity = Math.min(next, item.maxStock);
      saveState(); render();
    });
    root.querySelectorAll('[data-remove-cart]').forEach(b => b.onclick = () => { state.cart = state.cart.filter(c => c.productId !== b.dataset.removeCart); saveState(); render(); });
    const applyBtn = root.querySelector('#btnApplyCoupon');
    if (applyBtn) applyBtn.onclick = () => {
      const code = root.querySelector('#couponInput').value.trim().toUpperCase();
      const c = activeCoupons().find(x => x.code === code);
      if (!c) { toast('Invalid coupon code'); return; }
      const sub = state.cart.reduce((s, i) => s + i.sellingPrice * i.quantity, 0);
      if (sub < c.minOrderAmount) { toast(`Add ${inr(c.minOrderAmount - sub)} more for ${code}`); return; }
      state.appliedCoupon = code; saveState(); toast(`Coupon ${code} applied!`); render();
    };
    root.querySelectorAll('[data-pick-coupon]').forEach(b => b.onclick = () => {
      const code = b.dataset.pickCoupon;
      const c = activeCoupons().find(x => x.code === code);
      const sub = state.cart.reduce((s, i) => s + i.sellingPrice * i.quantity, 0);
      if (sub < c.minOrderAmount) { toast(`Min order ${inr(c.minOrderAmount)} for ${code}`); return; }
      state.appliedCoupon = code; saveState(); toast(`Coupon ${code} applied!`); render();
    });
    const goCheckout = root.querySelector('#btnGoCheckout');
    if (goCheckout) goCheckout.onclick = () => { buyNowItem = null; navigate('checkout'); };

    // Checkout
    root.querySelectorAll('input[name="payMethod"]').forEach(r => r.onchange = () => {
      root.querySelector('#upiFields').hidden = r.value !== 'UPI';
      root.querySelector('#cardFields').hidden = r.value !== 'CARD';
    });
    const addAddr = root.querySelector('#btnAddAddrModal');
    if (addAddr) addAddr.onclick = () => {
      openModal(`
        <h2 style="font-size:20px;margin-bottom:14px">Add Delivery Address</h2>
        <div class="grid-2"><div class="field"><label>Full Name</label><input id="aName" /></div><div class="field"><label>Phone (10 digits)</label><input id="aPhone" maxlength="10" /></div></div>
        <div class="field"><label>House / Flat / Building</label><input id="aLine1" /></div>
        <div class="grid-2"><div class="field"><label>City</label><input id="aCity" /></div><div class="field"><label>Pincode</label><input id="aPin" maxlength="6" /></div></div>
        <div class="field"><label>State</label><input id="aState" /></div>
        <button class="btn btn-primary" id="btnSaveAddr" type="button">Save Address</button>`);
      document.getElementById('btnSaveAddr').onclick = () => {
        const a = {
          id: 'addr-' + Date.now(), userId: state.currentUid || 'guest',
          fullName: document.getElementById('aName').value.trim(),
          phone: document.getElementById('aPhone').value.trim(),
          line1: document.getElementById('aLine1').value.trim(), line2: '',
          city: document.getElementById('aCity').value.trim(),
          pincode: document.getElementById('aPin').value.trim(),
          state: document.getElementById('aState').value.trim(), label: 'Home', isDefault: true
        };
        if (!a.fullName || a.phone.length !== 10 || !a.line1 || !a.city || a.pincode.length !== 6) { toast('Please fill valid address details'); return; }
        state.addresses.forEach(x => x.isDefault = false);
        state.addresses.unshift(a);
        saveState(); closeModal(); render(); toast('Address saved!');
      };
    };
    const placeBtn = root.querySelector('#btnPlaceOrder');
    if (placeBtn) placeBtn.onclick = () => {
      const addrId = root.querySelector('input[name="addrPick"]:checked')?.value;
      const addr = state.addresses.find(a => a.id === addrId);
      if (!addr) { toast('Please add a delivery address'); return; }
      const payVal = root.querySelector('input[name="payMethod"]:checked')?.value || 'COD';
      let method = 'Cash on Delivery', pStatus = 'Pending (COD)', ref = 'COD-' + Math.floor(100000 + Math.random() * 900000);
      if (payVal === 'UPI') {
        const upi = root.querySelector('#upiIdInput').value.trim();
        if (!upi.includes('@')) { toast('Enter a valid UPI ID'); return; }
        method = 'UPI (Sandbox)'; pStatus = 'Paid (Sandbox)'; ref = 'UPI-SBX-' + Math.floor(100000 + Math.random() * 900000);
      } else if (payVal === 'CARD') {
        const num = root.querySelector('#cardNumInput').value.replace(/\s+/g, '');
        if (!/^\d{16}$/.test(num)) { toast('Enter a valid 16-digit test card number'); return; }
        method = 'Card (Sandbox) •••• ' + num.slice(-4); pStatus = 'Paid (Sandbox)'; ref = 'CRD-SBX-' + Math.floor(100000 + Math.random() * 900000);
      }
      const items = buyNowItem ? [buyNowItem] : JSON.parse(JSON.stringify(state.cart));
      const t = calcTotals(items, state.appliedCoupon);
      const orderId = 'SE-2026-' + Math.floor(1000 + Math.random() * 9000);
      state.orders.unshift({
        orderId, userId: state.currentUid || 'guest', items, shippingAddress: addr,
        subtotal: t.subtotal, couponCode: state.appliedCoupon, couponDiscount: t.couponDiscount,
        deliveryCharge: t.delivery, totalAmount: t.total,
        paymentMethod: method, paymentStatus: pStatus, paymentRefId: ref,
        status: payVal === 'COD' ? 'Placed' : 'Confirmed', placedAt: Date.now(), estimatedDeliveryAt: Date.now() + 4 * 86400000
      });
      if (!buyNowItem) { state.cart = []; state.appliedCoupon = null; }
      buyNowItem = null;
      saveState();
      toast(`Order #${orderId} confirmed!`);
      navigate('orders');
    };

    // Orders
    root.querySelectorAll('[data-invoice]').forEach(b => b.onclick = () => downloadInvoice(b.dataset.invoice));
    root.querySelectorAll('[data-cancel-order]').forEach(b => b.onclick = () => {
      const o = state.orders.find(x => x.orderId === b.dataset.cancelOrder);
      if (o && confirm('Cancel this order?')) { o.status = 'Cancelled'; saveState(); render(); toast('Order cancelled'); }
    });
    root.querySelectorAll('[data-return-order]').forEach(b => b.onclick = () => {
      const o = state.orders.find(x => x.orderId === b.dataset.returnOrder);
      if (o && confirm('Submit a Return & Refund request for this order?')) { o.status = 'Return Requested'; saveState(); render(); toast('Return request submitted!'); }
    });

    // Auth & Profile
    const fill = root.querySelector('#btnFillDemo');
    if (fill) fill.onclick = () => { root.querySelector('#loginEmail').value = 'demo@shopease.in'; root.querySelector('#loginPwd').value = 'shopease123'; };
    const loginBtn = root.querySelector('#btnDoLogin');
    if (loginBtn) loginBtn.onclick = () => {
      const e = root.querySelector('#loginEmail').value.trim().toLowerCase();
      const p = root.querySelector('#loginPwd').value;
      const u = state.users.find(x => x.email.toLowerCase() === e && x.password === p);
      if (!u) { toast('Invalid credentials. Use demo@shopease.in / shopease123'); return; }
      state.currentUid = u.uid; saveState(); toast(`Welcome back, ${u.fullName}!`); navigate('home');
    };
    const openSU = root.querySelector('#btnOpenSignUp');
    if (openSU) openSU.onclick = () => {
      openModal(`
        <h2 style="font-size:20px;margin-bottom:14px">Create ShopEase Account</h2>
        <div class="field"><label>Full Name</label><input id="suName" /></div>
        <div class="field"><label>Email</label><input id="suEmail" type="email" /></div>
        <div class="field"><label>Phone (10 digits)</label><input id="suPhone" maxlength="10" /></div>
        <div class="field"><label>Password (min 6 chars)</label><input id="suPwd" type="password" /></div>
        <button class="btn btn-primary" id="btnDoSU" type="button" style="width:100%">Create Account</button>`);
      document.getElementById('btnDoSU').onclick = () => {
        const u = { uid: 'u-' + Date.now(), fullName: document.getElementById('suName').value.trim(), email: document.getElementById('suEmail').value.trim().toLowerCase(), phone: document.getElementById('suPhone').value.trim(), password: document.getElementById('suPwd').value };
        if (!u.fullName || !u.email.includes('@') || u.password.length < 6) { toast('Fill all fields validly'); return; }
        state.users.push(u); state.currentUid = u.uid; saveState(); closeModal(); toast('Account created!'); navigate('home');
      };
    };
    const fp = root.querySelector('#btnForgotPwd');
    if (fp) fp.onclick = () => toast('Password reset simulated (Local Demo Mode).');
    const saveP = root.querySelector('#btnSaveProfile');
    if (saveP) saveP.onclick = () => {
      const u = currentUser(); if (!u) return;
      u.fullName = root.querySelector('#profName').value.trim();
      u.phone = root.querySelector('#profPhone').value.trim();
      saveState(); toast('Profile updated!'); render();
    };
    const logoutBtn = root.querySelector('#btnLogout');
    if (logoutBtn) logoutBtn.onclick = () => { state.currentUid = null; saveState(); toast('Signed out'); render(); };
  }

  // Global Nav Listeners
  document.getElementById('navHomeBrand').onclick = () => navigate('home');
  document.getElementById('btnDownloadApkTop').onclick = openApkModal;
  document.querySelectorAll('[data-view]').forEach(el => el.onclick = () => navigate(el.dataset.view));
  document.getElementById('modalBackdrop').onclick = e => { if (e.target.id === 'modalBackdrop') closeModal(); };
  document.getElementById('globalSearch').addEventListener('input', e => {
    catalogFilter.query = e.target.value;
    if (view !== 'catalog') view = 'catalog';
    render();
  });

  updateBadges();
  render();
  startBannerTimer();
})();

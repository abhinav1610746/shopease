# ShopEase — E-Commerce Android App & Web Storefront

**B.Tech CSE Industrial Training Project**  
A complete, commercial-grade e-commerce platform built with **Java**, **XML**, **Material Design 3**, **MVVM Architecture**, **Firebase Authentication**, **Cloud Firestore**, and a matching responsive **ShopEase Web App**.

---

## Project Structure

```text
Project/
├── ShopEase/                  # Native Android Studio Project (Java + XML + MVVM)
│   ├── app/
│   │   ├── build.gradle       # Conditional google-services plugin
│   │   ├── google-services.json.template
│   │   └── src/main/
│   │       ├── java/com/shopease/app/
│   │       │   ├── data/model/        # User, Product, Category, Banner, CartItem, WishlistItem, Address, Order, Review, Coupon, ReturnRequest
│   │       │   ├── data/local/        # SeedDataProvider (36 Indian products), LocalStore (Gson + SharedPrefs fallback)
│   │       │   ├── data/remote/       # FirebaseManager (auto-detects live Firebase config)
│   │       │   ├── data/repository/   # Auth, Catalog, Cart, Wishlist, Address, Order repositories
│   │       │   ├── viewmodel/         # AuthViewModel, ShopViewModel, CartWishlistViewModel, OrderViewModel
│   │       │   ├── ui/                # Splash, Auth, Main (5-tab nav), Home, Categories, Product, Wishlist, Cart, Address, Checkout, Orders, Profile
│   │       │   └── utils/             # CurrencyUtils (₹), ValidationUtils, PdfInvoiceGenerator, ImageLoader, Constants, Result
│   │       └── res/                   # Material 3 Indigo/Purple XML layouts, themes, drawables, vectors
│   ├── firestore.rules                # Owner-only Firestore Security Rules
│   ├── storage.rules                  # Firebase Storage Security Rules
│   └── seed/
│       ├── shopease_seed.json         # 6 categories, 36 products, 4 coupons, sample reviews
│       └── upload_seed_firestore.js   # One-command Firestore seeder script
├── shopease-web/              # Companion Responsive Web Storefront
│   ├── index.html
│   ├── styles.css
│   ├── data.js                        # Shared 36-product Indian catalog & coupons
│   ├── app.js                         # Full SPA: Auth, Home, Catalog, Cart, Wishlist, Checkout, Orders, Invoice
│   └── firebase-config.js             # Optional Firebase Web SDK configuration
└── ShopEase-debug.apk         # Ready-to-install compiled Android Debug APK
```

---

## Implemented Modules

1. **Authentication** — Login, Sign Up, Forgot Password, Profile & Edit Profile, Logout, persistent session, and input validation.
2. **Home Screen** — Search bar, auto-sliding promotional banners with dot indicators, horizontal category strip, Featured & Trending carousels, Recommended 2-column grid, pull-to-refresh.
3. **Product Module** — Category listing, live search, sorting (Price, Rating, Discount), filtering (Price cap, 4.5★+, In Stock), multi-image slider, stock availability, highlights, description, ratings & customer reviews (read + write), Add to Cart & Buy Now.
4. **Cart & Wishlist** — Persistent cart & wishlist, quantity +/- controls, remove items, Move Wishlist → Cart, live bill breakdown in ₹, discount coupons (`WELCOME10`, `SAVE200`, `FESTIVE15`, `FREESHIP`), live cart badge on bottom nav.
5. **Checkout & Payment** — Delivery address CRUD (Home/Work/Other, default flag), order summary, free delivery above ₹999, Cash on Delivery, UPI & Card **sandbox/test mode** (card numbers/CVVs are **never** stored), price & stock re-validation before order placement, unique `SE-2026-XXXX` order ID.
6. **Order Management** — My Orders & Order History, Order Details, visual 5-step tracking timeline, Cancel Order with reason, Return & Refund Request, native **PDF Invoice generation** (`PdfDocument` + `FileProvider`).
7. **5-Tab Bottom Navigation** — Home, Categories, Wishlist, Cart (with badge), Profile.

---

## Demo Account & Promo Coupons

- **Demo Login (Local Mode):** `demo@shopease.in` / `shopease123`
- **Coupons:**
  - `WELCOME10` — 10% off up to ₹1,000 (min ₹499)
  - `SAVE200` — Flat ₹200 off (min ₹1,499)
  - `FESTIVE15` — 15% off up to ₹2,500 (min ₹2,999)
  - `FREESHIP` — Free delivery (min ₹299)

---

## Dual-Mode Backend (Works Immediately + Live Firebase Ready)

| Mode | When Active | Behavior |
| :--- | :--- | :--- |
| **Local Demo Mode** | Default (when `app/google-services.json` is absent or placeholder) | Full offline-capable persistent storage via `SharedPreferences` + Gson seeded with 36 realistic products, demo account, sample address, and delivered order. |
| **Cloud Mode (Firebase)** | Automatically activates when you add a real `app/google-services.json` | Connects directly to **Firebase Auth**, **Cloud Firestore** (all 10 collections), and **Firebase Storage**. |

The active mode badge is displayed live on the **Profile** screen.

---

## Features Requiring External Firebase Credentials

To switch from **Local Demo Mode** to live **Firebase Cloud Mode**:
1. Go to [Firebase Console](https://console.firebase.google.com/) and create a project (e.g., `shopease-ecommerce`).
2. Add an Android app with package name **`com.shopease.app`**.
3. Download **`google-services.json`** and place it inside **`ShopEase/app/google-services.json`**.
4. In Firebase Console, enable:
   - **Authentication** → Sign-in method → **Email/Password**.
   - **Cloud Firestore** → Create database → Deploy **`ShopEase/firestore.rules`**.
   - **Storage** (optional) → Deploy **`ShopEase/storage.rules`**.
5. Seed the 36 sample products, 6 categories, coupons & reviews using **`ShopEase/seed/upload_seed_firestore.js`**:
   ```bash
   cd ShopEase/seed
   npm install firebase-admin
   node upload_seed_firestore.js
   ```
6. Rebuild the app in Android Studio (Gradle automatically detects `google-services.json` and applies `com.google.gms.google-services`).

> **Note:** Real payment gateways (Razorpay/Stripe/UPI live merchant keys) require external merchant KYC credentials. For project safety and viva demonstrations, UPI and Card payments run in **sandbox/test mode** without storing sensitive card data.

---

## Companion Website (`shopease-web/`)

Open `shopease-web/index.html` directly in any modern browser or serve it locally:
```bash
npx serve shopease-web
# or
python -m http.server 8080 --directory shopease-web
```
Includes the full storefront experience, shared 36-product catalog, coupons, checkout, visual order tracking timeline, downloadable invoice, and a direct **Download Android APK** card.

---

## Build APK Locally

```powershell
cd ShopEase
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
# Using Android Studio: Build -> Build Bundle(s) / APK(s) -> Build APK(s)
# Or via Gradle CLI:
gradle assembleDebug
```
Output APK path: `ShopEase/app/build/outputs/apk/debug/app-debug.apk`

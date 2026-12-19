/**
 * Optional Firebase Web Configuration for ShopEase Web Storefront.
 *
 * By default, the website runs in Local Persistent Mode (localStorage) using
 * the exact same 36 products, coupons, and demo account as the Android app.
 *
 * To connect to your live Firebase project:
 * 1. Register a Web app in Firebase Console -> Project Settings.
 * 2. Replace the placeholder values below with your project's config object.
 */
window.SHOPEASE_FIREBASE_CONFIG = {
  enabled: false,
  apiKey: "REPLACE_WITH_YOUR_API_KEY",
  authDomain: "REPLACE_WITH_YOUR_PROJECT.firebaseapp.com",
  projectId: "REPLACE_WITH_YOUR_PROJECT_ID",
  storageBucket: "REPLACE_WITH_YOUR_PROJECT.appspot.com",
  messagingSenderId: "REPLACE_WITH_YOUR_SENDER_ID",
  appId: "REPLACE_WITH_YOUR_APP_ID"
};

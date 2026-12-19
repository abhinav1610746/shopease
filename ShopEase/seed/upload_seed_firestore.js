/**
 * ShopEase Firestore Seeder Script
 * Seeds all 6 categories, 36 products, 4 coupons, and sample reviews into Cloud Firestore.
 *
 * Usage:
 *   1. Download serviceAccountKey.json from Firebase Console -> Project Settings -> Service Accounts
 *   2. Place it in ShopEase/seed/serviceAccountKey.json (NEVER commit this file!)
 *   3. npm install firebase-admin
 *   4. node upload_seed_firestore.js
 */
const fs = require('fs');
const path = require('path');
const admin = require('firebase-admin');

const keyPath = path.join(__dirname, 'serviceAccountKey.json');
if (!fs.existsSync(keyPath)) {
  console.error('Missing serviceAccountKey.json in seed/. Download it from Firebase Console.');
  process.exit(1);
}

admin.initializeApp({
  credential: admin.credential.cert(require(keyPath)),
});

const db = admin.firestore();
const seedData = JSON.parse(fs.readFileSync(path.join(__dirname, 'shopease_seed.json'), 'utf8'));

async function seedCollection(name, items, idField) {
  const batch = db.batch();
  for (const item of items) {
    const docId = item[idField] || db.collection(name).doc().id;
    batch.set(db.collection(name).doc(docId), item);
  }
  await batch.commit();
  console.log(`Seeded ${items.length} documents into '${name}'.`);
}

(async () => {
  try {
    await seedCollection('categories', seedData.categories, 'id');
    await seedCollection('products', seedData.products, 'id');
    await seedCollection('coupons', seedData.coupons, 'code');
    await seedCollection('reviews', seedData.reviews, 'id');
    console.log('ShopEase Firestore seed complete!');
    process.exit(0);
  } catch (err) {
    console.error('Seed failed:', err);
    process.exit(1);
  }
})();

package com.shopease.app.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.shopease.app.data.model.Address;
import com.shopease.app.data.model.CartItem;
import com.shopease.app.data.model.Category;
import com.shopease.app.data.model.Coupon;
import com.shopease.app.data.model.Order;
import com.shopease.app.data.model.Product;
import com.shopease.app.data.model.ReturnRequest;
import com.shopease.app.data.model.Review;
import com.shopease.app.data.model.User;
import com.shopease.app.data.model.WishlistItem;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Persistent JSON store backed by SharedPreferences + Gson.
 * Ensures the complete customer journey works offline/out-of-the-box before
 * live Firebase credentials are attached, and mirrors every Firestore collection.
 */
public class LocalStore {
    private static final String PREF_NAME = "shopease_local_store_v1";
    private static final String KEY_USERS = "users_map";
    private static final String KEY_PASSWORDS = "user_passwords_map";
    private static final String KEY_CURRENT_UID = "current_uid";
    private static final String KEY_PRODUCTS = "products_list";
    private static final String KEY_CATEGORIES = "categories_list";
    private static final String KEY_COUPONS = "coupons_list";
    private static final String KEY_CARTS = "carts_map";
    private static final String KEY_WISHLISTS = "wishlists_map";
    private static final String KEY_ADDRESSES = "addresses_map";
    private static final String KEY_ORDERS = "orders_map";
    private static final String KEY_REVIEWS = "reviews_list";
    private static final String KEY_RETURNS = "returns_list";
    private static final String KEY_SEEDED = "is_seeded";

    private static LocalStore instance;
    private final SharedPreferences prefs;
    private final Gson gson;

    private LocalStore(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
        ensureSeeded();
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new LocalStore(context);
        }
    }

    public static LocalStore getInstance() {
        return instance;
    }

    private void ensureSeeded() {
        if (prefs.getBoolean(KEY_SEEDED, false)) return;
        saveProducts(SeedDataProvider.getProducts());
        saveCategories(SeedDataProvider.getCategories());
        saveCoupons(SeedDataProvider.getCoupons());
        saveReviews(SeedDataProvider.getInitialReviews());

        // Create a ready-to-use demo account so viva reviewers can sign in right away
        String demoUid = "demo-user-001";
        User demo = new User(demoUid, "Rahul Sharma", "demo@shopease.in", "9876543210", System.currentTimeMillis());
        Map<String, User> users = getUsersMap();
        users.put(demoUid, demo);
        saveUsersMap(users);

        Map<String, String> passwords = getPasswordMap();
        passwords.put("demo@shopease.in", "shopease123");
        savePasswordMap(passwords);

        // Add default address for demo user
        List<Address> demoAddrs = new ArrayList<>();
        demoAddrs.add(new Address("addr-demo-1", demoUid, "Rahul Sharma", "9876543210",
                "Flat 402, Sapphire Heights", "Sector 62, Near Tech Park",
                "Noida", "Uttar Pradesh", "201309", "Home", true));
        saveAddresses(demoUid, demoAddrs);

        // Add a realistic sample delivered order so Order History + PDF Invoice + Return can be demoed immediately
        Order sampleOrder = new Order();
        sampleOrder.setOrderId("SE-2026-1042");
        sampleOrder.setUserId(demoUid);
        List<CartItem> items = new ArrayList<>();
        List<Product> products = SeedDataProvider.getProducts();
        if (!products.isEmpty()) items.add(new CartItem(products.get(6), 1)); // Sony WH-1000XM5
        sampleOrder.setItems(items);
        sampleOrder.setShippingAddress(demoAddrs.get(0));
        sampleOrder.setSubtotal(26990);
        sampleOrder.setProductDiscount(8000);
        sampleOrder.setCouponCode("WELCOME10");
        sampleOrder.setCouponDiscount(1000);
        sampleOrder.setDeliveryCharge(0);
        sampleOrder.setTotalAmount(25990);
        sampleOrder.setPaymentMethod("UPI (Sandbox)");
        sampleOrder.setPaymentRefId("UPI-SBX-849201");
        sampleOrder.setPaymentStatus("Paid (Sandbox)");
        sampleOrder.setStatus(Order.STATUS_DELIVERED);
        long now = System.currentTimeMillis();
        sampleOrder.setPlacedAt(now - 5 * 86400000L);
        sampleOrder.setEstimatedDeliveryAt(now - 86400000L);
        List<Order> orders = new ArrayList<>();
        orders.add(sampleOrder);
        saveOrders(demoUid, orders);

        prefs.edit().putBoolean(KEY_SEEDED, true).apply();
    }

    // === USERS & SESSION ===
    public Map<String, User> getUsersMap() {
        String json = prefs.getString(KEY_USERS, null);
        if (json == null) return new HashMap<>();
        Type type = new TypeToken<Map<String, User>>(){}.getType();
        Map<String, User> map = gson.fromJson(json, type);
        return map != null ? map : new HashMap<>();
    }

    public void saveUsersMap(Map<String, User> map) {
        prefs.edit().putString(KEY_USERS, gson.toJson(map)).apply();
    }

    public Map<String, String> getPasswordMap() {
        String json = prefs.getString(KEY_PASSWORDS, null);
        if (json == null) return new HashMap<>();
        Type type = new TypeToken<Map<String, String>>(){}.getType();
        Map<String, String> map = gson.fromJson(json, type);
        return map != null ? map : new HashMap<>();
    }

    public void savePasswordMap(Map<String, String> map) {
        prefs.edit().putString(KEY_PASSWORDS, gson.toJson(map)).apply();
    }

    public String getCurrentUid() {
        return prefs.getString(KEY_CURRENT_UID, null);
    }

    public void setCurrentUid(String uid) {
        if (uid == null) prefs.edit().remove(KEY_CURRENT_UID).apply();
        else prefs.edit().putString(KEY_CURRENT_UID, uid).apply();
    }

    public User getCurrentUser() {
        String uid = getCurrentUid();
        if (uid == null) return null;
        return getUsersMap().get(uid);
    }

    public User findUserByEmail(String email) {
        if (email == null) return null;
        for (User u : getUsersMap().values()) {
            if (email.equalsIgnoreCase(u.getEmail())) return u;
        }
        return null;
    }

    // === CATALOG ===
    public List<Product> getProducts() {
        String json = prefs.getString(KEY_PRODUCTS, null);
        if (json == null) return SeedDataProvider.getProducts();
        Type type = new TypeToken<List<Product>>(){}.getType();
        List<Product> list = gson.fromJson(json, type);
        return list != null ? list : SeedDataProvider.getProducts();
    }

    public void saveProducts(List<Product> list) {
        prefs.edit().putString(KEY_PRODUCTS, gson.toJson(list)).apply();
    }

    public Product getProductById(String id) {
        if (id == null) return null;
        for (Product p : getProducts()) {
            if (id.equals(p.getId())) return p;
        }
        return null;
    }

    public List<Category> getCategories() {
        String json = prefs.getString(KEY_CATEGORIES, null);
        if (json == null) return SeedDataProvider.getCategories();
        Type type = new TypeToken<List<Category>>(){}.getType();
        List<Category> list = gson.fromJson(json, type);
        return list != null ? list : SeedDataProvider.getCategories();
    }

    public void saveCategories(List<Category> list) {
        prefs.edit().putString(KEY_CATEGORIES, gson.toJson(list)).apply();
    }

    public List<Coupon> getCoupons() {
        String json = prefs.getString(KEY_COUPONS, null);
        if (json == null) return SeedDataProvider.getCoupons();
        Type type = new TypeToken<List<Coupon>>(){}.getType();
        List<Coupon> list = gson.fromJson(json, type);
        return list != null ? list : SeedDataProvider.getCoupons();
    }

    public void saveCoupons(List<Coupon> list) {
        prefs.edit().putString(KEY_COUPONS, gson.toJson(list)).apply();
    }

    // === CART ===
    private Map<String, List<CartItem>> getCartsMap() {
        String json = prefs.getString(KEY_CARTS, null);
        if (json == null) return new HashMap<>();
        Type type = new TypeToken<Map<String, List<CartItem>>>(){}.getType();
        Map<String, List<CartItem>> map = gson.fromJson(json, type);
        return map != null ? map : new HashMap<>();
    }

    public List<CartItem> getCart(String uid) {
        String key = uid != null ? uid : "guest";
        List<CartItem> list = getCartsMap().get(key);
        return list != null ? list : new ArrayList<>();
    }

    public void saveCart(String uid, List<CartItem> items) {
        String key = uid != null ? uid : "guest";
        Map<String, List<CartItem>> map = getCartsMap();
        map.put(key, items);
        prefs.edit().putString(KEY_CARTS, gson.toJson(map)).apply();
    }

    // === WISHLIST ===
    private Map<String, List<WishlistItem>> getWishlistsMap() {
        String json = prefs.getString(KEY_WISHLISTS, null);
        if (json == null) return new HashMap<>();
        Type type = new TypeToken<Map<String, List<WishlistItem>>>(){}.getType();
        Map<String, List<WishlistItem>> map = gson.fromJson(json, type);
        return map != null ? map : new HashMap<>();
    }

    public List<WishlistItem> getWishlist(String uid) {
        String key = uid != null ? uid : "guest";
        List<WishlistItem> list = getWishlistsMap().get(key);
        return list != null ? list : new ArrayList<>();
    }

    public void saveWishlist(String uid, List<WishlistItem> items) {
        String key = uid != null ? uid : "guest";
        Map<String, List<WishlistItem>> map = getWishlistsMap();
        map.put(key, items);
        prefs.edit().putString(KEY_WISHLISTS, gson.toJson(map)).apply();
    }

    // === ADDRESSES ===
    private Map<String, List<Address>> getAddressesMap() {
        String json = prefs.getString(KEY_ADDRESSES, null);
        if (json == null) return new HashMap<>();
        Type type = new TypeToken<Map<String, List<Address>>>(){}.getType();
        Map<String, List<Address>> map = gson.fromJson(json, type);
        return map != null ? map : new HashMap<>();
    }

    public List<Address> getAddresses(String uid) {
        String key = uid != null ? uid : "guest";
        List<Address> list = getAddressesMap().get(key);
        return list != null ? list : new ArrayList<>();
    }

    public void saveAddresses(String uid, List<Address> items) {
        String key = uid != null ? uid : "guest";
        Map<String, List<Address>> map = getAddressesMap();
        map.put(key, items);
        prefs.edit().putString(KEY_ADDRESSES, gson.toJson(map)).apply();
    }

    // === ORDERS ===
    private Map<String, List<Order>> getOrdersMap() {
        String json = prefs.getString(KEY_ORDERS, null);
        if (json == null) return new HashMap<>();
        Type type = new TypeToken<Map<String, List<Order>>>(){}.getType();
        Map<String, List<Order>> map = gson.fromJson(json, type);
        return map != null ? map : new HashMap<>();
    }

    public List<Order> getOrders(String uid) {
        String key = uid != null ? uid : "guest";
        List<Order> list = getOrdersMap().get(key);
        return list != null ? list : new ArrayList<>();
    }

    public void saveOrders(String uid, List<Order> items) {
        String key = uid != null ? uid : "guest";
        Map<String, List<Order>> map = getOrdersMap();
        map.put(key, items);
        prefs.edit().putString(KEY_ORDERS, gson.toJson(map)).apply();
    }

    // === REVIEWS ===
    public List<Review> getReviews() {
        String json = prefs.getString(KEY_REVIEWS, null);
        if (json == null) return SeedDataProvider.getInitialReviews();
        Type type = new TypeToken<List<Review>>(){}.getType();
        List<Review> list = gson.fromJson(json, type);
        return list != null ? list : new ArrayList<>();
    }

    public void saveReviews(List<Review> list) {
        prefs.edit().putString(KEY_REVIEWS, gson.toJson(list)).apply();
    }

    // === RETURN REQUESTS ===
    public List<ReturnRequest> getReturnRequests() {
        String json = prefs.getString(KEY_RETURNS, null);
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<List<ReturnRequest>>(){}.getType();
        List<ReturnRequest> list = gson.fromJson(json, type);
        return list != null ? list : new ArrayList<>();
    }

    public void saveReturnRequests(List<ReturnRequest> list) {
        prefs.edit().putString(KEY_RETURNS, gson.toJson(list)).apply();
    }
}

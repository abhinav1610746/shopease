package com.shopease.admin.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.shopease.admin.data.model.AdminModels.*;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Dual-mode Admin repository.
 * Connects to live Cloud Firestore automatically when app/google-services.json is configured,
 * and persists locally with SharedPreferences + Gson seeded from assets/shopease_seed.json otherwise.
 */
public class AdminStore {
    public static final String[] ORDER_STATUSES = {
            "Placed", "Confirmed", "Shipped", "Out for Delivery", "Delivered", "Cancelled", "Return Requested"
    };

    private static final String PREF = "shopease_admin_store_v1";
    private static final String KEY_LOGGED_IN = "admin_logged_in";
    private static final String KEY_SEEDED = "admin_seeded";
    private static final String KEY_PRODUCTS = "products";
    private static final String KEY_CATEGORIES = "categories";
    private static final String KEY_COUPONS = "coupons";
    private static final String KEY_ORDERS = "orders";
    private static final String KEY_CUSTOMERS = "customers";
    private static final String KEY_FREE_DEL = "free_del_threshold";
    private static final String KEY_DEL_FEE = "std_del_fee";

    private static AdminStore instance;
    private final SharedPreferences prefs;
    private final Gson gson = new Gson();
    private boolean firebaseEnabled = false;
    private FirebaseFirestore firestore;

    private AdminStore(Context ctx) {
        prefs = ctx.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
        try {
            List<FirebaseApp> apps = FirebaseApp.getApps(ctx);
            if (apps != null && !apps.isEmpty()) {
                String pid = apps.get(0).getOptions().getProjectId();
                if (pid != null && !pid.isEmpty() && !pid.contains("REPLACE_WITH")) {
                    firestore = FirebaseFirestore.getInstance();
                    firebaseEnabled = true;
                }
            }
        } catch (Throwable ignored) {}
        ensureSeeded(ctx);
    }

    public static synchronized void init(Context ctx) {
        if (instance == null) instance = new AdminStore(ctx);
    }

    public static AdminStore get() {
        return instance;
    }

    public boolean isFirebaseEnabled() { return firebaseEnabled; }

    public boolean isLoggedIn() { return prefs.getBoolean(KEY_LOGGED_IN, false); }
    public void setLoggedIn(boolean v) { prefs.edit().putBoolean(KEY_LOGGED_IN, v).apply(); }

    private void ensureSeeded(Context ctx) {
        if (prefs.getBoolean(KEY_SEEDED, false)) return;
        try (InputStream is = ctx.getAssets().open("shopease_seed.json");
             InputStreamReader r = new InputStreamReader(is, StandardCharsets.UTF_8)) {
            SeedPayload seed = gson.fromJson(r, SeedPayload.class);
            if (seed != null) {
                saveProducts(seed.products);
                saveCategories(seed.categories);
                saveCoupons(seed.coupons);
            }
        } catch (Exception ignored) {}

        long now = System.currentTimeMillis();
        long day = 86400000L;
        List<Order> demoOrders = Arrays.asList(
                new Order("SE-2026-1042", "Rahul Sharma", "Noida", "1× Sony WH-1000XM5 Headphones", 1, 25990, "UPI (Sandbox)", "UPI-SBX-849201", "Delivered", now - 5 * day),
                new Order("SE-2026-1045", "Priya Nair", "Bengaluru", "1× OnePlus Nord CE 4 5G", 1, 24999, "Card (Sandbox)", "CRD-SBX-441092", "Shipped", now - 2 * day),
                new Order("SE-2026-1048", "Aarav Verma", "Delhi", "2× Velocity Nitro Running Shoes", 2, 11998, "Cash on Delivery", "COD-772103", "Placed", now - day),
                new Order("SE-2026-1051", "Sneha Patel", "Ahmedabad", "1× Digital Rapid Air Fryer (4.2L)", 1, 6999, "UPI (Sandbox)", "UPI-SBX-663218", "Return Requested", now - 6 * day)
        );
        saveOrders(new ArrayList<>(demoOrders));

        List<Customer> demoCust = Arrays.asList(
                new Customer("demo-user-001", "Rahul Sharma", "demo@shopease.in", "9876543210", 3, 42890),
                new Customer("u-002", "Priya Nair", "priya@example.in", "9812345670", 2, 29499),
                new Customer("u-003", "Aarav Verma", "aarav@example.in", "9899001122", 1, 11998),
                new Customer("u-004", "Sneha Patel", "sneha@example.in", "9725004433", 4, 31200)
        );
        saveCustomers(new ArrayList<>(demoCust));
        prefs.edit().putBoolean(KEY_SEEDED, true).apply();
    }

    public List<Product> getProducts() {
        return readList(KEY_PRODUCTS, new TypeToken<List<Product>>(){}.getType());
    }
    public void saveProducts(List<Product> list) {
        prefs.edit().putString(KEY_PRODUCTS, gson.toJson(list)).apply();
    }
    public void upsertProduct(Product p) {
        List<Product> list = getProducts();
        boolean found = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id.equals(p.id)) {
                list.set(i, p);
                found = true;
                break;
            }
        }
        if (!found) list.add(0, p);
        saveProducts(list);
        if (firebaseEnabled && firestore != null) {
            firestore.collection("products").document(p.id).set(p);
        }
    }
    public void deleteProduct(String id) {
        List<Product> list = getProducts();
        list.removeIf(p -> p.id.equals(id));
        saveProducts(list);
        if (firebaseEnabled && firestore != null) {
            firestore.collection("products").document(id).delete();
        }
    }

    public List<Category> getCategories() {
        return readList(KEY_CATEGORIES, new TypeToken<List<Category>>(){}.getType());
    }
    public void saveCategories(List<Category> list) {
        prefs.edit().putString(KEY_CATEGORIES, gson.toJson(list)).apply();
    }

    public List<Coupon> getCoupons() {
        return readList(KEY_COUPONS, new TypeToken<List<Coupon>>(){}.getType());
    }
    public void saveCoupons(List<Coupon> list) {
        prefs.edit().putString(KEY_COUPONS, gson.toJson(list)).apply();
        if (firebaseEnabled && firestore != null) {
            for (Coupon c : list) firestore.collection("coupons").document(c.code).set(c);
        }
    }

    public List<Order> getOrders() {
        return readList(KEY_ORDERS, new TypeToken<List<Order>>(){}.getType());
    }
    public void saveOrders(List<Order> list) {
        prefs.edit().putString(KEY_ORDERS, gson.toJson(list)).apply();
    }
    public void updateOrderStatus(String orderId, String newStatus) {
        List<Order> list = getOrders();
        for (Order o : list) {
            if (o.orderId.equals(orderId)) {
                o.status = newStatus;
                break;
            }
        }
        saveOrders(list);
        if (firebaseEnabled && firestore != null) {
            firestore.collection("orders").document(orderId).update("status", newStatus);
        }
    }

    public List<Customer> getCustomers() {
        return readList(KEY_CUSTOMERS, new TypeToken<List<Customer>>(){}.getType());
    }
    public void saveCustomers(List<Customer> list) {
        prefs.edit().putString(KEY_CUSTOMERS, gson.toJson(list)).apply();
    }

    public int getFreeDeliveryThreshold() { return prefs.getInt(KEY_FREE_DEL, 999); }
    public int getStandardDeliveryFee() { return prefs.getInt(KEY_DEL_FEE, 49); }
    public void saveSettings(int threshold, int fee) {
        prefs.edit().putInt(KEY_FREE_DEL, threshold).putInt(KEY_DEL_FEE, fee).apply();
    }

    private <T> List<T> readList(String key, Type type) {
        String json = prefs.getString(key, null);
        if (json == null) return new ArrayList<>();
        List<T> list = gson.fromJson(json, type);
        return list != null ? list : new ArrayList<>();
    }
}

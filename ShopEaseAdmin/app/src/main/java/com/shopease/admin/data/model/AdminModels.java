package com.shopease.admin.data.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class AdminModels {
    public static class Product implements Serializable {
        public String id;
        public String name;
        public String brand;
        public String categoryId;
        public String categoryName;
        public String description;
        public double originalPrice;
        public double sellingPrice;
        public double rating;
        public int reviewCount;
        public int stock;
        public List<String> imageUrls = new ArrayList<>();
        public List<String> highlights = new ArrayList<>();
        public boolean featured;
        public boolean trending;
        public boolean recommended;

        public Product() {}

        public String primaryImage() {
            return (imageUrls != null && !imageUrls.isEmpty()) ? imageUrls.get(0) : "";
        }

        public int discountPercent() {
            if (originalPrice <= sellingPrice || originalPrice <= 0) return 0;
            return (int) Math.round(((originalPrice - sellingPrice) / originalPrice) * 100.0);
        }
    }

    public static class Category implements Serializable {
        public String id;
        public String name;
        public String subtitle;
        public String imageUrl;
        public int productCount;
        public Category() {}
    }

    public static class Coupon implements Serializable {
        public String code;
        public String title;
        public String description;
        public String type; // PERCENT, FLAT, FREE_SHIP
        public double value;
        public double minOrderAmount;
        public double maxDiscount;
        public boolean active = true;
        public Coupon() {}
    }

    public static class Customer implements Serializable {
        public String uid;
        public String fullName;
        public String email;
        public String phone;
        public int orderCount;
        public double totalSpend;
        public Customer() {}
        public Customer(String uid, String fullName, String email, String phone, int orderCount, double totalSpend) {
            this.uid = uid; this.fullName = fullName; this.email = email;
            this.phone = phone; this.orderCount = orderCount; this.totalSpend = totalSpend;
        }
    }

    public static class Order implements Serializable {
        public String orderId;
        public String customerName;
        public String customerCity;
        public String itemsSummary;
        public int itemCount;
        public double totalAmount;
        public String paymentMethod;
        public String paymentRefId;
        public String status;
        public long placedAt;
        public Order() {}
        public Order(String orderId, String customerName, String customerCity, String itemsSummary,
                     int itemCount, double totalAmount, String paymentMethod, String paymentRefId,
                     String status, long placedAt) {
            this.orderId = orderId; this.customerName = customerName; this.customerCity = customerCity;
            this.itemsSummary = itemsSummary; this.itemCount = itemCount; this.totalAmount = totalAmount;
            this.paymentMethod = paymentMethod; this.paymentRefId = paymentRefId;
            this.status = status; this.placedAt = placedAt;
        }
    }

    public static class SeedPayload {
        public List<Product> products = new ArrayList<>();
        public List<Category> categories = new ArrayList<>();
        public List<Coupon> coupons = new ArrayList<>();
    }
}

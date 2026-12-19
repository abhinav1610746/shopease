package com.shopease.app.data.model;

import java.io.Serializable;

public class WishlistItem implements Serializable {
    private String productId;
    private String productName;
    private String brand;
    private String imageUrl;
    private double originalPrice;
    private double sellingPrice;
    private double rating;
    private int stock;
    private long addedAt;

    public WishlistItem() {}

    public WishlistItem(Product product) {
        this.productId = product.getId();
        this.productName = product.getName();
        this.brand = product.getBrand();
        this.imageUrl = product.getPrimaryImageUrl();
        this.originalPrice = product.getOriginalPrice();
        this.sellingPrice = product.getSellingPrice();
        this.rating = product.getRating();
        this.stock = product.getStock();
        this.addedAt = System.currentTimeMillis();
    }

    public int getDiscountPercent() {
        if (originalPrice <= 0 || sellingPrice >= originalPrice) return 0;
        return (int) Math.round(((originalPrice - sellingPrice) / originalPrice) * 100.0);
    }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public double getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(double originalPrice) { this.originalPrice = originalPrice; }

    public double getSellingPrice() { return sellingPrice; }
    public void setSellingPrice(double sellingPrice) { this.sellingPrice = sellingPrice; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public long getAddedAt() { return addedAt; }
    public void setAddedAt(long addedAt) { this.addedAt = addedAt; }
}

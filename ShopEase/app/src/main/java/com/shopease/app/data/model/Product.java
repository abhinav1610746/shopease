package com.shopease.app.data.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Product implements Serializable {
    private String id;
    private String name;
    private String brand;
    private String categoryId;
    private String categoryName;
    private String description;
    private double originalPrice;
    private double sellingPrice;
    private double rating;
    private int reviewCount;
    private int stock;
    private List<String> imageUrls = new ArrayList<>();
    private List<String> highlights = new ArrayList<>();
    private boolean featured;
    private boolean trending;
    private boolean recommended;
    private long createdAt;

    public Product() {}

    public Product(String id, String name, String brand, String categoryId, String categoryName,
                   String description, double originalPrice, double sellingPrice,
                   double rating, int reviewCount, int stock,
                   List<String> imageUrls, List<String> highlights,
                   boolean featured, boolean trending, boolean recommended) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.description = description;
        this.originalPrice = originalPrice;
        this.sellingPrice = sellingPrice;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.stock = stock;
        this.imageUrls = imageUrls != null ? imageUrls : new ArrayList<>();
        this.highlights = highlights != null ? highlights : new ArrayList<>();
        this.featured = featured;
        this.trending = trending;
        this.recommended = recommended;
        this.createdAt = System.currentTimeMillis();
    }

    public int getDiscountPercent() {
        if (originalPrice <= 0 || sellingPrice >= originalPrice) return 0;
        return (int) Math.round(((originalPrice - sellingPrice) / originalPrice) * 100.0);
    }

    public String getPrimaryImageUrl() {
        return (imageUrls != null && !imageUrls.isEmpty()) ? imageUrls.get(0) : "";
    }

    public boolean isInStock() {
        return stock > 0;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(double originalPrice) { this.originalPrice = originalPrice; }

    public double getSellingPrice() { return sellingPrice; }
    public void setSellingPrice(double sellingPrice) { this.sellingPrice = sellingPrice; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public List<String> getImageUrls() { return imageUrls; }
    public void setImageUrls(List<String> imageUrls) { this.imageUrls = imageUrls; }

    public List<String> getHighlights() { return highlights; }
    public void setHighlights(List<String> highlights) { this.highlights = highlights; }

    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }

    public boolean isTrending() { return trending; }
    public void setTrending(boolean trending) { this.trending = trending; }

    public boolean isRecommended() { return recommended; }
    public void setRecommended(boolean recommended) { this.recommended = recommended; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}

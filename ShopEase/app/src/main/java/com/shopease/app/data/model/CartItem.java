package com.shopease.app.data.model;

import java.io.Serializable;

public class CartItem implements Serializable {
    private String productId;
    private String productName;
    private String brand;
    private String imageUrl;
    private double originalPrice;
    private double sellingPrice;
    private int quantity;
    private int maxStock;

    public CartItem() {}

    public CartItem(Product product, int quantity) {
        this.productId = product.getId();
        this.productName = product.getName();
        this.brand = product.getBrand();
        this.imageUrl = product.getPrimaryImageUrl();
        this.originalPrice = product.getOriginalPrice();
        this.sellingPrice = product.getSellingPrice();
        this.quantity = quantity;
        this.maxStock = Math.max(1, product.getStock());
    }

    public double getLineTotal() {
        return sellingPrice * quantity;
    }

    public double getLineMrpTotal() {
        return originalPrice * quantity;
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

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getMaxStock() { return maxStock; }
    public void setMaxStock(int maxStock) { this.maxStock = maxStock; }
}

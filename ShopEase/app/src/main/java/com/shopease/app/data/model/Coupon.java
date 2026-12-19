package com.shopease.app.data.model;

import java.io.Serializable;

public class Coupon implements Serializable {
    private String code;
    private String title;
    private String description;
    private String type; // PERCENT, FLAT, FREE_SHIP
    private double value;
    private double minOrderAmount;
    private double maxDiscount;
    private boolean active;

    public Coupon() {}

    public Coupon(String code, String title, String description, String type, double value,
                  double minOrderAmount, double maxDiscount, boolean active) {
        this.code = code;
        this.title = title;
        this.description = description;
        this.type = type;
        this.value = value;
        this.minOrderAmount = minOrderAmount;
        this.maxDiscount = maxDiscount;
        this.active = active;
    }

    public double calculateDiscount(double subtotal, double deliveryCharge) {
        if (!active || subtotal < minOrderAmount) return 0;
        if ("PERCENT".equals(type)) {
            double discount = subtotal * (value / 100.0);
            if (maxDiscount > 0) discount = Math.min(discount, maxDiscount);
            return Math.round(discount);
        } else if ("FLAT".equals(type)) {
            return Math.min(value, subtotal);
        } else if ("FREE_SHIP".equals(type)) {
            return deliveryCharge;
        }
        return 0;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }

    public double getMinOrderAmount() { return minOrderAmount; }
    public void setMinOrderAmount(double minOrderAmount) { this.minOrderAmount = minOrderAmount; }

    public double getMaxDiscount() { return maxDiscount; }
    public void setMaxDiscount(double maxDiscount) { this.maxDiscount = maxDiscount; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}

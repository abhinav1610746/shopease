package com.shopease.app.data.model;

import java.io.Serializable;

public class Banner implements Serializable {
    private String id;
    private String title;
    private String subtitle;
    private String ctaText;
    private String couponCode;
    private String categoryId;
    private String startColor;
    private String endColor;
    private String badgeText;

    public Banner() {}

    public Banner(String id, String title, String subtitle, String ctaText, String couponCode,
                  String categoryId, String startColor, String endColor, String badgeText) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.ctaText = ctaText;
        this.couponCode = couponCode;
        this.categoryId = categoryId;
        this.startColor = startColor;
        this.endColor = endColor;
        this.badgeText = badgeText;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getSubtitle() { return subtitle; }
    public String getCtaText() { return ctaText; }
    public String getCouponCode() { return couponCode; }
    public String getCategoryId() { return categoryId; }
    public String getStartColor() { return startColor; }
    public String getEndColor() { return endColor; }
    public String getBadgeText() { return badgeText; }
}

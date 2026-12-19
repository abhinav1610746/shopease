package com.shopease.app.data.model;

import java.io.Serializable;

public class Category implements Serializable {
    private String id;
    private String name;
    private String subtitle;
    private String imageUrl;
    private String accentHex;
    private int productCount;

    public Category() {}

    public Category(String id, String name, String subtitle, String imageUrl, String accentHex, int productCount) {
        this.id = id;
        this.name = name;
        this.subtitle = subtitle;
        this.imageUrl = imageUrl;
        this.accentHex = accentHex;
        this.productCount = productCount;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getAccentHex() { return accentHex; }
    public void setAccentHex(String accentHex) { this.accentHex = accentHex; }

    public int getProductCount() { return productCount; }
    public void setProductCount(int productCount) { this.productCount = productCount; }
}

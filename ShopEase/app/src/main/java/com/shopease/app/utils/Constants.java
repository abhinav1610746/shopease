package com.shopease.app.utils;

public final class Constants {
    private Constants() {}

    // Firestore Collections (all 10 requested collections)
    public static final String COL_USERS = "users";
    public static final String COL_PRODUCTS = "products";
    public static final String COL_CATEGORIES = "categories";
    public static final String COL_CARTS = "carts";
    public static final String COL_WISHLISTS = "wishlists";
    public static final String COL_ORDERS = "orders";
    public static final String COL_ADDRESSES = "addresses";
    public static final String COL_REVIEWS = "reviews";
    public static final String COL_COUPONS = "coupons";
    public static final String COL_RETURN_REQUESTS = "return_requests";

    // Delivery Policy
    public static final double FREE_DELIVERY_THRESHOLD = 999.0;
    public static final double STANDARD_DELIVERY_CHARGE = 49.0;

    // Intent Extras
    public static final String EXTRA_PRODUCT_ID = "extra_product_id";
    public static final String EXTRA_CATEGORY_ID = "extra_category_id";
    public static final String EXTRA_CATEGORY_NAME = "extra_category_name";
    public static final String EXTRA_SEARCH_QUERY = "extra_search_query";
    public static final String EXTRA_SECTION_FILTER = "extra_section_filter";
    public static final String EXTRA_ORDER_ID = "extra_order_id";
    public static final String EXTRA_ADDRESS = "extra_address";
    public static final String EXTRA_SELECT_ADDRESS_MODE = "extra_select_address_mode";
    public static final String EXTRA_BUY_NOW_PRODUCT_ID = "extra_buy_now_product_id";
    public static final String EXTRA_BUY_NOW_QTY = "extra_buy_now_qty";
    public static final String EXTRA_OPEN_TAB = "extra_open_tab";
    public static final String EXTRA_COUPON_CODE = "extra_coupon_code";

    // Section Filters
    public static final String SECTION_FEATURED = "featured";
    public static final String SECTION_TRENDING = "trending";
    public static final String SECTION_RECOMMENDED = "recommended";
    public static final String SECTION_ALL = "all";

    // Payment Modes
    public static final String PAY_COD = "Cash on Delivery";
    public static final String PAY_UPI = "UPI (Sandbox)";
    public static final String PAY_CARD = "Card (Sandbox)";
}

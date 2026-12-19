package com.shopease.app.data.local;

import com.shopease.app.data.model.Banner;
import com.shopease.app.data.model.Category;
import com.shopease.app.data.model.Coupon;
import com.shopease.app.data.model.Product;
import com.shopease.app.data.model.Review;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Provides realistic Indian e-commerce seed data: 6 categories, 36 products,
 * promotional banners, discount coupons, and initial reviews.
 * Matches seed/shopease_seed.json used for Cloud Firestore seeding.
 */
public final class SeedDataProvider {
    private SeedDataProvider() {}

    public static List<Banner> getBanners() {
        List<Banner> list = new ArrayList<>();
        list.add(new Banner("b1", "Mega Tech Fest", "Up to 45% Off on Flagship 5G Smartphones",
                "Shop Mobiles", "FESTIVE15", "smartphones", "#312E81", "#4F46E5", "LIVE NOW"));
        list.add(new Banner("b2", "Sound & Vision Sale", "Premium Headphones, Buds & Smart Displays",
                "Explore Deals", "SAVE200", "electronics", "#4F46E5", "#7C3AED", "BESTSELLERS"));
        list.add(new Banner("b3", "Style Refresh 2026", "Trending Kurtas, Streetwear & Sneakers",
                "Shop Fashion", "WELCOME10", "clothing", "#5B21B6", "#818CF8", "EXTRA 10% OFF"));
        list.add(new Banner("b4", "Smart Home Upgrades", "Air Fryers, Purifiers & Kitchen Essentials",
                "Upgrade Home", "FREESHIP", "appliances", "#1E3A8A", "#6366F1", "FREE DELIVERY"));
        return list;
    }

    public static List<Category> getCategories() {
        List<Category> list = new ArrayList<>();
        list.add(new Category("smartphones", "Smartphones", "5G Flagships & Budget",
                "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=600&q=80", "#EEF2FF", 6));
        list.add(new Category("electronics", "Electronics", "Audio, Tablets & More",
                "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=600&q=80", "#F5F3FF", 6));
        list.add(new Category("clothing", "Clothing", "Men & Women Fashion",
                "https://images.unsplash.com/photo-1523381210434-271e8be1f52b?auto=format&fit=crop&w=600&q=80", "#EFF6FF", 6));
        list.add(new Category("footwear", "Footwear", "Sneakers, Boots & Sports",
                "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=600&q=80", "#FDF2F8", 6));
        list.add(new Category("accessories", "Accessories", "Watches, Bags & Essentials",
                "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=600&q=80", "#ECFDF5", 6));
        list.add(new Category("appliances", "Home Appliances", "Smart Kitchen & Living",
                "https://images.unsplash.com/photo-1556911220-bff31c812dba?auto=format&fit=crop&w=600&q=80", "#FFFBEB", 6));
        return list;
    }

    public static List<Coupon> getCoupons() {
        List<Coupon> list = new ArrayList<>();
        list.add(new Coupon("WELCOME10", "10% Off First Order", "Get 10% instant off up to ₹1,000 on orders above ₹499", "PERCENT", 10, 499, 1000, true));
        list.add(new Coupon("SAVE200", "Flat ₹200 Off", "Save ₹200 on electronics, fashion & more above ₹1,499", "FLAT", 200, 1499, 200, true));
        list.add(new Coupon("FESTIVE15", "15% Festive Offer", "Extra 15% off up to ₹2,500 on orders above ₹2,999", "PERCENT", 15, 2999, 2500, true));
        list.add(new Coupon("FREESHIP", "Free Delivery", "Zero shipping fee on your order above ₹299", "FREE_SHIP", 49, 299, 49, true));
        return list;
    }

    public static List<Product> getProducts() {
        List<Product> p = new ArrayList<>();

        // === SMARTPHONES (6) ===
        p.add(new Product("sp-01", "OnePlus Nord CE 4 5G (8GB, 256GB)", "OnePlus", "smartphones", "Smartphones",
                "Experience silky-smooth 120Hz AMOLED visuals, Snapdragon 7 Gen 3 performance, and 100W SUPERVOOC charging that powers your day in minutes.",
                28999, 24999, 4.5, 428, 18,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1592899677977-9c10ca588bbd?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("Snapdragon 7 Gen 3 5G", "5500mAh Battery + 100W Fast Charge", "50MP Sony OIS Camera", "120Hz FHD+ AMOLED Display"),
                true, true, true));

        p.add(new Product("sp-02", "Samsung Galaxy S24 FE 5G (8GB, 128GB)", "Samsung", "smartphones", "Smartphones",
                "Galaxy AI comes to the Fan Edition with a pro-grade triple camera system, Dynamic AMOLED 2X display, and IP68 water resistance.",
                59999, 47999, 4.6, 312, 12,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1610945415295-d9bbf067e59c?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1580910051074-3eb694886505?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("Galaxy AI Photo & Translate", "6.7\" Dynamic AMOLED 2X 120Hz", "50MP + 12MP + 8MP Telephoto", "IP68 Dust & Water Resistant"),
                true, false, true));

        p.add(new Product("sp-03", "iQOO Neo 9 Pro 5G (12GB, 256GB)", "iQOO", "smartphones", "Smartphones",
                "Built for mobile gamers and power users with flagship Snapdragon 8 Gen 2, dedicated Q1 supercomputing chip, and dual-tone vegan leather finish.",
                41999, 34999, 4.7, 256, 9,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1598327105666-5b89351aff97?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("Snapdragon 8 Gen 2 Flagship", "144Hz LTPO AMOLED Display", "120W FlashCharge", "50MP Sony IMX920 Night Camera"),
                false, true, false));

        p.add(new Product("sp-04", "Google Pixel 8a (8GB, 128GB)", "Google", "smartphones", "Smartphones",
                "Pure Android with Google Tensor G3, industry-leading computational photography, Best Take, Audio Magic Eraser, and 7 years of updates.",
                52999, 42999, 4.6, 189, 15,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1592750475338-74b7b21085ab?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1512054502232-10a0a035d672?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("Google Tensor G3 Processor", "64MP Main + Magic Editor", "7 Years OS & Security Updates", "Wireless Charging Support"),
                true, false, true));

        p.add(new Product("sp-05", "Redmi Note 13 Pro 5G (8GB, 128GB)", "Xiaomi", "smartphones", "Smartphones",
                "Capture crystal-clear 200MP shots with OIS, enjoy a super-crisp 1.5K AMOLED screen protected by Gorilla Glass Victus, and all-day battery life.",
                28999, 21999, 4.3, 610, 26,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1565849904461-04a58ad377e0?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1598327105666-5b89351aff97?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("200MP Ultra-Clear OIS Camera", "1.5K 120Hz AMOLED Display", "67W Turbo Charging", "Corning Gorilla Glass Victus"),
                false, true, false));

        p.add(new Product("sp-06", "Realme Narzo 70 Pro 5G (8GB, 256GB)", "Realme", "smartphones", "Smartphones",
                "Sleek Horizon Glass design with flagship Sony IMX890 sensor, innovative Air Gestures, and ultra-responsive 120Hz AMOLED viewing.",
                24999, 17999, 4.2, 344, 22,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1580910051074-3eb694886505?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("50MP Sony IMX890 OIS Sensor", "Dual-Tone Horizon Glass Design", "67W SUPERVOOC Charge", "Air Gesture Controls"),
                false, false, true));

        // === ELECTRONICS (6) ===
        p.add(new Product("el-01", "Sony WH-1000XM5 Wireless ANC Headphones", "Sony", "electronics", "Electronics",
                "Industry-leading noise cancellation powered by dual processors and eight microphones. Enjoy 30 hours of battery life and studio-grade LDAC audio.",
                34990, 26990, 4.8, 520, 14,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1484704849700-f032a568e944?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("Industry-Leading Multi-Mic ANC", "30-Hour Battery Life", "Multipoint Bluetooth 5.2", "Ultra-Plush Soft Fit Leather"),
                true, true, true));

        p.add(new Product("el-02", "boAt Airdopes 141 ANC TWS Earbuds", "boAt", "electronics", "Electronics",
                "Tune out distractions with up to 32dB Active Noise Cancellation, 42 hours total playback, low-latency BEAST Mode for gaming, and IPX5 sweat resistance.",
                4490, 1499, 4.2, 1840, 45,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("32dB Active Noise Cancellation", "42H Playback + ASAP Charge", "50ms Low Latency Mode", "IPX5 Splash & Sweat Resistant"),
                false, true, true));

        p.add(new Product("el-03", "Apple iPad 10th Gen (10.9\", Wi-Fi, 64GB)", "Apple", "electronics", "Electronics",
                "Stunning all-screen 10.9-inch Liquid Retina display, A14 Bionic chip, landscape 12MP Ultra Wide front camera with Center Stage, and USB-C connectivity.",
                39900, 32900, 4.7, 298, 11,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1561154464-82e9adf32764?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("10.9\" Liquid Retina Display", "A14 Bionic Chip", "12MP Ultra Wide Center Stage", "All-Day 10H Battery Life"),
                true, false, false));

        p.add(new Product("el-04", "JBL Flip 6 Portable Bluetooth Speaker", "JBL", "electronics", "Electronics",
                "Bold JBL Original Pro Sound with dual passive radiators, IP67 waterproof & dustproof protection, and 12 hours of nonstop outdoor playtime.",
                13999, 8999, 4.6, 476, 20,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1545454675-3531b543be5d?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("2-Way Speaker System (30W)", "IP67 Waterproof & Dustproof", "12 Hours Playtime", "PartyBoost Multi-Speaker Pairing"),
                false, true, false));

        p.add(new Product("el-05", "Kindle Paperwhite 11th Gen (16GB)", "Amazon", "electronics", "Electronics",
                "Read comfortably in bright sunlight or at night with a 6.8\" glare-free 300 ppi display, adjustable warm light, waterproof build, and 10-week battery.",
                15999, 13499, 4.7, 389, 16,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1592496431122-2349e0fbc666?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("6.8\" Glare-Free 300 ppi Screen", "Adjustable Warm Light", "IPX8 Waterproof Design", "Up to 10 Weeks Battery"),
                false, false, true));

        p.add(new Product("el-06", "Dell 24\" FHD IPS Monitor (75Hz)", "Dell", "electronics", "Electronics",
                "Ultra-thin bezel 23.8-inch IPS display with ComfortView anti-glare protection, 99% sRGB color accuracy, and smooth AMD FreeSync visuals.",
                14999, 9899, 4.4, 214, 13,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1587829741301-dc798b83add3?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("23.8\" Full HD IPS Panel", "3-Sided Ultra-Thin Bezels", "75Hz Refresh + FreeSync", "ComfortView Low Blue Light"),
                false, false, false));

        // === CLOTHING (6) ===
        p.add(new Product("cl-01", "Premium Indigo Cotton Kurta", "Fabindia", "clothing", "Clothing",
                "Hand-crafted breathable pure cotton kurta in rich indigo tones. Ideal for festive celebrations, casual outings, and all-day summer comfort.",
                2499, 1399, 4.5, 290, 32,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("100% Pure Breathable Cotton", "Tailored Comfort Fit", "Mandarin Collar with Wood Buttons", "Machine Wash Cold"),
                true, false, true));

        p.add(new Product("cl-02", "Classic Washed Denim Jacket", "Levi's", "clothing", "Clothing",
                "Timeless trucker silhouette crafted from durable mid-weight cotton denim with antique brass buttons and subtle vintage fade.",
                4999, 2999, 4.6, 412, 19,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1576995853123-5a10305d93c0?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1551537482-f2075a1d41f2?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("Heavyweight Pure Cotton Denim", "Regular Trucker Fit", "Twin Chest Flap Pockets", "All-Season Layering Piece"),
                true, true, false));

        p.add(new Product("cl-03", "Slim Fit Oxford Formal Shirt", "Allen Solly", "clothing", "Clothing",
                "Crisp wrinkle-resistant Oxford cotton shirt engineered for sharp office meetings and evening dinners without compromising breathability.",
                2299, 1299, 4.3, 338, 40,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("Easy-Iron Oxford Cotton", "Modern Slim Fit", "Reinforced Collar Stays", "Breathable All-Day Weave"),
                false, false, true));

        p.add(new Product("cl-04", "Heavyweight Oversized Fleece Hoodie", "HRX", "clothing", "Clothing",
                "Ultra-soft brushed fleece hoodie with relaxed drop-shoulder fit, double-lined hood, and deep kangaroo pocket for effortless streetwear style.",
                2999, 1699, 4.5, 505, 28,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1556821840-3a63f95609a7?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1523381210434-271e8be1f52b?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("380 GSM Brushed Cotton Fleece", "Relaxed Drop-Shoulder Fit", "Ribbed Cuffs & Hem", "Unisex Streetwear Essential"),
                false, true, true));

        p.add(new Product("cl-05", "Floral Embroidered Anarkali Set", "Biba", "clothing", "Clothing",
                "Graceful festive Anarkali kurta paired with matching straight pants and a sheer organza dupatta featuring delicate zari border accents.",
                4599, 2699, 4.6, 224, 14,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1583391733956-6c78276477e2?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("3-Piece Festive Ethnic Set", "Intricate Thread Embroidery", "Soft Viscose Inner Lining", "Includes Organza Dupatta"),
                true, false, false));

        p.add(new Product("cl-06", "Stretch Cotton Tapered Chinos", "U.S. Polo Assn.", "clothing", "Clothing",
                "Versatile mid-rise chino trousers blended with 2% elastane for superior mobility, clean tapered cuffs, and smart-casual polish.",
                2699, 1599, 4.4, 198, 35,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1473966968600-fa801b869a1a?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1523381210434-271e8be1f52b?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("98% Cotton, 2% Elastane", "Comfortable Tapered Fit", "Garment-Dyed Fade Resistant", "4 Functional Deep Pockets"),
                false, false, false));

        // === FOOTWEAR (6) ===
        p.add(new Product("fw-01", "Velocity Nitro Running Shoes", "Nike", "footwear", "Footwear",
                "Responsive foam cushioning meets breathable engineered mesh to deliver featherlight energy return on daily runs and gym workouts.",
                8995, 5999, 4.7, 645, 24,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1460353581641-37baddab0fa2?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("Responsive Cushion Foam Midsole", "Breathable Knit Mesh Upper", "High-Traction Rubber Outsole", "Lightweight 248g Build"),
                true, true, true));

        p.add(new Product("fw-02", "Classic White Court Sneakers", "Adidas", "footwear", "Footwear",
                "Minimalist everyday sneakers featuring clean synthetic leather, soft Cloudfoam sockliner, and durable cupsole designed to match any outfit.",
                5999, 3499, 4.5, 488, 30,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1525966222134-fcfa99b8ae77?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("Timeless Low-Top Silhouette", "Plush Cloudfoam Insole", "Easy-Clean Upper", "Flexible Grippy Sole"),
                false, true, true));

        p.add(new Product("fw-03", "Handcrafted Leather Chelsea Boots", "Woodland", "footwear", "Footwear",
                "Full-grain tan leather ankle boots with elastic side gussets, cushioned footbed, and rugged stitched outsole built for Indian weather.",
                6495, 4299, 4.4, 174, 11,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1608256246200-53e635b5b65f?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("Genuine Full-Grain Leather", "Slip-On Elastic Side Panels", "Anti-Slip TPR Lug Sole", "Memory Foam Footbed"),
                true, false, false));

        p.add(new Product("fw-04", "Retro High-Top Canvas Sneakers", "Converse", "footwear", "Footwear",
                "Iconic high-top silhouette with reinforced canvas upper, vulcanized rubber toe cap, and OrthoLite cushioning for timeless comfort.",
                4999, 3299, 4.6, 392, 20,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1525966222134-fcfa99b8ae77?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("Durable Heavy Canvas Upper", "OrthoLite Cushioned Insole", "Vulcanized Diamond Outsole", "Classic Ankle Patch Detail"),
                false, false, true));

        p.add(new Product("fw-05", "AeroTrail Outdoor Sports Sandals", "Puma", "footwear", "Footwear",
                "Breathable quick-dry Velcro strap sandals engineered with contoured EVA footbeds for monsoon commutes, hikes, and relaxed weekends.",
                2999, 1799, 4.2, 236, 36,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1603487742131-4160ec999306?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("3-Point Adjustable Straps", "Quick-Dry Cushioned Padding", "Anti-Skid Grip Tread", "All-Weather Ready"),
                false, false, false));

        p.add(new Product("fw-06", "Executive Leather Derby Oxfords", "Clarks", "footwear", "Footwear",
                "Sophisticated formal lace-ups crafted from smooth polished leather with breathable lining and shock-absorbing heel support.",
                5999, 3799, 4.5, 162, 16,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1614252369475-531eba835eb1?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1608256246200-53e635b5b65f?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("Polished Genuine Leather", "Padded Heel Collar", "Formal Round-Toe Profile", "Lightweight Flex Sole"),
                false, false, false));

        // === ACCESSORIES (6) ===
        p.add(new Product("ac-01", "ChronoPulse AMOLED Smartwatch", "Noise", "accessories", "Accessories",
                "Vivid 1.43\" Always-On AMOLED dial, Bluetooth calling, SpO2 & heart-rate monitoring, 100+ sports modes, and 7-day battery backup.",
                5999, 2799, 4.4, 790, 38,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1546868871-7041f2a55e12?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("1.43\" AMOLED Always-On Display", "HD Bluetooth Calling", "Heart Rate, SpO2 & Sleep Track", "IP68 Water Resistant"),
                true, true, true));

        p.add(new Product("ac-02", "Minimalist Chronograph Analog Watch", "Fossil", "accessories", "Accessories",
                "Brushed stainless steel bezel paired with rich brown leather strap and precision quartz chronograph movement for versatile styling.",
                11995, 7499, 4.7, 265, 13,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1524805444758-089113d48a6d?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("Precision Quartz Chronograph", "Genuine Saddle Leather Strap", "5 ATM Water Resistance", "2-Year Manufacturer Warranty"),
                false, true, false));

        p.add(new Product("ac-03", "Polarized Aviator UV400 Sunglasses", "Ray-Ban", "accessories", "Accessories",
                "Lightweight titanium-alloy frame fitted with anti-glare polarized lenses offering 100% UVA/UVB protection while driving or travelling.",
                8590, 5490, 4.6, 310, 21,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1572635196237-14b3f281503f?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1511499767150-a48a237f0083?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("UV400 Polarized Glass Lenses", "Ultra-Light Metal Frame", "Soft Nose Pads for Fit", "Includes Hard Travel Case"),
                false, false, true));

        p.add(new Product("ac-04", "Urban Waterproof Laptop Backpack (30L)", "Mokobara", "accessories", "Accessories",
                "Ergonomic college and office backpack with padded 16\" laptop compartment, hidden anti-theft pocket, luggage sleeve, and USB pass-through.",
                3999, 2499, 4.5, 428, 29,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1622560480605-d83c853bc5c3?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("Fits up to 16\" Laptop", "Water-Repellent Ballistic Nylon", "USB Charging Port Slot", "Breathable Air-Mesh Back"),
                true, false, true));

        p.add(new Product("ac-05", "RFID-Safe Slim Leather Bifold Wallet", "Titan", "accessories", "Accessories",
                "Crafted from supple top-grain leather with built-in RFID blocking lining, 8 card slots, twin currency sleeves, and coin pouch.",
                1799, 999, 4.4, 344, 52,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1627123424574-724758594e93?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("RFID Theft Protection", "100% Top-Grain Leather", "8 Card Slots + Coin Pocket", "Gift Box Included"),
                false, false, false));

        p.add(new Product("ac-06", "Tech Cable & Gadget Travel Organizer", "DailyObjects", "accessories", "Accessories",
                "Compact water-resistant pouch with elastic loops and mesh dividers to keep chargers, power banks, SSDs, and earbuds tangle-free.",
                1499, 799, 4.3, 219, 44,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1584917865442-de89df76afd3?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("Shock-Padded Ripstop Shell", "Dedicated Power Bank Pocket", "YKK Smooth Dual Zipper", "Fits Easily in Any Backpack"),
                false, false, false));

        // === HOME APPLIANCES (6) ===
        p.add(new Product("ha-01", "Digital Rapid Air Fryer (4.2L)", "Philips", "appliances", "Home Appliances",
                "Cook crispy fries, samosas, and tandoori favorites with up to 90% less fat using Rapid Air technology and 7 one-touch preset menus.",
                9995, 6999, 4.6, 512, 16,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1556911220-bff31c812dba?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1585515320310-259814833e62?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("4.2L Family Basket Capacity", "Up to 90% Less Oil Cooking", "Touch LED with 7 Presets", "Dishwasher-Safe Non-Stick Pan"),
                true, true, true));

        p.add(new Product("ha-02", "True HEPA Smart Air Purifier", "Dyson", "appliances", "Home Appliances",
                "Captures 99.97% of PM2.5 dust, allergens, and odors with real-time AQI display, whisper-quiet night mode, and app scheduling.",
                18999, 12999, 4.7, 204, 8,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1585771724684-38269d6639fd?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1556911220-bff31c812dba?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("H13 True HEPA + Carbon Filter", "Covers up to 480 sq. ft.", "Live PM2.5 Color Ring", "Ultra-Quiet 24dB Sleep Mode"),
                true, false, false));

        p.add(new Product("ha-03", "750W Pro Mixer Grinder (3 Jars)", "Prestige", "appliances", "Home Appliances",
                "Heavy-duty copper motor engineered for tough Indian spices, dosa batter, and smoothies with overload protection and stainless jars.",
                5295, 3499, 4.3, 682, 27,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1570222094114-d054a817e56b?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1556911220-bff31c812dba?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("750W Pure Copper Motor", "3 Food-Grade SS Jars", "3-Speed + Pulse Control", "Thermal Overload Protection"),
                false, true, true));

        p.add(new Product("ha-04", "Smart Touch Induction Cooktop (2000W)", "Havells", "appliances", "Home Appliances",
                "Fast, flameless cooking with crystal micro-plate surface, auto pan detection, timer shut-off, and 7 Indian cooking presets.",
                4495, 2599, 4.4, 326, 22,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1584269600464-37b1b58a9fe7?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1556911220-bff31c812dba?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("2000W Rapid Heat Coil", "7 Preset Indian Menus", "Auto Power-Off Safety", "Easy-Clean Crystal Glass Top"),
                false, false, false));

        p.add(new Product("ha-05", "RoboClean Laser Mop Vacuum", "Roborock", "appliances", "Home Appliances",
                "Smart LiDAR mapping robot vacuum and wet mop with 4000Pa suction, anti-drop sensors, and automatic dock recharging.",
                29999, 19999, 4.6, 158, 7,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1558317374-067fb5f30001?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1585771724684-38269d6639fd?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("4000Pa Strong Suction", "360° LiDAR Room Mapping", "2-in-1 Sweep & Wet Mop", "Auto Recharge & Resume"),
                false, true, false));

        p.add(new Product("ha-06", "Double-Wall Cool Touch Electric Kettle (1.8L)", "Pigeon", "appliances", "Home Appliances",
                "Boil water for tea, coffee, or instant noodles in under 3 minutes with rust-free 304 stainless steel interior and boil-dry safety.",
                1695, 899, 4.3, 945, 50,
                Arrays.asList(
                        "https://images.unsplash.com/photo-1594213114663-d94db9b17125?auto=format&fit=crop&w=800&q=80",
                        "https://images.unsplash.com/photo-1556911220-bff31c812dba?auto=format&fit=crop&w=800&q=80"),
                Arrays.asList("1.8L Large Capacity", "Cool-Touch Double Wall", "1500W Fast Boil Element", "360° Cordless Swivel Base"),
                false, false, true));

        return p;
    }

    public static List<Review> getInitialReviews() {
        List<Review> list = new ArrayList<>();
        long now = System.currentTimeMillis();
        long day = 86400000L;
        list.add(new Review("rev-1", "sp-01", "u-seed-1", "Aarav Sharma", 5.0f,
                "Blazing fast charging and the display is super vibrant outdoors. Best phone under ₹25k!", now - 3 * day));
        list.add(new Review("rev-2", "sp-01", "u-seed-2", "Priya Nair", 4.5f,
                "Battery easily lasts 1.5 days with heavy college use. Camera performs great in daylight.", now - 7 * day));
        list.add(new Review("rev-3", "el-01", "u-seed-3", "Rohan Verma", 5.0f,
                "Noise cancellation completely silences metro and hostel noise. Worth every rupee.", now - 5 * day));
        list.add(new Review("rev-4", "fw-01", "u-seed-4", "Sneha Patel", 4.5f,
                "Super comfortable cushioning for 5K morning jogs. Fits true to size!", now - 2 * day));
        list.add(new Review("rev-5", "ha-01", "u-seed-5", "Vikram Singh", 5.0f,
                "Crispy snacks with barely a spoon of oil. Cleaning the basket takes 2 minutes.", now - 6 * day));
        list.add(new Review("rev-6", "ac-01", "u-seed-6", "Ananya Gupta", 4.5f,
                "AMOLED screen looks sharp and calling audio is surprisingly clear.", now - 4 * day));
        return list;
    }
}

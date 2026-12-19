package com.shopease.app.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.DocumentSnapshot;
import com.shopease.app.data.local.LocalStore;
import com.shopease.app.data.local.SeedDataProvider;
import com.shopease.app.data.model.Banner;
import com.shopease.app.data.model.Category;
import com.shopease.app.data.model.Coupon;
import com.shopease.app.data.model.Product;
import com.shopease.app.data.model.Review;
import com.shopease.app.data.remote.FirebaseManager;
import com.shopease.app.utils.Constants;
import com.shopease.app.utils.Result;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class CatalogRepository {
    private final FirebaseManager fm = FirebaseManager.getInstance();
    private final LocalStore local = LocalStore.getInstance();

    public List<Banner> getBanners() {
        return SeedDataProvider.getBanners();
    }

    public LiveData<Result<List<Category>>> getCategories() {
        MutableLiveData<Result<List<Category>>> live = new MutableLiveData<>();
        if (fm.isFirebaseEnabled()) {
            live.setValue(Result.loading());
            fm.getFirestore().collection(Constants.COL_CATEGORIES).get()
                    .addOnSuccessListener(snap -> {
                        List<Category> list = new ArrayList<>();
                        for (DocumentSnapshot d : snap.getDocuments()) {
                            Category c = d.toObject(Category.class);
                            if (c != null) list.add(c);
                        }
                        if (list.isEmpty()) list = local.getCategories();
                        live.setValue(Result.success(list));
                    })
                    .addOnFailureListener(e -> live.setValue(Result.success(local.getCategories())));
        } else {
            live.setValue(Result.success(local.getCategories()));
        }
        return live;
    }

    public LiveData<Result<List<Product>>> getProducts() {
        MutableLiveData<Result<List<Product>>> live = new MutableLiveData<>();
        if (fm.isFirebaseEnabled()) {
            live.setValue(Result.loading());
            fm.getFirestore().collection(Constants.COL_PRODUCTS).get()
                    .addOnSuccessListener(snap -> {
                        List<Product> list = new ArrayList<>();
                        for (DocumentSnapshot d : snap.getDocuments()) {
                            Product p = d.toObject(Product.class);
                            if (p != null) {
                                if (p.getId() == null) p.setId(d.getId());
                                list.add(p);
                            }
                        }
                        if (list.isEmpty()) list = local.getProducts();
                        live.setValue(Result.success(list));
                    })
                    .addOnFailureListener(e -> live.setValue(Result.success(local.getProducts())));
        } else {
            live.setValue(Result.success(local.getProducts()));
        }
        return live;
    }

    public LiveData<Result<Product>> getProductById(String productId) {
        MutableLiveData<Result<Product>> live = new MutableLiveData<>();
        if (fm.isFirebaseEnabled()) {
            live.setValue(Result.loading());
            fm.getFirestore().collection(Constants.COL_PRODUCTS).document(productId).get()
                    .addOnSuccessListener(doc -> {
                        Product p = doc.toObject(Product.class);
                        if (p == null) p = local.getProductById(productId);
                        if (p != null) live.setValue(Result.success(p));
                        else live.setValue(Result.error("Product not found"));
                    })
                    .addOnFailureListener(e -> {
                        Product p = local.getProductById(productId);
                        if (p != null) live.setValue(Result.success(p));
                        else live.setValue(Result.error(e.getMessage()));
                    });
        } else {
            Product p = local.getProductById(productId);
            if (p != null) live.setValue(Result.success(p));
            else live.setValue(Result.error("Product not found"));
        }
        return live;
    }

    public LiveData<Result<List<Coupon>>> getCoupons() {
        MutableLiveData<Result<List<Coupon>>> live = new MutableLiveData<>();
        if (fm.isFirebaseEnabled()) {
            fm.getFirestore().collection(Constants.COL_COUPONS).get()
                    .addOnSuccessListener(snap -> {
                        List<Coupon> list = new ArrayList<>();
                        for (DocumentSnapshot d : snap.getDocuments()) {
                            Coupon c = d.toObject(Coupon.class);
                            if (c != null) list.add(c);
                        }
                        if (list.isEmpty()) list = local.getCoupons();
                        live.setValue(Result.success(list));
                    })
                    .addOnFailureListener(e -> live.setValue(Result.success(local.getCoupons())));
        } else {
            live.setValue(Result.success(local.getCoupons()));
        }
        return live;
    }

    public LiveData<Result<List<Review>>> getReviewsForProduct(String productId) {
        MutableLiveData<Result<List<Review>>> live = new MutableLiveData<>();
        if (fm.isFirebaseEnabled()) {
            fm.getFirestore().collection(Constants.COL_REVIEWS)
                    .whereEqualTo("productId", productId)
                    .get()
                    .addOnSuccessListener(snap -> {
                        List<Review> list = new ArrayList<>();
                        for (DocumentSnapshot d : snap.getDocuments()) {
                            Review r = d.toObject(Review.class);
                            if (r != null) list.add(r);
                        }
                        Collections.sort(list, (a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
                        live.setValue(Result.success(list));
                    })
                    .addOnFailureListener(e -> live.setValue(Result.success(filterLocalReviews(productId))));
        } else {
            live.setValue(Result.success(filterLocalReviews(productId)));
        }
        return live;
    }

    private List<Review> filterLocalReviews(String productId) {
        List<Review> out = new ArrayList<>();
        for (Review r : local.getReviews()) {
            if (productId.equals(r.getProductId())) out.add(r);
        }
        Collections.sort(out, (a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
        return out;
    }

    public LiveData<Result<Review>> addReview(String productId, String userId, String userName, float rating, String comment) {
        MutableLiveData<Result<Review>> live = new MutableLiveData<>();
        Review review = new Review("rev-" + UUID.randomUUID().toString().substring(0, 8),
                productId, userId, userName, rating, comment.trim(), System.currentTimeMillis());

        if (fm.isFirebaseEnabled()) {
            fm.getFirestore().collection(Constants.COL_REVIEWS).document(review.getId())
                    .set(review)
                    .addOnSuccessListener(v -> live.setValue(Result.success(review)))
                    .addOnFailureListener(e -> live.setValue(Result.error(e.getMessage())));
        } else {
            List<Review> all = local.getReviews();
            all.add(0, review);
            local.saveReviews(all);

            // Update local aggregate rating on product
            List<Product> products = local.getProducts();
            for (Product p : products) {
                if (productId.equals(p.getId())) {
                    int count = p.getReviewCount();
                    double newAvg = ((p.getRating() * count) + rating) / (count + 1);
                    p.setRating(Math.round(newAvg * 10.0) / 10.0);
                    p.setReviewCount(count + 1);
                    break;
                }
            }
            local.saveProducts(products);
            live.setValue(Result.success(review));
        }
        return live;
    }
}

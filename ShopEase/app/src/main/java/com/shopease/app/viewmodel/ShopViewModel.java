package com.shopease.app.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.shopease.app.data.model.Banner;
import com.shopease.app.data.model.Category;
import com.shopease.app.data.model.Product;
import com.shopease.app.data.model.Review;
import com.shopease.app.data.repository.CatalogRepository;
import com.shopease.app.utils.Result;

import java.util.List;

public class ShopViewModel extends ViewModel {
    private final CatalogRepository repo = new CatalogRepository();

    public List<Banner> getBanners() { return repo.getBanners(); }
    public LiveData<Result<List<Category>>> getCategories() { return repo.getCategories(); }
    public LiveData<Result<List<Product>>> getProducts() { return repo.getProducts(); }
    public LiveData<Result<Product>> getProductById(String id) { return repo.getProductById(id); }
    public LiveData<Result<List<Review>>> getReviews(String productId) { return repo.getReviewsForProduct(productId); }
    public LiveData<Result<Review>> addReview(String productId, String userId, String userName, float rating, String comment) {
        return repo.addReview(productId, userId, userName, rating, comment);
    }
}

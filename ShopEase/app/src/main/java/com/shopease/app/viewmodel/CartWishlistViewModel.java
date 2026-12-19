package com.shopease.app.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.shopease.app.data.model.CartItem;
import com.shopease.app.data.model.Coupon;
import com.shopease.app.data.model.Product;
import com.shopease.app.data.model.WishlistItem;
import com.shopease.app.data.repository.CartRepository;
import com.shopease.app.data.repository.CatalogRepository;
import com.shopease.app.data.repository.WishlistRepository;
import com.shopease.app.utils.Result;

import java.util.List;

public class CartWishlistViewModel extends ViewModel {
    private final CartRepository cartRepo = CartRepository.getInstance();
    private final WishlistRepository wishlistRepo = WishlistRepository.getInstance();
    private final CatalogRepository catalogRepo = new CatalogRepository();

    public LiveData<Integer> getCartCount() { return cartRepo.getCartCount(); }
    public LiveData<List<CartItem>> getCartItems() { return cartRepo.getCartItems(); }
    public void addToCart(Product product, int qty) { cartRepo.addToCart(product, qty); }
    public void updateQuantity(String productId, int qty) { cartRepo.updateQuantity(productId, qty); }
    public void removeFromCart(String productId) { cartRepo.removeFromCart(productId); }
    public void clearCart() { cartRepo.clearCart(); }

    public LiveData<List<WishlistItem>> getWishlist() { return wishlistRepo.getWishlist(); }
    public boolean isInWishlist(String productId) { return wishlistRepo.isInWishlist(productId); }
    public boolean toggleWishlist(Product product) { return wishlistRepo.toggleWishlist(product); }
    public void removeFromWishlist(String productId) { wishlistRepo.removeFromWishlist(productId); }

    public LiveData<Result<List<Coupon>>> getCoupons() { return catalogRepo.getCoupons(); }
}

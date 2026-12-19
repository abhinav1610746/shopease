package com.shopease.app.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.DocumentSnapshot;
import com.shopease.app.data.local.LocalStore;
import com.shopease.app.data.model.CartItem;
import com.shopease.app.data.model.Product;
import com.shopease.app.data.remote.FirebaseManager;
import com.shopease.app.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class CartRepository {
    private static CartRepository instance;
    private final FirebaseManager fm = FirebaseManager.getInstance();
    private final LocalStore local = LocalStore.getInstance();
    private final MutableLiveData<Integer> cartCountLive = new MutableLiveData<>(0);

    private CartRepository() {
        refreshCount(null);
    }

    public static synchronized CartRepository getInstance() {
        if (instance == null) instance = new CartRepository();
        return instance;
    }

    private String uid() {
        if (fm.isFirebaseEnabled() && fm.getAuth().getCurrentUser() != null) {
            return fm.getAuth().getCurrentUser().getUid();
        }
        String u = local.getCurrentUid();
        return u != null ? u : "guest";
    }

    public LiveData<Integer> getCartCount() {
        return cartCountLive;
    }

    public void refreshCount(List<CartItem> items) {
        if (items == null) items = local.getCart(uid());
        int total = 0;
        for (CartItem item : items) total += item.getQuantity();
        cartCountLive.postValue(total);
    }

    public LiveData<List<CartItem>> getCartItems() {
        MutableLiveData<List<CartItem>> live = new MutableLiveData<>();
        String userId = uid();
        if (fm.isFirebaseEnabled() && !"guest".equals(userId)) {
            fm.getFirestore().collection(Constants.COL_CARTS).document(userId)
                    .collection("items").get()
                    .addOnSuccessListener(snap -> {
                        List<CartItem> list = new ArrayList<>();
                        for (DocumentSnapshot d : snap.getDocuments()) {
                            CartItem item = d.toObject(CartItem.class);
                            if (item != null) list.add(item);
                        }
                        local.saveCart(userId, list);
                        refreshCount(list);
                        live.setValue(list);
                    })
                    .addOnFailureListener(e -> {
                        List<CartItem> fallback = local.getCart(userId);
                        refreshCount(fallback);
                        live.setValue(fallback);
                    });
        } else {
            List<CartItem> list = local.getCart(userId);
            refreshCount(list);
            live.setValue(list);
        }
        return live;
    }

    public void addToCart(Product product, int qtyToAdd) {
        String userId = uid();
        List<CartItem> list = local.getCart(userId);
        CartItem target = null;
        for (CartItem item : list) {
            if (item.getProductId().equals(product.getId())) {
                target = item;
                break;
            }
        }
        if (target != null) {
            int newQty = Math.min(product.getStock(), target.getQuantity() + qtyToAdd);
            target.setQuantity(Math.max(1, newQty));
            target.setMaxStock(product.getStock());
            target.setSellingPrice(product.getSellingPrice());
        } else {
            target = new CartItem(product, Math.min(Math.max(1, qtyToAdd), Math.max(1, product.getStock())));
            list.add(target);
        }
        local.saveCart(userId, list);
        refreshCount(list);

        if (fm.isFirebaseEnabled() && !"guest".equals(userId)) {
            fm.getFirestore().collection(Constants.COL_CARTS).document(userId)
                    .collection("items").document(product.getId()).set(target);
        }
    }

    public void updateQuantity(String productId, int newQty) {
        String userId = uid();
        List<CartItem> list = local.getCart(userId);
        CartItem updated = null;
        for (int i = 0; i < list.size(); i++) {
            CartItem item = list.get(i);
            if (item.getProductId().equals(productId)) {
                if (newQty <= 0) {
                    list.remove(i);
                } else {
                    item.setQuantity(Math.min(newQty, item.getMaxStock()));
                    updated = item;
                }
                break;
            }
        }
        local.saveCart(userId, list);
        refreshCount(list);

        if (fm.isFirebaseEnabled() && !"guest".equals(userId)) {
            if (updated == null) {
                fm.getFirestore().collection(Constants.COL_CARTS).document(userId)
                        .collection("items").document(productId).delete();
            } else {
                fm.getFirestore().collection(Constants.COL_CARTS).document(userId)
                        .collection("items").document(productId).set(updated);
            }
        }
    }

    public void removeFromCart(String productId) {
        updateQuantity(productId, 0);
    }

    public void clearCart() {
        String userId = uid();
        List<CartItem> existing = local.getCart(userId);
        local.saveCart(userId, new ArrayList<>());
        refreshCount(new ArrayList<>());

        if (fm.isFirebaseEnabled() && !"guest".equals(userId)) {
            for (CartItem item : existing) {
                fm.getFirestore().collection(Constants.COL_CARTS).document(userId)
                        .collection("items").document(item.getProductId()).delete();
            }
        }
    }
}

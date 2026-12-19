package com.shopease.app.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.DocumentSnapshot;
import com.shopease.app.data.local.LocalStore;
import com.shopease.app.data.model.Product;
import com.shopease.app.data.model.WishlistItem;
import com.shopease.app.data.remote.FirebaseManager;
import com.shopease.app.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class WishlistRepository {
    private static WishlistRepository instance;
    private final FirebaseManager fm = FirebaseManager.getInstance();
    private final LocalStore local = LocalStore.getInstance();

    private WishlistRepository() {}

    public static synchronized WishlistRepository getInstance() {
        if (instance == null) instance = new WishlistRepository();
        return instance;
    }

    private String uid() {
        if (fm.isFirebaseEnabled() && fm.getAuth().getCurrentUser() != null) {
            return fm.getAuth().getCurrentUser().getUid();
        }
        String u = local.getCurrentUid();
        return u != null ? u : "guest";
    }

    public LiveData<List<WishlistItem>> getWishlist() {
        MutableLiveData<List<WishlistItem>> live = new MutableLiveData<>();
        String userId = uid();
        if (fm.isFirebaseEnabled() && !"guest".equals(userId)) {
            fm.getFirestore().collection(Constants.COL_WISHLISTS).document(userId)
                    .collection("items").get()
                    .addOnSuccessListener(snap -> {
                        List<WishlistItem> list = new ArrayList<>();
                        for (DocumentSnapshot d : snap.getDocuments()) {
                            WishlistItem w = d.toObject(WishlistItem.class);
                            if (w != null) list.add(w);
                        }
                        local.saveWishlist(userId, list);
                        live.setValue(list);
                    })
                    .addOnFailureListener(e -> live.setValue(local.getWishlist(userId)));
        } else {
            live.setValue(local.getWishlist(userId));
        }
        return live;
    }

    public boolean isInWishlist(String productId) {
        for (WishlistItem item : local.getWishlist(uid())) {
            if (item.getProductId().equals(productId)) return true;
        }
        return false;
    }

    /** Returns true if added, false if removed. */
    public boolean toggleWishlist(Product product) {
        String userId = uid();
        List<WishlistItem> list = local.getWishlist(userId);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getProductId().equals(product.getId())) {
                list.remove(i);
                local.saveWishlist(userId, list);
                if (fm.isFirebaseEnabled() && !"guest".equals(userId)) {
                    fm.getFirestore().collection(Constants.COL_WISHLISTS).document(userId)
                            .collection("items").document(product.getId()).delete();
                }
                return false;
            }
        }
        WishlistItem item = new WishlistItem(product);
        list.add(0, item);
        local.saveWishlist(userId, list);
        if (fm.isFirebaseEnabled() && !"guest".equals(userId)) {
            fm.getFirestore().collection(Constants.COL_WISHLISTS).document(userId)
                    .collection("items").document(product.getId()).set(item);
        }
        return true;
    }

    public void removeFromWishlist(String productId) {
        String userId = uid();
        List<WishlistItem> list = local.getWishlist(userId);
        list.removeIf(item -> item.getProductId().equals(productId));
        local.saveWishlist(userId, list);
        if (fm.isFirebaseEnabled() && !"guest".equals(userId)) {
            fm.getFirestore().collection(Constants.COL_WISHLISTS).document(userId)
                    .collection("items").document(productId).delete();
        }
    }
}

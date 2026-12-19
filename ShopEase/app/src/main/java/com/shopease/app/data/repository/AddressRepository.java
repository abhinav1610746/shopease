package com.shopease.app.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.DocumentSnapshot;
import com.shopease.app.data.local.LocalStore;
import com.shopease.app.data.model.Address;
import com.shopease.app.data.remote.FirebaseManager;
import com.shopease.app.utils.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AddressRepository {
    private final FirebaseManager fm = FirebaseManager.getInstance();
    private final LocalStore local = LocalStore.getInstance();

    private String uid() {
        if (fm.isFirebaseEnabled() && fm.getAuth().getCurrentUser() != null) {
            return fm.getAuth().getCurrentUser().getUid();
        }
        String u = local.getCurrentUid();
        return u != null ? u : "guest";
    }

    public LiveData<List<Address>> getAddresses() {
        MutableLiveData<List<Address>> live = new MutableLiveData<>();
        String userId = uid();
        if (fm.isFirebaseEnabled() && !"guest".equals(userId)) {
            fm.getFirestore().collection(Constants.COL_ADDRESSES)
                    .whereEqualTo("userId", userId)
                    .get()
                    .addOnSuccessListener(snap -> {
                        List<Address> list = new ArrayList<>();
                        for (DocumentSnapshot d : snap.getDocuments()) {
                            Address a = d.toObject(Address.class);
                            if (a != null) list.add(a);
                        }
                        local.saveAddresses(userId, list);
                        live.setValue(list);
                    })
                    .addOnFailureListener(e -> live.setValue(local.getAddresses(userId)));
        } else {
            live.setValue(local.getAddresses(userId));
        }
        return live;
    }

    public void saveAddress(Address address) {
        String userId = uid();
        List<Address> list = local.getAddresses(userId);
        if (address.getId() == null || address.getId().isEmpty()) {
            address.setId("addr-" + UUID.randomUUID().toString().substring(0, 8));
        }
        address.setUserId(userId);

        if (address.isDefault() || list.isEmpty()) {
            address.setDefault(true);
            for (Address a : list) a.setDefault(false);
        }

        boolean replaced = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(address.getId())) {
                list.set(i, address);
                replaced = true;
                break;
            }
        }
        if (!replaced) list.add(0, address);
        local.saveAddresses(userId, list);

        if (fm.isFirebaseEnabled() && !"guest".equals(userId)) {
            fm.getFirestore().collection(Constants.COL_ADDRESSES).document(address.getId()).set(address);
        }
    }

    public void deleteAddress(String addressId) {
        String userId = uid();
        List<Address> list = local.getAddresses(userId);
        list.removeIf(a -> a.getId().equals(addressId));
        if (!list.isEmpty()) {
            boolean hasDefault = false;
            for (Address a : list) if (a.isDefault()) hasDefault = true;
            if (!hasDefault) list.get(0).setDefault(true);
        }
        local.saveAddresses(userId, list);

        if (fm.isFirebaseEnabled() && !"guest".equals(userId)) {
            fm.getFirestore().collection(Constants.COL_ADDRESSES).document(addressId).delete();
        }
    }
}

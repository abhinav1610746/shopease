package com.shopease.app.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.shopease.app.data.local.LocalStore;
import com.shopease.app.data.model.User;
import com.shopease.app.data.remote.FirebaseManager;
import com.shopease.app.utils.Constants;
import com.shopease.app.utils.Result;

import java.util.Map;
import java.util.UUID;

public class AuthRepository {
    private final FirebaseManager fm = FirebaseManager.getInstance();
    private final LocalStore local = LocalStore.getInstance();

    public boolean isFirebaseMode() {
        return fm.isFirebaseEnabled();
    }

    public boolean isLoggedIn() {
        if (isFirebaseMode()) {
            return fm.getAuth().getCurrentUser() != null;
        }
        return local.getCurrentUser() != null;
    }

    public String getCurrentUserId() {
        if (isFirebaseMode()) {
            FirebaseUser u = fm.getAuth().getCurrentUser();
            return u != null ? u.getUid() : null;
        }
        return local.getCurrentUid();
    }

    public LiveData<Result<User>> getCurrentUserProfile() {
        MutableLiveData<Result<User>> live = new MutableLiveData<>();
        if (isFirebaseMode()) {
            FirebaseUser fu = fm.getAuth().getCurrentUser();
            if (fu == null) {
                live.setValue(Result.error("Not signed in"));
                return live;
            }
            live.setValue(Result.loading());
            fm.getFirestore().collection(Constants.COL_USERS).document(fu.getUid())
                    .get()
                    .addOnSuccessListener(doc -> {
                        User user = doc.toObject(User.class);
                        if (user == null) {
                            user = new User(fu.getUid(),
                                    fu.getDisplayName() != null ? fu.getDisplayName() : "ShopEase User",
                                    fu.getEmail(), "", System.currentTimeMillis());
                        }
                        live.setValue(Result.success(user));
                    })
                    .addOnFailureListener(e -> live.setValue(Result.error(e.getMessage())));
        } else {
            User user = local.getCurrentUser();
            if (user != null) live.setValue(Result.success(user));
            else live.setValue(Result.error("Not signed in"));
        }
        return live;
    }

    public LiveData<Result<User>> login(String email, String password) {
        MutableLiveData<Result<User>> live = new MutableLiveData<>();
        live.setValue(Result.loading());
        String cleanEmail = email.trim().toLowerCase();

        if (isFirebaseMode()) {
            FirebaseAuth auth = fm.getAuth();
            auth.signInWithEmailAndPassword(cleanEmail, password)
                    .addOnSuccessListener(res -> {
                        FirebaseUser fu = res.getUser();
                        if (fu == null) {
                            live.setValue(Result.error("Sign in failed"));
                            return;
                        }
                        fm.getFirestore().collection(Constants.COL_USERS).document(fu.getUid())
                                .get()
                                .addOnSuccessListener(doc -> {
                                    User u = doc.toObject(User.class);
                                    if (u == null) {
                                        u = new User(fu.getUid(), "ShopEase User", cleanEmail, "", System.currentTimeMillis());
                                    }
                                    live.setValue(Result.success(u));
                                })
                                .addOnFailureListener(e -> live.setValue(Result.success(
                                        new User(fu.getUid(), "ShopEase User", cleanEmail, "", System.currentTimeMillis()))));
                    })
                    .addOnFailureListener(e -> live.setValue(Result.error(e.getMessage())));
        } else {
            Map<String, String> pwds = local.getPasswordMap();
            String savedPwd = pwds.get(cleanEmail);
            User user = local.findUserByEmail(cleanEmail);
            if (user == null || savedPwd == null || !savedPwd.equals(password)) {
                live.setValue(Result.error("Invalid email or password. Demo: demo@shopease.in / shopease123"));
            } else {
                local.setCurrentUid(user.getUid());
                live.setValue(Result.success(user));
            }
        }
        return live;
    }

    public LiveData<Result<User>> signUp(String fullName, String email, String phone, String password) {
        MutableLiveData<Result<User>> live = new MutableLiveData<>();
        live.setValue(Result.loading());
        String cleanEmail = email.trim().toLowerCase();

        if (isFirebaseMode()) {
            fm.getAuth().createUserWithEmailAndPassword(cleanEmail, password)
                    .addOnSuccessListener(res -> {
                        FirebaseUser fu = res.getUser();
                        if (fu == null) {
                            live.setValue(Result.error("Account creation failed"));
                            return;
                        }
                        User user = new User(fu.getUid(), fullName.trim(), cleanEmail, phone.trim(), System.currentTimeMillis());
                        FirebaseFirestore db = fm.getFirestore();
                        db.collection(Constants.COL_USERS).document(fu.getUid()).set(user)
                                .addOnSuccessListener(v -> live.setValue(Result.success(user)))
                                .addOnFailureListener(e -> live.setValue(Result.error(e.getMessage())));
                    })
                    .addOnFailureListener(e -> live.setValue(Result.error(e.getMessage())));
        } else {
            if (local.findUserByEmail(cleanEmail) != null) {
                live.setValue(Result.error("An account with this email already exists."));
                return live;
            }
            String uid = "u-" + UUID.randomUUID().toString().substring(0, 8);
            User user = new User(uid, fullName.trim(), cleanEmail, phone.trim(), System.currentTimeMillis());
            Map<String, User> users = local.getUsersMap();
            users.put(uid, user);
            local.saveUsersMap(users);

            Map<String, String> pwds = local.getPasswordMap();
            pwds.put(cleanEmail, password);
            local.savePasswordMap(pwds);

            local.setCurrentUid(uid);
            live.setValue(Result.success(user));
        }
        return live;
    }

    public LiveData<Result<String>> sendPasswordReset(String email) {
        MutableLiveData<Result<String>> live = new MutableLiveData<>();
        live.setValue(Result.loading());
        String cleanEmail = email.trim().toLowerCase();

        if (isFirebaseMode()) {
            fm.getAuth().sendPasswordResetEmail(cleanEmail)
                    .addOnSuccessListener(v -> live.setValue(Result.success("Password reset link sent to " + cleanEmail)))
                    .addOnFailureListener(e -> live.setValue(Result.error(e.getMessage())));
        } else {
            User user = local.findUserByEmail(cleanEmail);
            if (user == null) {
                live.setValue(Result.error("No account found with that email address."));
            } else {
                live.setValue(Result.success("Password reset email simulated for " + cleanEmail + " (Local Demo Mode)."));
            }
        }
        return live;
    }

    public LiveData<Result<User>> updateProfile(String fullName, String phone) {
        MutableLiveData<Result<User>> live = new MutableLiveData<>();
        live.setValue(Result.loading());

        if (isFirebaseMode()) {
            FirebaseUser fu = fm.getAuth().getCurrentUser();
            if (fu == null) {
                live.setValue(Result.error("Not signed in"));
                return live;
            }
            fm.getFirestore().collection(Constants.COL_USERS).document(fu.getUid())
                    .update("fullName", fullName.trim(), "phone", phone.trim())
                    .addOnSuccessListener(v -> {
                        User updated = new User(fu.getUid(), fullName.trim(), fu.getEmail(), phone.trim(), System.currentTimeMillis());
                        live.setValue(Result.success(updated));
                    })
                    .addOnFailureListener(e -> live.setValue(Result.error(e.getMessage())));
        } else {
            User user = local.getCurrentUser();
            if (user == null) {
                live.setValue(Result.error("Not signed in"));
                return live;
            }
            user.setFullName(fullName.trim());
            user.setPhone(phone.trim());
            Map<String, User> users = local.getUsersMap();
            users.put(user.getUid(), user);
            local.saveUsersMap(users);
            live.setValue(Result.success(user));
        }
        return live;
    }

    public void logout() {
        if (isFirebaseMode()) {
            fm.getAuth().signOut();
        }
        local.setCurrentUid(null);
    }
}

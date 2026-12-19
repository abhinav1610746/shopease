package com.shopease.app.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.shopease.app.data.model.User;
import com.shopease.app.data.repository.AuthRepository;
import com.shopease.app.utils.Result;

public class AuthViewModel extends ViewModel {
    private final AuthRepository repo = new AuthRepository();

    public boolean isLoggedIn() { return repo.isLoggedIn(); }
    public boolean isFirebaseMode() { return repo.isFirebaseMode(); }
    public String getCurrentUserId() { return repo.getCurrentUserId(); }
    public LiveData<Result<User>> getProfile() { return repo.getCurrentUserProfile(); }
    public LiveData<Result<User>> login(String email, String password) { return repo.login(email, password); }
    public LiveData<Result<User>> signUp(String name, String email, String phone, String password) {
        return repo.signUp(name, email, phone, password);
    }
    public LiveData<Result<String>> sendPasswordReset(String email) { return repo.sendPasswordReset(email); }
    public LiveData<Result<User>> updateProfile(String name, String phone) { return repo.updateProfile(name, phone); }
    public void logout() { repo.logout(); }
}

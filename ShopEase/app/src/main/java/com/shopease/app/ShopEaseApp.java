package com.shopease.app;

import android.app.Application;

import com.shopease.app.data.local.LocalStore;
import com.shopease.app.data.remote.FirebaseManager;

public class ShopEaseApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseManager.init(this);
        LocalStore.init(this);
    }
}

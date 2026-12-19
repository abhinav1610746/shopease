package com.shopease.admin;

import android.app.Application;

import com.shopease.admin.data.AdminStore;

public class ShopEaseAdminApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        AdminStore.init(this);
    }
}

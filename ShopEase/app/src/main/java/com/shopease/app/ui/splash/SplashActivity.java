package com.shopease.app.ui.splash;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.shopease.app.R;
import com.shopease.app.data.repository.AuthRepository;
import com.shopease.app.ui.auth.LoginActivity;
import com.shopease.app.ui.main.MainActivity;

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        View brand = findViewById(R.id.brandContainer);
        brand.setAlpha(0f);
        brand.setScaleX(0.85f);
        brand.setScaleY(0.85f);
        brand.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(700)
                .start();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            AuthRepository authRepo = new AuthRepository();
            Intent intent = new Intent(this,
                    authRepo.isLoggedIn() ? MainActivity.class : LoginActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 1400);
    }
}

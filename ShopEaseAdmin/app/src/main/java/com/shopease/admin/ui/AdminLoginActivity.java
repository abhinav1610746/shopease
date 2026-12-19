package com.shopease.admin.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.shopease.admin.data.AdminStore;
import com.shopease.admin.databinding.ActivityAdminLoginBinding;

public class AdminLoginActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (AdminStore.get().isLoggedIn()) {
            startActivity(new Intent(this, AdminMainActivity.class));
            finish();
            return;
        }
        ActivityAdminLoginBinding binding = ActivityAdminLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.cardDemo.setOnClickListener(v -> {
            binding.etEmail.setText("admin@shopease.in");
            binding.etPassword.setText("admin123");
        });

        binding.btnLogin.setOnClickListener(v -> {
            String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim().toLowerCase() : "";
            String pwd = binding.etPassword.getText() != null ? binding.etPassword.getText().toString() : "";
            if ("admin@shopease.in".equals(email) && "admin123".equals(pwd)) {
                AdminStore.get().setLoggedIn(true);
                Toast.makeText(this, "Welcome to ShopEase Admin", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, AdminMainActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Invalid credentials. Tap demo box to auto-fill.", Toast.LENGTH_LONG).show();
            }
        });
    }
}

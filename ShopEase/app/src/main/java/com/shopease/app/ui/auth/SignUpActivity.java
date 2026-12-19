package com.shopease.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.shopease.app.databinding.ActivitySignupBinding;
import com.shopease.app.ui.main.MainActivity;
import com.shopease.app.utils.ValidationUtils;
import com.shopease.app.viewmodel.AuthViewModel;

public class SignUpActivity extends AppCompatActivity {
    private ActivitySignupBinding binding;
    private AuthViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.btnBack.setOnClickListener(v -> finish());
        binding.tvGoToLogin.setOnClickListener(v -> finish());
        binding.btnSignUp.setOnClickListener(v -> attemptSignUp());
    }

    private void attemptSignUp() {
        String name = getText(binding.etName);
        String email = getText(binding.etEmail);
        String phone = getText(binding.etPhone);
        String password = getText(binding.etPassword);
        String confirm = getText(binding.etConfirmPassword);

        binding.tilName.setError(null);
        binding.tilEmail.setError(null);
        binding.tilPhone.setError(null);
        binding.tilPassword.setError(null);
        binding.tilConfirmPassword.setError(null);

        if (!ValidationUtils.isNotEmpty(name) || name.length() < 2) {
            binding.tilName.setError("Enter your full name");
            return;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            binding.tilEmail.setError("Enter a valid email address");
            return;
        }
        if (!ValidationUtils.isValidPhone(phone)) {
            binding.tilPhone.setError("Enter a valid 10-digit mobile number");
            return;
        }
        if (!ValidationUtils.isValidPassword(password)) {
            binding.tilPassword.setError("Password must be at least 6 characters");
            return;
        }
        if (!password.equals(confirm)) {
            binding.tilConfirmPassword.setError("Passwords do not match");
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnSignUp.setEnabled(false);

        viewModel.signUp(name, email, phone, password).observe(this, res -> {
            if (res == null || res.isLoading()) return;
            binding.progressBar.setVisibility(View.GONE);
            binding.btnSignUp.setEnabled(true);
            if (res.isSuccess()) {
                Toast.makeText(this, "Account created! Happy shopping.", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, res.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private String getText(android.widget.EditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}

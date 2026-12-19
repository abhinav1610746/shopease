package com.shopease.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.shopease.app.databinding.ActivityLoginBinding;
import com.shopease.app.ui.main.MainActivity;
import com.shopease.app.utils.ValidationUtils;
import com.shopease.app.viewmodel.AuthViewModel;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private AuthViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        if (viewModel.isFirebaseMode()) {
            binding.cardDemoHint.setVisibility(View.GONE);
        } else {
            binding.tvModeBadge.setText("Local Demo Mode • Ready to Test");
            binding.cardDemoHint.setOnClickListener(v -> {
                binding.etEmail.setText("demo@shopease.in");
                binding.etPassword.setText("shopease123");
            });
        }

        binding.btnLogin.setOnClickListener(v -> attemptLogin());
        binding.tvForgotPassword.setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));
        binding.tvGoToSignUp.setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class)));
        binding.btnBrowseGuest.setOnClickListener(v -> goToMain());
    }

    private void attemptLogin() {
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString() : "";

        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);

        if (!ValidationUtils.isValidEmail(email)) {
            binding.tilEmail.setError("Enter a valid email address");
            return;
        }
        if (!ValidationUtils.isValidPassword(password)) {
            binding.tilPassword.setError("Password must be at least 6 characters");
            return;
        }

        setLoading(true);
        viewModel.login(email, password).observe(this, res -> {
            if (res == null) return;
            if (res.isLoading()) {
                setLoading(true);
            } else if (res.isSuccess()) {
                setLoading(false);
                Toast.makeText(this, "Welcome back, " + res.getData().getFullName() + "!", Toast.LENGTH_SHORT).show();
                goToMain();
            } else {
                setLoading(false);
                Toast.makeText(this, res.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnLogin.setEnabled(!loading);
    }

    private void goToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}

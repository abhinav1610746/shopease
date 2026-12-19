package com.shopease.app.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.shopease.app.databinding.ActivityForgotPasswordBinding;
import com.shopease.app.utils.ValidationUtils;
import com.shopease.app.viewmodel.AuthViewModel;

public class ForgotPasswordActivity extends AppCompatActivity {
    private ActivityForgotPasswordBinding binding;
    private AuthViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForgotPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnReset.setOnClickListener(v -> {
            String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
            binding.tilEmail.setError(null);
            if (!ValidationUtils.isValidEmail(email)) {
                binding.tilEmail.setError("Enter a valid email address");
                return;
            }
            binding.progressBar.setVisibility(View.VISIBLE);
            binding.btnReset.setEnabled(false);
            viewModel.sendPasswordReset(email).observe(this, res -> {
                if (res == null || res.isLoading()) return;
                binding.progressBar.setVisibility(View.GONE);
                binding.btnReset.setEnabled(true);
                Toast.makeText(this, res.isSuccess() ? res.getData() : res.getMessage(), Toast.LENGTH_LONG).show();
                if (res.isSuccess()) finish();
            });
        });
    }
}

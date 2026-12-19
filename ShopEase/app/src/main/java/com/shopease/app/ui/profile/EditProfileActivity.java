package com.shopease.app.ui.profile;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.shopease.app.data.model.User;
import com.shopease.app.databinding.ActivityEditProfileBinding;
import com.shopease.app.utils.ValidationUtils;
import com.shopease.app.viewmodel.AuthViewModel;

public class EditProfileActivity extends AppCompatActivity {
    private ActivityEditProfileBinding binding;
    private AuthViewModel vm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        vm = new ViewModelProvider(this).get(AuthViewModel.class);
        binding.btnBack.setOnClickListener(v -> finish());

        vm.getProfile().observe(this, res -> {
            if (res != null && res.isSuccess() && res.getData() != null) {
                User u = res.getData();
                binding.etName.setText(u.getFullName());
                binding.etEmail.setText(u.getEmail());
                binding.etPhone.setText(u.getPhone());
            }
        });

        binding.btnSave.setOnClickListener(v -> {
            String name = binding.etName.getText() != null ? binding.etName.getText().toString().trim() : "";
            String phone = binding.etPhone.getText() != null ? binding.etPhone.getText().toString().trim() : "";
            if (!ValidationUtils.isNotEmpty(name)) {
                Toast.makeText(this, "Enter your full name", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!ValidationUtils.isValidPhone(phone)) {
                Toast.makeText(this, "Enter a valid 10-digit mobile number", Toast.LENGTH_SHORT).show();
                return;
            }
            vm.updateProfile(name, phone).observe(this, res -> {
                if (res != null && res.isSuccess()) {
                    Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
                    finish();
                } else if (res != null && res.isError()) {
                    Toast.makeText(this, res.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });
    }
}

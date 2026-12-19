package com.shopease.admin.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.shopease.admin.data.AdminStore;
import com.shopease.admin.databinding.FragmentMoreBinding;

public class MoreFragment extends Fragment {
    private FragmentMoreBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMoreBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        AdminStore store = AdminStore.get();
        binding.etThreshold.setText(String.valueOf(store.getFreeDeliveryThreshold()));
        binding.etFee.setText(String.valueOf(store.getStandardDeliveryFee()));

        binding.rowCoupons.setOnClickListener(v -> startActivity(new Intent(requireContext(), CouponsActivity.class)));
        binding.rowCustomers.setOnClickListener(v -> startActivity(new Intent(requireContext(), CustomersActivity.class)));

        binding.btnSaveSettings.setOnClickListener(v -> {
            try {
                int thresh = Integer.parseInt(binding.etThreshold.getText().toString().trim());
                int fee = Integer.parseInt(binding.etFee.getText().toString().trim());
                store.saveSettings(thresh, fee);
                Toast.makeText(requireContext(), "Delivery settings saved!", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(requireContext(), "Enter valid numeric values", Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnLogout.setOnClickListener(v -> {
            store.setLoggedIn(false);
            Intent i = new Intent(requireContext(), AdminLoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}

package com.shopease.app.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.shopease.app.R;
import com.shopease.app.data.model.User;
import com.shopease.app.databinding.FragmentProfileBinding;
import com.shopease.app.ui.address.AddressListActivity;
import com.shopease.app.ui.auth.LoginActivity;
import com.shopease.app.ui.main.MainActivity;
import com.shopease.app.ui.orders.OrdersActivity;
import com.shopease.app.viewmodel.AuthViewModel;

public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private AuthViewModel vm;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vm = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.tvBackendStatus.setText(vm.isFirebaseMode()
                ? "Cloud Mode • Firebase Connected"
                : "Local Demo Mode • Persistent Storage");

        binding.rowEditProfile.setOnClickListener(v -> {
            if (!vm.isLoggedIn()) {
                promptSignIn();
                return;
            }
            startActivity(new Intent(requireContext(), EditProfileActivity.class));
        });
        binding.rowOrders.setOnClickListener(v -> startActivity(new Intent(requireContext(), OrdersActivity.class)));
        binding.rowAddresses.setOnClickListener(v -> startActivity(new Intent(requireContext(), AddressListActivity.class)));
        binding.rowWishlist.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).switchToTab(R.id.nav_wishlist);
            }
        });

        binding.btnAuthAction.setOnClickListener(v -> {
            if (vm.isLoggedIn()) {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Sign Out")
                        .setMessage("Are you sure you want to sign out of ShopEase?")
                        .setPositiveButton("Sign Out", (d, w) -> {
                            vm.logout();
                            Toast.makeText(requireContext(), "Signed out successfully", Toast.LENGTH_SHORT).show();
                            Intent i = new Intent(requireContext(), LoginActivity.class);
                            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(i);
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            } else {
                startActivity(new Intent(requireContext(), LoginActivity.class));
            }
        });

        loadProfile();
    }

    private void loadProfile() {
        if (!vm.isLoggedIn()) {
            binding.tvAvatar.setText("SE");
            binding.tvName.setText("Guest Shopper");
            binding.tvEmail.setText("Sign in to sync orders & profile");
            binding.btnAuthAction.setText("Sign In / Create Account");
            return;
        }
        binding.btnAuthAction.setText(R.string.logout);
        vm.getProfile().observe(getViewLifecycleOwner(), res -> {
            if (binding != null && res != null && res.isSuccess() && res.getData() != null) {
                User u = res.getData();
                binding.tvAvatar.setText(u.getInitials());
                binding.tvName.setText(u.getFullName());
                binding.tvEmail.setText(u.getEmail() + (u.getPhone() != null && !u.getPhone().isEmpty() ? "  •  " + u.getPhone() : ""));
            }
        });
    }

    private void promptSignIn() {
        startActivity(new Intent(requireContext(), LoginActivity.class));
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) loadProfile();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

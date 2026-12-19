package com.shopease.app.ui.main;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.badge.BadgeDrawable;
import com.shopease.app.R;
import com.shopease.app.databinding.ActivityMainBinding;
import com.shopease.app.ui.cart.CartFragment;
import com.shopease.app.ui.categories.CategoriesFragment;
import com.shopease.app.ui.home.HomeFragment;
import com.shopease.app.ui.profile.ProfileFragment;
import com.shopease.app.ui.wishlist.WishlistFragment;
import com.shopease.app.utils.Constants;
import com.shopease.app.viewmodel.CartWishlistViewModel;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private CartWishlistViewModel cartVm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        cartVm = new ViewModelProvider(this).get(CartWishlistViewModel.class);
        cartVm.getCartCount().observe(this, count -> {
            BadgeDrawable badge = binding.bottomNav.getOrCreateBadge(R.id.nav_cart);
            if (count != null && count > 0) {
                badge.setVisible(true);
                badge.setNumber(count);
                badge.setBackgroundColor(getColor(R.color.primary));
                badge.setBadgeTextColor(getColor(R.color.white));
            } else {
                badge.setVisible(false);
            }
        });

        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) loadFragment(new HomeFragment());
            else if (id == R.id.nav_categories) loadFragment(new CategoriesFragment());
            else if (id == R.id.nav_wishlist) loadFragment(new WishlistFragment());
            else if (id == R.id.nav_cart) loadFragment(new CartFragment());
            else if (id == R.id.nav_profile) loadFragment(new ProfileFragment());
            else return false;
            return true;
        });

        int initialTab = getIntent().getIntExtra(Constants.EXTRA_OPEN_TAB, R.id.nav_home);
        if (savedInstanceState == null) {
            binding.bottomNav.setSelectedItemId(initialTab);
        }
    }

    public void switchToTab(int menuItemId) {
        binding.bottomNav.setSelectedItemId(menuItemId);
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}

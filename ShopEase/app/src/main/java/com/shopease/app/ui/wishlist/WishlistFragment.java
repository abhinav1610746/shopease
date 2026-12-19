package com.shopease.app.ui.wishlist;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.shopease.app.R;
import com.shopease.app.data.local.LocalStore;
import com.shopease.app.data.model.Product;
import com.shopease.app.data.model.WishlistItem;
import com.shopease.app.databinding.FragmentWishlistBinding;
import com.shopease.app.ui.adapter.WishlistAdapter;
import com.shopease.app.ui.main.MainActivity;
import com.shopease.app.ui.product.ProductDetailActivity;
import com.shopease.app.utils.Constants;
import com.shopease.app.viewmodel.CartWishlistViewModel;

import java.util.List;

public class WishlistFragment extends Fragment {
    private FragmentWishlistBinding binding;
    private CartWishlistViewModel vm;
    private WishlistAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentWishlistBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vm = new ViewModelProvider(requireActivity()).get(CartWishlistViewModel.class);

        adapter = new WishlistAdapter(new WishlistAdapter.OnWishlistActionListener() {
            @Override
            public void onMoveToCart(WishlistItem item) {
                Product p = LocalStore.getInstance().getProductById(item.getProductId());
                if (p != null) {
                    vm.addToCart(p, 1);
                    vm.removeFromWishlist(item.getProductId());
                    Toast.makeText(requireContext(), "Moved to Cart!", Toast.LENGTH_SHORT).show();
                    loadWishlist();
                }
            }

            @Override
            public void onRemove(WishlistItem item) {
                vm.removeFromWishlist(item.getProductId());
                Toast.makeText(requireContext(), "Removed from Wishlist", Toast.LENGTH_SHORT).show();
                loadWishlist();
            }

            @Override
            public void onItemClick(WishlistItem item) {
                Intent i = new Intent(requireContext(), ProductDetailActivity.class);
                i.putExtra(Constants.EXTRA_PRODUCT_ID, item.getProductId());
                startActivity(i);
            }
        });

        binding.rvWishlist.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvWishlist.setAdapter(adapter);

        binding.btnExplore.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).switchToTab(R.id.nav_home);
            }
        });

        loadWishlist();
    }

    private void loadWishlist() {
        vm.getWishlist().observe(getViewLifecycleOwner(), list -> {
            if (binding == null) return;
            renderList(list);
        });
    }

    private void renderList(List<WishlistItem> list) {
        int count = list != null ? list.size() : 0;
        binding.tvSubtitle.setText(count + (count == 1 ? " saved item" : " saved items"));
        adapter.setItems(list);
        binding.emptyState.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
        binding.rvWishlist.setVisibility(count == 0 ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) loadWishlist();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

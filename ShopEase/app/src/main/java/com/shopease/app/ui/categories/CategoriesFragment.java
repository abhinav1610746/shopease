package com.shopease.app.ui.categories;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.shopease.app.databinding.FragmentCategoriesBinding;
import com.shopease.app.ui.adapter.CategoryAdapter;
import com.shopease.app.ui.product.ProductListActivity;
import com.shopease.app.utils.Constants;
import com.shopease.app.viewmodel.ShopViewModel;

public class CategoriesFragment extends Fragment {
    private FragmentCategoriesBinding binding;
    private CategoryAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCategoriesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ShopViewModel vm = new ViewModelProvider(this).get(ShopViewModel.class);

        adapter = new CategoryAdapter(true, cat -> {
            Intent i = new Intent(requireContext(), ProductListActivity.class);
            i.putExtra(Constants.EXTRA_CATEGORY_ID, cat.getId());
            i.putExtra(Constants.EXTRA_CATEGORY_NAME, cat.getName());
            startActivity(i);
        });
        binding.rvCategories.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvCategories.setAdapter(adapter);

        vm.getCategories().observe(getViewLifecycleOwner(), res -> {
            if (binding != null && res != null && res.isSuccess()) {
                adapter.setItems(res.getData());
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

package com.shopease.app.ui.product;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.shopease.app.data.model.Product;
import com.shopease.app.databinding.ActivityProductListBinding;
import com.shopease.app.ui.adapter.ProductAdapter;
import com.shopease.app.utils.Constants;
import com.shopease.app.viewmodel.ShopViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ProductListActivity extends AppCompatActivity {
    private ActivityProductListBinding binding;
    private ProductAdapter adapter;
    private List<Product> allProducts = new ArrayList<>();

    private String categoryId;
    private String sectionFilter = Constants.SECTION_ALL;
    private String searchQuery = "";
    private int sortMode = 0; // 0: Relevance, 1: Price Low-High, 2: Price High-Low, 3: Top Rated, 4: Highest Discount
    private double maxPriceFilter = Double.MAX_VALUE;
    private double minRatingFilter = 0;
    private boolean inStockOnly = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        categoryId = getIntent().getStringExtra(Constants.EXTRA_CATEGORY_ID);
        String title = getIntent().getStringExtra(Constants.EXTRA_CATEGORY_NAME);
        String sec = getIntent().getStringExtra(Constants.EXTRA_SECTION_FILTER);
        if (sec != null) sectionFilter = sec;
        String q = getIntent().getStringExtra(Constants.EXTRA_SEARCH_QUERY);
        if (q != null) searchQuery = q;

        binding.tvTitle.setText(title != null ? title : "All Products");
        binding.btnBack.setOnClickListener(v -> finish());

        adapter = new ProductAdapter(false, product -> {
            Intent i = new Intent(this, ProductDetailActivity.class);
            i.putExtra(Constants.EXTRA_PRODUCT_ID, product.getId());
            startActivity(i);
        });
        binding.rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
        binding.rvProducts.setAdapter(adapter);

        binding.etSearch.setText(searchQuery);
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().trim();
                applyFiltersAndSort();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.chipSort.setOnClickListener(v -> showSortDialog());
        binding.chipFilter.setOnClickListener(v -> showFilterDialog());

        ShopViewModel vm = new ViewModelProvider(this).get(ShopViewModel.class);
        vm.getProducts().observe(this, res -> {
            if (res != null && res.isSuccess() && res.getData() != null) {
                allProducts = res.getData();
                applyFiltersAndSort();
            }
        });
    }

    private void showSortDialog() {
        String[] options = {"Relevance", "Price: Low to High", "Price: High to Low", "Highest Rated", "Biggest Discount"};
        new AlertDialog.Builder(this)
                .setTitle("Sort Products")
                .setSingleChoiceItems(options, sortMode, (d, which) -> {
                    sortMode = which;
                    binding.chipSort.setText(which == 0 ? "Sort" : options[which].split(":")[0]);
                    applyFiltersAndSort();
                    d.dismiss();
                })
                .show();
    }

    private void showFilterDialog() {
        String[] options = {
                "Clear All Filters",
                "Under ₹2,000",
                "Under ₹10,000",
                "Under ₹30,000",
                "4.5★ & Above",
                "In Stock Only"
        };
        new AlertDialog.Builder(this)
                .setTitle("Filter Products")
                .setItems(options, (d, which) -> {
                    switch (which) {
                        case 0:
                            maxPriceFilter = Double.MAX_VALUE;
                            minRatingFilter = 0;
                            inStockOnly = false;
                            binding.chipFilter.setText("Filter");
                            break;
                        case 1: maxPriceFilter = 2000; binding.chipFilter.setText("≤₹2k"); break;
                        case 2: maxPriceFilter = 10000; binding.chipFilter.setText("≤₹10k"); break;
                        case 3: maxPriceFilter = 30000; binding.chipFilter.setText("≤₹30k"); break;
                        case 4: minRatingFilter = 4.5; binding.chipFilter.setText("4.5★+"); break;
                        case 5: inStockOnly = true; binding.chipFilter.setText("In Stock"); break;
                    }
                    applyFiltersAndSort();
                })
                .show();
    }

    private void applyFiltersAndSort() {
        List<Product> filtered = new ArrayList<>();
        String lower = searchQuery.toLowerCase();

        for (Product p : allProducts) {
            if (categoryId != null && !categoryId.isEmpty() && !categoryId.equals(p.getCategoryId())) continue;
            if (Constants.SECTION_FEATURED.equals(sectionFilter) && !p.isFeatured()) continue;
            if (Constants.SECTION_TRENDING.equals(sectionFilter) && !p.isTrending()) continue;
            if (Constants.SECTION_RECOMMENDED.equals(sectionFilter) && !p.isRecommended()) continue;
            if (!lower.isEmpty()) {
                boolean match = p.getName().toLowerCase().contains(lower)
                        || p.getBrand().toLowerCase().contains(lower)
                        || p.getCategoryName().toLowerCase().contains(lower);
                if (!match) continue;
            }
            if (p.getSellingPrice() > maxPriceFilter) continue;
            if (p.getRating() < minRatingFilter) continue;
            if (inStockOnly && !p.isInStock()) continue;
            filtered.add(p);
        }

        switch (sortMode) {
            case 1: Collections.sort(filtered, Comparator.comparingDouble(Product::getSellingPrice)); break;
            case 2: Collections.sort(filtered, (a, b) -> Double.compare(b.getSellingPrice(), a.getSellingPrice())); break;
            case 3: Collections.sort(filtered, (a, b) -> Double.compare(b.getRating(), a.getRating())); break;
            case 4: Collections.sort(filtered, (a, b) -> Integer.compare(b.getDiscountPercent(), a.getDiscountPercent())); break;
        }

        adapter.setItems(filtered);
        binding.tvCount.setText(filtered.size() + (filtered.size() == 1 ? " item" : " items"));
        binding.emptyState.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        binding.rvProducts.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) adapter.notifyDataSetChanged();
    }
}

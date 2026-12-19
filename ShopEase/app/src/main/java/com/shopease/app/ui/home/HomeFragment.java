package com.shopease.app.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.viewpager2.widget.ViewPager2;

import com.shopease.app.R;
import com.shopease.app.data.model.Banner;
import com.shopease.app.data.model.Product;
import com.shopease.app.databinding.FragmentHomeBinding;
import com.shopease.app.ui.adapter.BannerAdapter;
import com.shopease.app.ui.adapter.CategoryAdapter;
import com.shopease.app.ui.adapter.ProductAdapter;
import com.shopease.app.ui.main.MainActivity;
import com.shopease.app.ui.orders.OrdersActivity;
import com.shopease.app.ui.product.ProductDetailActivity;
import com.shopease.app.ui.product.ProductListActivity;
import com.shopease.app.utils.Constants;
import com.shopease.app.viewmodel.AuthViewModel;
import com.shopease.app.viewmodel.ShopViewModel;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;
    private ShopViewModel shopVm;
    private AuthViewModel authVm;

    private CategoryAdapter categoryAdapter;
    private ProductAdapter featuredAdapter;
    private ProductAdapter trendingAdapter;
    private ProductAdapter recommendedAdapter;

    private final Handler sliderHandler = new Handler(Looper.getMainLooper());
    private Runnable sliderRunnable;
    private int bannerCount = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        shopVm = new ViewModelProvider(this).get(ShopViewModel.class);
        authVm = new ViewModelProvider(this).get(AuthViewModel.class);

        setupHeader();
        setupBanners();
        setupLists();
        loadData();

        binding.swipeRefresh.setColorSchemeResources(R.color.primary);
        binding.swipeRefresh.setOnRefreshListener(this::loadData);
    }

    private void setupHeader() {
        authVm.getProfile().observe(getViewLifecycleOwner(), res -> {
            if (binding != null && res != null && res.isSuccess() && res.getData() != null) {
                String first = res.getData().getFullName().split("\\s+")[0];
                binding.tvGreeting.setText("Hi " + first + ", discover today's best deals");
            }
        });

        binding.searchBar.setOnClickListener(v -> openProductList(null, "Search Products", Constants.SECTION_ALL));
        binding.btnOrdersTop.setOnClickListener(v -> startActivity(new Intent(requireContext(), OrdersActivity.class)));
        binding.tvAllCategories.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).switchToTab(R.id.nav_categories);
            }
        });
        binding.tvViewFeatured.setOnClickListener(v -> openProductList(null, "Featured Products", Constants.SECTION_FEATURED));
        binding.tvViewTrending.setOnClickListener(v -> openProductList(null, "Trending Now", Constants.SECTION_TRENDING));
        binding.tvViewAll.setOnClickListener(v -> openProductList(null, "All Products", Constants.SECTION_ALL));
    }

    private void setupBanners() {
        List<Banner> banners = shopVm.getBanners();
        bannerCount = banners.size();
        BannerAdapter adapter = new BannerAdapter(banners, banner ->
                openProductList(banner.getCategoryId(), banner.getTitle(), Constants.SECTION_ALL));
        binding.vpBanners.setAdapter(adapter);
        buildDots(bannerCount, 0);

        binding.vpBanners.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                if (binding != null) buildDots(bannerCount, position);
            }
        });

        sliderRunnable = () -> {
            if (binding != null && bannerCount > 0) {
                int next = (binding.vpBanners.getCurrentItem() + 1) % bannerCount;
                binding.vpBanners.setCurrentItem(next, true);
                sliderHandler.postDelayed(sliderRunnable, 3500);
            }
        };
    }

    private void buildDots(int count, int active) {
        binding.bannerDots.removeAllViews();
        for (int i = 0; i < count; i++) {
            ImageView dot = new ImageView(requireContext());
            dot.setImageResource(i == active ? R.drawable.dot_active : R.drawable.dot_inactive);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(5, 0, 5, 0);
            dot.setLayoutParams(lp);
            binding.bannerDots.addView(dot);
        }
    }

    private void setupLists() {
        categoryAdapter = new CategoryAdapter(false, cat ->
                openProductList(cat.getId(), cat.getName(), Constants.SECTION_ALL));
        binding.rvCategories.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvCategories.setAdapter(categoryAdapter);

        featuredAdapter = new ProductAdapter(true, this::openProductDetail);
        binding.rvFeatured.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvFeatured.setAdapter(featuredAdapter);

        trendingAdapter = new ProductAdapter(true, this::openProductDetail);
        binding.rvTrending.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvTrending.setAdapter(trendingAdapter);

        recommendedAdapter = new ProductAdapter(false, this::openProductDetail);
        binding.rvRecommended.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvRecommended.setAdapter(recommendedAdapter);
    }

    private void loadData() {
        shopVm.getCategories().observe(getViewLifecycleOwner(), res -> {
            if (binding != null && res != null && res.isSuccess()) {
                categoryAdapter.setItems(res.getData());
            }
        });

        shopVm.getProducts().observe(getViewLifecycleOwner(), res -> {
            if (binding == null || res == null) return;
            if (res.isLoading()) {
                binding.progressBar.setVisibility(View.VISIBLE);
                return;
            }
            binding.progressBar.setVisibility(View.GONE);
            binding.swipeRefresh.setRefreshing(false);
            if (res.isSuccess() && res.getData() != null) {
                List<Product> all = res.getData();
                List<Product> featured = new ArrayList<>();
                List<Product> trending = new ArrayList<>();
                List<Product> recommended = new ArrayList<>();
                for (Product p : all) {
                    if (p.isFeatured()) featured.add(p);
                    if (p.isTrending()) trending.add(p);
                    if (p.isRecommended()) recommended.add(p);
                }
                featuredAdapter.setItems(featured);
                trendingAdapter.setItems(trending);
                recommendedAdapter.setItems(recommended.size() > 8 ? recommended.subList(0, 8) : recommended);
            }
        });
    }

    private void openProductList(String categoryId, String title, String section) {
        Intent i = new Intent(requireContext(), ProductListActivity.class);
        if (categoryId != null) i.putExtra(Constants.EXTRA_CATEGORY_ID, categoryId);
        i.putExtra(Constants.EXTRA_CATEGORY_NAME, title);
        i.putExtra(Constants.EXTRA_SECTION_FILTER, section);
        startActivity(i);
    }

    private void openProductDetail(Product product) {
        Intent i = new Intent(requireContext(), ProductDetailActivity.class);
        i.putExtra(Constants.EXTRA_PRODUCT_ID, product.getId());
        startActivity(i);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (sliderRunnable != null) sliderHandler.postDelayed(sliderRunnable, 3500);
        if (featuredAdapter != null) featuredAdapter.notifyDataSetChanged();
        if (trendingAdapter != null) trendingAdapter.notifyDataSetChanged();
        if (recommendedAdapter != null) recommendedAdapter.notifyDataSetChanged();
    }

    @Override
    public void onPause() {
        super.onPause();
        sliderHandler.removeCallbacks(sliderRunnable);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        sliderHandler.removeCallbacks(sliderRunnable);
        binding = null;
    }
}

package com.shopease.app.ui.product;

import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.viewpager2.widget.ViewPager2;

import com.shopease.app.R;
import com.shopease.app.data.model.Product;
import com.shopease.app.data.model.Review;
import com.shopease.app.databinding.ActivityProductDetailBinding;
import com.shopease.app.ui.adapter.ImageSliderAdapter;
import com.shopease.app.ui.adapter.ReviewAdapter;
import com.shopease.app.ui.checkout.CheckoutActivity;
import com.shopease.app.ui.main.MainActivity;
import com.shopease.app.utils.Constants;
import com.shopease.app.utils.CurrencyUtils;
import com.shopease.app.viewmodel.AuthViewModel;
import com.shopease.app.viewmodel.CartWishlistViewModel;
import com.shopease.app.viewmodel.ShopViewModel;

import java.util.List;
import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {
    private ActivityProductDetailBinding binding;
    private ShopViewModel shopVm;
    private CartWishlistViewModel cartVm;
    private AuthViewModel authVm;
    private ReviewAdapter reviewAdapter;
    private Product product;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        shopVm = new ViewModelProvider(this).get(ShopViewModel.class);
        cartVm = new ViewModelProvider(this).get(CartWishlistViewModel.class);
        authVm = new ViewModelProvider(this).get(AuthViewModel.class);

        String productId = getIntent().getStringExtra(Constants.EXTRA_PRODUCT_ID);
        if (productId == null) {
            finish();
            return;
        }

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnCartTop.setOnClickListener(v -> {
            Intent i = new Intent(this, MainActivity.class);
            i.putExtra(Constants.EXTRA_OPEN_TAB, R.id.nav_cart);
            startActivity(i);
        });

        reviewAdapter = new ReviewAdapter();
        binding.rvReviews.setLayoutManager(new LinearLayoutManager(this));
        binding.rvReviews.setAdapter(reviewAdapter);

        shopVm.getProductById(productId).observe(this, res -> {
            if (res != null && res.isSuccess() && res.getData() != null) {
                product = res.getData();
                bindProduct(product);
                loadReviews(product.getId());
            }
        });
    }

    private void bindProduct(Product p) {
        binding.tvHeaderCategory.setText(p.getCategoryName());
        binding.tvBrand.setText(p.getBrand());
        binding.tvName.setText(p.getName());
        binding.tvDescription.setText(p.getDescription());
        binding.tvPrice.setText(CurrencyUtils.formatINR(p.getSellingPrice()));
        binding.tvMrp.setText(CurrencyUtils.formatINR(p.getOriginalPrice()));
        binding.tvMrp.setPaintFlags(binding.tvMrp.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        binding.tvDiscount.setText(p.getDiscountPercent() > 0 ? p.getDiscountPercent() + "% off" : "");
        binding.tvRatingBadge.setText(String.format(Locale.ENGLISH, "%.1f ★", p.getRating()));
        binding.tvReviewCount.setText(p.getReviewCount() + " ratings & reviews");

        if (p.isInStock()) {
            binding.tvStock.setText("In Stock (" + p.getStock() + ")");
            binding.tvStock.setBackgroundColor(getColor(R.color.success_bg));
            binding.tvStock.setTextColor(getColor(R.color.success));
            binding.btnAddToCart.setEnabled(true);
            binding.btnBuyNow.setEnabled(true);
        } else {
            binding.tvStock.setText("Out of Stock");
            binding.tvStock.setBackgroundColor(getColor(R.color.danger_bg));
            binding.tvStock.setTextColor(getColor(R.color.danger));
            binding.btnAddToCart.setEnabled(false);
            binding.btnBuyNow.setEnabled(false);
        }

        StringBuilder hl = new StringBuilder();
        if (p.getHighlights() != null) {
            for (String h : p.getHighlights()) hl.append("•  ").append(h).append("\n");
        }
        binding.tvHighlights.setText(hl.toString().trim());

        List<String> urls = p.getImageUrls();
        binding.vpImages.setAdapter(new ImageSliderAdapter(urls));
        buildDots(urls.size(), 0);
        binding.vpImages.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                buildDots(urls.size(), position);
            }
        });

        updateWishlistIcon(cartVm.isInWishlist(p.getId()));
        binding.btnWishlistTop.setOnClickListener(v -> {
            boolean saved = cartVm.toggleWishlist(p);
            updateWishlistIcon(saved);
            Toast.makeText(this, saved ? "Saved to Wishlist" : "Removed from Wishlist", Toast.LENGTH_SHORT).show();
        });

        binding.btnAddToCart.setOnClickListener(v -> {
            cartVm.addToCart(p, 1);
            Toast.makeText(this, "Added to Cart!", Toast.LENGTH_SHORT).show();
        });

        binding.btnBuyNow.setOnClickListener(v -> {
            Intent i = new Intent(this, CheckoutActivity.class);
            i.putExtra(Constants.EXTRA_BUY_NOW_PRODUCT_ID, p.getId());
            i.putExtra(Constants.EXTRA_BUY_NOW_QTY, 1);
            startActivity(i);
        });

        binding.btnWriteReview.setOnClickListener(v -> showWriteReviewDialog());
    }

    private void updateWishlistIcon(boolean saved) {
        binding.btnWishlistTop.setImageResource(saved ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
        binding.btnWishlistTop.setColorFilter(ContextCompat.getColor(this,
                saved ? R.color.danger : R.color.text_primary));
    }

    private void buildDots(int count, int active) {
        binding.imageDots.removeAllViews();
        if (count <= 1) return;
        for (int i = 0; i < count; i++) {
            ImageView dot = new ImageView(this);
            dot.setImageResource(i == active ? R.drawable.dot_active : R.drawable.dot_inactive);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(5, 0, 5, 0);
            dot.setLayoutParams(lp);
            binding.imageDots.addView(dot);
        }
    }

    private void loadReviews(String productId) {
        shopVm.getReviews(productId).observe(this, res -> {
            if (res != null && res.isSuccess()) {
                List<Review> list = res.getData();
                reviewAdapter.setItems(list);
                binding.tvNoReviews.setVisibility((list == null || list.isEmpty()) ? View.VISIBLE : View.GONE);
            }
        });
    }

    private void showWriteReviewDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (18 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad / 2, pad, 0);

        RatingBar ratingBar = new RatingBar(this);
        ratingBar.setNumStars(5);
        ratingBar.setStepSize(0.5f);
        ratingBar.setRating(4.5f);
        layout.addView(ratingBar);

        EditText etComment = new EditText(this);
        etComment.setHint("Share your experience with this product...");
        etComment.setMinLines(3);
        layout.addView(etComment);

        new AlertDialog.Builder(this)
                .setTitle("Write a Review")
                .setView(layout)
                .setPositiveButton("Submit", (d, w) -> {
                    String comment = etComment.getText().toString().trim();
                    if (comment.isEmpty()) {
                        Toast.makeText(this, "Please enter a review comment", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String uid = authVm.getCurrentUserId() != null ? authVm.getCurrentUserId() : "guest";
                    authVm.getProfile().observe(this, userRes -> {
                        String userName = (userRes != null && userRes.isSuccess() && userRes.getData() != null)
                                ? userRes.getData().getFullName() : "ShopEase Customer";
                        shopVm.addReview(product.getId(), uid, userName, ratingBar.getRating(), comment)
                                .observe(this, r -> {
                                    if (r != null && r.isSuccess()) {
                                        Toast.makeText(this, "Thank you for your review!", Toast.LENGTH_SHORT).show();
                                        loadReviews(product.getId());
                                    }
                                });
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

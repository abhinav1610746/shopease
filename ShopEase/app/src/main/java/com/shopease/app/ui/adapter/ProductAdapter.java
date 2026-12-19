package com.shopease.app.ui.adapter;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.shopease.app.R;
import com.shopease.app.data.model.Product;
import com.shopease.app.data.repository.WishlistRepository;
import com.shopease.app.utils.CurrencyUtils;
import com.shopease.app.utils.ImageLoader;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductVH> {
    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    private List<Product> items = new ArrayList<>();
    private final boolean horizontalMode;
    private final OnProductClickListener listener;

    public ProductAdapter(boolean horizontalMode, OnProductClickListener listener) {
        this.horizontalMode = horizontalMode;
        this.listener = listener;
    }

    public void setItems(List<Product> list) {
        this.items = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = horizontalMode ? R.layout.item_product_horizontal : R.layout.item_product_card;
        View v = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new ProductVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductVH holder, int position) {
        Product p = items.get(position);
        ImageLoader.load(holder.ivProduct, p.getPrimaryImageUrl());
        holder.tvBrand.setText(p.getBrand());
        holder.tvName.setText(p.getName());
        holder.tvPrice.setText(CurrencyUtils.formatINR(p.getSellingPrice()));
        holder.tvMrp.setText(CurrencyUtils.formatINR(p.getOriginalPrice()));
        holder.tvMrp.setPaintFlags(holder.tvMrp.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        holder.tvRating.setText(String.format(Locale.ENGLISH, "%.1f", p.getRating()));
        holder.tvReviewCount.setText("(" + p.getReviewCount() + ")");

        int disc = p.getDiscountPercent();
        if (disc > 0) {
            holder.tvDiscount.setVisibility(View.VISIBLE);
            holder.tvDiscount.setText(disc + "% OFF");
        } else {
            holder.tvDiscount.setVisibility(View.GONE);
        }

        WishlistRepository wr = WishlistRepository.getInstance();
        bindHeart(holder.btnWishlist, wr.isInWishlist(p.getId()));
        holder.btnWishlist.setOnClickListener(v -> {
            boolean added = wr.toggleWishlist(p);
            bindHeart(holder.btnWishlist, added);
            Toast.makeText(v.getContext(),
                    added ? "Saved to Wishlist" : "Removed from Wishlist", Toast.LENGTH_SHORT).show();
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onProductClick(p);
        });
    }

    private void bindHeart(ImageButton btn, boolean saved) {
        btn.setImageResource(saved ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
        btn.setColorFilter(ContextCompat.getColor(btn.getContext(),
                saved ? R.color.danger : R.color.text_secondary));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ProductVH extends RecyclerView.ViewHolder {
        ImageView ivProduct;
        ImageButton btnWishlist;
        TextView tvDiscount, tvBrand, tvName, tvRating, tvReviewCount, tvPrice, tvMrp;

        ProductVH(@NonNull View v) {
            super(v);
            ivProduct = v.findViewById(R.id.ivProduct);
            btnWishlist = v.findViewById(R.id.btnWishlist);
            tvDiscount = v.findViewById(R.id.tvDiscount);
            tvBrand = v.findViewById(R.id.tvBrand);
            tvName = v.findViewById(R.id.tvName);
            tvRating = v.findViewById(R.id.tvRating);
            tvReviewCount = v.findViewById(R.id.tvReviewCount);
            tvPrice = v.findViewById(R.id.tvPrice);
            tvMrp = v.findViewById(R.id.tvMrp);
        }
    }
}

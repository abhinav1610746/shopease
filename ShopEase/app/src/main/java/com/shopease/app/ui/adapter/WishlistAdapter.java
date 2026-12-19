package com.shopease.app.ui.adapter;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.shopease.app.R;
import com.shopease.app.data.model.WishlistItem;
import com.shopease.app.utils.CurrencyUtils;
import com.shopease.app.utils.ImageLoader;

import java.util.ArrayList;
import java.util.List;

public class WishlistAdapter extends RecyclerView.Adapter<WishlistAdapter.WishlistVH> {
    public interface OnWishlistActionListener {
        void onMoveToCart(WishlistItem item);
        void onRemove(WishlistItem item);
        void onItemClick(WishlistItem item);
    }

    private List<WishlistItem> items = new ArrayList<>();
    private final OnWishlistActionListener listener;

    public WishlistAdapter(OnWishlistActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<WishlistItem> list) {
        this.items = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public WishlistVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_wishlist, parent, false);
        return new WishlistVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull WishlistVH holder, int position) {
        WishlistItem item = items.get(position);
        ImageLoader.load(holder.ivProduct, item.getImageUrl());
        holder.tvBrand.setText(item.getBrand());
        holder.tvName.setText(item.getProductName());
        holder.tvPrice.setText(CurrencyUtils.formatINR(item.getSellingPrice()));
        holder.tvMrp.setText(CurrencyUtils.formatINR(item.getOriginalPrice()));
        holder.tvMrp.setPaintFlags(holder.tvMrp.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        int disc = item.getDiscountPercent();
        holder.tvDiscount.setText(disc > 0 ? disc + "% off" : "");

        holder.btnMoveToCart.setOnClickListener(v -> listener.onMoveToCart(item));
        holder.btnRemove.setOnClickListener(v -> listener.onRemove(item));
        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class WishlistVH extends RecyclerView.ViewHolder {
        ImageView ivProduct;
        TextView tvBrand, tvName, tvPrice, tvMrp, tvDiscount;
        MaterialButton btnMoveToCart;
        ImageButton btnRemove;

        WishlistVH(@NonNull View v) {
            super(v);
            ivProduct = v.findViewById(R.id.ivProduct);
            tvBrand = v.findViewById(R.id.tvBrand);
            tvName = v.findViewById(R.id.tvName);
            tvPrice = v.findViewById(R.id.tvPrice);
            tvMrp = v.findViewById(R.id.tvMrp);
            tvDiscount = v.findViewById(R.id.tvDiscount);
            btnMoveToCart = v.findViewById(R.id.btnMoveToCart);
            btnRemove = v.findViewById(R.id.btnRemove);
        }
    }
}

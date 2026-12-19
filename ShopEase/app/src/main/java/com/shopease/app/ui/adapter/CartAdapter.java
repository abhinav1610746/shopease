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

import com.shopease.app.R;
import com.shopease.app.data.model.CartItem;
import com.shopease.app.utils.CurrencyUtils;
import com.shopease.app.utils.ImageLoader;

import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartVH> {
    public interface OnCartActionListener {
        void onQuantityChanged(CartItem item, int newQty);
        void onRemove(CartItem item);
        void onItemClick(CartItem item);
    }

    private List<CartItem> items = new ArrayList<>();
    private final OnCartActionListener listener;

    public CartAdapter(OnCartActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<CartItem> list) {
        this.items = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new CartVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CartVH holder, int position) {
        CartItem item = items.get(position);
        ImageLoader.load(holder.ivProduct, item.getImageUrl());
        holder.tvBrand.setText(item.getBrand());
        holder.tvName.setText(item.getProductName());
        holder.tvPrice.setText(CurrencyUtils.formatINR(item.getSellingPrice() * item.getQuantity()));
        holder.tvMrp.setText(CurrencyUtils.formatINR(item.getOriginalPrice() * item.getQuantity()));
        holder.tvMrp.setPaintFlags(holder.tvMrp.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        holder.tvQty.setText(String.valueOf(item.getQuantity()));

        holder.btnMinus.setOnClickListener(v -> listener.onQuantityChanged(item, item.getQuantity() - 1));
        holder.btnPlus.setOnClickListener(v -> {
            if (item.getQuantity() < item.getMaxStock()) {
                listener.onQuantityChanged(item, item.getQuantity() + 1);
            }
        });
        holder.btnRemove.setOnClickListener(v -> listener.onRemove(item));
        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CartVH extends RecyclerView.ViewHolder {
        ImageView ivProduct;
        TextView tvBrand, tvName, tvPrice, tvMrp, tvQty;
        ImageButton btnMinus, btnPlus, btnRemove;

        CartVH(@NonNull View v) {
            super(v);
            ivProduct = v.findViewById(R.id.ivProduct);
            tvBrand = v.findViewById(R.id.tvBrand);
            tvName = v.findViewById(R.id.tvName);
            tvPrice = v.findViewById(R.id.tvPrice);
            tvMrp = v.findViewById(R.id.tvMrp);
            tvQty = v.findViewById(R.id.tvQty);
            btnMinus = v.findViewById(R.id.btnMinus);
            btnPlus = v.findViewById(R.id.btnPlus);
            btnRemove = v.findViewById(R.id.btnRemove);
        }
    }
}

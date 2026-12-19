package com.shopease.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.shopease.app.R;
import com.shopease.app.data.model.Category;
import com.shopease.app.utils.ImageLoader;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryVH> {
    public interface OnCategoryClickListener {
        void onCategoryClick(Category category);
    }

    private List<Category> items = new ArrayList<>();
    private final boolean cardMode;
    private final OnCategoryClickListener listener;

    public CategoryAdapter(boolean cardMode, OnCategoryClickListener listener) {
        this.cardMode = cardMode;
        this.listener = listener;
    }

    public void setItems(List<Category> list) {
        this.items = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = cardMode ? R.layout.item_category_card : R.layout.item_category_chip;
        View v = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new CategoryVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryVH holder, int position) {
        Category c = items.get(position);
        holder.tvName.setText(c.getName());
        ImageLoader.load(holder.ivCategory, c.getImageUrl());
        if (holder.tvSubtitle != null) holder.tvSubtitle.setText(c.getSubtitle());
        if (holder.tvCount != null) holder.tvCount.setText(c.getProductCount() + " products");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onCategoryClick(c);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CategoryVH extends RecyclerView.ViewHolder {
        ImageView ivCategory;
        TextView tvName, tvSubtitle, tvCount;

        CategoryVH(@NonNull View v) {
            super(v);
            ivCategory = v.findViewById(R.id.ivCategory);
            tvName = v.findViewById(R.id.tvCategoryName);
            tvSubtitle = v.findViewById(R.id.tvSubtitle);
            tvCount = v.findViewById(R.id.tvCount);
        }
    }
}

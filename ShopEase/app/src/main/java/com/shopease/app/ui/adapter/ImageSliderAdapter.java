package com.shopease.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.shopease.app.R;
import com.shopease.app.utils.ImageLoader;

import java.util.List;

public class ImageSliderAdapter extends RecyclerView.Adapter<ImageSliderAdapter.SlideVH> {
    private final List<String> imageUrls;

    public ImageSliderAdapter(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }

    @NonNull
    @Override
    public SlideVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_image_slide, parent, false);
        return new SlideVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull SlideVH holder, int position) {
        ImageLoader.load(holder.ivSlide, imageUrls.get(position));
    }

    @Override
    public int getItemCount() {
        return imageUrls != null ? imageUrls.size() : 0;
    }

    static class SlideVH extends RecyclerView.ViewHolder {
        ImageView ivSlide;

        SlideVH(@NonNull View v) {
            super(v);
            ivSlide = v.findViewById(R.id.ivSlide);
        }
    }
}

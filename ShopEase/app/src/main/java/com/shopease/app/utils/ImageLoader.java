package com.shopease.app.utils;

import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.shopease.app.R;

public final class ImageLoader {
    private ImageLoader() {}

    public static void load(ImageView imageView, String url) {
        if (imageView == null) return;
        if (url == null || url.trim().isEmpty()) {
            imageView.setImageResource(R.drawable.img_placeholder);
            return;
        }
        Glide.with(imageView.getContext())
                .load(url.trim())
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(R.drawable.img_placeholder)
                .error(R.drawable.img_placeholder)
                .transition(DrawableTransitionOptions.withCrossFade(220))
                .into(imageView);
    }
}

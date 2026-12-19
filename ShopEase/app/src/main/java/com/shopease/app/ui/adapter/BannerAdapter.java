package com.shopease.app.ui.adapter;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.shopease.app.R;
import com.shopease.app.data.model.Banner;

import java.util.List;

public class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.BannerVH> {
    public interface OnBannerClickListener {
        void onBannerClick(Banner banner);
    }

    private final List<Banner> banners;
    private final OnBannerClickListener listener;

    public BannerAdapter(List<Banner> banners, OnBannerClickListener listener) {
        this.banners = banners;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BannerVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_banner, parent, false);
        return new BannerVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull BannerVH holder, int position) {
        Banner b = banners.get(position);
        holder.tvBadge.setText(b.getBadgeText());
        holder.tvTitle.setText(b.getTitle());
        holder.tvSubtitle.setText(b.getSubtitle());
        holder.tvCta.setText(b.getCtaText());
        holder.tvCouponHint.setText("Code: " + b.getCouponCode());

        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor(b.getStartColor()), Color.parseColor(b.getEndColor())});
        gd.setCornerRadius(18 * holder.itemView.getResources().getDisplayMetrics().density);
        holder.bg.setBackground(gd);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onBannerClick(b);
        });
    }

    @Override
    public int getItemCount() {
        return banners != null ? banners.size() : 0;
    }

    static class BannerVH extends RecyclerView.ViewHolder {
        LinearLayout bg;
        TextView tvBadge, tvTitle, tvSubtitle, tvCta, tvCouponHint;

        BannerVH(@NonNull View v) {
            super(v);
            bg = v.findViewById(R.id.bannerBg);
            tvBadge = v.findViewById(R.id.tvBadge);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvSubtitle = v.findViewById(R.id.tvSubtitle);
            tvCta = v.findViewById(R.id.tvCta);
            tvCouponHint = v.findViewById(R.id.tvCouponHint);
        }
    }
}

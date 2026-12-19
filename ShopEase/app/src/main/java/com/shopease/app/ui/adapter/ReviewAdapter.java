package com.shopease.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.shopease.app.R;
import com.shopease.app.data.model.Review;
import com.shopease.app.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewVH> {
    private List<Review> items = new ArrayList<>();

    public void setItems(List<Review> list) {
        this.items = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReviewVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review, parent, false);
        return new ReviewVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewVH holder, int position) {
        Review r = items.get(position);
        holder.tvRatingBadge.setText(String.format(Locale.ENGLISH, "%.1f ★", r.getRating()));
        holder.tvReviewer.setText(r.getUserName());
        holder.tvDate.setText(CurrencyUtils.formatDate(r.getCreatedAt()));
        holder.tvComment.setText(r.getComment());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ReviewVH extends RecyclerView.ViewHolder {
        TextView tvRatingBadge, tvReviewer, tvDate, tvComment;

        ReviewVH(@NonNull View v) {
            super(v);
            tvRatingBadge = v.findViewById(R.id.tvRatingBadge);
            tvReviewer = v.findViewById(R.id.tvReviewer);
            tvDate = v.findViewById(R.id.tvDate);
            tvComment = v.findViewById(R.id.tvComment);
        }
    }
}

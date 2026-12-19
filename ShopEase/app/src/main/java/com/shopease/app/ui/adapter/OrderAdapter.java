package com.shopease.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.shopease.app.R;
import com.shopease.app.data.model.CartItem;
import com.shopease.app.data.model.Order;
import com.shopease.app.utils.CurrencyUtils;
import com.shopease.app.utils.ImageLoader;

import java.util.ArrayList;
import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderVH> {
    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    private List<Order> items = new ArrayList<>();
    private final OnOrderClickListener listener;

    public OrderAdapter(OnOrderClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Order> list) {
        this.items = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new OrderVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderVH holder, int position) {
        Order o = items.get(position);
        holder.tvOrderId.setText("Order #" + o.getOrderId());
        holder.tvDate.setText("Placed on " + CurrencyUtils.formatDate(o.getPlacedAt()));
        holder.tvStatus.setText(o.getStatus());
        holder.tvTotal.setText(CurrencyUtils.formatINR(o.getTotalAmount()));

        int count = o.getTotalItemCount();
        holder.tvPayment.setText(count + (count == 1 ? " item" : " items") + " • " + o.getPaymentMethod());

        if (o.getItems() != null && !o.getItems().isEmpty()) {
            CartItem first = o.getItems().get(0);
            ImageLoader.load(holder.ivThumb, first.getImageUrl());
            String summary = first.getProductName();
            if (o.getItems().size() > 1) summary += " +" + (o.getItems().size() - 1) + " more";
            holder.tvItemSummary.setText(summary);
        }

        int bgRes = R.color.info_bg;
        int txtRes = R.color.info;
        if (Order.STATUS_DELIVERED.equals(o.getStatus())) {
            bgRes = R.color.success_bg;
            txtRes = R.color.success;
        } else if (Order.STATUS_CANCELLED.equals(o.getStatus())) {
            bgRes = R.color.danger_bg;
            txtRes = R.color.danger;
        } else if (Order.STATUS_RETURN_REQUESTED.equals(o.getStatus())) {
            bgRes = R.color.warning_bg;
            txtRes = R.color.warning;
        }
        holder.tvStatus.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), bgRes));
        holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), txtRes));

        holder.itemView.setOnClickListener(v -> listener.onOrderClick(o));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class OrderVH extends RecyclerView.ViewHolder {
        ImageView ivThumb;
        TextView tvOrderId, tvStatus, tvDate, tvItemSummary, tvPayment, tvTotal;

        OrderVH(@NonNull View v) {
            super(v);
            ivThumb = v.findViewById(R.id.ivThumb);
            tvOrderId = v.findViewById(R.id.tvOrderId);
            tvStatus = v.findViewById(R.id.tvStatus);
            tvDate = v.findViewById(R.id.tvDate);
            tvItemSummary = v.findViewById(R.id.tvItemSummary);
            tvPayment = v.findViewById(R.id.tvPayment);
            tvTotal = v.findViewById(R.id.tvTotal);
        }
    }
}

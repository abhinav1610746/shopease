package com.shopease.admin.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.shopease.admin.R;
import com.shopease.admin.data.AdminStore;
import com.shopease.admin.data.model.AdminModels.Order;
import com.shopease.admin.databinding.FragmentOrdersBinding;
import com.shopease.admin.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.List;

public class OrdersFragment extends Fragment {
    private FragmentOrdersBinding binding;
    private OrderAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOrdersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        adapter = new OrderAdapter();
        binding.rvOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvOrders.setAdapter(adapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) {
            List<Order> list = AdminStore.get().getOrders();
            binding.tvSub.setText(list.size() + " orders • Tap 'Update Status' to manage fulfillment");
            adapter.setItems(list);
        }
    }

    private class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.VH> {
        private List<Order> items = new ArrayList<>();
        void setItems(List<Order> l) { items = l; notifyDataSetChanged(); }

        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_order, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            Order o = items.get(pos);
            h.tvOrderId.setText("Order #" + o.orderId);
            h.tvStatus.setText(o.status);
            h.tvCustomer.setText(o.customerName + " • " + o.customerCity + " • " + CurrencyUtils.date(o.placedAt));
            h.tvItems.setText(o.itemsSummary + " (" + o.paymentMethod + ")");
            h.tvTotal.setText(CurrencyUtils.inr(o.totalAmount));

            int bg = R.color.info_bg, fg = R.color.info;
            if ("Delivered".equals(o.status)) { bg = R.color.success_bg; fg = R.color.success; }
            else if ("Cancelled".equals(o.status)) { bg = R.color.danger_bg; fg = R.color.danger; }
            else if ("Return Requested".equals(o.status)) { bg = R.color.warning_bg; fg = R.color.warning; }
            h.tvStatus.setBackgroundColor(requireContext().getColor(bg));
            h.tvStatus.setTextColor(requireContext().getColor(fg));

            h.btnUpdate.setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                    .setTitle("Update Status — #" + o.orderId)
                    .setItems(AdminStore.ORDER_STATUSES, (d, which) -> {
                        String next = AdminStore.ORDER_STATUSES[which];
                        AdminStore.get().updateOrderStatus(o.orderId, next);
                        Toast.makeText(requireContext(), "Order #" + o.orderId + " → " + next, Toast.LENGTH_SHORT).show();
                        adapter.setItems(AdminStore.get().getOrders());
                    })
                    .show());
        }

        @Override public int getItemCount() { return items.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView tvOrderId, tvStatus, tvCustomer, tvItems, tvTotal, btnUpdate;
            VH(View v) {
                super(v);
                tvOrderId = v.findViewById(R.id.tvOrderId);
                tvStatus = v.findViewById(R.id.tvStatus);
                tvCustomer = v.findViewById(R.id.tvCustomer);
                tvItems = v.findViewById(R.id.tvItems);
                tvTotal = v.findViewById(R.id.tvTotal);
                btnUpdate = v.findViewById(R.id.btnUpdateStatus);
            }
        }
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}

package com.shopease.admin.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.shopease.admin.R;
import com.shopease.admin.data.AdminStore;
import com.shopease.admin.data.model.AdminModels.*;
import com.shopease.admin.databinding.FragmentDashboardBinding;
import com.shopease.admin.utils.CurrencyUtils;

import java.util.List;

public class DashboardFragment extends Fragment {
    private FragmentDashboardBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) render();
    }

    private void render() {
        AdminStore store = AdminStore.get();
        List<Product> products = store.getProducts();
        List<Order> orders = store.getOrders();
        List<Customer> customers = store.getCustomers();
        List<Coupon> coupons = store.getCoupons();

        binding.tvModeBadge.setText(store.isFirebaseEnabled()
                ? "● Cloud Mode • Firebase Connected"
                : "● Local Persistent Mode • Ready");

        double revenue = 0;
        int valid = 0, returns = 0;
        for (Order o : orders) {
            if (!"Cancelled".equals(o.status)) { revenue += o.totalAmount; valid++; }
            if ("Return Requested".equals(o.status)) returns++;
        }
        int lowStock = 0;
        for (Product p : products) if (p.stock <= 10) lowStock++;
        int activeCoupons = 0;
        for (Coupon c : coupons) if (c.active) activeCoupons++;

        binding.tvRevenue.setText(CurrencyUtils.inr(revenue));
        binding.tvRevenueSub.setText(valid + " valid orders");
        binding.tvOrdersCount.setText(String.valueOf(orders.size()));
        binding.tvReturnsSub.setText(returns + " returns pending");
        binding.tvProductsCount.setText(String.valueOf(products.size()));
        binding.tvLowStockSub.setText(lowStock + " low stock");
        binding.tvCustomersCount.setText(String.valueOf(customers.size()));
        binding.tvCouponsSub.setText(activeCoupons + " active coupons");

        // Low stock rows
        binding.lowStockContainer.removeAllViews();
        int shown = 0;
        for (Product p : products) {
            if (p.stock <= 10 && shown < 5) {
                View row = LayoutInflater.from(requireContext()).inflate(R.layout.item_admin_simple, binding.lowStockContainer, false);
                ((TextView) row.findViewById(R.id.tvTitle)).setText(p.name);
                ((TextView) row.findViewById(R.id.tvSub)).setText(p.brand + " • " + p.stock + " left");
                TextView btn = row.findViewById(R.id.btnAction);
                btn.setText("+10 Stock");
                btn.setOnClickListener(v -> {
                    p.stock += 10;
                    store.upsertProduct(p);
                    Toast.makeText(requireContext(), "Restocked +10 for " + p.brand, Toast.LENGTH_SHORT).show();
                    render();
                });
                binding.lowStockContainer.addView(row);
                shown++;
            }
        }
        if (shown == 0) {
            TextView tv = new TextView(requireContext());
            tv.setText("All products are well-stocked!");
            tv.setTextColor(requireContext().getColor(R.color.success));
            binding.lowStockContainer.addView(tv);
        }

        // Recent orders
        binding.recentOrdersContainer.removeAllViews();
        for (int i = 0; i < Math.min(4, orders.size()); i++) {
            Order o = orders.get(i);
            View row = LayoutInflater.from(requireContext()).inflate(R.layout.item_admin_simple, binding.recentOrdersContainer, false);
            ((TextView) row.findViewById(R.id.tvTitle)).setText("#" + o.orderId + " • " + o.customerName);
            ((TextView) row.findViewById(R.id.tvSub)).setText(o.itemsSummary + " • " + CurrencyUtils.inr(o.totalAmount));
            TextView badge = row.findViewById(R.id.btnAction);
            badge.setText(o.status);
            badge.setTextColor(requireContext().getColor("Delivered".equals(o.status) ? R.color.success : R.color.info));
            binding.recentOrdersContainer.addView(row);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

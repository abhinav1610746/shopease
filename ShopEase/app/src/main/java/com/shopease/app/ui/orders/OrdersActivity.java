package com.shopease.app.ui.orders;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.shopease.app.databinding.ActivityOrdersBinding;
import com.shopease.app.ui.adapter.OrderAdapter;
import com.shopease.app.utils.Constants;
import com.shopease.app.viewmodel.OrderViewModel;

public class OrdersActivity extends AppCompatActivity {
    private ActivityOrdersBinding binding;
    private OrderViewModel vm;
    private OrderAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrdersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        vm = new ViewModelProvider(this).get(OrderViewModel.class);
        binding.btnBack.setOnClickListener(v -> finish());

        adapter = new OrderAdapter(order -> {
            Intent i = new Intent(this, OrderDetailActivity.class);
            i.putExtra(Constants.EXTRA_ORDER_ID, order.getOrderId());
            startActivity(i);
        });
        binding.rvOrders.setLayoutManager(new LinearLayoutManager(this));
        binding.rvOrders.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        vm.getOrders().observe(this, res -> {
            if (res != null && res.isSuccess()) {
                boolean empty = res.getData() == null || res.getData().isEmpty();
                adapter.setItems(res.getData());
                binding.emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
                binding.rvOrders.setVisibility(empty ? View.GONE : View.VISIBLE);
            }
        });
    }
}

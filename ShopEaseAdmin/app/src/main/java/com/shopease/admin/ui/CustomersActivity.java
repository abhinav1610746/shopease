package com.shopease.admin.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.shopease.admin.R;
import com.shopease.admin.data.AdminStore;
import com.shopease.admin.data.model.AdminModels.Customer;
import com.shopease.admin.databinding.ActivityCustomersBinding;
import com.shopease.admin.utils.CurrencyUtils;

import java.util.List;

public class CustomersActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityCustomersBinding binding = ActivityCustomersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.btnBack.setOnClickListener(v -> finish());

        List<Customer> list = AdminStore.get().getCustomers();
        binding.rvCustomers.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCustomers.setAdapter(new RecyclerView.Adapter<VH>() {
            @NonNull @Override
            public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
                return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_admin_simple, p, false));
            }
            @Override
            public void onBindViewHolder(@NonNull VH h, int pos) {
                Customer c = list.get(pos);
                h.title.setText(c.fullName);
                h.sub.setText(c.email + " • +91 " + c.phone + "\n" + c.orderCount + " orders");
                h.action.setText(CurrencyUtils.inr(c.totalSpend));
            }
            @Override public int getItemCount() { return list.size(); }
        });
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, sub, action;
        VH(View v) { super(v); title = v.findViewById(R.id.tvTitle); sub = v.findViewById(R.id.tvSub); action = v.findViewById(R.id.btnAction); }
    }
}

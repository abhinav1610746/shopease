package com.shopease.admin.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.shopease.admin.R;
import com.shopease.admin.data.AdminStore;
import com.shopease.admin.data.model.AdminModels.Coupon;
import com.shopease.admin.databinding.ActivityCouponsBinding;

import java.util.List;

public class CouponsActivity extends AppCompatActivity {
    private ActivityCouponsBinding binding;
    private List<Coupon> coupons;
    private RecyclerView.Adapter<VH> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCouponsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());
        coupons = AdminStore.get().getCoupons();

        adapter = new RecyclerView.Adapter<VH>() {
            @NonNull @Override
            public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
                return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_admin_simple, p, false));
            }
            @Override
            public void onBindViewHolder(@NonNull VH h, int pos) {
                Coupon c = coupons.get(pos);
                h.title.setText(c.code + " • " + (c.active ? "ACTIVE" : "PAUSED"));
                h.sub.setText(c.title + " — " + c.description);
                h.action.setText(c.active ? "Pause" : "Activate");
                h.action.setOnClickListener(v -> {
                    c.active = !c.active;
                    AdminStore.get().saveCoupons(coupons);
                    notifyItemChanged(pos);
                });
                h.itemView.setOnLongClickListener(v -> {
                    coupons.remove(pos);
                    AdminStore.get().saveCoupons(coupons);
                    notifyDataSetChanged();
                    Toast.makeText(CouponsActivity.this, "Coupon deleted", Toast.LENGTH_SHORT).show();
                    return true;
                });
            }
            @Override public int getItemCount() { return coupons.size(); }
        };
        binding.rvCoupons.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCoupons.setAdapter(adapter);

        binding.fabAddCoupon.setOnClickListener(v -> showAddCoupon());
    }

    private void showAddCoupon() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad / 2, pad, 0);
        EditText etCode = new EditText(this); etCode.setHint("Code (e.g. SUMMER25)"); box.addView(etCode);
        EditText etTitle = new EditText(this); etTitle.setHint("Title (e.g. 25% Off)"); box.addView(etTitle);
        EditText etVal = new EditText(this); etVal.setHint("Flat Discount (₹)"); etVal.setInputType(android.text.InputType.TYPE_CLASS_NUMBER); box.addView(etVal);

        new AlertDialog.Builder(this)
                .setTitle("Create Flat Coupon")
                .setView(box)
                .setPositiveButton("Create", (d, w) -> {
                    String code = etCode.getText().toString().trim().toUpperCase();
                    if (code.isEmpty()) return;
                    Coupon c = new Coupon();
                    c.code = code;
                    c.title = etTitle.getText().toString().trim();
                    c.type = "FLAT";
                    c.value = etVal.getText().toString().isEmpty() ? 100 : Double.parseDouble(etVal.getText().toString());
                    c.minOrderAmount = 499;
                    c.maxDiscount = c.value;
                    c.description = "Flat ₹" + (int) c.value + " off on orders above ₹499";
                    c.active = true;
                    coupons.add(0, c);
                    AdminStore.get().saveCoupons(coupons);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Coupon " + code + " created!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, sub, action;
        VH(View v) { super(v); title = v.findViewById(R.id.tvTitle); sub = v.findViewById(R.id.tvSub); action = v.findViewById(R.id.btnAction); }
    }
}

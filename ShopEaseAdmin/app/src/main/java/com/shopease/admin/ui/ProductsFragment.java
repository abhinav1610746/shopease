package com.shopease.admin.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.shopease.admin.R;
import com.shopease.admin.data.AdminStore;
import com.shopease.admin.data.model.AdminModels.Product;
import com.shopease.admin.databinding.FragmentProductsBinding;
import com.shopease.admin.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.List;

public class ProductsFragment extends Fragment {
    private FragmentProductsBinding binding;
    private ProductAdapter adapter;
    private String query = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProductsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        adapter = new ProductAdapter();
        binding.rvProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvProducts.setAdapter(adapter);

        binding.fabAdd.setOnClickListener(v -> startActivity(new Intent(requireContext(), ProductFormActivity.class)));
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s.toString().trim().toLowerCase();
                load();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) load();
    }

    private void load() {
        List<Product> filtered = new ArrayList<>();
        for (Product p : AdminStore.get().getProducts()) {
            if (query.isEmpty() || p.name.toLowerCase().contains(query) || p.brand.toLowerCase().contains(query)) {
                filtered.add(p);
            }
        }
        binding.tvHeader.setText("Products (" + filtered.size() + ")");
        adapter.setItems(filtered);
    }

    private class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.VH> {
        private List<Product> items = new ArrayList<>();
        void setItems(List<Product> l) { items = l; notifyDataSetChanged(); }

        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_product, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            Product p = items.get(pos);
            h.tvName.setText(p.name);
            h.tvMeta.setText(p.brand + " • " + p.categoryName);
            h.tvPrice.setText(CurrencyUtils.inr(p.sellingPrice));
            h.tvStock.setText(p.stock + " in stock");
            int bg = p.stock <= 0 ? R.color.danger_bg : p.stock <= 10 ? R.color.warning_bg : R.color.success_bg;
            int fg = p.stock <= 0 ? R.color.danger : p.stock <= 10 ? R.color.warning : R.color.success;
            h.tvStock.setBackgroundColor(requireContext().getColor(bg));
            h.tvStock.setTextColor(requireContext().getColor(fg));
            Glide.with(h.ivThumb.getContext()).load(p.primaryImage()).placeholder(R.drawable.img_placeholder).into(h.ivThumb);

            h.btnEdit.setOnClickListener(v -> {
                Intent i = new Intent(requireContext(), ProductFormActivity.class);
                i.putExtra("product", p);
                startActivity(i);
            });
            h.btnDelete.setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                    .setTitle("Delete Product")
                    .setMessage("Remove " + p.name + " from catalog?")
                    .setPositiveButton("Delete", (d, w) -> {
                        AdminStore.get().deleteProduct(p.id);
                        Toast.makeText(requireContext(), "Product deleted", Toast.LENGTH_SHORT).show();
                        load();
                    })
                    .setNegativeButton("Cancel", null)
                    .show());
        }

        @Override public int getItemCount() { return items.size(); }

        class VH extends RecyclerView.ViewHolder {
            ImageView ivThumb; TextView tvName, tvMeta, tvPrice, tvStock, btnEdit, btnDelete;
            VH(View v) {
                super(v);
                ivThumb = v.findViewById(R.id.ivThumb);
                tvName = v.findViewById(R.id.tvName);
                tvMeta = v.findViewById(R.id.tvMeta);
                tvPrice = v.findViewById(R.id.tvPrice);
                tvStock = v.findViewById(R.id.tvStock);
                btnEdit = v.findViewById(R.id.btnEdit);
                btnDelete = v.findViewById(R.id.btnDelete);
            }
        }
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}

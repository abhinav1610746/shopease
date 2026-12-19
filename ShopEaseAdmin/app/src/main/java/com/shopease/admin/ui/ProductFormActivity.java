package com.shopease.admin.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.shopease.admin.data.AdminStore;
import com.shopease.admin.data.model.AdminModels.Category;
import com.shopease.admin.data.model.AdminModels.Product;
import com.shopease.admin.databinding.ActivityProductFormBinding;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class ProductFormActivity extends AppCompatActivity {
    private ActivityProductFormBinding binding;
    private Product editing;
    private List<Category> categories;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());
        categories = AdminStore.get().getCategories();
        List<String> catNames = new ArrayList<>();
        for (Category c : categories) catNames.add(c.name);
        binding.spCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, catNames));

        editing = (Product) getIntent().getSerializableExtra("product");
        if (editing != null) {
            binding.tvTitle.setText("Edit Product");
            binding.etName.setText(editing.name);
            binding.etBrand.setText(editing.brand);
            binding.etMrp.setText(String.valueOf((int) editing.originalPrice));
            binding.etPrice.setText(String.valueOf((int) editing.sellingPrice));
            binding.etStock.setText(String.valueOf(editing.stock));
            binding.etImageUrl.setText(editing.primaryImage());
            binding.etDesc.setText(editing.description);
            binding.cbFeatured.setChecked(editing.featured);
            binding.cbTrending.setChecked(editing.trending);
            binding.cbRecommended.setChecked(editing.recommended);
            for (int i = 0; i < categories.size(); i++) {
                if (categories.get(i).id.equals(editing.categoryId)) {
                    binding.spCategory.setSelection(i);
                    break;
                }
            }
        } else {
            binding.etImageUrl.setText("https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=800&q=80");
        }

        binding.btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String name = binding.etName.getText().toString().trim();
        String brand = binding.etBrand.getText().toString().trim();
        if (name.isEmpty() || brand.isEmpty()) {
            Toast.makeText(this, "Enter product name and brand", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            double mrp = Double.parseDouble(binding.etMrp.getText().toString().trim());
            double price = Double.parseDouble(binding.etPrice.getText().toString().trim());
            int stock = Integer.parseInt(binding.etStock.getText().toString().trim());
            String img = binding.etImageUrl.getText().toString().trim();
            Category cat = categories.get(binding.spCategory.getSelectedItemPosition());

            Product p = editing != null ? editing : new Product();
            if (p.id == null) {
                p.id = cat.id.substring(0, 2) + "-" + (100 + new Random().nextInt(900));
                p.rating = 4.5;
                p.reviewCount = 12;
            }
            p.name = name;
            p.brand = brand;
            p.categoryId = cat.id;
            p.categoryName = cat.name;
            p.originalPrice = Math.max(mrp, price);
            p.sellingPrice = price;
            p.stock = stock;
            p.imageUrls = Collections.singletonList(img);
            p.description = binding.etDesc.getText().toString().trim();
            p.featured = binding.cbFeatured.isChecked();
            p.trending = binding.cbTrending.isChecked();
            p.recommended = binding.cbRecommended.isChecked();

            AdminStore.get().upsertProduct(p);
            Toast.makeText(this, editing != null ? "Product updated!" : "Product added!", Toast.LENGTH_SHORT).show();
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Check numeric values (MRP, Price, Stock)", Toast.LENGTH_SHORT).show();
        }
    }
}

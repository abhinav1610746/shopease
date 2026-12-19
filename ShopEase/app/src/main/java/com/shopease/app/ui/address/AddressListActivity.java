package com.shopease.app.ui.address;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.shopease.app.data.model.Address;
import com.shopease.app.databinding.ActivityAddressListBinding;
import com.shopease.app.ui.adapter.AddressAdapter;
import com.shopease.app.utils.Constants;
import com.shopease.app.viewmodel.OrderViewModel;

public class AddressListActivity extends AppCompatActivity {
    private ActivityAddressListBinding binding;
    private OrderViewModel vm;
    private AddressAdapter adapter;
    private boolean selectMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddressListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        selectMode = getIntent().getBooleanExtra(Constants.EXTRA_SELECT_ADDRESS_MODE, false);
        vm = new ViewModelProvider(this).get(OrderViewModel.class);

        binding.btnBack.setOnClickListener(v -> finish());
        if (selectMode) binding.tvTitle.setText("Select Delivery Address");

        adapter = new AddressAdapter(new AddressAdapter.OnAddressActionListener() {
            @Override
            public void onSelect(Address address) {
                if (selectMode) {
                    Intent res = new Intent();
                    res.putExtra(Constants.EXTRA_ADDRESS, address);
                    setResult(RESULT_OK, res);
                    finish();
                } else {
                    address.setDefault(true);
                    vm.saveAddress(address);
                    loadAddresses();
                }
            }

            @Override
            public void onEdit(Address address) {
                Intent i = new Intent(AddressListActivity.this, AddEditAddressActivity.class);
                i.putExtra(Constants.EXTRA_ADDRESS, address);
                startActivity(i);
            }

            @Override
            public void onDelete(Address address) {
                new AlertDialog.Builder(AddressListActivity.this)
                        .setTitle("Delete Address")
                        .setMessage("Remove this delivery address?")
                        .setPositiveButton("Delete", (d, w) -> {
                            vm.deleteAddress(address.getId());
                            loadAddresses();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });

        binding.rvAddresses.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAddresses.setAdapter(adapter);

        binding.btnAddAddress.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditAddressActivity.class)));
    }

    private void loadAddresses() {
        vm.getAddresses().observe(this, list -> {
            adapter.setItems(list);
            binding.tvEmpty.setVisibility((list == null || list.isEmpty()) ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAddresses();
    }
}

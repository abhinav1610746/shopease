package com.shopease.app.ui.address;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.shopease.app.R;
import com.shopease.app.data.model.Address;
import com.shopease.app.databinding.ActivityAddEditAddressBinding;
import com.shopease.app.utils.Constants;
import com.shopease.app.utils.ValidationUtils;
import com.shopease.app.viewmodel.OrderViewModel;

public class AddEditAddressActivity extends AppCompatActivity {
    private ActivityAddEditAddressBinding binding;
    private OrderViewModel vm;
    private Address editing;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditAddressBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        vm = new ViewModelProvider(this).get(OrderViewModel.class);
        binding.btnBack.setOnClickListener(v -> finish());

        editing = (Address) getIntent().getSerializableExtra(Constants.EXTRA_ADDRESS);
        if (editing != null) {
            binding.tvTitle.setText("Edit Delivery Address");
            binding.etName.setText(editing.getFullName());
            binding.etPhone.setText(editing.getPhone());
            binding.etLine1.setText(editing.getAddressLine1());
            binding.etLine2.setText(editing.getAddressLine2());
            binding.etCity.setText(editing.getCity());
            binding.etState.setText(editing.getState());
            binding.etPincode.setText(editing.getPincode());
            binding.cbDefault.setChecked(editing.isDefault());
            if ("Work".equalsIgnoreCase(editing.getLabel())) binding.rbWork.setChecked(true);
            else if ("Other".equalsIgnoreCase(editing.getLabel())) binding.rbOther.setChecked(true);
            else binding.rbHome.setChecked(true);
        }

        binding.btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String name = text(binding.etName);
        String phone = text(binding.etPhone);
        String line1 = text(binding.etLine1);
        String line2 = text(binding.etLine2);
        String city = text(binding.etCity);
        String state = text(binding.etState);
        String pin = text(binding.etPincode);

        if (!ValidationUtils.isNotEmpty(name)) { toast("Enter recipient name"); return; }
        if (!ValidationUtils.isValidPhone(phone)) { toast("Enter a valid 10-digit phone"); return; }
        if (!ValidationUtils.isNotEmpty(line1)) { toast("Enter house/flat address"); return; }
        if (!ValidationUtils.isNotEmpty(city)) { toast("Enter city"); return; }
        if (!ValidationUtils.isValidPincode(pin)) { toast("Enter a valid 6-digit Indian pincode"); return; }
        if (!ValidationUtils.isNotEmpty(state)) { toast("Enter state"); return; }

        String label = "Home";
        int checked = binding.rgLabel.getCheckedRadioButtonId();
        if (checked == R.id.rbWork) label = "Work";
        else if (checked == R.id.rbOther) label = "Other";

        Address address = editing != null ? editing : new Address();
        address.setFullName(name);
        address.setPhone(phone);
        address.setAddressLine1(line1);
        address.setAddressLine2(line2);
        address.setCity(city);
        address.setState(state);
        address.setPincode(pin);
        address.setLabel(label);
        address.setDefault(binding.cbDefault.isChecked());

        vm.saveAddress(address);
        toast("Address saved!");
        finish();
    }

    private String text(EditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}

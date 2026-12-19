package com.shopease.app.ui.checkout;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.shopease.app.R;
import com.shopease.app.data.local.LocalStore;
import com.shopease.app.data.model.Address;
import com.shopease.app.data.model.CartItem;
import com.shopease.app.data.model.Coupon;
import com.shopease.app.data.model.Order;
import com.shopease.app.data.model.Product;
import com.shopease.app.databinding.ActivityCheckoutBinding;
import com.shopease.app.ui.address.AddressListActivity;
import com.shopease.app.utils.Constants;
import com.shopease.app.utils.CurrencyUtils;
import com.shopease.app.utils.ValidationUtils;
import com.shopease.app.viewmodel.CartWishlistViewModel;
import com.shopease.app.viewmodel.OrderViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CheckoutActivity extends AppCompatActivity {
    private ActivityCheckoutBinding binding;
    private OrderViewModel orderVm;
    private CartWishlistViewModel cartVm;

    private List<CartItem> items = new ArrayList<>();
    private Address selectedAddress;
    private String couponCode;
    private double couponDiscount = 0;
    private boolean buyNowMode = false;

    private final ActivityResultLauncher<Intent> addressLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Address a = (Address) result.getData().getSerializableExtra(Constants.EXTRA_ADDRESS);
                    if (a != null) {
                        selectedAddress = a;
                        renderAddress();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCheckoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        orderVm = new ViewModelProvider(this).get(OrderViewModel.class);
        cartVm = new ViewModelProvider(this).get(CartWishlistViewModel.class);

        couponCode = getIntent().getStringExtra(Constants.EXTRA_COUPON_CODE);
        String buyNowId = getIntent().getStringExtra(Constants.EXTRA_BUY_NOW_PRODUCT_ID);
        int buyNowQty = getIntent().getIntExtra(Constants.EXTRA_BUY_NOW_QTY, 1);

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnChangeAddress.setOnClickListener(v -> {
            Intent i = new Intent(this, AddressListActivity.class);
            i.putExtra(Constants.EXTRA_SELECT_ADDRESS_MODE, true);
            addressLauncher.launch(i);
        });

        binding.rgPayment.setOnCheckedChangeListener((group, checkedId) -> {
            binding.layoutUpi.setVisibility(checkedId == R.id.rbUpi ? View.VISIBLE : View.GONE);
            binding.layoutCard.setVisibility(checkedId == R.id.rbCard ? View.VISIBLE : View.GONE);
        });

        if (buyNowId != null) {
            buyNowMode = true;
            Product p = LocalStore.getInstance().getProductById(buyNowId);
            if (p != null) items.add(new CartItem(p, buyNowQty));
            renderSummary();
        } else {
            cartVm.getCartItems().observe(this, list -> {
                items = list != null ? list : new ArrayList<>();
                renderSummary();
            });
        }

        orderVm.getAddresses().observe(this, list -> {
            if (selectedAddress == null && list != null && !list.isEmpty()) {
                selectedAddress = list.get(0);
                for (Address a : list) if (a.isDefault()) selectedAddress = a;
                renderAddress();
            }
        });

        binding.btnPlaceOrder.setOnClickListener(v -> placeOrder());
    }

    private void renderAddress() {
        if (selectedAddress == null) return;
        binding.tvSelectedAddressName.setText(selectedAddress.getFullName() + "  (" + selectedAddress.getLabel() + ")");
        binding.tvSelectedAddressBody.setText(selectedAddress.getFormattedAddress() + "\nPhone: +91 " + selectedAddress.getPhone());
    }

    private void renderSummary() {
        StringBuilder sb = new StringBuilder();
        double subtotal = 0;
        for (CartItem item : items) {
            subtotal += item.getLineTotal();
            sb.append(item.getQuantity()).append("× ").append(item.getProductName())
                    .append(" — ").append(CurrencyUtils.formatINR(item.getLineTotal())).append("\n");
        }
        binding.tvItemsSummary.setText(sb.toString().trim());

        double delivery = (subtotal >= Constants.FREE_DELIVERY_THRESHOLD) ? 0 : Constants.STANDARD_DELIVERY_CHARGE;
        couponDiscount = 0;
        if (couponCode != null && !couponCode.isEmpty()) {
            for (Coupon c : LocalStore.getInstance().getCoupons()) {
                if (c.getCode().equalsIgnoreCase(couponCode)) {
                    couponDiscount = c.calculateDiscount(subtotal, delivery);
                    if ("FREE_SHIP".equals(c.getType())) delivery = 0;
                    break;
                }
            }
        }
        double total = Math.max(0, subtotal - (couponCode != null && "FREESHIP".equalsIgnoreCase(couponCode) ? 0 : couponDiscount) + delivery);

        binding.tvSubtotal.setText(CurrencyUtils.formatINR(subtotal));
        binding.tvCouponDiscount.setText("-" + CurrencyUtils.formatINR(couponDiscount));
        binding.tvDelivery.setText(delivery <= 0 ? "FREE" : CurrencyUtils.formatINR(delivery));
        binding.tvTotal.setText(CurrencyUtils.formatINR(total));
    }

    private void placeOrder() {
        if (items.isEmpty()) {
            Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedAddress == null) {
            Toast.makeText(this, "Please add or select a delivery address", Toast.LENGTH_SHORT).show();
            Intent i = new Intent(this, AddressListActivity.class);
            i.putExtra(Constants.EXTRA_SELECT_ADDRESS_MODE, true);
            addressLauncher.launch(i);
            return;
        }

        String method = Constants.PAY_COD;
        String paymentStatus = "Pending (COD)";
        String refId = "COD-" + (100000 + new Random().nextInt(900000));

        int checked = binding.rgPayment.getCheckedRadioButtonId();
        if (checked == R.id.rbUpi) {
            String upi = binding.etUpiId.getText() != null ? binding.etUpiId.getText().toString().trim() : "";
            if (!ValidationUtils.isValidUpi(upi)) {
                Toast.makeText(this, "Enter a valid UPI ID (e.g. name@okaxis)", Toast.LENGTH_SHORT).show();
                return;
            }
            method = Constants.PAY_UPI;
            paymentStatus = "Paid (Sandbox)";
            refId = "UPI-SBX-" + (100000 + new Random().nextInt(900000));
        } else if (checked == R.id.rbCard) {
            String num = binding.etCardNumber.getText() != null ? binding.etCardNumber.getText().toString().trim() : "";
            String exp = binding.etCardExpiry.getText() != null ? binding.etCardExpiry.getText().toString().trim() : "";
            String cvv = binding.etCardCvv.getText() != null ? binding.etCardCvv.getText().toString().trim() : "";
            if (!ValidationUtils.isValidCardNumber(num) || !ValidationUtils.isValidExpiry(exp) || !ValidationUtils.isValidCvv(cvv)) {
                Toast.makeText(this, "Enter valid test card number, MM/YY, and CVV", Toast.LENGTH_SHORT).show();
                return;
            }
            // Note: Card number & CVV are NEVER persisted or transmitted!
            method = Constants.PAY_CARD + " •••• " + num.substring(num.length() - 4);
            paymentStatus = "Paid (Sandbox)";
            refId = "CRD-SBX-" + (100000 + new Random().nextInt(900000));
        }

        Order order = new Order();
        order.setItems(new ArrayList<>(items));
        order.setShippingAddress(selectedAddress);
        order.setCouponCode(couponCode);
        order.setCouponDiscount("FREESHIP".equalsIgnoreCase(couponCode) ? 0 : couponDiscount);
        order.setPaymentMethod(method);
        order.setPaymentStatus(paymentStatus);
        order.setPaymentRefId(refId);

        binding.btnPlaceOrder.setEnabled(false);
        orderVm.placeOrder(order).observe(this, res -> {
            if (res == null || res.isLoading()) return;
            binding.btnPlaceOrder.setEnabled(true);
            if (res.isSuccess() && res.getData() != null) {
                if (!buyNowMode) cartVm.clearCart();
                Intent i = new Intent(this, OrderSuccessActivity.class);
                i.putExtra(Constants.EXTRA_ORDER_ID, res.getData().getOrderId());
                startActivity(i);
                finish();
            } else {
                Toast.makeText(this, res.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}

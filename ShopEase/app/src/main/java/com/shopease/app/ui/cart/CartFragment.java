package com.shopease.app.ui.cart;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.shopease.app.R;
import com.shopease.app.data.model.CartItem;
import com.shopease.app.data.model.Coupon;
import com.shopease.app.databinding.FragmentCartBinding;
import com.shopease.app.ui.adapter.CartAdapter;
import com.shopease.app.ui.checkout.CheckoutActivity;
import com.shopease.app.ui.main.MainActivity;
import com.shopease.app.ui.product.ProductDetailActivity;
import com.shopease.app.utils.Constants;
import com.shopease.app.utils.CurrencyUtils;
import com.shopease.app.viewmodel.CartWishlistViewModel;

import java.util.ArrayList;
import java.util.List;

public class CartFragment extends Fragment {
    private FragmentCartBinding binding;
    private CartWishlistViewModel vm;
    private CartAdapter adapter;

    private List<CartItem> currentItems = new ArrayList<>();
    private List<Coupon> availableCoupons = new ArrayList<>();
    private Coupon appliedCoupon = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCartBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vm = new ViewModelProvider(requireActivity()).get(CartWishlistViewModel.class);

        adapter = new CartAdapter(new CartAdapter.OnCartActionListener() {
            @Override
            public void onQuantityChanged(CartItem item, int newQty) {
                vm.updateQuantity(item.getProductId(), newQty);
                loadCart();
            }

            @Override
            public void onRemove(CartItem item) {
                vm.removeFromCart(item.getProductId());
                Toast.makeText(requireContext(), "Item removed from cart", Toast.LENGTH_SHORT).show();
                loadCart();
            }

            @Override
            public void onItemClick(CartItem item) {
                Intent i = new Intent(requireContext(), ProductDetailActivity.class);
                i.putExtra(Constants.EXTRA_PRODUCT_ID, item.getProductId());
                startActivity(i);
            }
        });

        binding.rvCart.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCart.setAdapter(adapter);

        binding.btnShopNow.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).switchToTab(R.id.nav_home);
            }
        });

        binding.btnApplyCoupon.setOnClickListener(v -> applyCouponCode(binding.etCoupon.getText().toString().trim()));
        binding.tvViewCoupons.setOnClickListener(v -> showCouponsSheet());

        binding.btnCheckout.setOnClickListener(v -> {
            if (currentItems.isEmpty()) return;
            Intent i = new Intent(requireContext(), CheckoutActivity.class);
            if (appliedCoupon != null) i.putExtra(Constants.EXTRA_COUPON_CODE, appliedCoupon.getCode());
            startActivity(i);
        });

        vm.getCoupons().observe(getViewLifecycleOwner(), res -> {
            if (res != null && res.isSuccess() && res.getData() != null) {
                availableCoupons = res.getData();
            }
        });

        loadCart();
    }

    private void loadCart() {
        vm.getCartItems().observe(getViewLifecycleOwner(), list -> {
            if (binding == null) return;
            currentItems = list != null ? list : new ArrayList<>();
            adapter.setItems(currentItems);
            boolean empty = currentItems.isEmpty();
            binding.emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.contentScroll.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.checkoutBar.setVisibility(empty ? View.GONE : View.VISIBLE);
            int totalQty = 0;
            for (CartItem item : currentItems) totalQty += item.getQuantity();
            binding.tvSubtitle.setText(totalQty + (totalQty == 1 ? " item" : " items"));
            updateTotals();
        });
    }

    private void applyCouponCode(String rawCode) {
        if (rawCode.isEmpty()) {
            Toast.makeText(requireContext(), "Enter a coupon code", Toast.LENGTH_SHORT).show();
            return;
        }
        Coupon matched = null;
        for (Coupon c : availableCoupons) {
            if (c.getCode().equalsIgnoreCase(rawCode)) {
                matched = c;
                break;
            }
        }
        if (matched == null) {
            binding.tvCouponStatus.setVisibility(View.VISIBLE);
            binding.tvCouponStatus.setTextColor(requireContext().getColor(R.color.danger));
            binding.tvCouponStatus.setText("Invalid coupon code. Tap 'View Offers' to see valid codes.");
            appliedCoupon = null;
            updateTotals();
            return;
        }
        double subtotal = getSubtotal();
        if (subtotal < matched.getMinOrderAmount()) {
            binding.tvCouponStatus.setVisibility(View.VISIBLE);
            binding.tvCouponStatus.setTextColor(requireContext().getColor(R.color.danger));
            binding.tvCouponStatus.setText("Add " + CurrencyUtils.formatINR(matched.getMinOrderAmount() - subtotal)
                    + " more to use " + matched.getCode());
            appliedCoupon = null;
            updateTotals();
            return;
        }
        appliedCoupon = matched;
        binding.etCoupon.setText(matched.getCode());
        binding.tvCouponStatus.setVisibility(View.VISIBLE);
        binding.tvCouponStatus.setTextColor(requireContext().getColor(R.color.success));
        binding.tvCouponStatus.setText("✓ Coupon " + matched.getCode() + " applied!");
        updateTotals();
    }

    private void showCouponsSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (18 * getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad, pad, pad);

        TextView heading = new TextView(requireContext());
        heading.setText("Available Coupons");
        heading.setTextSize(18);
        heading.setTextColor(requireContext().getColor(R.color.text_primary));
        heading.setPadding(0, 0, 0, pad / 2);
        container.addView(heading);

        for (Coupon c : availableCoupons) {
            View row = LayoutInflater.from(requireContext()).inflate(R.layout.item_coupon, container, false);
            ((TextView) row.findViewById(R.id.tvCode)).setText(c.getCode() + "  •  " + c.getTitle());
            ((TextView) row.findViewById(R.id.tvDesc)).setText(c.getDescription());
            row.findViewById(R.id.btnUseCoupon).setOnClickListener(v -> {
                applyCouponCode(c.getCode());
                dialog.dismiss();
            });
            container.addView(row);
        }
        dialog.setContentView(container);
        dialog.show();
    }

    private double getSubtotal() {
        double subtotal = 0;
        for (CartItem item : currentItems) subtotal += item.getLineTotal();
        return subtotal;
    }

    private void updateTotals() {
        double mrp = 0;
        double subtotal = 0;
        for (CartItem item : currentItems) {
            mrp += item.getLineMrpTotal();
            subtotal += item.getLineTotal();
        }
        double productDiscount = Math.max(0, mrp - subtotal);
        double delivery = (subtotal == 0 || subtotal >= Constants.FREE_DELIVERY_THRESHOLD) ? 0 : Constants.STANDARD_DELIVERY_CHARGE;
        double couponDiscount = 0;
        if (appliedCoupon != null) {
            couponDiscount = appliedCoupon.calculateDiscount(subtotal, delivery);
            if ("FREE_SHIP".equals(appliedCoupon.getType())) {
                delivery = 0;
            }
        }
        double total = Math.max(0, subtotal - (appliedCoupon != null && !"FREE_SHIP".equals(appliedCoupon.getType()) ? couponDiscount : 0) + delivery);

        binding.tvMrpTotal.setText(CurrencyUtils.formatINR(mrp));
        binding.tvProductDiscount.setText("-" + CurrencyUtils.formatINR(productDiscount));
        binding.tvCouponDiscount.setText("-" + CurrencyUtils.formatINR(couponDiscount));
        binding.tvDelivery.setText(delivery <= 0 ? "FREE" : CurrencyUtils.formatINR(delivery));
        binding.tvTotal.setText(CurrencyUtils.formatINR(total));
        binding.tvBottomTotal.setText(CurrencyUtils.formatINR(total));
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) loadCart();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

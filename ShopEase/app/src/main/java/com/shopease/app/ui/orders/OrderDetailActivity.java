package com.shopease.app.ui.orders;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;

import com.shopease.app.R;
import com.shopease.app.data.model.CartItem;
import com.shopease.app.data.model.Order;
import com.shopease.app.databinding.ActivityOrderDetailBinding;
import com.shopease.app.utils.Constants;
import com.shopease.app.utils.CurrencyUtils;
import com.shopease.app.utils.PdfInvoiceGenerator;
import com.shopease.app.viewmodel.OrderViewModel;

import java.io.File;

public class OrderDetailActivity extends AppCompatActivity {
    private ActivityOrderDetailBinding binding;
    private OrderViewModel vm;
    private Order currentOrder;
    private String orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        orderId = getIntent().getStringExtra(Constants.EXTRA_ORDER_ID);
        vm = new ViewModelProvider(this).get(OrderViewModel.class);
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnDownloadInvoice.setOnClickListener(v -> downloadAndShareInvoice());
        binding.btnCancelOrder.setOnClickListener(v -> showCancelDialog());
        binding.btnReturnOrder.setOnClickListener(v -> showReturnDialog());

        loadOrder();
    }

    private void loadOrder() {
        if (orderId == null) { finish(); return; }
        vm.getOrderById(orderId).observe(this, res -> {
            if (res != null && res.isSuccess() && res.getData() != null) {
                currentOrder = res.getData();
                bindOrder(currentOrder);
            }
        });
    }

    private void bindOrder(Order o) {
        binding.tvOrderId.setText("Order #" + o.getOrderId());
        binding.tvStatus.setText(o.getStatus());
        binding.tvOrderDate.setText("Placed on " + CurrencyUtils.formatDateTime(o.getPlacedAt()));

        if (Order.STATUS_CANCELLED.equals(o.getStatus())) {
            binding.tvEta.setText("Cancelled" + (o.getCancelReason() != null ? " • " + o.getCancelReason() : ""));
            binding.tvEta.setTextColor(getColor(R.color.danger));
            binding.tvStatus.setBackgroundColor(getColor(R.color.danger_bg));
            binding.tvStatus.setTextColor(getColor(R.color.danger));
        } else if (Order.STATUS_DELIVERED.equals(o.getStatus())) {
            binding.tvEta.setText("Delivered on " + CurrencyUtils.formatDate(o.getEstimatedDeliveryAt()));
            binding.tvEta.setTextColor(getColor(R.color.success));
            binding.tvStatus.setBackgroundColor(getColor(R.color.success_bg));
            binding.tvStatus.setTextColor(getColor(R.color.success));
        } else if (Order.STATUS_RETURN_REQUESTED.equals(o.getStatus())) {
            binding.tvEta.setText("Return pickup & refund under review");
            binding.tvEta.setTextColor(getColor(R.color.warning));
            binding.tvStatus.setBackgroundColor(getColor(R.color.warning_bg));
            binding.tvStatus.setTextColor(getColor(R.color.warning));
        } else {
            binding.tvEta.setText("Estimated delivery: " + CurrencyUtils.formatDate(o.getEstimatedDeliveryAt()));
            binding.tvEta.setTextColor(getColor(R.color.primary));
            binding.tvStatus.setBackgroundColor(getColor(R.color.info_bg));
            binding.tvStatus.setTextColor(getColor(R.color.info));
        }

        buildTimeline(o);

        StringBuilder itemsText = new StringBuilder();
        if (o.getItems() != null) {
            for (CartItem item : o.getItems()) {
                itemsText.append("• ").append(item.getQuantity()).append("× ")
                        .append(item.getProductName()).append("  —  ")
                        .append(CurrencyUtils.formatINR(item.getLineTotal())).append("\n");
            }
        }
        binding.tvItemsList.setText(itemsText.toString().trim());

        if (o.getShippingAddress() != null) {
            binding.tvAddress.setText(o.getShippingAddress().getFullName() + "\n"
                    + o.getShippingAddress().getFormattedAddress()
                    + "\nPhone: +91 " + o.getShippingAddress().getPhone());
        }

        binding.tvPaymentInfo.setText(
                "Method: " + o.getPaymentMethod() + "\n"
                        + "Status: " + o.getPaymentStatus() + "\n"
                        + "Transaction Ref: " + o.getPaymentRefId() + "\n"
                        + "Subtotal: " + CurrencyUtils.formatINR(o.getSubtotal()) + "\n"
                        + "Coupon Savings: -" + CurrencyUtils.formatINR(o.getCouponDiscount()) + "\n"
                        + "Delivery: " + (o.getDeliveryCharge() <= 0 ? "FREE" : CurrencyUtils.formatINR(o.getDeliveryCharge())) + "\n"
                        + "Total Paid / Payable: " + CurrencyUtils.formatINR(o.getTotalAmount())
        );

        binding.btnCancelOrder.setVisibility(o.canCancel() ? View.VISIBLE : View.GONE);
        binding.btnReturnOrder.setVisibility(o.canReturn() ? View.VISIBLE : View.GONE);
    }

    private void buildTimeline(Order o) {
        binding.timelineContainer.removeAllViews();
        String[] titles = {"Order Placed", "Confirmed", "Shipped", "Out for Delivery", "Delivered"};
        String[] descs = {
                "Received on " + CurrencyUtils.formatDate(o.getPlacedAt()),
                "Seller verified stock & packed your order",
                "Dispatched from ShopEase fulfilment hub",
                "Courier partner is on the way",
                "Expected by " + CurrencyUtils.formatDate(o.getEstimatedDeliveryAt())
        };
        int activeStep = o.getTimelineStep();

        for (int i = 0; i < titles.length; i++) {
            View row = LayoutInflater.from(this).inflate(R.layout.item_timeline_step, binding.timelineContainer, false);
            View dot = row.findViewById(R.id.dotView);
            View line = row.findViewById(R.id.lineView);
            TextView tvTitle = row.findViewById(R.id.tvStepTitle);
            TextView tvDesc = row.findViewById(R.id.tvStepDesc);

            boolean reached = (activeStep >= 0 && i <= activeStep);
            dot.setBackgroundResource(reached ? R.drawable.dot_active : R.drawable.dot_inactive);
            tvTitle.setText(titles[i]);
            tvTitle.setTextColor(ContextCompat.getColor(this, reached ? R.color.text_primary : R.color.text_tertiary));
            tvDesc.setText(descs[i]);

            if (i == titles.length - 1) {
                line.setVisibility(View.INVISIBLE);
            } else {
                line.setBackgroundColor(ContextCompat.getColor(this,
                        (activeStep >= 0 && i < activeStep) ? R.color.primary : R.color.divider));
            }
            binding.timelineContainer.addView(row);
        }
    }

    private void showCancelDialog() {
        String[] reasons = {"Ordered by mistake", "Found a better price", "Delivery taking too long", "Change of mind"};
        new AlertDialog.Builder(this)
                .setTitle("Cancel Order")
                .setItems(reasons, (d, which) -> vm.cancelOrder(currentOrder.getOrderId(), reasons[which]).observe(this, res -> {
                    if (res != null && res.isSuccess()) {
                        Toast.makeText(this, "Order cancelled.", Toast.LENGTH_SHORT).show();
                        bindOrder(res.getData());
                    }
                }))
                .setNegativeButton("Keep Order", null)
                .show();
    }

    private void showReturnDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (18 * getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad / 2, pad, 0);

        EditText etNotes = new EditText(this);
        etNotes.setHint("Describe issue (e.g. damaged, wrong size, defective)...");
        etNotes.setMinLines(3);
        box.addView(etNotes);

        new AlertDialog.Builder(this)
                .setTitle("Request Return / Refund")
                .setView(box)
                .setPositiveButton("Submit Request", (d, w) -> {
                    String notes = etNotes.getText().toString().trim();
                    vm.submitReturn(currentOrder, "Customer Return Request",
                            notes.isEmpty() ? "Requested via ShopEase app" : notes)
                            .observe(this, res -> {
                                if (res != null && res.isSuccess()) {
                                    Toast.makeText(this, "Return Request #" + res.getData().getId() + " submitted!", Toast.LENGTH_LONG).show();
                                    loadOrder();
                                }
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void downloadAndShareInvoice() {
        if (currentOrder == null) return;
        try {
            File pdfFile = PdfInvoiceGenerator.generateInvoice(this, currentOrder);
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", pdfFile);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Toast.makeText(this, "PDF Invoice generated: " + pdfFile.getName(), Toast.LENGTH_SHORT).show();
            try {
                startActivity(Intent.createChooser(intent, "Open / Share PDF Invoice"));
            } catch (Exception e) {
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("application/pdf");
                share.putExtra(Intent.EXTRA_STREAM, uri);
                share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(Intent.createChooser(share, "Share PDF Invoice"));
            }
        } catch (Exception e) {
            Toast.makeText(this, "Could not create invoice: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}

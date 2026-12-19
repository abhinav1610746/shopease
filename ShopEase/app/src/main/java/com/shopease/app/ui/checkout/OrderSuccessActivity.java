package com.shopease.app.ui.checkout;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.shopease.app.R;
import com.shopease.app.databinding.ActivityOrderSuccessBinding;
import com.shopease.app.ui.main.MainActivity;
import com.shopease.app.ui.orders.OrderDetailActivity;
import com.shopease.app.utils.Constants;

public class OrderSuccessActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityOrderSuccessBinding binding = ActivityOrderSuccessBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String orderId = getIntent().getStringExtra(Constants.EXTRA_ORDER_ID);
        binding.tvOrderId.setText("Order #" + (orderId != null ? orderId : "SE-2026"));

        binding.ivSuccess.setScaleX(0.4f);
        binding.ivSuccess.setScaleY(0.4f);
        binding.ivSuccess.animate().scaleX(1f).scaleY(1f).setDuration(550).start();

        binding.btnTrackOrder.setOnClickListener(v -> {
            Intent i = new Intent(this, OrderDetailActivity.class);
            i.putExtra(Constants.EXTRA_ORDER_ID, orderId);
            startActivity(i);
            finish();
        });

        binding.btnContinue.setOnClickListener(v -> {
            Intent i = new Intent(this, MainActivity.class);
            i.putExtra(Constants.EXTRA_OPEN_TAB, R.id.nav_home);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        });
    }
}

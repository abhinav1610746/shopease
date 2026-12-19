package com.shopease.app.utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;

import com.shopease.app.data.model.CartItem;
import com.shopease.app.data.model.Order;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public final class PdfInvoiceGenerator {
    private PdfInvoiceGenerator() {}

    public static File generateInvoice(Context context, Order order) throws IOException {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        // Indigo Header Band
        paint.setColor(Color.parseColor("#4F46E5"));
        canvas.drawRect(0, 0, 595, 110, paint);

        paint.setColor(Color.WHITE);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSize(26);
        canvas.drawText("ShopEase", 36, 52, paint);

        paint.setTypeface(Typeface.DEFAULT);
        paint.setTextSize(11);
        canvas.drawText("Smart Shopping, Delivered Fast  •  Tax Invoice", 36, 74, paint);

        paint.setTextSize(16);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("INVOICE", 559, 52, paint);
        paint.setTextSize(11);
        paint.setTypeface(Typeface.DEFAULT);
        canvas.drawText("Order #" + order.getOrderId(), 559, 72, paint);
        canvas.drawText("Date: " + CurrencyUtils.formatDate(order.getPlacedAt()), 559, 88, paint);
        paint.setTextAlign(Paint.Align.LEFT);

        // Shipping & Payment Meta
        int y = 148;
        paint.setColor(Color.parseColor("#4F46E5"));
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSize(12);
        canvas.drawText("BILL TO / SHIPPING ADDRESS", 36, y, paint);
        canvas.drawText("PAYMENT SUMMARY", 340, y, paint);

        paint.setColor(Color.parseColor("#0F172A"));
        paint.setTypeface(Typeface.DEFAULT);
        paint.setTextSize(11);
        y += 20;
        if (order.getShippingAddress() != null) {
            paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            canvas.drawText(safe(order.getShippingAddress().getFullName()), 36, y, paint);
            paint.setTypeface(Typeface.DEFAULT);
            y += 16;
            canvas.drawText("Phone: " + safe(order.getShippingAddress().getPhone()), 36, y, paint);
            y += 16;
            String addr = order.getShippingAddress().getFormattedAddress();
            if (addr.length() > 46) {
                canvas.drawText(addr.substring(0, 46), 36, y, paint);
                y += 15;
                canvas.drawText(addr.substring(46), 36, y, paint);
            } else {
                canvas.drawText(addr, 36, y, paint);
            }
        }

        int py = 168;
        canvas.drawText("Method: " + safe(order.getPaymentMethod()), 340, py, paint);
        py += 16;
        canvas.drawText("Status: " + safe(order.getPaymentStatus()), 340, py, paint);
        py += 16;
        canvas.drawText("Ref ID: " + safe(order.getPaymentRefId()), 340, py, paint);
        py += 16;
        canvas.drawText("Order Status: " + safe(order.getStatus()), 340, py, paint);

        // Table Header
        y = Math.max(y, py) + 34;
        paint.setColor(Color.parseColor("#EEF2FF"));
        canvas.drawRect(36, y - 16, 559, y + 10, paint);

        paint.setColor(Color.parseColor("#312E81"));
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSize(11);
        canvas.drawText("Item", 44, y + 1, paint);
        canvas.drawText("Qty", 355, y + 1, paint);
        canvas.drawText("Unit Price", 405, y + 1, paint);
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("Amount", 550, y + 1, paint);
        paint.setTextAlign(Paint.Align.LEFT);

        // Items
        y += 30;
        paint.setTypeface(Typeface.DEFAULT);
        paint.setColor(Color.parseColor("#0F172A"));
        paint.setTextSize(10.5f);
        if (order.getItems() != null) {
            for (CartItem item : order.getItems()) {
                if (y > 670) break;
                String name = safe(item.getProductName());
                if (name.length() > 42) name = name.substring(0, 39) + "...";
                canvas.drawText(name, 44, y, paint);
                canvas.drawText(String.valueOf(item.getQuantity()), 362, y, paint);
                canvas.drawText(CurrencyUtils.formatINR(item.getSellingPrice()), 405, y, paint);
                paint.setTextAlign(Paint.Align.RIGHT);
                canvas.drawText(CurrencyUtils.formatINR(item.getLineTotal()), 550, y, paint);
                paint.setTextAlign(Paint.Align.LEFT);

                paint.setColor(Color.parseColor("#E2E8F0"));
                canvas.drawLine(36, y + 8, 559, y + 8, paint);
                paint.setColor(Color.parseColor("#0F172A"));
                y += 26;
            }
        }

        // Totals Box
        y += 18;
        int txLabel = 365;
        int txVal = 550;
        paint.setTextSize(11);
        paint.setColor(Color.parseColor("#475569"));
        canvas.drawText("Subtotal", txLabel, y, paint);
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(CurrencyUtils.formatINR(order.getSubtotal()), txVal, y, paint);
        paint.setTextAlign(Paint.Align.LEFT);

        y += 18;
        canvas.drawText("Coupon Discount" + (order.getCouponCode() != null && !order.getCouponCode().isEmpty()
                ? " (" + order.getCouponCode() + ")" : ""), txLabel, y, paint);
        paint.setColor(Color.parseColor("#16A34A"));
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("-" + CurrencyUtils.formatINR(order.getCouponDiscount()), txVal, y, paint);
        paint.setTextAlign(Paint.Align.LEFT);

        y += 18;
        paint.setColor(Color.parseColor("#475569"));
        canvas.drawText("Delivery Charge", txLabel, y, paint);
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(order.getDeliveryCharge() <= 0 ? "FREE" : CurrencyUtils.formatINR(order.getDeliveryCharge()), txVal, y, paint);
        paint.setTextAlign(Paint.Align.LEFT);

        y += 16;
        paint.setColor(Color.parseColor("#4F46E5"));
        canvas.drawRect(txLabel - 10, y, 559, y + 34, paint);
        paint.setColor(Color.WHITE);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSize(13);
        canvas.drawText("Total Payable", txLabel, y + 22, paint);
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(CurrencyUtils.formatINR(order.getTotalAmount()), txVal, y + 22, paint);
        paint.setTextAlign(Paint.Align.LEFT);

        // Footer
        paint.setColor(Color.parseColor("#64748B"));
        paint.setTypeface(Typeface.DEFAULT);
        paint.setTextSize(9.5f);
        canvas.drawText("This is a computer-generated invoice for ShopEase (B.Tech CSE Industrial Training Project).", 36, 785, paint);
        canvas.drawText("All prices are inclusive of applicable taxes. Thank you for shopping with ShopEase!", 36, 801, paint);

        document.finishPage(page);

        File dir = new File(context.getCacheDir(), "invoices");
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, "ShopEase_Invoice_" + order.getOrderId() + ".pdf");
        try (FileOutputStream fos = new FileOutputStream(file)) {
            document.writeTo(fos);
        } finally {
            document.close();
        }
        return file;
    }

    private static String safe(String s) {
        return s == null ? "-" : s;
    }
}

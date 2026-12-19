package com.shopease.app.data.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Order implements Serializable {
    public static final String STATUS_PLACED = "Placed";
    public static final String STATUS_CONFIRMED = "Confirmed";
    public static final String STATUS_SHIPPED = "Shipped";
    public static final String STATUS_OUT_FOR_DELIVERY = "Out for Delivery";
    public static final String STATUS_DELIVERED = "Delivered";
    public static final String STATUS_CANCELLED = "Cancelled";
    public static final String STATUS_RETURN_REQUESTED = "Return Requested";

    private String orderId;
    private String userId;
    private List<CartItem> items = new ArrayList<>();
    private Address shippingAddress;
    private double subtotal;
    private double productDiscount;
    private double couponDiscount;
    private String couponCode;
    private double deliveryCharge;
    private double totalAmount;
    private String paymentMethod; // COD, UPI (Sandbox), Card (Sandbox)
    private String paymentRefId;
    private String paymentStatus; // Pending, Paid (Sandbox)
    private String status;
    private String cancelReason;
    private long placedAt;
    private long estimatedDeliveryAt;

    public Order() {}

    public int getTimelineStep() {
        if (status == null) return 0;
        switch (status) {
            case STATUS_PLACED: return 0;
            case STATUS_CONFIRMED: return 1;
            case STATUS_SHIPPED: return 2;
            case STATUS_OUT_FOR_DELIVERY: return 3;
            case STATUS_DELIVERED:
            case STATUS_RETURN_REQUESTED: return 4;
            case STATUS_CANCELLED: return -1;
            default: return 0;
        }
    }

    public boolean canCancel() {
        return STATUS_PLACED.equals(status) || STATUS_CONFIRMED.equals(status);
    }

    public boolean canReturn() {
        return STATUS_DELIVERED.equals(status);
    }

    public int getTotalItemCount() {
        int count = 0;
        if (items != null) {
            for (CartItem item : items) count += item.getQuantity();
        }
        return count;
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }

    public Address getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(Address shippingAddress) { this.shippingAddress = shippingAddress; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getProductDiscount() { return productDiscount; }
    public void setProductDiscount(double productDiscount) { this.productDiscount = productDiscount; }

    public double getCouponDiscount() { return couponDiscount; }
    public void setCouponDiscount(double couponDiscount) { this.couponDiscount = couponDiscount; }

    public String getCouponCode() { return couponCode; }
    public void setCouponCode(String couponCode) { this.couponCode = couponCode; }

    public double getDeliveryCharge() { return deliveryCharge; }
    public void setDeliveryCharge(double deliveryCharge) { this.deliveryCharge = deliveryCharge; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentRefId() { return paymentRefId; }
    public void setPaymentRefId(String paymentRefId) { this.paymentRefId = paymentRefId; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCancelReason() { return cancelReason; }
    public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }

    public long getPlacedAt() { return placedAt; }
    public void setPlacedAt(long placedAt) { this.placedAt = placedAt; }

    public long getEstimatedDeliveryAt() { return estimatedDeliveryAt; }
    public void setEstimatedDeliveryAt(long estimatedDeliveryAt) { this.estimatedDeliveryAt = estimatedDeliveryAt; }
}

package com.shopease.app.data.model;

import java.io.Serializable;

public class ReturnRequest implements Serializable {
    private String id;
    private String orderId;
    private String userId;
    private String reason;
    private String notes;
    private double refundAmount;
    private String status; // Requested, Approved, Refunded
    private long requestedAt;

    public ReturnRequest() {}

    public ReturnRequest(String id, String orderId, String userId, String reason, String notes,
                         double refundAmount, String status, long requestedAt) {
        this.id = id;
        this.orderId = orderId;
        this.userId = userId;
        this.reason = reason;
        this.notes = notes;
        this.refundAmount = refundAmount;
        this.status = status;
        this.requestedAt = requestedAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public double getRefundAmount() { return refundAmount; }
    public void setRefundAmount(double refundAmount) { this.refundAmount = refundAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getRequestedAt() { return requestedAt; }
    public void setRequestedAt(long requestedAt) { this.requestedAt = requestedAt; }
}

package com.ecom.payment_service.events;

public class OrderCreatedEvent {
    private String orderId;
    private String customerId;
    private String totalAmount;

    public OrderCreatedEvent() {
    }

    public OrderCreatedEvent(String orderId, String customerId, String totalAmount) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.totalAmount = totalAmount;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(String totalAmount) {
        this.totalAmount = totalAmount;
    }
}

package com.ecom.payment_service.events;

public class PaymentCompletedEvent {

    private String orderId;
    private String status;

    public PaymentCompletedEvent() {
    }

    public PaymentCompletedEvent(String orderId, String status) {
        this.orderId = orderId;
        this.status = status;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

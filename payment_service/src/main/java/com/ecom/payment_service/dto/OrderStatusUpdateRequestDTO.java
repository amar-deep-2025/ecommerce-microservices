package com.ecom.payment_service.dto;

public class OrderStatusUpdateRequestDTO {
    private String orderId;
    private String status;

    public OrderStatusUpdateRequestDTO() {
    }

    public OrderStatusUpdateRequestDTO(String orderId, String status) {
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

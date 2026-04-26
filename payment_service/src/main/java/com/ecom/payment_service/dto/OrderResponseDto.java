package com.ecom.payment_service.dto;

public class OrderResponseDto {
    private String orderId;
    private String status;
    private double totalAmount;

    public OrderResponseDto(String orderId, String status, double totalAmount) {
        this.orderId = orderId;
        this.status = status;

        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }




    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
}

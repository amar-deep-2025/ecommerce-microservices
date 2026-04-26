package com.ecom.order_service.dto;

import lombok.Data;

import java.util.List;


public class OrderRequestDTO {
    private String customerId;
    private List<OrderItemRequestDTO> items;

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public List<OrderItemRequestDTO> getItems() {
        return items;
    }

    public void setItems(List<OrderItemRequestDTO> items) {
        this.items = items;
    }
}

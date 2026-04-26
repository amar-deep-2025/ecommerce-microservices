package com.ecom.order_service.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.util.UUID;


@Entity
@Table(name="orderItems")
public class OrderItem {

    @Id
    private String orderItemId;
    private String orderId;
    private String productId;
    private Integer quantity;
    private Double price;

    public OrderItem() {
    }

    public OrderItem(String orderItemId, String orderId, String productId, Integer quantity, Double price) {
        this.orderItemId = orderItemId;
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.price = price;
    }

    public String getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(String orderItemId) {
        this.orderItemId = orderItemId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    @PrePersist
    public void generateOrderItemId(){
        this.orderItemId="item-"+ UUID.randomUUID()
                .toString()
                .replace("-","")
                .substring(0,8);
    }

}

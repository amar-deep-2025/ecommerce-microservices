package com.ecom.payment_service.service;

import com.ecom.payment_service.dto.OrderResponseDto;
import com.ecom.payment_service.dto.OrderStatusUpdateRequestDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;



@Component
public class OrderClient {

    private final RestTemplate restTemplate;

    public OrderClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }


    public OrderResponseDto getOrderDetails(String orderId) {
        try{
            String url = "http://order-service/orders/" + orderId;
            return restTemplate.getForObject(url, OrderResponseDto.class);
        }
        catch (Exception e){
            throw new RuntimeException("Failed to fetch order details in payment-service: " + orderId, e);
        }

    }
    public void updateOrderStatus(String orderId, String status) {
        String url = "http://order-service/orders/" + orderId + "/status?status=" + status;
        OrderStatusUpdateRequestDTO request = new OrderStatusUpdateRequestDTO(orderId, status);
        String response  = restTemplate.patchForObject(url, request, String.class);
        System.out.println("Order status updated: " + response);
    }

}

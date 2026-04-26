package com.ecom.order_service.service;

import com.ecom.order_service.dto.*;
import com.ecom.order_service.entity.OrderItem;
import com.ecom.order_service.entity.Orders;
import com.ecom.order_service.events.OrderCreatedEvent;
import com.ecom.order_service.exception.InsufficientStockException;
import com.ecom.order_service.exception.InsufficientStockException;
import com.ecom.order_service.exception.OrderNotFoundException;
import com.ecom.order_service.repository.OrderItemRepository;
import com.ecom.order_service.repository.OrderRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductClient productClient;
    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        ProductClient productClient,
                        KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productClient = productClient;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public OrderResponseDTO placeOrder(OrderRequestDTO requestDTO) {

        // 1️⃣ Save Order First
        Orders order = new Orders();
        order.setCustomerId(requestDTO.getCustomerId());
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);

        order = orderRepository.save(order);

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        for (OrderItemRequestDTO itemRequest : requestDTO.getItems()) {

            ProductResponseDTO product =
                    productClient.getProductName(itemRequest.getProductId());

            if (product.getStockQuantity() < itemRequest.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for product please increase quantity of your product: " + product.getName());
            }

            productClient.updateStock(
                    itemRequest.getProductId(),
                    -itemRequest.getQuantity()
            );

            BigDecimal itemTotal = BigDecimal.valueOf(product.getPrice())
                    .multiply(BigDecimal.valueOf(itemRequest.getQuantity()));

            totalAmount = totalAmount.add(itemTotal);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getOrderId());
            orderItem.setProductId(itemRequest.getProductId());
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setPrice(product.getPrice());

            orderItems.add(orderItem);
        }

        order.setTotalAmount(totalAmount.doubleValue());

        orderItemRepository.saveAll(orderItems);
        orderRepository.save(order);

        // 3️⃣ Publish Kafka Event
        publishOrderCreatedEvent(order, totalAmount);

        return new OrderResponseDTO(
                order.getOrderId(),
                order.getCustomerId(),
                order.getOrderDate(),
                order.getTotalAmount(),
                order.getStatus(),
                orderItems
        );
    }



    private void publishOrderCreatedEvent(Orders order, BigDecimal totalAmount) {
        try {
            OrderCreatedEvent event = new OrderCreatedEvent(
                    order.getOrderId(),
                    order.getCustomerId(),
                    totalAmount
            );

            log.info("Sending OrderCreatedEvent for order ID: {}", order.getOrderId());

            kafkaTemplate.send("order-events",
                    order.getOrderId(),
                    event);

            log.info("OrderCreatedEvent sent successfully for order ID: {}", order.getOrderId());

        } catch (Exception e) {
            log.error("Kafka publish failed for order ID: {}", order.getOrderId(), e);
            throw new RuntimeException("Kafka publish failed", e);
        }
    }

    public void updateOrderStatus(String orderId, OrderStatus orderStatus) {
        Orders order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));

        order.setStatus(orderStatus);
        orderRepository.save(order);

    }

    public OrderResponseDTO getOrderById(String orderId) {
        Orders order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);

        return new OrderResponseDTO(
                order.getOrderId(),
                order.getCustomerId(),
                order.getOrderDate(),
                order.getTotalAmount(),
                order.getStatus(),
                items
        );

    }

    public List<OrderResponseDTO> getOrdersByCustomerId(String customerId) {

        List<Orders> orders = orderRepository.findByCustomerId(customerId);

        if (orders.isEmpty()) {
            throw new RuntimeException(
                    "No orders found for customer ID: " + customerId);
        }

        List<OrderResponseDTO> responseList = new ArrayList<>();

        for (Orders order : orders) {

            List<OrderItem> items =
                    orderItemRepository.findByOrderId(order.getOrderId());

            OrderResponseDTO response = new OrderResponseDTO(
                    order.getOrderId(),
                    order.getCustomerId(),
                    order.getOrderDate(),
                    order.getTotalAmount(),
                    order.getStatus(),
                    items
            );

            responseList.add(response);
        }

        return responseList;
    }

}

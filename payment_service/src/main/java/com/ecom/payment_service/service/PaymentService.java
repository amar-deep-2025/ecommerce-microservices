package com.ecom.payment_service.service;

import com.ecom.payment_service.dto.OrderResponseDto;
import com.ecom.payment_service.dto.PaymentRequestDTO;
import com.ecom.payment_service.dto.PaymentResponseDTO;
import com.ecom.payment_service.dto.PaymentStatus;
import com.ecom.payment_service.entity.Payment;
import com.ecom.payment_service.events.PaymentCompletedEvent;
import com.ecom.payment_service.repository.PaymentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final OrderClient orderClient;
    private static final Logger log= LoggerFactory.getLogger(PaymentService.class);

    public PaymentService(PaymentRepository paymentRepository, KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper, OrderClient orderClient) {
        this.paymentRepository = paymentRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.orderClient=orderClient;
    }
//    private OrderClient orderClient;

    public PaymentResponseDTO processPayment(PaymentRequestDTO paymentRequestDTO) {

        //  Fetch order
        OrderResponseDto order =
                orderClient.getOrderDetails(paymentRequestDTO.getOrderId());

        if (order == null) {
            throw new RuntimeException(
                    "Order not found with id " + paymentRequestDTO.getOrderId());
        }

        //  Check order status
        if (!order.getStatus().equals("PENDING")) {
            throw new RuntimeException(
                    "Order not eligible for payment. Status is in PENDING");
        }

        // Validate amount
        if (paymentRequestDTO.getAmount()
                .compareTo(order.getTotalAmount()) != 0) {

            return new PaymentResponseDTO(
                    generatePaymentId(),
                    paymentRequestDTO.getOrderId(),
                    paymentRequestDTO.getCustomerId(),
                    paymentRequestDTO.getAmount(),
                    LocalDateTime.now(),
                    PaymentStatus.FAILED,

                    "INVALID_AMOUNT"
            );
        }

        //  Process payment (simulate)
        String paymentId = generatePaymentId();

        Payment payment = new Payment();
        payment.setPaymentId(paymentId);
        payment.setOrderId(paymentRequestDTO.getOrderId());
        payment.setCustomerId(paymentRequestDTO.getCustomerId());
        payment.setAmount(paymentRequestDTO.getAmount());
        payment.setPaymentDate(LocalDateTime.now());

        boolean paymentSuccess = new Random().nextBoolean();

        if (paymentSuccess) {
            payment.setPaymentStatus(PaymentStatus.SUCCESS);
            payment.setTransactionId(UUID.randomUUID().toString());
        } else {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            payment.setTransactionId("N/A");
        }

        paymentRepository.save(payment);


        String status = paymentSuccess ? "CONFIRMED" : "CANCELLED";
        updatePaymentStatus(paymentRequestDTO.getOrderId(), status);

        // Return response
        return new PaymentResponseDTO(
                payment.getPaymentId(),
                payment.getOrderId(),
                payment.getCustomerId(),
                payment.getAmount(),
                payment.getPaymentDate(),
                payment.getPaymentStatus(),
                payment.getTransactionId()
        );
    }



    public PaymentResponseDTO getPaymentByOrderId(String orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId);
        if (payment == null) {
            return null; // or throw an exception
        }
        PaymentResponseDTO paymentResponseDTO = new PaymentResponseDTO();
        paymentResponseDTO.setPaymentId(payment.getPaymentId());
        paymentResponseDTO.setOrderId(payment.getOrderId());
        paymentResponseDTO.setAmount(payment.getAmount());
        paymentResponseDTO.setPaymentStatus(payment.getPaymentStatus());
        paymentResponseDTO.setTransactionId(payment.getTransactionId());
        return paymentResponseDTO;
    }

    public void updatePaymentStatus(String orderId, String status) {
        try {
            log.info("Updating payment status for payment {}", orderId);
            PaymentCompletedEvent event = new PaymentCompletedEvent(orderId, status);
            String eventString = objectMapper.writeValueAsString(event);
            kafkaTemplate.send("payment-events", eventString);
            log.info("Payment status update event sent to Kafka for payment {}", orderId);
        } catch (Exception e) {
            log.error("Failed to update payment status for order {}: {}", orderId, e.getMessage());
            throw new RuntimeException("Failed to update payment status", e);
        }


    }
    private String generatePaymentId() {
        return "pay-" + UUID.randomUUID().toString().substring(0, 8);
    }


}

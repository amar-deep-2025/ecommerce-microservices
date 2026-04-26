package com.ecom.order_service.repository;

import com.ecom.order_service.entity.OrderItem;
import com.ecom.order_service.entity.Orders;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, String> {
    List<OrderItem> findByOrderId(String orderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("Select oi from OrderItem oi where oi.productId = :productId order by oi.orderItemId desc")
    List<OrderItem> findLastProductId(Pageable pageable);






}

package com.ecom.product_service.repository;

import com.ecom.product_service.entity.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("Select c from Product c ORDER BY c.productId DESC")
    public List<Product> findLastProductById(Pageable pageable);

    Optional<Product> findByName(String name);
}

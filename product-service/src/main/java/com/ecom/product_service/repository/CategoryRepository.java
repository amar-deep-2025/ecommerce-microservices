package com.ecom.product_service.repository;


import com.ecom.product_service.dto.CategoryResponseDto;
import com.ecom.product_service.entity.Category;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;


import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Category c ORDER BY c.categoryId DESC")
    List<Category> findLastCategory(Pageable pageable);

    Optional<Category> findByName(String name);

}

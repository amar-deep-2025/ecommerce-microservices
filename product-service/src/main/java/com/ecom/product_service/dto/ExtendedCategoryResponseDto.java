package com.ecom.product_service.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


public class ExtendedCategoryResponseDto extends CategoryResponseDto {
    List<ProductResponseDto> products;

    public ExtendedCategoryResponseDto(String categoryId, String name, String description, List<ProductResponseDto> products) {
        super(categoryId, name, description);
        this.products = products;
    }

    public List<ProductResponseDto> getProducts() {
        return products;
    }

    public void setProducts(List<ProductResponseDto> products) {
        this.products = products;
    }
}

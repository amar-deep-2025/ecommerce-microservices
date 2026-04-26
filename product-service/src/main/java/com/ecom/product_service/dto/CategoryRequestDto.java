package com.ecom.product_service.dto;

import lombok.Data;


public class CategoryRequestDto {
    private String name;
    private String description;

    public CategoryRequestDto() {
    }

    public CategoryRequestDto(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}


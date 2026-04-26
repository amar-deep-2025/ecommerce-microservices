package com.ecom.product_service.service.impl;

import com.ecom.product_service.dto.CategoryRequestDto;
import com.ecom.product_service.dto.CategoryResponseDto;
import com.ecom.product_service.dto.ExtendedCategoryResponseDto;
import com.ecom.product_service.entity.Category;
import com.ecom.product_service.entity.Product;
import com.ecom.product_service.exception.CategoryAlreadyExistException;
import com.ecom.product_service.exception.CategoryNotFoundException;
import com.ecom.product_service.mapper.CategoryMapping;
import com.ecom.product_service.mapper.ProductMapping;
import com.ecom.product_service.repository.CategoryRepository;
import com.ecom.product_service.service.CategoryService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }


    @Override
    @Transactional
    public CategoryResponseDto createCategory(CategoryRequestDto categoryRequestDto) {

        //Duplicate name check
        Optional<Category> existingCategory =
                categoryRepository.findByName(categoryRequestDto.getName());

        if (existingCategory.isPresent()) {
            throw new CategoryAlreadyExistException("Category with the same name already exists");
        }
        Pageable limit = PageRequest.of(0, 1);
        List<Category> list = categoryRepository.findLastCategory(limit);

        String newId;

        if (list.isEmpty()) {
            newId = "cat-00001";
        } else {
            String lastId = list.get(0).getCategoryId();
            int number = Integer.parseInt(lastId.substring(4));
            number++;
            newId = "cat-" + String.format("%05d", number);
        }

        Category category = new Category();
        category.setCategoryId(newId);
        category.setName(categoryRequestDto.getName());
        category.setDescription(categoryRequestDto.getDescription());

        Category savedCategory = categoryRepository.save(category);

        return CategoryMapping.toCategoryResponseDto(savedCategory);
    }


    @Override
    public ExtendedCategoryResponseDto getCategoryById(String categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found with ID: " + categoryId));
        return convertToExtendedCategoryResponseDto(category);
    }

    @Override
    public List<ExtendedCategoryResponseDto> getAllCategories() {
        List<Category> categoryList = categoryRepository.findAll();
        List<ExtendedCategoryResponseDto> categoryResponseDtos = new ArrayList<>();
        for (Category category : categoryList) {
            ExtendedCategoryResponseDto categoryResponseDto = convertToExtendedCategoryResponseDto(category);
            categoryResponseDtos.add(categoryResponseDto);
        }
        return categoryResponseDtos;

    }

    @Override
    public CategoryResponseDto updateCategory(String categoryId, CategoryRequestDto categoryRequestDto) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found with ID: " + categoryId));
        category.setName(categoryRequestDto.getName());
        category.setDescription(categoryRequestDto.getDescription());
        Category updatedCategory = categoryRepository.save(category);
        return CategoryMapping.toCategoryResponseDto(updatedCategory);
    }

    @Override
    public String deleteCategory(String categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found with ID: " + categoryId));
        categoryRepository.delete(category);
        return "Category deleted successfully";

    }

    private ExtendedCategoryResponseDto convertToExtendedCategoryResponseDto(Category category) {
        List<Product> productList = category.getProducts();
        return new ExtendedCategoryResponseDto(category.getCategoryId(), category.getName(), category.getDescription(),
                productList.stream().map(ProductMapping::toProductResponseDto).toList());

    }
}

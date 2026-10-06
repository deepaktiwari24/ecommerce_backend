package com.deepak.ecommerce_backend.service.Impl;

import com.deepak.ecommerce_backend.dto.CategoryDto;
import com.deepak.ecommerce_backend.entity.Category;
import com.deepak.ecommerce_backend.exceptions.DuplicateCategoryException;
import com.deepak.ecommerce_backend.repository.CategoryRepository;
import com.deepak.ecommerce_backend.service.ICategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CategoryService implements ICategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public CategoryDto.CategoryResponse createCategory(CategoryDto.CategoryRequest categoryRequest) {
        log.info("Creating new category with name: {}", categoryRequest.name());
        if(categoryRepository.existsByName(categoryRequest.name())){
            throw new DuplicateCategoryException(categoryRequest.name());
        }
        Category category = new Category();
        category.setName(categoryRequest.name());
        Category savedCategory = categoryRepository.save(category);
        log.info("Created category with id: {}", savedCategory.getPublicId());
        return new CategoryDto.CategoryResponse(
                savedCategory.getPublicId(),
                savedCategory.getName(),
                savedCategory.getCreatedAt(),
                savedCategory.getUpdatedAt());
    }

    @Override
    public List<CategoryDto.CategoryResponse> getAllCategories() {
        log.info("Getting all categories");
        List<Category> category = categoryRepository.findAll();
        log.info("Found {} categories", category.size());
        return  category.stream()
                .map(e -> new CategoryDto.CategoryResponse(e.getPublicId(),e.getName(),e.getCreatedAt(),e.getUpdatedAt()))
                .collect(Collectors.toList());
    }
}

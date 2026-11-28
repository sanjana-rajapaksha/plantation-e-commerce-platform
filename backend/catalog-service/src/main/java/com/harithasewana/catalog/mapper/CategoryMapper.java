package com.harithasewana.catalog.mapper;

import com.harithasewana.catalog.dto.CategoryRequest;
import com.harithasewana.catalog.dto.CategoryResponse;
import com.harithasewana.catalog.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    // Convert CategoryRequest DTO to Category entity
    public Category toEntity(CategoryRequest request) {

        Category category = new Category();

        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setImageUrl(request.getImageUrl());

        return category;
    }

    // Convert Category entity to CategoryResponse DTO
    public CategoryResponse toResponse(Category category) {

        CategoryResponse response = new CategoryResponse();

        response.setId(category.getId());
        response.setName(category.getName());
        response.setDescription(category.getDescription());
        response.setImageUrl(category.getImageUrl());
        response.setActive(category.isActive());
        response.setCreatedAt(category.getCreatedAt());
        response.setUpdatedAt(category.getUpdatedAt());

        if (category.getParentCategory() != null) {
            response.setParentCategoryId(
                    category.getParentCategory().getId()
            );

            response.setParentCategoryName(
                    category.getParentCategory().getName()
            );
        }

        return response;
    }
}

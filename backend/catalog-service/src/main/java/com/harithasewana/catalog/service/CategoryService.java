
package com.harithasewana.catalog.service;

import com.harithasewana.catalog.dto.CategoryRequest;
import com.harithasewana.catalog.dto.CategoryResponse;
import com.harithasewana.catalog.entity.Category;
import com.harithasewana.catalog.exception.BadRequestException;
import com.harithasewana.catalog.exception.ResourceNotFoundException;
import com.harithasewana.catalog.mapper.CategoryMapper;
import com.harithasewana.catalog.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


//@Transactional tells Spring to execute service methods within database transactions by default.
//A transaction helps maintain database consistency.
//For example, if a database operation fails, the transaction can be rolled back.
@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public CategoryService(CategoryRepository categoryRepository,
                           CategoryMapper categoryMapper) {

        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    // Retrieve all categories
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    // Retrieve category by ID
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Category not found with ID: " + id
                        )
                );

        return categoryMapper.toResponse(category);
    }

    // Create a new category

    public CategoryResponse createCategory(CategoryRequest request) {

        Category category = categoryMapper.toEntity(request);

        if (request.getParentCategoryId() != null) { //Checks whether a parent category was provided

            Long parentId = request.getParentCategoryId();  //Retrieves the parent ID

            Category parent = categoryRepository.findById(parentId)  //Searches the database for that parent
                        .orElseThrow(() ->                               //If it exists, assigns the actual parent entity
                                new ResourceNotFoundException(
                                        "Parent category not found with ID: " + parentId
                                )
                        );

                category.setParentCategory(parent);
            }

            Category savedCategory = categoryRepository.save(category);

            return categoryMapper.toResponse(savedCategory);
        }

}


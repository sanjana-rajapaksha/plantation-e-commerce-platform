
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
        return categoryRepository.findByActiveTrue()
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

    public CategoryResponse updateCategory(Long id, CategoryRequest request) {

        //  Find the existing category
        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Category not found with ID: " + id
                        )
                );

        //  Update category details
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setImageUrl(request.getImageUrl());

        //  Handle parent category
        if (request.getParentCategoryId() != null) {

            Long parentId = request.getParentCategoryId();

            // Prevent a category from becoming its own parent
            if (id.equals(parentId)) {
                throw new BadRequestException(
                        "A category cannot be its own parent"
                );
            }

            Category parent = categoryRepository.findById(parentId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Parent category not found with ID: " + parentId
                            )
                    );

            category.setParentCategory(parent);

        } else {
            // Make this a root category
            category.setParentCategory(null);
        }

        //  Save updated category
        Category updatedCategory = categoryRepository.save(category);

        //  Convert entity to response DTO
        return categoryMapper.toResponse(updatedCategory);
    }

    public void deleteCategory(Long id) {

        //  Find the category
        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Category not found with ID: " + id
                        )
                );

        // Check whether this category has child categories
        boolean hasChildren =
                categoryRepository.existsByParentCategoryId(id);

        if (hasChildren) {
            throw new BadRequestException(
                    "Cannot delete category because it has subcategories"
            );
        }

        // Perform soft deletion
        category.setActive(false);

        categoryRepository.save(category);
    }

}


package com.harithasewana.catalog.service;

import com.harithasewana.catalog.dto.ProductRequest;
import com.harithasewana.catalog.dto.ProductResponse;
import com.harithasewana.catalog.entity.Category;
import com.harithasewana.catalog.entity.Product;
import com.harithasewana.catalog.exception.BadRequestException;
import com.harithasewana.catalog.exception.ResourceNotFoundException;
import com.harithasewana.catalog.mapper.ProductMapper;
import com.harithasewana.catalog.repository.CategoryRepository;
import com.harithasewana.catalog.repository.ProductRepository;
import com.harithasewana.catalog.specification.ProductSpecification;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            ProductMapper productMapper) {

        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.productMapper = productMapper;
    }

    // Get all active products
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(Pageable pageable) {

        return productRepository.findAll(
                        ProductSpecification.isActive(),
                        pageable
                )
                .map(productMapper::toResponse);
    }

    // Get active product by ID
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {

        Product product = productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID: " + id
                        )
                );

        return productMapper.toResponse(product);
    }

    // Create product
    public ProductResponse createProduct(ProductRequest request) {

        // Check duplicate SKU
        if (productRepository.existsBySku(request.getSku())) {
            throw new BadRequestException(
                    "Product with SKU already exists: " + request.getSku()
            );
        }

        // Convert DTO to entity
        Product product = productMapper.toEntity(request);

        // Retrieve and validate categories
        Set<Category> categories = new HashSet<>();

        for (Long categoryId : request.getCategoryIds()) {

            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Category not found with ID: " + categoryId
                            )
                    );

            if (!category.isActive()) {
                throw new BadRequestException(
                        "Cannot assign inactive category: " + category.getName()
                );
            }

            categories.add(category);
        }

        // Assign categories to product
        product.setCategories(categories);

        // Save product
        Product savedProduct = productRepository.save(product);

        return productMapper.toResponse(savedProduct);
    }

    // Update product
    public ProductResponse updateProduct(Long id, ProductRequest request) {

        //  Find existing active product
        Product product = productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID: " + id
                        )
                );

        //  Check duplicate SKU
        productRepository.findBySku(request.getSku())
                .ifPresent(existingProduct -> {
                    if (!existingProduct.getId().equals(id)) {
                        throw new BadRequestException(
                                "Product with SKU already exists: " + request.getSku()
                        );
                    }
                });

        //  Update product details
        product.setName(request.getName());
        product.setSku(request.getSku());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setImageUrl(request.getImageUrl());

        //  Retrieve and validate categories
        Set<Category> categories = new HashSet<>();

        for (Long categoryId : request.getCategoryIds()) {

            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Category not found with ID: " + categoryId
                            )
                    );

            if (!category.isActive()) {
                throw new BadRequestException(
                        "Cannot assign inactive category: " + category.getName()
                );
            }

            categories.add(category);
        }

        //  Update product categories
        product.setCategories(categories);

        //  Save updated product
        Product updatedProduct = productRepository.save(product);

        return productMapper.toResponse(updatedProduct);
    }

    // Soft delete product
    public void deleteProduct(Long id) {

        //  Find existing active product
        Product product = productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID: " + id
                        )
                );

        //  Mark product as inactive
        product.setActive(false);

        //  Save the updated product
        productRepository.save(product);
    }

    // Search and filter active products with pagination
    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(
            String search,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Long categoryId,
            Pageable pageable
    ) {

        // Validate price range
        if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {

            throw new BadRequestException(
                    "Minimum price cannot be greater than maximum price"
            );
        }

        // Store all the specifications we want to apply
        List<Specification<Product>> specifications = new ArrayList<>();

        // Always return active products
        specifications.add(ProductSpecification.isActive());

        // Add name search condition if search is provided
        if (search != null && !search.isBlank()) {
            specifications.add(ProductSpecification.hasName(search));
        }

        // Add minimum price condition if provided
        if (minPrice != null) {
            specifications.add(ProductSpecification.hasMinPrice(minPrice));
        }

        // Add maximum price condition if provided
        if (maxPrice != null) {
            specifications.add(ProductSpecification.hasMaxPrice(maxPrice));
        }

        // Add category condition if provided
        if (categoryId != null) {
            specifications.add(ProductSpecification.hasCategory(categoryId));
        }

        // Combine all specifications into one query condition
        Specification<Product> combinedSpecification =
                Specification.allOf(specifications);

        // Execute the paginated query and convert entities into DTOs
        return productRepository.findAll(combinedSpecification, pageable)
                .map(productMapper::toResponse);
    }
}

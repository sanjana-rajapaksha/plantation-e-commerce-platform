package com.harithasewana.catalog.controller;

import com.harithasewana.catalog.dto.ProductRequest;
import com.harithasewana.catalog.dto.ProductResponse;
import com.harithasewana.catalog.exception.BadRequestException;
import com.harithasewana.catalog.service.ProductService;
import org.springframework.data.domain.PageRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.DecimalMin;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@Validated
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Get all active products
    @GetMapping
    public ResponseEntity<Page<ProductResponse>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {

        Pageable pageable = createPageable(
                page,
                size,
                sortBy,
                sortDirection
        );

        return ResponseEntity.ok(
                productService.getAllProducts(pageable)
        );
    }

    // Get product by ID
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                productService.getProductById(id)
        );
    }

    // Create product
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody ProductRequest request) {

        ProductResponse response =
                productService.createProduct(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Update product
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {

        ProductResponse response =
                productService.updateProduct(id, request);

        return ResponseEntity.ok(response);
    }

    // Delete product (soft delete)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id) {

        productService.deleteProduct(id);

        return ResponseEntity.noContent().build();
    }

    // Search and filter products
    @GetMapping("/search")
    public ResponseEntity<Page<ProductResponse>> searchProducts(

            @RequestParam(required = false) String search,

            @RequestParam(required = false)
            @DecimalMin(value = "0.0", message = "Minimum price cannot be negative")
            BigDecimal minPrice,

            @RequestParam(required = false)
            @DecimalMin(value = "0.0", message = "Maximum price cannot be negative")
            BigDecimal maxPrice,

            @RequestParam(required = false)
            @Positive(message = "Category ID must be a positive number")
            Long categoryId,

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection
    ) {

        Pageable pageable = createPageable(
                page,
                size,
                sortBy,
                sortDirection
        );

        return ResponseEntity.ok(
                productService.searchProducts(
                        search,
                        minPrice,
                        maxPrice,
                        categoryId,
                        pageable
                )
        );
    }

    private void validatePagination(int page, int size) {

        if (page < 0) {
            throw new BadRequestException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new BadRequestException(
                    "Page size must be between 1 and 100"
            );
        }
    }

    private Pageable createPageable(
            int page,
            int size,
            String sortBy,
            String sortDirection
    ) {
        validatePagination(page, size);

        List<String> allowedSortFields = List.of(
                "id",
                "name",
                "price",
                "createdAt"
        );

        if (!allowedSortFields.contains(sortBy)) {
            throw new BadRequestException(
                    "Invalid sort field. Allowed fields: " + allowedSortFields
            );
        }

        Sort.Direction direction;

        try {
            direction = Sort.Direction.fromString(sortDirection);
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException(
                    "Invalid sort direction. Use 'asc' or 'desc'"
            );
        }

        return PageRequest.of(
                page,
                size,
                Sort.by(direction, sortBy)
        );
    }
}

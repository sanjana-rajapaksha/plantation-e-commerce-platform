package com.harithasewana.catalog.mapper;

import com.harithasewana.catalog.dto.ProductRequest;
import com.harithasewana.catalog.dto.ProductResponse;
import com.harithasewana.catalog.entity.Product;
import com.harithasewana.catalog.entity.Category;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class ProductMapper {

    // Convert ProductRequest DTO to Product entity
    public Product toEntity(ProductRequest request) {

        Product product = new Product();

        product.setName(request.getName());
        product.setSku(request.getSku());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setImageUrl(request.getImageUrl());

        return product;
    }

    // Convert Product entity to ProductResponse DTO
    public ProductResponse toResponse(Product product) {

        ProductResponse response = new ProductResponse();

        response.setId(product.getId());
        response.setName(product.getName());
        response.setSku(product.getSku());
        response.setDescription(product.getDescription());
        response.setPrice(product.getPrice());
        response.setImageUrl(product.getImageUrl());
        response.setActive(product.isActive());

        response.setCategoryIds(
                product.getCategories()
                        .stream() //processes those objects
                        .map(Category::getId) //extracts their IDs
                        .collect(Collectors.toSet()) //collects those IDs into a Set
        );

        response.setCategoryNames(
                product.getCategories()
                        .stream()
                        .map(Category::getName)
                        .collect(Collectors.toSet())
        );

        response.setCreatedAt(product.getCreatedAt());
        response.setUpdatedAt(product.getUpdatedAt());

        return response;
    }
}

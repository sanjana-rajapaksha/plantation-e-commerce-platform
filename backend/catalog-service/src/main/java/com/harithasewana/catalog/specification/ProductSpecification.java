package com.harithasewana.catalog.specification;

import com.harithasewana.catalog.entity.Product;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class ProductSpecification {


    /**
     * ProductSpecification defines reusable database query conditions.
     *
     * Each Specification method represents a condition similar to a SQL WHERE clause.
     * We can combine multiple specifications (AND / OR) to build dynamic queries
     * based on the customer's search and filter requirements.
     *
     * Example:
     * hasName("Rose") + hasMinPrice(500) + isActive()
     *
     * Conceptually generates:
     * WHERE name LIKE '%Rose%'
     * AND price >= 500
     * AND active = true
     */

    // Search products by name
    public static Specification<Product> hasName(String search) {

//        root	-> Represents the entity/table being queried (Product)
//        query	-> Represents the complete database query
//        criteriaBuilder -> Helps construct query conditions such as =, LIKE, >=

        return (root, query, criteriaBuilder) ->

                /*
                 * CriteriaBuilder is a JPA API object used to construct database query
                 * conditions programmatically using Java methods instead of writing SQL.
                 *
                 * It provides methods such as:
                 * equal()                  -> =
                 * like()                   -> LIKE
                 * greaterThan()            -> >
                 * greaterThanOrEqualTo()   -> >=
                 * lessThan()               -> <
                 * lessThanOrEqualTo()      -> <=
                 * and()                    -> AND
                 * or()                     -> OR
                 *
                 * Example:
                 * criteriaBuilder.greaterThanOrEqualTo(root.get("price"), minPrice)
                 *
                 * root.get("price") -> Database field,  minPrice -> Customer's filter value
                 *
                 * Equivalent SQL:
                 * WHERE price >= minPrice
                 *
                 * root.get("price") = Which database field should I check?
                 * minPrice = What value should I compare it with?
                 * greaterThanOrEqualTo() = What comparison should I perform?
                 */

                criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")), //root.get("name") = access the name field of the Product entity
                        "%" + search.toLowerCase() + "%"
                );
    }

    // Filter products by minimum price
    public static Specification<Product> hasMinPrice(BigDecimal minPrice) {

        return (root, query, criteriaBuilder) ->

                criteriaBuilder.greaterThanOrEqualTo(
                        root.get("price"),
                        minPrice
                );
    }

    // Filter products by maximum price
    public static Specification<Product> hasMaxPrice(BigDecimal maxPrice) {

        return (root, query, criteriaBuilder) ->

                criteriaBuilder.lessThanOrEqualTo(
                        root.get("price"),
                        maxPrice
                );
    }

    // Filter products by category ID
    public static Specification<Product> hasCategory(Long categoryId) {

        return (root, query, criteriaBuilder) -> {

            query.distinct(true);

            return criteriaBuilder.equal(
                    root.join("categories").get("id"),
                    categoryId
            );
        };
    }

    // Return only active products
    public static Specification<Product> isActive() {

        return (root, query, criteriaBuilder) ->

                criteriaBuilder.isTrue(root.get("active"));
    }
}

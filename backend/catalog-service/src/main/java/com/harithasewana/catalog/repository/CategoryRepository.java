
package com.harithasewana.catalog.repository;

import com.harithasewana.catalog.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByParentCategoryId(Long parentCategoryId);
    List<Category> findByActiveTrue();
}


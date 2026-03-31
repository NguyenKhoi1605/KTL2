package com.example.productmanagement.repository;

import com.example.productmanagement.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Category entity.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Find a category by its name.
     * @param name the category name
     * @return Optional containing the category if found
     */
    Optional<Category> findByName(String name);
}

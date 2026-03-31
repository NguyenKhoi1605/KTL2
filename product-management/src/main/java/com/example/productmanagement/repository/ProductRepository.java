package com.example.productmanagement.repository;

import com.example.productmanagement.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Product entity.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Find products by category.
     * @param categoryId the category ID
     * @return List of products in the category
     */
    List<Product> findByCategoryId(Long categoryId);

    /**
     * Search products by name (case-insensitive).
     * @param keyword the search keyword
     * @return List of matching products
     */
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Product> searchByName(@Param("keyword") String keyword);

    /**
     * Search products by name with pagination.
     * @param keyword the search keyword
     * @param pageable the pagination info
     * @return Page of matching products
     */
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Product> searchByName(@Param("keyword") String keyword, Pageable pageable);

    /**
     * Find products by category with pagination.
     * @param categoryId the category ID
     * @param pageable the pagination info
     * @return Page of products
     */
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    /**
     * Search products by name and category with pagination.
     * @param keyword the search keyword
     * @param categoryId the category ID
     * @param pageable the pagination info
     * @return Page of matching products
     */
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) AND p.category.id = :categoryId")
    Page<Product> searchByNameAndCategory(@Param("keyword") String keyword, @Param("categoryId") Long categoryId, Pageable pageable);

    /**
     * Find all products with pagination.
     * @param pageable the pagination info
     * @return Page of products
     */
    Page<Product> findAll(Pageable pageable);
}

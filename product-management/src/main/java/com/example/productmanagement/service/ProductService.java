package com.example.productmanagement.service;

import com.example.productmanagement.model.Product;
import com.example.productmanagement.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing products.
 */
@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Get all products.
     * @return List of all products
     */
    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    /**
     * Get all products with pagination and sorting.
     * @param page page number (0-based)
     * @param size page size
     * @param sortBy field to sort by
     * @param ascending sort direction
     * @return Page of products
     */
    @Transactional(readOnly = true)
    public Page<Product> findAll(int page, int size, String sortBy, boolean ascending) {
        Sort sort = ascending ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return productRepository.findAll(pageable);
    }

    /**
     * Find a product by ID.
     * @param id the product ID
     * @return Optional containing the product if found
     */
    @Transactional(readOnly = true)
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    /**
     * Save a product.
     * @param product the product to save
     * @return the saved product
     */
    public Product save(Product product) {
        return productRepository.save(product);
    }

    /**
     * Delete a product by ID.
     * @param id the product ID
     */
    public void deleteById(Long id) {
        productRepository.deleteById(id);
    }

    /**
     * Find products by category.
     * @param categoryId the category ID
     * @return List of products in the category
     */
    @Transactional(readOnly = true)
    public List<Product> findByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    /**
     * Search products by name with pagination and sorting.
     * @param keyword the search keyword
     * @param page page number (0-based)
     * @param size page size
     * @param sortBy field to sort by
     * @param ascending sort direction
     * @return Page of matching products
     */
    @Transactional(readOnly = true)
    public Page<Product> searchByName(String keyword, int page, int size, String sortBy, boolean ascending) {
        Sort sort = ascending ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return productRepository.searchByName(keyword, pageable);
    }

    /**
     * Find products by category with pagination and sorting.
     * @param categoryId the category ID
     * @param page page number (0-based)
     * @param size page size
     * @param sortBy field to sort by
     * @param ascending sort direction
     * @return Page of products
     */
    @Transactional(readOnly = true)
    public Page<Product> findByCategory(Long categoryId, int page, int size, String sortBy, boolean ascending) {
        Sort sort = ascending ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return productRepository.findByCategoryId(categoryId, pageable);
    }

    /**
     * Search products by name and category with pagination and sorting.
     * @param keyword the search keyword
     * @param categoryId the category ID
     * @param page page number (0-based)
     * @param size page size
     * @param sortBy field to sort by
     * @param ascending sort direction
     * @return Page of matching products
     */
    @Transactional(readOnly = true)
    public Page<Product> searchByNameAndCategory(String keyword, Long categoryId, int page, int size, String sortBy, boolean ascending) {
        Sort sort = ascending ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return productRepository.searchByNameAndCategory(keyword, categoryId, pageable);
    }
}

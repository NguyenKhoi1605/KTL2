package com.example.productmanagement.repository;

import com.example.productmanagement.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Order entity.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Find orders by customer email.
     * @param email the customer email
     * @return List of orders
     */
    List<Order> findByCustomerEmail(String email);

    /**
     * Find orders by status.
     * @param status the order status
     * @return List of orders
     */
    List<Order> findByStatus(String status);

    /**
     * Find all orders with pagination.
     * @param pageable the pagination info
     * @return Page of orders
     */
    Page<Order> findAll(Pageable pageable);
}

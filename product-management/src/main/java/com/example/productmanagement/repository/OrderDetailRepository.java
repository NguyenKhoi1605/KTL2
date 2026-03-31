package com.example.productmanagement.repository;

import com.example.productmanagement.model.OrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for OrderDetail entity.
 */
@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {

    /**
     * Find order details by order ID.
     * @param orderId the order ID
     * @return List of order details
     */
    List<OrderDetail> findByOrderId(Long orderId);
}

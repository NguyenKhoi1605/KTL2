package com.example.productmanagement.service;

import com.example.productmanagement.model.Order;
import com.example.productmanagement.model.OrderDetail;
import com.example.productmanagement.model.Product;
import com.example.productmanagement.model.cart.Cart;
import com.example.productmanagement.model.cart.CartItem;
import com.example.productmanagement.repository.OrderDetailRepository;
import com.example.productmanagement.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing orders.
 */
@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;

    public OrderService(OrderRepository orderRepository, OrderDetailRepository orderDetailRepository) {
        this.orderRepository = orderRepository;
        this.orderDetailRepository = orderDetailRepository;
    }

    /**
     * Create an order from cart.
     * @param cart the shopping cart
     * @param customerName the customer name
     * @param customerEmail the customer email
     * @param customerPhone the customer phone
     * @param shippingAddress the shipping address
     * @return the created order
     */
    public Order createOrder(Cart cart, String customerName, String customerEmail, 
                             String customerPhone, String shippingAddress) {
        // Create order
        Order order = new Order();
        order.setCustomerName(customerName);
        order.setCustomerEmail(customerEmail);
        order.setCustomerPhone(customerPhone);
        order.setShippingAddress(shippingAddress);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PENDING");

        // Add order details from cart
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            OrderDetail orderDetail = new OrderDetail(
                    product,
                    cartItem.getQuantity(),
                    product.getPrice()
            );
            order.addOrderDetail(orderDetail);
        }

        // Calculate total amount
        order.calculateTotalAmount();

        // Save order
        return orderRepository.save(order);
    }

    /**
     * Get all orders.
     * @return List of all orders
     */
    @Transactional(readOnly = true)
    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    /**
     * Find an order by ID.
     * @param id the order ID
     * @return Optional containing the order if found
     */
    @Transactional(readOnly = true)
    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }

    /**
     * Find orders by customer email.
     * @param email the customer email
     * @return List of orders
     */
    @Transactional(readOnly = true)
    public List<Order> findByCustomerEmail(String email) {
        return orderRepository.findByCustomerEmail(email);
    }

    /**
     * Update order status.
     * @param orderId the order ID
     * @param status the new status
     * @return the updated order
     */
    public Order updateStatus(Long orderId, String status) {
        return orderRepository.findById(orderId)
                .map(order -> {
                    order.setStatus(status);
                    return orderRepository.save(order);
                })
                .orElse(null);
    }

    /**
     * Get order details by order ID.
     * @param orderId the order ID
     * @return List of order details
     */
    @Transactional(readOnly = true)
    public List<OrderDetail> findOrderDetails(Long orderId) {
        return orderDetailRepository.findByOrderId(orderId);
    }
}

package com.example.productmanagement.controller;

import com.example.productmanagement.model.Order;
import com.example.productmanagement.model.cart.Cart;
import com.example.productmanagement.service.CartService;
import com.example.productmanagement.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

/**
 * Controller for managing order checkout operations.
 */
@Controller
@RequestMapping("/checkout")
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;

    public OrderController(OrderService orderService, CartService cartService) {
        this.orderService = orderService;
        this.cartService = cartService;
    }

    /**
     * View order details by ID (redirected from checkout).
     */
    @GetMapping("/orders/{id}")
    public String viewOrder(@PathVariable Long id, Model model) {
        return orderService.findById(id)
                .map(order -> {
                    model.addAttribute("order", order);
                    model.addAttribute("orderDetails", order.getOrderDetails());
                    return "checkout/order-success";
                })
                .orElse("redirect:/products");
    }

    /**
     * Show checkout page.
     */
    @GetMapping
    public String showCheckout(HttpSession session, Model model) {
        Cart cart = cartService.getCart(session);

        if (cart.isEmpty()) {
            return "redirect:/cart";
        }

        model.addAttribute("cart", cart);
        model.addAttribute("totalPrice", cart.getTotalPrice());
        model.addAttribute("totalItems", cart.getTotalItems());

        return "checkout/checkout";
    }

    /**
     * Process checkout and create order.
     */
    @PostMapping
    public String processCheckout(@RequestParam String customerName,
                                   @RequestParam String customerEmail,
                                   @RequestParam String customerPhone,
                                   @RequestParam String shippingAddress,
                                   HttpSession session,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        Cart cart = cartService.getCart(session);

        if (cart.isEmpty()) {
            return "redirect:/cart";
        }

        try {
            // Create order from cart
            Order order = orderService.createOrder(
                    cart,
                    customerName,
                    customerEmail,
                    customerPhone,
                    shippingAddress
            );

            // Clear cart after successful order
            cartService.clearCart(session);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Order placed successfully! Order ID: " + order.getId());
            return "redirect:/checkout/orders/" + order.getId();

        } catch (Exception e) {
            model.addAttribute("errorMessage", "Failed to place order: " + e.getMessage());
            model.addAttribute("cart", cart);
            model.addAttribute("totalPrice", cart.getTotalPrice());
            return "checkout/checkout";
        }
    }
}

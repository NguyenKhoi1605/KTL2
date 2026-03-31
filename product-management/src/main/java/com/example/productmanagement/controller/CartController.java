package com.example.productmanagement.controller;

import com.example.productmanagement.model.Product;
import com.example.productmanagement.model.cart.Cart;
import com.example.productmanagement.service.CartService;
import com.example.productmanagement.service.ProductService;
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
 * Controller for managing shopping cart operations.
 */
@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final ProductService productService;

    public CartController(CartService cartService, ProductService productService) {
        this.cartService = cartService;
        this.productService = productService;
    }

    /**
     * Display shopping cart.
     */
    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        Cart cart = cartService.getCart(session);
        model.addAttribute("cart", cart);
        model.addAttribute("cartItems", cart.getItems());
        model.addAttribute("totalItems", cart.getTotalItems());
        model.addAttribute("totalPrice", cart.getTotalPrice());
        return "cart/cart";
    }

    /**
     * Add a product to the cart.
     */
    @PostMapping("/add")
    public String addToCart(@RequestParam Long productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        Product product = productService.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

        cartService.addToCart(session, product, quantity);
        redirectAttributes.addFlashAttribute("successMessage", "Product added to cart successfully!");
        return "redirect:/cart";
    }

    /**
     * Remove a product from the cart.
     */
    @GetMapping("/remove/{id}")
    public String removeFromCart(@PathVariable Long id,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        cartService.removeFromCart(session, id);
        redirectAttributes.addFlashAttribute("successMessage", "Product removed from cart!");
        return "redirect:/cart";
    }

    /**
     * Update quantity of a product in the cart.
     */
    @PostMapping("/update")
    public String updateQuantity(@RequestParam Long productId,
                                  @RequestParam int quantity,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        cartService.updateQuantity(session, productId, quantity);
        redirectAttributes.addFlashAttribute("successMessage", "Cart updated successfully!");
        return "redirect:/cart";
    }

    /**
     * Clear the cart.
     */
    @GetMapping("/clear")
    public String clearCart(HttpSession session,
                            RedirectAttributes redirectAttributes) {
        cartService.clearCart(session);
        redirectAttributes.addFlashAttribute("successMessage", "Cart cleared!");
        return "redirect:/cart";
    }
}

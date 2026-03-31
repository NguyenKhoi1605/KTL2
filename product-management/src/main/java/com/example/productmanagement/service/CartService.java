package com.example.productmanagement.service;

import com.example.productmanagement.model.Product;
import com.example.productmanagement.model.cart.Cart;
import com.example.productmanagement.model.cart.CartItem;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

/**
 * Service class for managing shopping cart operations.
 */
@Service
public class CartService {

    private static final String CART_SESSION_ATTRIBUTE = "cart";

    /**
     * Get or create cart from session.
     * @param session the HTTP session
     * @return the cart
     */
    public Cart getCart(HttpSession session) {
        Cart cart = (Cart) session.getAttribute(CART_SESSION_ATTRIBUTE);
        if (cart == null) {
            cart = new Cart();
            session.setAttribute(CART_SESSION_ATTRIBUTE, cart);
        }
        return cart;
    }

    /**
     * Add a product to the cart.
     * @param session the HTTP session
     * @param product the product to add
     * @param quantity the quantity to add
     */
    public void addToCart(HttpSession session, Product product, int quantity) {
        Cart cart = getCart(session);
        cart.addItem(product, quantity);
        session.setAttribute(CART_SESSION_ATTRIBUTE, cart);
    }

    /**
     * Remove a product from the cart.
     * @param session the HTTP session
     * @param productId the product ID to remove
     */
    public void removeFromCart(HttpSession session, Long productId) {
        Cart cart = getCart(session);
        cart.removeItem(productId);
        session.setAttribute(CART_SESSION_ATTRIBUTE, cart);
    }

    /**
     * Update the quantity of a product in the cart.
     * @param session the HTTP session
     * @param productId the product ID
     * @param quantity the new quantity
     */
    public void updateQuantity(HttpSession session, Long productId, int quantity) {
        Cart cart = getCart(session);
        cart.updateQuantity(productId, quantity);
        session.setAttribute(CART_SESSION_ATTRIBUTE, cart);
    }

    /**
     * Clear the cart.
     * @param session the HTTP session
     */
    public void clearCart(HttpSession session) {
        Cart cart = getCart(session);
        cart.clear();
        session.setAttribute(CART_SESSION_ATTRIBUTE, cart);
    }

    /**
     * Get cart item count.
     * @param session the HTTP session
     * @return total items in cart
     */
    public int getCartItemCount(HttpSession session) {
        Cart cart = getCart(session);
        return cart.getTotalItems();
    }
}

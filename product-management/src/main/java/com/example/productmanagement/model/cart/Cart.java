package com.example.productmanagement.model.cart;

import com.example.productmanagement.model.Product;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a shopping cart.
 */
public class Cart implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<CartItem> items;

    public Cart() {
        this.items = new ArrayList<>();
    }

    /**
     * Add a product to the cart.
     * @param product the product to add
     * @param quantity the quantity to add
     */
    public void addItem(Product product, int quantity) {
        for (CartItem item : items) {
            if (item.getProduct().getId().equals(product.getId())) {
                item.increaseQuantity(quantity);
                return;
            }
        }
        items.add(new CartItem(product, quantity));
    }

    /**
     * Remove a product from the cart.
     * @param productId the product ID to remove
     */
    public void removeItem(Long productId) {
        items.removeIf(item -> item.getProduct().getId().equals(productId));
    }

    /**
     * Update the quantity of a product.
     * @param productId the product ID
     * @param quantity the new quantity
     */
    public void updateQuantity(Long productId, int quantity) {
        for (CartItem item : items) {
            if (item.getProduct().getId().equals(productId)) {
                if (quantity <= 0) {
                    removeItem(productId);
                } else {
                    item.setQuantity(quantity);
                }
                return;
            }
        }
    }

    /**
     * Get all cart items.
     * @return list of cart items
     */
    public List<CartItem> getItems() {
        return items;
    }

    /**
     * Get the total number of items in the cart.
     * @return total quantity
     */
    public int getTotalItems() {
        return items.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    /**
     * Get the total price of all items in the cart.
     * @return total price
     */
    public double getTotalPrice() {
        return items.stream()
                .mapToDouble(CartItem::getTotalPrice)
                .sum();
    }

    /**
     * Check if the cart is empty.
     * @return true if empty
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Clear all items from the cart.
     */
    public void clear() {
        items.clear();
    }
}

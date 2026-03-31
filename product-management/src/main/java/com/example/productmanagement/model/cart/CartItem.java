package com.example.productmanagement.model.cart;

import com.example.productmanagement.model.Product;

import java.io.Serializable;

/**
 * Represents a cart item with product and quantity.
 */
public class CartItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private Product product;
    private int quantity;

    public CartItem() {
    }

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /**
     * Get the total price for this item.
     * @return quantity * product price
     */
    public double getTotalPrice() {
        return quantity * product.getPrice();
    }

    /**
     * Increase quantity by given amount.
     * @param amount the amount to increase
     */
    public void increaseQuantity(int amount) {
        this.quantity += amount;
    }
}

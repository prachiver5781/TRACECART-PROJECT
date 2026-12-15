package com.tracecart.model;

/** One product and its quantity inside a customer's shopping cart. */
public class CartItem {
    private final Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        if (product == null) throw new IllegalArgumentException("Product is required.");
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public void increaseQuantity(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive.");
        quantity += amount;
    }
    public double getSubtotal() { return product.getPrice() * quantity; }
}

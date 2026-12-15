package com.tracecart.service;

import com.tracecart.model.CartItem;
import com.tracecart.model.Product;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Simple in-memory cart using ArrayList and collection traversal. */
public class ShoppingCart {
    private final List<CartItem> items = new ArrayList<>();

    public void add(Product product, int quantity) {
        if (product == null) throw new IllegalArgumentException("Product is required.");
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        for (CartItem item : items) {
            if (item.getProduct().getId() == product.getId()) {
                item.increaseQuantity(quantity);
                return;
            }
        }
        items.add(new CartItem(product, quantity));
    }

    public boolean remove(int productId) {
        return items.removeIf(item -> item.getProduct().getId() == productId);
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public double getTotal() {
        double total = 0;
        for (CartItem item : items) total += item.getSubtotal();
        return total;
    }

    public void clear() { items.clear(); }
    public boolean isEmpty() { return items.isEmpty(); }
}

package com.tracecart.service;

import com.tracecart.model.Product;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** Searches product names and categories without changing the original list. */
public class ProductSearch {
    public List<Product> search(List<Product> products, String keyword) {
        if (products == null) throw new IllegalArgumentException("Product list is required.");
        if (keyword == null || keyword.trim().isEmpty()) return List.copyOf(products);

        String query = keyword.toLowerCase(Locale.ROOT).trim();
        return products.stream()
                .filter(p -> p.getName().toLowerCase(Locale.ROOT).contains(query)
                        || p.getCategory().toLowerCase(Locale.ROOT).contains(query))
                .collect(Collectors.toList());
    }
}

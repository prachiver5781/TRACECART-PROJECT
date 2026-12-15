package com.tracecart.util;

import com.tracecart.model.Product;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Returns sorted copies, keeping the caller's product list unchanged. */
public class ProductSorter {
    public List<Product> byPriceAscending(List<Product> products) {
        List<Product> result = new ArrayList<>(products);
        result.sort(Comparator.comparingDouble(Product::getPrice));
        return result;
    }

    public List<Product> byName(List<Product> products) {
        List<Product> result = new ArrayList<>(products);
        result.sort(Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER));
        return result;
    }
}

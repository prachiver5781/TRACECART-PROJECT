package com.tracecart.learning;

import com.tracecart.model.Product;
import java.util.List;
import java.util.stream.Collectors;

/** Lambda expressions, method references and Stream intermediate/terminal operations. */
public class StreamReport {
    public void show(List<Product> products) {
        System.out.println("\n--- LAMBDA AND STREAM REPORT ---");
        products.stream()
                .filter(p -> p.getPrice() > 0)       // filter
                .sorted((a, b) -> Double.compare(a.getPrice(), b.getPrice())) // lambda comparator
                .map(Product::getName)               // method reference + map
                .distinct()
                .limit(5)
                .forEach(name -> System.out.println("Product: " + name));

        List<String> names = products.stream()
                .map(Product::getName)
                .skip(1)
                .limit(3)
                .collect(Collectors.toList());
        System.out.println("Names after skip(1), limit(3): " + names);
    }
}

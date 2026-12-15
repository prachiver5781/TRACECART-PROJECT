package com.tracecart.learning;

import com.tracecart.dao.ProductDao;
import com.tracecart.model.Product;
import java.nio.file.Path;
import java.util.List;

/** Optional syllabus practice mode. Normal TraceCart menu remains unchanged. */
public class LearningShowcase {
    public static void run() throws Exception {
        List<Product> products = new ProductDao().all();
        System.out.println("TRACE CART - JAVA SYLLABUS PRACTICE MODE");
        new CollectionExamples().show(products);
        new StreamReport().show(products);

        GenericBox<List<Product>> box = new GenericBox<>();
        box.set(products); // diamond operator is used at object creation
        GenericBox.printValue("Generic method works; products = " + box.get().size());

        Path csv = Path.of("data", "products-export.csv");
        new ProductFileService().exportCsv(products, csv);
        new ProductFileService().countTokens(csv);

        new StockCoordinator().runDemo();
        new ThreadStateReporter().showStates();

        // Search and sort actual products; the database list remains unchanged.
        System.out.println("Search results for 'phone': " +
                new com.tracecart.service.ProductSearch().search(products, "phone"));
        System.out.println("Products sorted by price: " +
                new com.tracecart.util.ProductSorter().byPriceAscending(products));

        if (!products.isEmpty()) {
            com.tracecart.service.ShoppingCart cart = new com.tracecart.service.ShoppingCart();
            cart.add(products.get(0), 2);
            System.out.println("Demo cart total: Rs." + cart.getTotal());
        }
        System.out.println("\nPractice mode completed.");
    }
}

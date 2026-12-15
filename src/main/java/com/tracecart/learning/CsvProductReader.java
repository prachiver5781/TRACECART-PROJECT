package com.tracecart.learning;

import com.tracecart.model.Product;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Reads simple product CSV rows: id,name,category,price. */
public class CsvProductReader {
    public List<Product> read(Path file) throws IOException {
        List<Product> products = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            boolean firstLine = true;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (firstLine && line.toLowerCase().startsWith("id,")) {
                    firstLine = false;
                    continue;
                }
                firstLine = false;
                if (line.isBlank()) continue;

                String[] parts = line.split(",", -1);
                if (parts.length != 4)
                    throw new IOException("Invalid CSV row at line " + lineNumber);
                try {
                    int id = Integer.parseInt(parts[0].trim());
                    String name = parts[1].trim();
                    String category = parts[2].trim();
                    double price = Double.parseDouble(parts[3].trim());
                    if (id <= 0 || name.isEmpty() || category.isEmpty() || price < 0)
                        throw new IllegalArgumentException();
                    products.add(new Product(id, name, category, price));
                } catch (RuntimeException ex) {
                    throw new IOException("Invalid product data at line " + lineNumber, ex);
                }
            }
        }
        return products;
    }
}

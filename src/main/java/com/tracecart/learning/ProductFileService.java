package com.tracecart.learning;

import com.tracecart.model.Product;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** CSV export plus examples of byte streams, character streams and StreamTokenizer. */
public class ProductFileService {
    public void exportCsv(List<Product> products, Path file) throws IOException {
        // FileWriter writes characters; try-with-resources closes it safely.
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(file.toFile(), StandardCharsets.UTF_8))) {
            writer.write("id,name,category,price");
            writer.newLine();
            for (Product p : products) {
                writer.write(p.getId() + "," + clean(p.getName()) + "," +
                        clean(p.getCategory()) + "," + p.getPrice());
                writer.newLine();
            }
        }

        // FileOutputStream demonstrates byte-stream writing.
        Path copy = file.resolveSibling("products-backup.csv");
        try (InputStream in = new FileInputStream(file.toFile());
             OutputStream out = new FileOutputStream(copy.toFile())) {
            byte[] buffer = new byte[1024];
            int count;
            while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
        }
        System.out.println("CSV exported to: " + file.toAbsolutePath());
        System.out.println("Byte-stream backup created: " + copy.toAbsolutePath());
    }

    public void countTokens(Path file) throws IOException {
        // StreamTokenizer reads tokens from a character stream.
        try (Reader reader = new FileReader(file.toFile())) {
            StreamTokenizer tokenizer = new StreamTokenizer(reader);
            int count = 0;
            while (tokenizer.nextToken() != StreamTokenizer.TT_EOF) count++;
            System.out.println("CSV token count (StreamTokenizer demo): " + count);
        }
    }

    private String clean(String value) {
        return value == null ? "" : value.replace(",", " ");
    }
}

package com.tracecart.dao;

import java.sql.*;
import java.util.*;
import com.tracecart.db.Database;
import com.tracecart.model.Product;

public class ProductDao {
    private void ensureBlockTable(Connection c) throws SQLException {
        try (Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS product_blocks (product_id INT PRIMARY KEY, reason TEXT NOT NULL, blocked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, CONSTRAINT fk_product_blocks_product FOREIGN KEY(product_id) REFERENCES products(id)) ENGINE=InnoDB");
        }
    }

    public List<Product> all() throws SQLException {
        List<Product> list = new ArrayList<>();
        try (Connection c = Database.connect()) {
            ensureBlockTable(c);
            String sql = "SELECT p.id,p.name,p.category,p.price FROM products p "
                    + "WHERE NOT EXISTS (SELECT 1 FROM product_blocks pb WHERE pb.product_id=p.id) ORDER BY p.id";
            try (PreparedStatement s = c.prepareStatement(sql); ResultSet r = s.executeQuery()) {
                while (r.next()) list.add(new Product(r.getInt("id"), r.getString("name"),
                        r.getString("category"), r.getDouble("price")));
            }
        }
        return list;
    }

    /** All products for administration; blocked products remain visible to admins. */
    public List<Product> adminAll() throws SQLException {
        List<Product> list = new ArrayList<>();
        try (Connection c = Database.connect();
             PreparedStatement s = c.prepareStatement("SELECT id,name,category,price FROM products ORDER BY id");
             ResultSet r = s.executeQuery()) {
            while (r.next()) list.add(new Product(r.getInt("id"), r.getString("name"), r.getString("category"), r.getDouble("price")));
        }
        return list;
    }
    public List<Product> activeForAdmin() throws SQLException { return adminAll(); }

    public void add(String name, String category, double price) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement(
                     "INSERT INTO products(name,category,price) VALUES(?,?,?)")) {
            p.setString(1, name); p.setString(2, category); p.setDouble(3, price); p.executeUpdate();
        }
    }

    public int addWithBatch(String name, int quantity, double price, String batchCode) throws SQLException {
        try (Connection c = Database.connect()) {
            c.setAutoCommit(false);
            try {
                int productId;
                try (PreparedStatement p = c.prepareStatement(
                        "INSERT INTO products(name,category,price) VALUES(?,'General',?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    p.setString(1, name); p.setDouble(2, price); p.executeUpdate();
                    try (ResultSet keys = p.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Could not create product.");
                        productId = keys.getInt(1);
                    }
                }
                String storedCode = (batchCode == null || batchCode.isBlank())
                        ? "AUTO-" + java.util.UUID.randomUUID()
                        : batchCode.trim().toUpperCase(java.util.Locale.ROOT);
                try (PreparedStatement p = c.prepareStatement(
                        "INSERT INTO batches(product_id,code,quantity) VALUES(?,?,?)")) {
                    p.setInt(1, productId); p.setString(2, storedCode); p.setInt(3, quantity); p.executeUpdate();
                }
                c.commit();
                return productId;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void block(int productId, String reason) throws SQLException {
        try (Connection c = Database.connect()) {
            ensureBlockTable(c);
            try (PreparedStatement check = c.prepareStatement("SELECT id FROM products WHERE id=?")) {
                check.setInt(1, productId);
                try (ResultSet r = check.executeQuery()) {
                    if (!r.next()) throw new SQLException("Product not found.");
                }
            }
            try (PreparedStatement p = c.prepareStatement(
                    "INSERT INTO product_blocks(product_id,reason) VALUES(?,?)")) {
                p.setInt(1, productId); p.setString(2, reason); p.executeUpdate();
            }
        }
    }

    public void unblock(int productId) throws SQLException {
        try (Connection c = Database.connect()) {
            ensureBlockTable(c);
            try (PreparedStatement p = c.prepareStatement("DELETE FROM product_blocks WHERE product_id=?")) {
                p.setInt(1, productId);
                if (p.executeUpdate() == 0) throw new SQLException("Product is not blocked.");
            }
        }
    }

    /** Product IDs currently blocked by an administrator. */
    public Set<Integer> blockedProductIds() throws SQLException {
        Set<Integer> ids = new HashSet<>();
        try (Connection c = Database.connect()) {
            ensureBlockTable(c);
            try (PreparedStatement p = c.prepareStatement("SELECT product_id FROM product_blocks");
                 ResultSet r = p.executeQuery()) {
                while (r.next()) ids.add(r.getInt("product_id"));
            }
        }
        return ids;
    }

    public List<String> blocked() throws SQLException {
        List<String> rows = new ArrayList<>();
        try (Connection c = Database.connect()) {
            ensureBlockTable(c);
            try (PreparedStatement p = c.prepareStatement(
                    "SELECT p.id,p.name,pb.reason FROM product_blocks pb JOIN products p ON p.id=pb.product_id ORDER BY p.id");
                 ResultSet r = p.executeQuery()) {
                while (r.next()) rows.add("Product #" + r.getInt(1) + " | " + r.getString(2) + " | Reason: " + r.getString(3));
            }
        }
        return rows;
    }
}

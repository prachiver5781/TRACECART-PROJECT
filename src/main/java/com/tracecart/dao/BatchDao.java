package com.tracecart.dao;

import java.sql.*;
import java.util.*;
import com.tracecart.db.Database;
import com.tracecart.model.Batch;

public class BatchDao {
    private void ensureBlockTable(Connection c) throws SQLException {
        try (Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS product_blocks (product_id INT PRIMARY KEY, reason TEXT NOT NULL, blocked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, CONSTRAINT fk_product_blocks_product FOREIGN KEY(product_id) REFERENCES products(id)) ENGINE=InnoDB");
        }
    }
    public List<Batch> all() throws SQLException {
        List<Batch> list = new ArrayList<>();
        String sql = "SELECT b.*, p.name AS product_name FROM batches b "
                   + "JOIN products p ON p.id=b.product_id "
                   + "WHERE b.recalled=0 AND NOT EXISTS (SELECT 1 FROM product_blocks pb WHERE pb.product_id=p.id) ORDER BY b.id";
        try (Connection c = Database.connect()) {
            ensureBlockTable(c);
            try (Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) {
                list.add(new Batch(r.getInt("id"), r.getInt("product_id"),
                    r.getString("product_name"), r.getString("code"),
                    r.getInt("quantity"), r.getInt("recalled") == 1));
            }
            }
        }
        return list;
    }

    public List<Batch> adminAll() throws SQLException {
        List<Batch> list = new ArrayList<>();
        String sql = "SELECT b.*, p.name AS product_name FROM batches b JOIN products p ON p.id=b.product_id ORDER BY b.id";
        try (Connection c = Database.connect()) {
            ensureBlockTable(c);
            try (Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) list.add(new Batch(r.getInt("id"), r.getInt("product_id"),
                    r.getString("product_name"), r.getString("code"), r.getInt("quantity"),
                    r.getInt("recalled") == 1));
            }
        }
        return list;
    }

    public void adjustStock(int batchId, int quantity, boolean add) throws SQLException {
        if (quantity <= 0) throw new SQLException("Quantity must be greater than zero.");
        String sql = add
                ? "UPDATE batches SET quantity=quantity+? WHERE id=? AND recalled=0 AND quantity<=2147483647-?"
                : "UPDATE batches SET quantity=quantity-? WHERE id=? AND recalled=0 AND quantity>=?";
        try (Connection c = Database.connect(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, quantity); p.setInt(2, batchId); p.setInt(3, quantity);
            if (p.executeUpdate() != 1) throw new SQLException(add
                    ? "Batch not found, recalled, or quantity limit exceeded."
                    : "Batch not found, recalled, or insufficient stock. Stock cannot become negative.");
        }
    }

    public List<Batch> active() throws SQLException {
        List<Batch> list = new ArrayList<>();
        String sql = "SELECT b.*, p.name AS product_name FROM batches b "
                   + "JOIN products p ON p.id=b.product_id WHERE b.recalled=0 AND NOT EXISTS (SELECT 1 FROM product_blocks pb WHERE pb.product_id=p.id) ORDER BY b.id";
        try (Connection c = Database.connect()) {
            ensureBlockTable(c);
            try (Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
                while (r.next()) {
                    list.add(new Batch(r.getInt("id"), r.getInt("product_id"),
                        r.getString("product_name"), r.getString("code"),
                        r.getInt("quantity"), false));
                }
            }
        }
        return list;
    }

    public void add(int productId, String code, int quantity) throws SQLException {
        String normalizedCode = (code == null || code.isBlank())
                ? "AUTO-" + UUID.randomUUID()
                : code.trim().toUpperCase(Locale.ROOT);
        try (Connection c = Database.connect()) {
            try (PreparedStatement product = c.prepareStatement(
                    "SELECT id FROM products WHERE id=?")) {
                product.setInt(1, productId);
                try (ResultSet r = product.executeQuery()) {
                    if (!r.next()) {
                        throw new SQLException("Product ID " + productId
                            + " does not exist. Please choose an ID from the product list.");
                    }
                }
            }

            // Treat codes case-insensitively: HEAD-A and head-a are duplicates.
            try (PreparedStatement duplicate = c.prepareStatement(
                    "SELECT code FROM batches WHERE lower(code)=lower(?)")) {
                duplicate.setString(1, normalizedCode);
                try (ResultSet r = duplicate.executeQuery()) {
                    if (r.next()) {
                        throw new SQLException("Batch code '" + normalizedCode
                            + "' already exists. Please enter a different batch code.");
                    }
                }
            }

            try (PreparedStatement p = c.prepareStatement(
                    "INSERT INTO batches(product_id,code,quantity) VALUES(?,?,?)")) {
                p.setInt(1, productId);
                p.setString(2, normalizedCode);
                p.setInt(3, quantity);
                p.executeUpdate();
            } catch (SQLException e) {
                if (e.getMessage() != null && e.getMessage().toUpperCase(Locale.ROOT).contains("UNIQUE")) {
                    throw new SQLException("Batch code '" + normalizedCode
                        + "' already exists. Please enter a different batch code.", e);
                }
                throw e;
            }
        }
    }

    public void restock(int id, int quantity) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement p = c.prepareStatement(
                 "UPDATE batches SET quantity=quantity+? WHERE id=? AND recalled=0")) {
            p.setInt(1, quantity);
            p.setInt(2, id);
            if (p.executeUpdate() == 0) {
                throw new SQLException("Batch not found or recalled.");
            }
        }
    }
}

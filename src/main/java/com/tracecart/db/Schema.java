package com.tracecart.db;

import java.sql.*;

public class Schema {
    public static void create() throws SQLException {
        try (Connection c = Database.connect(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS users (id INT PRIMARY KEY AUTO_INCREMENT, name VARCHAR(120) NOT NULL, email VARCHAR(190) UNIQUE NOT NULL, password VARCHAR(255) NOT NULL, role VARCHAR(20) NOT NULL) ENGINE=InnoDB");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS products (id INT PRIMARY KEY AUTO_INCREMENT, name VARCHAR(150) NOT NULL, category VARCHAR(100) NOT NULL, price DECIMAL(12,2) NOT NULL CHECK(price > 0)) ENGINE=InnoDB");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS batches (id INT PRIMARY KEY AUTO_INCREMENT, product_id INT NOT NULL, code VARCHAR(100) UNIQUE NOT NULL, quantity INT NOT NULL CHECK(quantity >= 0), recalled TINYINT NOT NULL DEFAULT 0, CONSTRAINT fk_batches_product FOREIGN KEY(product_id) REFERENCES products(id)) ENGINE=InnoDB");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS orders (id INT PRIMARY KEY AUTO_INCREMENT, user_id INT NOT NULL, total DECIMAL(12,2) NOT NULL, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, CONSTRAINT fk_orders_user FOREIGN KEY(user_id) REFERENCES users(id)) ENGINE=InnoDB");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS order_items (id INT PRIMARY KEY AUTO_INCREMENT, order_id INT NOT NULL, batch_id INT NOT NULL, quantity INT NOT NULL CHECK(quantity > 0), price DECIMAL(12,2) NOT NULL, CONSTRAINT fk_order_items_order FOREIGN KEY(order_id) REFERENCES orders(id), CONSTRAINT fk_order_items_batch FOREIGN KEY(batch_id) REFERENCES batches(id)) ENGINE=InnoDB");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS claims (id INT PRIMARY KEY AUTO_INCREMENT, item_id INT NOT NULL, user_id INT NOT NULL, type VARCHAR(40) NOT NULL, reason TEXT NOT NULL, status VARCHAR(30) NOT NULL DEFAULT 'PENDING', CONSTRAINT fk_claims_item FOREIGN KEY(item_id) REFERENCES order_items(id), CONSTRAINT fk_claims_user FOREIGN KEY(user_id) REFERENCES users(id)) ENGINE=InnoDB");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS recalls (id INT PRIMARY KEY AUTO_INCREMENT, batch_id INT UNIQUE NOT NULL, reason TEXT NOT NULL, status VARCHAR(30) NOT NULL DEFAULT 'PENDING', CONSTRAINT fk_recalls_batch FOREIGN KEY(batch_id) REFERENCES batches(id)) ENGINE=InnoDB");

            // Keep older databases compatible with product catalogue queries.
            // Existing product rows are preserved; legacy rows receive a neutral category.
            if (!hasColumn(c, "products", "category")) {
                s.executeUpdate("ALTER TABLE products ADD COLUMN category VARCHAR(100) NOT NULL DEFAULT 'General'");
            }

            // Keeps older TraceCart MySQL databases compatible with the recall status feature.
            if (!hasColumn(c, "recalls", "status")) {
                s.executeUpdate("ALTER TABLE recalls ADD COLUMN status VARCHAR(30) NOT NULL DEFAULT 'PENDING'");
            }

            // Do not create or retain the old sample admin login.
            s.executeUpdate("DELETE FROM users WHERE lower(email)='admin@tracecart.com' AND password='admin123' AND name='Admin' AND NOT EXISTS (SELECT 1 FROM orders WHERE orders.user_id=users.id)");
            try (ResultSet r = s.executeQuery("SELECT COUNT(*) FROM products")) {
                if (r.next() && r.getInt(1) == 0) {
                    s.executeUpdate("INSERT INTO products(name,category,price) VALUES('Laptop','Electronics',45000),('Headphones','Electronics',1500),('Notebook','Stationery',80)");
                    s.executeUpdate("INSERT INTO batches(product_id,code,quantity) VALUES(1,'LAP-A',10),(1,'LAP-B',8),(2,'HEAD-A',20),(3,'NOTE-A',50)");
                }
            }
        }
    }

    private static boolean hasColumn(Connection c, String table, String column) throws SQLException {
        try (ResultSet r = c.getMetaData().getColumns(c.getCatalog(), null, table, column)) {
            return r.next();
        }
    }
}

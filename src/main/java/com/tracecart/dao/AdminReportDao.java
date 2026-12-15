package com.tracecart.dao;

import com.tracecart.db.Database;
import java.sql.*;
import java.util.*;

public class AdminReportDao {
    public List<String> affectedRecords() throws SQLException {
        List<String> rows = new ArrayList<>();
        String claimsSql = "SELECT u.name customer_name,p.name product_name,o.id order_id,c.reason complaint,"
                + "b.code batch_code,c.status status FROM claims c JOIN users u ON u.id=c.user_id "
                + "JOIN order_items i ON i.id=c.item_id JOIN orders o ON o.id=i.order_id "
                + "JOIN batches b ON b.id=i.batch_id JOIN products p ON p.id=b.product_id ORDER BY c.id DESC";
        try (Connection c = Database.connect(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(claimsSql)) {
            while (r.next()) rows.add("CLAIM | Customer: " + r.getString("customer_name")
                    + " | Product: " + r.getString("product_name") + " | Order: #" + r.getInt("order_id")
                    + " | Batch: " + r.getString("batch_code") + " | Complaint: " + r.getString("complaint")
                    + " | Status: " + r.getString("status"));
        }
        String recallsSql = "SELECT b.code batch_code,p.name product_name,rc.reason,rc.status,"
                + "u.name customer_name,o.id order_id FROM recalls rc JOIN batches b ON b.id=rc.batch_id "
                + "JOIN products p ON p.id=b.product_id LEFT JOIN order_items i ON i.batch_id=b.id "
                + "LEFT JOIN orders o ON o.id=i.order_id LEFT JOIN users u ON u.id=o.user_id "
                + "ORDER BY rc.id DESC,o.id";
        try (Connection c = Database.connect(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(recallsSql)) {
            while (r.next()) rows.add("RECALL | Customer: " + (r.getString("customer_name") == null ? "N/A" : r.getString("customer_name"))
                    + " | Product: " + r.getString("product_name") + " | Order: "
                    + (r.getObject("order_id") == null ? "N/A" : "#" + r.getInt("order_id"))
                    + " | Complaint/Recall: " + r.getString("reason") + " | Batch: " + r.getString("batch_code")
                    + " | Status: " + r.getString("status"));
        }
        return rows;
    }

    public List<String> claimsWithCustomer() throws SQLException {
        List<String> rows = new ArrayList<>();
        String sql = "SELECT c.id,u.name,p.name product_name,o.id order_id,b.code,c.type,c.reason,c.status "
                + "FROM claims c JOIN users u ON u.id=c.user_id JOIN order_items i ON i.id=c.item_id "
                + "JOIN orders o ON o.id=i.order_id JOIN batches b ON b.id=i.batch_id "
                + "JOIN products p ON p.id=b.product_id WHERE c.status='PENDING' ORDER BY c.id DESC";
        try (Connection c = Database.connect(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) rows.add("Claim #" + r.getInt("id") + " | " + r.getString("type")
                    + " | Customer: " + r.getString("name") + " | Product: " + r.getString("product_name")
                    + " | Order: #" + r.getInt("order_id") + " | Batch: " + r.getString("code")
                    + " | Complaint: " + r.getString("reason") + " | " + r.getString("status"));
        }
        return rows;
    }
}

package com.tracecart.service;

import java.sql.SQLException;
import java.util.List;
import com.tracecart.model.Order;

public class BillService {
    private final OrderService orders = new OrderService();

    public void printAll(int customerId) throws SQLException {
        List<Order> customerOrders = orders.orders(customerId);
        System.out.println("\n========== TRACECART CONSOLIDATED BILL ==========\n");
        if (customerOrders.isEmpty()) {
            System.out.println("No orders found. Place an order to view your bill.");
            return;
        }
        System.out.printf("%-12s %18s%n", "Order ID", "Amount (Rs.)");
        System.out.println("-".repeat(32));
        double grandTotal = 0.0;
        for (Order order : customerOrders) {
            System.out.printf("%-12s %18.2f%n", "#" + order.getId(), order.getTotal());
            grandTotal += order.getTotal();
        }
        System.out.println("-".repeat(32));
        System.out.printf("%-12s %18.2f%n", "GRAND TOTAL", grandTotal);
        System.out.println("\nThank you for shopping with TraceCart!");
    }
}

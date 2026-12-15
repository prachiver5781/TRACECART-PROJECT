package com.tracecart.ui;

import java.util.List;
import com.tracecart.model.Batch;
import com.tracecart.model.Product;
import com.tracecart.model.ReturnRequest;
import com.tracecart.service.*;
import com.tracecart.dao.AdminReportDao;
import com.tracecart.util.Input;
import com.tracecart.util.TablePrinter;

/** Admin actions using the existing TraceCart MySQL database and services. */
public class AdminMenu {
    private final Input in;
    private final ProductService products = new ProductService();
    private final InventoryService stock = new InventoryService();
    private final ReturnService claims = new ReturnService();
    private final AdminReportDao reports = new AdminReportDao();

    public AdminMenu(Input in) { this.in = in; }

    public void start() {
        while (true) {
            try {
                showMenu();
                switch (in.number("Enter option (1-8): ")) {
                    case 1 -> viewProducts();
                    case 2 -> addProduct();
                    case 3 -> addBatch();
                    case 4 -> manageStock();
                    case 5 -> viewAffectedCustomers();
                    case 6 -> resolveClaims();
                    case 7 -> blockProduct();
                    case 8 -> { System.out.println("You have been logged out of the Admin Panel."); return; }
                    default -> System.out.println("Invalid option. Please enter a number from 1 to 8.");
                }
            } catch (Exception e) {
                System.out.println("Could not complete that action: " + e.getMessage());
                System.out.println("Please check the details and try again.");
            }
        }
    }

    private void showMenu() {
        TablePrinter.heading("TRACECART ADMIN PANEL");
        System.out.println("1. View All Products");
        System.out.println("2. Add New Product");
        System.out.println("3. Add Batch to Existing Product");
        System.out.println("4. Add / Remove Stock");
        System.out.println("5. View Affected Customers & Orders");
        System.out.println("6. Resolve Customer Claims");
        System.out.println("7. Block Product");
        System.out.println("8. Logout");
        System.out.println("------------------------------------------------");
    }

    private void viewProducts() throws Exception {
        TablePrinter.heading("PRODUCT AND BATCH INVENTORY");
        List<Product> allProducts = products.adminList();
        List<Batch> batches = stock.adminList();
        java.util.Set<Integer> blockedProductIds = products.blockedProductIds();
        if (allProducts.isEmpty()) { System.out.println("No products found."); return; }

        System.out.printf("%-11s %-10s %-22s %-16s %-10s %-12s %-10s%n",
                "Product ID", "Batch ID", "Product Name", "Batch Code", "Price", "Quantity", "Status");
        System.out.println("-".repeat(98));

        for (Product product : allProducts) {
            List<Batch> productBatches = batches.stream()
                    .filter(batch -> batch.getProductId() == product.getId())
                    .toList();

            if (productBatches.isEmpty()) {
                System.out.printf("%-11d %-10s %-22s %-16s %-10.2f %-12d %-10s%n",
                        product.getId(), "-", product.getName(), "-", product.getPrice(), 0,
                        blockedProductIds.contains(product.getId()) ? "BLOCKED" : "NO BATCH");
                continue;
            }

            // Print one row per saved batch so each Batch ID, code and its own
            // database quantity remain clearly associated with one another.
            for (Batch batch : productBatches) {
                String status = blockedProductIds.contains(product.getId()) ? "BLOCKED"
                        : (batch.isRecalled() ? "RECALLED" : "ACTIVE");
                System.out.printf("%-11d %-10d %-22s %-16s %-10.2f %-12d %-10s%n",
                        product.getId(), batch.getId(), product.getName(), batch.getStoredCode(),
                        product.getPrice(), batch.getQuantity(), status);
            }
        }
        System.out.println("\nEach row represents one saved batch for the product.");
        System.out.println("Batch ID, Batch Code and Quantity are read directly from the batches table.");
        System.out.println("Products without saved batches are shown with '-' and quantity 0.");
    }

    private void addProduct() throws Exception {
        TablePrinter.heading("ADD NEW PRODUCT");
        String name = in.text("Product name: ");
        int quantity = in.number("Initial quantity: ");
        double price = in.decimal("Price (Rs.): ");
        String batchCode = in.text("Batch code (optional; press Enter to skip): ");
        int id = products.addWithBatch(name, quantity, price, batchCode);
        System.out.println("Product #" + id + " and its initial batch were saved. The Batch ID was generated automatically.");
    }

    private void addBatch() throws Exception {
        TablePrinter.heading("ADD BATCH TO EXISTING PRODUCT");
        List<Product> active = products.list();
        TablePrinter.show(active);
        if (active.isEmpty()) return;
        int productId = in.number("Existing Product ID: ");
        boolean exists = active.stream().anyMatch(p -> p.getId() == productId);
        if (!exists) { System.out.println("Choose an active Product ID from the list."); return; }
        String code = in.text("Batch code (optional; press Enter to skip): ");
        int quantity = in.number("Initial quantity: ");
        stock.add(productId, code, quantity);
        System.out.println("New batch saved for Product #" + productId + ". The Batch ID was generated automatically.");
    }

    private void manageStock() throws Exception {
        TablePrinter.heading("ADD / REMOVE STOCK");
        List<Batch> batches = stock.activeBatches();
        TablePrinter.show(batches);
        if (batches.isEmpty()) return;
        int productId = in.number("Product ID (not Batch ID): ");
        boolean productExists = batches.stream().anyMatch(b -> b.getProductId() == productId && !b.isRecalled());
        if (!productExists) { System.out.println("No active batches found for that Product ID."); return; }
        List<Batch> matching = batches.stream().filter(b -> b.getProductId() == productId && !b.isRecalled()).toList();
        TablePrinter.show(matching);
        int batchId = in.number("Batch ID belonging to Product #" + productId + ": ");
        Batch selected = matching.stream().filter(b -> b.getId() == batchId).findFirst().orElse(null);
        if (selected == null) { System.out.println("That batch does not belong to the selected product."); return; }
        System.out.println("A. Add Stock\nB. Remove Stock");
        String operation = in.text("Choose operation (A/B): ");
        if (!operation.equalsIgnoreCase("A") && !operation.equalsIgnoreCase("B")) {
            System.out.println("Invalid operation."); return;
        }
        int quantity = in.number("Quantity: ");
        stock.adjustStock(batchId, quantity, operation.equalsIgnoreCase("A"));
        System.out.println("Batch #" + batchId + " quantity updated in the database.");
    }

    private void viewAffectedCustomers() throws Exception {
        TablePrinter.heading("CUSTOMER COMPLAINTS, CLAIMS, ORDERS AND RECALLS");
        List<String> rows = reports.affectedRecords();
        if (rows.isEmpty()) System.out.println("No complaints, claims or recall records found.");
        else rows.forEach(System.out::println);
    }

    private void resolveClaims() throws Exception {
        TablePrinter.heading("PENDING CUSTOMER CLAIMS");
        List<ReturnRequest> pending = claims.all();
        TablePrinter.show(pending);
        if (pending.isEmpty()) return;
        int id = in.number("Claim ID to resolve (0 to go back): ");
        if (id == 0) return;
        if (pending.stream().noneMatch(c -> c.getId() == id)) {
            System.out.println("Choose a pending Claim ID shown above."); return;
        }
        System.out.println("1. Approve\n2. Reject");
        int decision = in.number("Decision: ");
        if (decision != 1 && decision != 2) { System.out.println("Invalid decision."); return; }
        claims.review(id, decision == 1);
        System.out.println("Claim #" + id + " updated to " + (decision == 1 ? "APPROVED" : "REJECTED") + ".");
    }

    private void blockProduct() throws Exception {
        TablePrinter.heading("PRODUCT COMPLAINTS");
        List<String> complaintRows = reports.claimsWithCustomer();
        if (complaintRows.isEmpty()) System.out.println("No pending product complaints.");
        else complaintRows.forEach(System.out::println);

        System.out.println("\n1. Block an active product\n2. Unblock a product\n0. Back");
        int action = in.number("Choose: ");
        if (action == 0) return;
        if (action == 1) {
            List<Product> active = products.list();
            TablePrinter.show(active);
            if (active.isEmpty()) return;
            int id = in.number("Product ID to block: ");
            if (active.stream().noneMatch(p -> p.getId() == id)) {
                System.out.println("Choose an active Product ID."); return;
            }
            String reason = in.text("Reason for blocking: ");
            if (!in.text("Confirm block? Type YES: ").equalsIgnoreCase("YES")) {
                System.out.println("Block cancelled."); return;
            }
            products.block(id, reason);
            System.out.println("Product #" + id + " is now blocked. Customer catalogue and checkout will reject it.");
        } else if (action == 2) {
            List<String> blocked = products.blocked();
            if (blocked.isEmpty()) { System.out.println("No blocked products."); return; }
            blocked.forEach(System.out::println);
            int id = in.number("Product ID to unblock: ");
            products.unblock(id);
            System.out.println("Product #" + id + " is available again, subject to its batch recall status.");
        } else System.out.println("Invalid option.");
    }
}

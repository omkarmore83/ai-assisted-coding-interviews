package com.bookstore;

import com.bookstore.model.Book;
import com.bookstore.model.OrderItem;
import com.bookstore.service.DiscountService;
import com.bookstore.service.InventoryManager;
import com.bookstore.service.OrderService;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.Map;

public class App {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  Bookstore Order Processing System");
        System.out.println("========================================\n");

        // ── Setup services ─────────────────────────────────────
        InventoryManager inventory       = new InventoryManager();
        DiscountService  discountService = new DiscountService();
        OrderService     orderService    = new OrderService(inventory, discountService);

        // ── Populate catalog ────────────────────────────────────
        inventory.addBook(new Book("978-0-13-468599-1",
                "The Pragmatic Programmer", "Hunt & Thomas", 49.99), 25);
        inventory.addBook(new Book("978-0-20-161622-4",
                "Refactoring", "Martin Fowler", 44.99), 15);
        inventory.addBook(new Book("978-0-59-651798-7",
                "Head First Design Patterns", "Freeman & Robson", 39.99), 30);

        // ─────────────────────────────────────────────────────────
        // Scenario 1: Simple order, no discount
        // ─────────────────────────────────────────────────────────
        System.out.println("--- Scenario 1: Simple order, no discount ---");
        System.out.println("    2x Pragmatic Programmer ($49.99) + 1x Refactoring ($44.99)");

        List<OrderItem> order1 = List.of(
                new OrderItem("978-0-13-468599-1", 2),
                new OrderItem("978-0-20-161622-4", 1)
        );
        double total1 = orderService.processOrder(order1, null);
        System.out.printf("    Result:   $%.2f%n", total1);
        System.out.printf("    Expected: $144.97%n%n");

        // ─────────────────────────────────────────────────────────
        // Scenario 2: Order with coupon code SAVE10
        // ─────────────────────────────────────────────────────────
        System.out.println("--- Scenario 2: Order with SAVE10 coupon ---");
        System.out.println("    3x Head First Design Patterns ($39.99) with 10% off");

        List<OrderItem> order2 = List.of(
                new OrderItem("978-0-59-651798-7", 3)
        );
        // Simulating code entered by user at runtime
        String code = new String("SAVE10");
        double total2 = orderService.processOrder(order2, code);
        System.out.printf("    Result:   $%.2f%n", total2);
        System.out.printf("    Expected: $107.97%n%n");

        // ─────────────────────────────────────────────────────────
        // Scenario 3: Bulk order (exactly 10 items — should get 5% bulk discount)
        // ─────────────────────────────────────────────────────────
        System.out.println("--- Scenario 3: Bulk order, 10 items (5% bulk discount expected) ---");
        System.out.println("    10x Head First Design Patterns ($39.99)");

        List<OrderItem> order3 = List.of(
                new OrderItem("978-0-59-651798-7", 10)
        );
        double total3 = orderService.processOrder(order3, null);
        System.out.printf("    Result:   $%.2f%n", total3);
        System.out.printf("    Expected: $379.91%n%n");

        // ─────────────────────────────────────────────────────────
        // Scenario 4: Batch processing (one order will fail — insufficient stock)
        // ─────────────────────────────────────────────────────────
        System.out.println("--- Scenario 4: Batch processing ---");

        List<List<OrderItem>> batch = new ArrayList<>();
        batch.add(List.of(new OrderItem("978-0-13-468599-1", 1)));    // should succeed
        batch.add(List.of(new OrderItem("978-0-13-468599-1", 999)));  // will fail
        batch.add(List.of(new OrderItem("978-0-20-161622-4", 1)));    // should succeed

        try {
            Map<Integer, Double> batchResults = orderService.processBatch(batch, null);
            System.out.println("    Batch results: " + batchResults);
        } catch (ConcurrentModificationException e) {
            System.out.println("    ERROR: " + e.getClass().getSimpleName()
                    + " during batch processing!");
        }
        System.out.println();

        // ─────────────────────────────────────────────────────────
        // Scenario 5: Stock check for unknown ISBN
        // ─────────────────────────────────────────────────────────
        System.out.println("--- Scenario 5: Stock check for unknown ISBN ---");
        try {
            int unknownStock = inventory.getStock("000-0-00-000000-0");
            System.out.println("    Stock: " + unknownStock);
        } catch (NullPointerException e) {
            System.out.println("    ERROR: NullPointerException when checking stock"
                    + " for unknown ISBN!");
        }

        System.out.println("\n========================================");
        System.out.println("  Processing Complete");
        System.out.println("========================================");
    }
}

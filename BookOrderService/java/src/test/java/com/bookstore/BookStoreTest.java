package com.bookstore;

import com.bookstore.model.Book;
import com.bookstore.model.OrderItem;
import com.bookstore.service.DiscountService;
import com.bookstore.service.InventoryManager;
import com.bookstore.service.OrderService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class BookStoreTest {

    private InventoryManager inventory;
    private DiscountService  discountService;
    private OrderService     orderService;

    @BeforeEach
    void setUp() {
        inventory       = new InventoryManager();
        discountService = new DiscountService();
        orderService    = new OrderService(inventory, discountService);

        inventory.addBook(new Book("ISBN-001", "Test Book A", "Author A", 25.00), 50);
        inventory.addBook(new Book("ISBN-002", "Test Book B", "Author B", 15.00), 20);
        inventory.addBook(new Book("ISBN-003", "Test Book C", "Author C", 10.00), 100);
    }

    // ==================== Order Total Tests ====================

    @Test
    @DisplayName("Single item order should equal price × quantity")
    void singleItemOrder_totalReflectsQuantity() {
        // 3 copies of Book A at $25.00 → expected $75.00
        List<OrderItem> order = List.of(new OrderItem("ISBN-001", 3));
        double total = orderService.processOrder(order, null);
        assertEquals(75.00, total, 0.01,
                "3 × $25.00 should be $75.00");
    }

    @Test
    @DisplayName("Multi-item order total should sum all line items correctly")
    void multiItemOrder_totalSumsCorrectly() {
        // 2x Book A ($25) + 4x Book B ($15) → $50 + $60 = $110.00
        List<OrderItem> order = List.of(
                new OrderItem("ISBN-001", 2),
                new OrderItem("ISBN-002", 4)
        );
        double total = orderService.processOrder(order, null);
        assertEquals(110.00, total, 0.01,
                "2×$25 + 4×$15 should be $110.00");
    }

    // ==================== Discount Tests ====================

    @Test
    @DisplayName("SAVE10 coupon should apply 10% discount")
    void couponSave10_shouldApply10PercentDiscount() {
        // $25.00 with 10% off → $22.50
        List<OrderItem> order = List.of(new OrderItem("ISBN-001", 1));
        String userCode = new String("SAVE10"); // not interned — simulates runtime input
        double total = orderService.processOrder(order, userCode);
        assertEquals(22.50, total, 0.01,
                "$25.00 with 10% off should be $22.50");
    }

    @Test
    @DisplayName("HALFOFF coupon should apply 50% discount")
    void couponHalfOff_shouldApply50PercentDiscount() {
        // 2 × $15 = $30 with 50% off → $15.00
        List<OrderItem> order = List.of(new OrderItem("ISBN-002", 2));
        String userCode = new String("HALFOFF");
        double total = orderService.processOrder(order, userCode);
        assertEquals(15.00, total, 0.01,
                "$30.00 with 50% off should be $15.00");
    }

    @Test
    @DisplayName("Bulk discount should apply for exactly 10 items")
    void bulkDiscount_exactlyTenItems_shouldApply() {
        // 10 × $10.00 = $100.00 with 5% bulk → $95.00
        List<OrderItem> order = List.of(new OrderItem("ISBN-003", 10));
        double total = orderService.processOrder(order, null);
        assertEquals(95.00, total, 0.01,
                "10 × $10.00 with 5% bulk discount should be $95.00");
    }

    // ==================== Batch Processing Tests ====================

    @Test
    @DisplayName("Batch processing should handle failed orders without throwing")
    void batchProcessing_shouldNotThrowOnFailedOrder() {
        List<List<OrderItem>> batch = new ArrayList<>();
        batch.add(List.of(new OrderItem("ISBN-001", 1)));      // succeeds
        batch.add(List.of(new OrderItem("ISBN-001", 9999)));   // fails (insufficient stock)
        batch.add(List.of(new OrderItem("ISBN-002", 1)));      // succeeds

        assertDoesNotThrow(() -> {
            Map<Integer, Double> results = orderService.processBatch(batch, null);
            assertEquals(2, results.size(), "Two orders should succeed");
        });
    }

    // ==================== Inventory Tests ====================

    @Test
    @DisplayName("Stock check for unknown ISBN should return 0, not throw")
    void stockCheck_unknownIsbn_shouldReturnZero() {
        assertDoesNotThrow(() -> {
            int s = inventory.getStock("UNKNOWN-ISBN");
            assertEquals(0, s);
        }, "Checking stock for unknown ISBN should not throw");
    }

    @Test
    @DisplayName("Reserving stock should decrement available quantity")
    void reserveStock_shouldDecrementCorrectly() {
        assertTrue(inventory.reserveStock("ISBN-002", 5));
        assertEquals(15, inventory.getStock("ISBN-002"));
    }

    // ==================== Concurrency Tests ====================

    @Test
    @DisplayName("Concurrent reservations should not oversell inventory")
    void concurrentReservations_shouldNotOversell() throws InterruptedException {
        // Only 1 copy in stock
        inventory.addBook(new Book("ISBN-RACE", "Race Condition Book", "Author", 10.00), 1);

        int threadCount = 50;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch  startGate = new CountDownLatch(1);
        AtomicInteger   successCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startGate.await(); // all threads start simultaneously
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
                if (inventory.reserveStock("ISBN-RACE", 1)) {
                    successCount.incrementAndGet();
                }
            });
        }

        startGate.countDown(); // release all threads
        executor.shutdown();
        assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));

        assertEquals(1, successCount.get(),
                "Only 1 reservation should succeed when stock is 1, but "
                        + successCount.get() + " succeeded (race condition!)");
    }
}

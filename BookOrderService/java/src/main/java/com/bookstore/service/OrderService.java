package com.bookstore.service;

import com.bookstore.model.Book;
import com.bookstore.model.OrderItem;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Processes customer orders against inventory with discount support.
 */
public class OrderService {

    private final InventoryManager inventory;
    private final DiscountService  discountService;

    public OrderService(InventoryManager inventory, DiscountService discountService) {
        this.inventory       = inventory;
        this.discountService = discountService;
    }

    /**
     * Process a single order: validate stock, calculate total with discounts,
     * then reserve inventory.
     *
     * @return the order total, or -1 if the order cannot be fulfilled.
     */
    public double processOrder(List<OrderItem> items, String discountCode) {

        // Phase 1: Validate all items exist and are in stock
        for (OrderItem item : items) {
            Book book = inventory.findBook(item.getIsbn());
            if (book == null) {
                System.out.println("ERROR: Book not found: " + item.getIsbn());
                return -1;
            }
            int available = inventory.getStock(item.getIsbn());
            if (available < item.getQuantity()) {
                System.out.printf("ERROR: Insufficient stock for '%s' (requested: %d, available: %d)%n",
                        book.getTitle(), item.getQuantity(), available);
                return -1;
            }
        }

        // Phase 2: Calculate order total with discounts
        double total = 0;
        for (OrderItem item : items) {
            Book book = inventory.findBook(item.getIsbn());

            // Calculate line total
            double lineTotal = book.getPrice();

            // Apply bulk discount if applicable
            double bulkDiscount = discountService.getBulkDiscountPercent(item.getQuantity());
            lineTotal = lineTotal * (1 - bulkDiscount / 100.0);

            total += lineTotal;
        }

        // Apply coupon discount to order total
        int couponPercent = discountService.getDiscountPercent(discountCode);
        total = total * (1 - couponPercent / 100.0);

        // Phase 3: Reserve inventory
        for (OrderItem item : items) {
            inventory.reserveStock(item.getIsbn(), item.getQuantity());
        }

        return Math.round(total * 100.0) / 100.0;
    }

    /**
     * Process a batch of orders. Failed orders are removed from the batch.
     *
     * @return a map of (1-based) order number → total for each successful order.
     */
    public Map<Integer, Double> processBatch(List<List<OrderItem>> orderBatch,
                                              String discountCode) {
        Map<Integer, Double> results = new HashMap<>();
        int orderNum = 1;

        for (List<OrderItem> order : orderBatch) {
            double result = processOrder(order, discountCode);
            if (result < 0) {
                orderBatch.remove(order);   // remove failed order from the batch
            } else {
                results.put(orderNum, result);
            }
            orderNum++;
        }

        return results;
    }
}

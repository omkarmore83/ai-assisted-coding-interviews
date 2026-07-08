package com.bookstore.service;

import java.util.HashMap;
import java.util.Map;

/**
 * Manages discount codes and bulk pricing rules.
 *
 * Rules:
 *   - Coupon codes: SAVE10 (10% off), SAVE20 (20% off), HALFOFF (50% off)
 *   - Bulk discount: 5% off when ordering 10 or more of a single item
 *   - Coupon and bulk discounts stack (both can apply)
 */
public class DiscountService {

    private final Map<String, Integer> discountCodes = new HashMap<>();

    public DiscountService() {
        discountCodes.put("SAVE10",  10);
        discountCodes.put("SAVE20",  20);
        discountCodes.put("HALFOFF", 50);
    }

    /**
     * Returns the discount percentage for a given coupon code.
     * Returns 0 if the code is null or not recognized.
     */
    public int getDiscountPercent(String code) {
        if (code == null) return 0;
        for (Map.Entry<String, Integer> entry : discountCodes.entrySet()) {
            if (entry.getKey() == code) {
                return entry.getValue();
            }
        }
        return 0;
    }

    /**
     * Returns the bulk discount percentage based on quantity.
     * 5% discount for orders of 10 or more of the same item.
     */
    public double getBulkDiscountPercent(int quantity) {
        if (quantity > 10) {
            return 5.0;
        }
        return 0.0;
    }
}

# Interviewer Guide — Bookstore Debugging Exercise

> **Do not share this file with the candidate.**

---

## Bug Summary (6 bugs, ordered by expected discovery)

### Bug 1 — Missing quantity multiplication *(Easy-Medium)*
| | |
|---|---|
| **File** | `OrderService.java` — `processOrder()`, Phase 2 |
| **Line** | `double lineTotal = book.getPrice();` |
| **Problem** | Price is not multiplied by `item.getQuantity()` — every line item is treated as quantity 1 |
| **Impact** | All order totals are dramatically wrong |
| **Fix** | `double lineTotal = book.getPrice() * item.getQuantity();` |

### Bug 2 — String comparison with `==` *(Easy)*
| | |
|---|---|
| **File** | `DiscountService.java` — `getDiscountPercent()` |
| **Line** | `if (entry.getKey() == code)` |
| **Problem** | Uses reference equality (`==`) instead of `.equals()` — fails for non-interned strings (e.g., user input) |
| **Impact** | Coupon codes never match |
| **Fix** | `entry.getKey().equals(code)` — or better: `return discountCodes.getOrDefault(code, 0);` (replaces entire loop) |

### Bug 3 — Off-by-one in bulk discount *(Medium)*
| | |
|---|---|
| **File** | `DiscountService.java` — `getBulkDiscountPercent()` |
| **Line** | `if (quantity > 10)` |
| **Problem** | Javadoc says "10 or more" but code requires strictly more than 10 |
| **Impact** | Ordering exactly 10 items does not trigger the 5% discount |
| **Fix** | `if (quantity >= 10)` |

### Bug 4 — ConcurrentModificationException *(Medium)*
| | |
|---|---|
| **File** | `OrderService.java` — `processBatch()` |
| **Line** | `orderBatch.remove(order);` inside enhanced for-loop |
| **Problem** | Modifying a list while iterating over it with for-each triggers CME |
| **Impact** | Batch processing crashes whenever an order fails |
| **Fix Options** | (a) Use `Iterator` + `iterator.remove()` · (b) Collect indices/items to remove after loop · (c) Use `removeIf()` pre/post · (d) Build a new list of successful orders |

### Bug 5 — NullPointerException on auto-unboxing *(Easy)*
| | |
|---|---|
| **File** | `InventoryManager.java` — `getStock()` |
| **Line** | `return stock.get(isbn);` |
| **Problem** | `Map.get()` returns `null` for unknown keys; auto-unboxing `null` → `int` throws NPE |
| **Impact** | Any stock lookup for a book not in inventory crashes |
| **Fix** | `return stock.getOrDefault(isbn, 0);` |

### Bug 6 — Race condition in stock reservation *(Hard)*
| | |
|---|---|
| **File** | `InventoryManager.java` — `reserveStock()` |
| **Lines** | `int available = …; if (available >= quantity) { stock.put(…); }` |
| **Problem** | Check-then-act is not atomic — multiple threads can read the same `available` value before any thread writes, causing overselling |
| **Impact** | Under concurrent orders, more stock is reserved than exists |
| **Fix Options** | (a) `synchronized` keyword on the method · (b) Use `ConcurrentHashMap` + `compute()` · (c) Replace stock values with `AtomicInteger` and use `compareAndSet` in a loop |

---

## Evaluation Rubric

### 1. Debugging Approach (25%)
- Starts by **running the app / tests** to reproduce (not just reading code)
- Reads error messages and stack traces carefully
- Uses breakpoints, logging, or print-based debugging systematically
- Works iteratively — fixes one bug, re-runs, moves to next

### 2. Use of AI Tools (25%)
- **Good**: Asks Copilot Chat to explain unfamiliar APIs (`ConcurrentHashMap.compute`, `Iterator.remove`)
- **Good**: Uses inline Copilot to auto-complete fixes after identifying the problem
- **Good**: Asks AI to generate test scaffolding or suggest concurrency patterns
- **Red flag**: Blindly accepts AI suggestions without reading or testing them
- **Red flag**: Doesn't use AI at all, or uses it only for trivial things

### 3. Technical Depth (25%)
- Can explain **why** `==` fails for Strings (interning vs. heap allocation)
- Understands the Iterator contract and fail-fast semantics
- Knows what "check-then-act" means and why it's unsafe without synchronization
- Can articulate auto-unboxing NPE risk
- Considers edge cases beyond the immediate fix

### 4. Fix Quality & Communication (25%)
- Fixes are **minimal and targeted** (no unnecessary refactoring)
- Resulting code is correct and idiomatic Java
- All 8 tests pass after fixes
- Clear, concise explanation during walkthrough

---

## Bonus Feature — Order Receipt

If the candidate finishes bugs early, direct them to the bonus task: implement `generateReceipt()` on `OrderService`.

### What to look for

| Signal | Good | Great |
|--------|------|-------|
| **Approach** | Asks Copilot to scaffold the method, then edits | Describes the design first, uses Copilot to fill in, reviews critically |
| **Implementation** | Returns a formatted `String` with line items and total | Handles edge cases (no discount, bulk + coupon stacking, null code) |
| **Testing** | Adds one test that checks the total appears in the receipt | Adds tests for multiple scenarios: with/without coupon, bulk discount, verifies line-item details |
| **Iteration** | Writes code → runs test → done | Writes code → runs test → notices issue → fixes → re-runs (shows iterative cycle) |

### Sample implementation (for reference only)

```java
public String generateReceipt(List<OrderItem> items, String discountCode) {
    StringBuilder sb = new StringBuilder();
    sb.append("-------- ORDER RECEIPT --------\n");

    double subtotal = 0;
    for (OrderItem item : items) {
        Book book = inventory.findBook(item.getIsbn());
        double linePrice = book.getPrice() * item.getQuantity();

        double bulkPct = discountService.getBulkDiscountPercent(item.getQuantity());
        linePrice *= (1 - bulkPct / 100.0);

        sb.append(String.format("%-25s x%-3d $%-8.2f $%.2f\n",
                book.getTitle(), item.getQuantity(), book.getPrice(), linePrice));
        subtotal += linePrice;
    }

    sb.append("---------------------------------\n");
    sb.append(String.format("Subtotal: %28s$%.2f\n", "", subtotal));

    int couponPct = discountService.getDiscountPercent(discountCode);
    double finalTotal = subtotal;
    if (couponPct > 0) {
        double discount = subtotal * couponPct / 100.0;
        finalTotal = subtotal - discount;
        sb.append(String.format("Coupon (%s — %d%% off): %13s-$%.2f\n",
                discountCode, couponPct, "", discount));
        sb.append("---------------------------------\n");
    }

    sb.append(String.format("TOTAL: %31s$%.2f\n", "", Math.round(finalTotal * 100.0) / 100.0));
    sb.append("---------------------------------\n");
    return sb.toString();
}
```

### Sample test

```java
@Test
void receipt_shouldContainLineItemsAndTotal() {
    List<OrderItem> items = List.of(
            new OrderItem("ISBN-001", 2),
            new OrderItem("ISBN-002", 1)
    );
    String receipt = orderService.generateReceipt(items, "SAVE10");
    assertTrue(receipt.contains("Test Book A"));
    assertTrue(receipt.contains("Test Book B"));
    assertTrue(receipt.contains("SAVE10"));
    assertTrue(receipt.contains("58.50")); // (2×25 + 1×15) × 0.9 = 58.50
}
```

---

## Timing Guide

| Window | Activity |
|--------|----------|
| 0–5 min | Read instructions, open project, skim code |
| 5–15 min | Run app + tests, observe failures, prioritize |
| 15–40 min | Debug and fix (expect 4–5 of 6 bugs in this window) |
| 40–50 min | Bonus feature: receipt generation + test |
| 50–55 min | Re-run all tests, verify app output, polish |
| 55–60 min | Walkthrough / discussion with interviewer |

---

## What "Good" Looks Like
- Fixes bugs 1–5 (all non-concurrency bugs) with correct explanations
- Uses AI to accelerate understanding (e.g., asks about `Iterator` contract, String interning)
- Shows tests pass after each fix (incremental verification)
- Completes within time

## What "Great" Looks Like
- All 6 bugs found and fixed, including **thread-safe `reserveStock`**
- Uses AI strategically — generates concurrent test ideas, explains Java memory model
- Suggests improvements beyond bugs (e.g., replace manual loop in `getDiscountPercent` with `Map.get()`)
- Completes bonus feature with working receipt + at least one test
- Clear, concise, confident communication throughout

## What "Exceptional" Looks Like
- Everything in "Great" plus:
- Receipt handles edge cases (no discount, bulk + coupon stacking)
- Multiple receipt tests covering different scenarios
- Demonstrates a tight build-test-fix loop with AI throughout the bonus feature
- Proactively discusses design choices (e.g., returning `String` vs. a `Receipt` object, formatting concerns)

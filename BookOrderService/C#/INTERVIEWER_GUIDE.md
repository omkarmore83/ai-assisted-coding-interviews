# Interviewer Guide — Bookstore Debugging Exercise (C#)

> **Do not share this file with the candidate.**

---

## Bug Summary (6 bugs, ordered by expected discovery)

### Bug 1 — Missing quantity multiplication *(Easy-Medium)*
| | |
|---|---|
| **File** | `OrderService.cs` — `ProcessOrder()`, Phase 2 |
| **Line** | `decimal lineTotal = book.Price;` |
| **Problem** | Price is not multiplied by `item.Quantity` — every line item is treated as quantity 1 |
| **Impact** | All order totals are dramatically wrong |
| **Fix** | `decimal lineTotal = book.Price * item.Quantity;` |

### Bug 2 — `ReferenceEquals` instead of `==` or `.Equals()` *(Easy-Medium)*
| | |
|---|---|
| **File** | `DiscountService.cs` — `GetDiscountPercent()` |
| **Line** | `if (ReferenceEquals(entry.Key, code))` |
| **Problem** | Uses `ReferenceEquals` (identity/reference check) instead of `==` or `.Equals()`. C# normally interns string literals so `==` works, but `string.Concat()` at runtime creates a new string object that won't be reference-equal to the dictionary key |
| **Impact** | Coupon codes never match when strings are dynamically constructed |
| **Fix** | `if (entry.Key == code)` — or better: `return _discountCodes.GetValueOrDefault(code, 0);` (replaces entire loop) |
| **C# note** | Unlike Java, C#'s `==` operator for `string` is overloaded to do value comparison. The bug here is the explicit use of `ReferenceEquals` which bypasses this. |

### Bug 3 — Off-by-one in bulk discount *(Medium)*
| | |
|---|---|
| **File** | `DiscountService.cs` — `GetBulkDiscountPercent()` |
| **Line** | `if (quantity > 10)` |
| **Problem** | XML doc says "10 or more" but code requires strictly more than 10 |
| **Impact** | Ordering exactly 10 items does not trigger the 5% discount |
| **Fix** | `if (quantity >= 10)` |

### Bug 4 — `InvalidOperationException` — modifying collection during foreach *(Medium)*
| | |
|---|---|
| **File** | `OrderService.cs` — `ProcessBatch()` |
| **Line** | `orderBatch.Remove(order);` inside foreach loop |
| **Problem** | Modifying a `List<T>` while iterating over it with `foreach` throws `InvalidOperationException` ("Collection was modified; enumeration operation may not execute") |
| **Impact** | Batch processing crashes whenever an order fails |
| **Fix Options** | (a) Use a `for` loop with index and adjust index on remove · (b) Iterate over a copy: `foreach (var order in orderBatch.ToList())` · (c) Collect items to remove after the loop · (d) Build a new list of successful orders |

### Bug 5 — `KeyNotFoundException` on Dictionary indexer *(Easy)*
| | |
|---|---|
| **File** | `InventoryManager.cs` — `GetStock()` |
| **Line** | `return _stock[isbn];` |
| **Problem** | `Dictionary<TKey,TValue>` indexer throws `KeyNotFoundException` for unknown keys |
| **Impact** | Any stock lookup for a book not in inventory crashes |
| **Fix** | `return _stock.GetValueOrDefault(isbn, 0);` or use `TryGetValue` |

### Bug 6 — Race condition in stock reservation *(Hard)*
| | |
|---|---|
| **File** | `InventoryManager.cs` — `ReserveStock()` |
| **Lines** | `int available = …; if (available >= quantity) { _stock[isbn] = …; }` |
| **Problem** | Check-then-act is not atomic — multiple threads can read the same `available` value before any thread writes, causing overselling |
| **Impact** | Under concurrent orders, more stock is reserved than exists |
| **Fix Options** | (a) `lock` statement around the method body · (b) Use `ConcurrentDictionary<string, int>` with `AddOrUpdate` · (c) Use `Interlocked.CompareExchange` with a retry loop |

---

## Evaluation Rubric

### 1. Debugging Approach (25%)
- Starts by **running the app / tests** to reproduce (not just reading code)
- Reads error messages and stack traces carefully
- Uses breakpoints, `Console.WriteLine`, or the VS Code debugger systematically
- Works iteratively — fixes one bug, re-runs, moves to next

### 2. Use of AI Tools (25%)
- **Good**: Asks Copilot Chat to explain `ReferenceEquals` vs `==` vs `.Equals()` in C#
- **Good**: Uses inline Copilot to auto-complete fixes after identifying the problem
- **Good**: Asks AI to generate test scaffolding or suggest thread-safety patterns (`lock`, `ConcurrentDictionary`)
- **Red flag**: Blindly accepts AI suggestions without reading or testing them
- **Red flag**: Doesn't use AI at all, or uses it only for trivial things

### 3. Technical Depth (25%)
- Can explain **why** `ReferenceEquals` fails for dynamically-built strings (string interning in .NET)
- Understands the `foreach` / enumerator contract and `InvalidOperationException`
- Knows what "check-then-act" means and why it's unsafe without synchronization
- Can articulate `Dictionary[key]` vs `GetValueOrDefault` / `TryGetValue`
- Considers edge cases beyond the immediate fix

### 4. Fix Quality & Communication (25%)
- Fixes are **minimal and targeted** (no unnecessary refactoring)
- Resulting code is correct and idiomatic C#
- All 8 tests pass after fixes
- Clear, concise explanation during walkthrough

---

## Bonus Feature — Order Receipt

If the candidate finishes bugs early, direct them to the bonus task: implement `GenerateReceipt()` on `OrderService`.

### What to look for

| Signal | Good | Great |
|--------|------|-------|
| **Approach** | Asks Copilot to scaffold the method, then edits | Describes the design first, uses Copilot to fill in, reviews critically |
| **Implementation** | Returns a formatted `string` with line items and total | Handles edge cases (no discount, bulk + coupon stacking, null code) |
| **Testing** | Adds one test that checks the total appears in the receipt | Adds tests for multiple scenarios: with/without coupon, bulk discount, verifies line-item details |
| **Iteration** | Writes code → runs test → done | Writes code → runs test → notices issue → fixes → re-runs (shows iterative cycle) |

### Sample implementation (for reference only)

```csharp
public string GenerateReceipt(List<OrderItem> items, string? discountCode)
{
    var sb = new System.Text.StringBuilder();
    sb.AppendLine("-------- ORDER RECEIPT --------");

    decimal subtotal = 0;
    foreach (var item in items)
    {
        var book = _inventory.FindBook(item.Isbn)!;
        decimal linePrice = book.Price * item.Quantity;

        double bulkPct = _discountService.GetBulkDiscountPercent(item.Quantity);
        linePrice *= (1 - (decimal)bulkPct / 100m);

        sb.AppendLine($"{book.Title,-25} x{item.Quantity,-3} ${book.Price,-8:F2} ${linePrice:F2}");
        subtotal += linePrice;
    }

    sb.AppendLine("---------------------------------");
    sb.AppendLine($"{"Subtotal:",-37}${subtotal:F2}");

    int couponPct = _discountService.GetDiscountPercent(discountCode);
    decimal finalTotal = subtotal;
    if (couponPct > 0)
    {
        decimal discount = subtotal * couponPct / 100m;
        finalTotal = subtotal - discount;
        sb.AppendLine($"Coupon ({discountCode} — {couponPct}% off):{"",13}-${discount:F2}");
        sb.AppendLine("---------------------------------");
    }

    sb.AppendLine($"{"TOTAL:",-37}${Math.Round(finalTotal, 2):F2}");
    sb.AppendLine("---------------------------------");
    return sb.ToString();
}
```

### Sample test

```csharp
[Fact]
public void Receipt_ShouldContainLineItemsAndTotal()
{
    var items = new List<OrderItem>
    {
        new("ISBN-001", 2),
        new("ISBN-002", 1)
    };
    string userCode = string.Concat("SAVE", "10");
    string receipt = _orderService.GenerateReceipt(items, userCode);
    Assert.Contains("Test Book A", receipt);
    Assert.Contains("Test Book B", receipt);
    Assert.Contains("SAVE10", receipt);
    Assert.Contains("58.50", receipt); // (2×25 + 1×15) × 0.9 = 58.50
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
- Uses AI to accelerate understanding (e.g., asks about `ReferenceEquals` vs `==`, collection modification)
- Shows tests pass after each fix (incremental verification)
- Completes within time

## What "Great" Looks Like
- All 6 bugs found and fixed, including **thread-safe `ReserveStock`**
- Uses AI strategically — generates concurrent test ideas, explains `lock` vs `ConcurrentDictionary`
- Suggests improvements beyond bugs (e.g., replace manual loop in `GetDiscountPercent` with `Dictionary.TryGetValue()`)
- Completes bonus feature with working receipt + at least one test
- Clear, concise, confident communication throughout

## What "Exceptional" Looks Like
- Everything in "Great" plus:
- Receipt handles edge cases (no discount, bulk + coupon stacking)
- Multiple receipt tests covering different scenarios
- Demonstrates a tight build-test-fix loop with AI throughout the bonus feature
- Proactively discusses design choices (e.g., `StringBuilder` vs string interpolation, returning `string` vs a `Receipt` record)

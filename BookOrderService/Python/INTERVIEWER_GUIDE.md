# Interviewer Guide — Bookstore Debugging Exercise (Python)

> **Do not share this file with the candidate.**

---

## Bug Summary (6 bugs, ordered by expected discovery)

### Bug 1 — Missing quantity multiplication *(Easy-Medium)*
| | |
|---|---|
| **File** | `order_service.py` — `process_order()`, Phase 2 |
| **Line** | `line_total = book.price` |
| **Problem** | Price is not multiplied by `item.quantity` — every line item is treated as quantity 1 |
| **Impact** | All order totals are dramatically wrong |
| **Fix** | `line_total = book.price * item.quantity` |

### Bug 2 — Identity check with `is` instead of `==` *(Easy)*
| | |
|---|---|
| **File** | `discount_service.py` — `get_discount_percent()` |
| **Line** | `if key is code:` |
| **Problem** | Uses `is` (identity/reference check) instead of `==` (value equality) — fails for dynamically-constructed strings that aren't interned |
| **Impact** | Coupon codes never match |
| **Fix** | `if key == code:` — or better: `return self._discount_codes.get(code, 0)` (replaces entire loop) |
| **Python note** | CPython interns short string literals, so `"SAVE10" is "SAVE10"` is `True` — but `"".join([...]) is "SAVE10"` is `False`. The test constructs the string dynamically to expose this. |

### Bug 3 — Off-by-one in bulk discount *(Medium)*
| | |
|---|---|
| **File** | `discount_service.py` — `get_bulk_discount_percent()` |
| **Line** | `if quantity > 10:` |
| **Problem** | Docstring says "10 or more" but code requires strictly more than 10 |
| **Impact** | Ordering exactly 10 items does not trigger the 5% discount |
| **Fix** | `if quantity >= 10:` |

### Bug 4 — Modifying list during iteration *(Medium)*
| | |
|---|---|
| **File** | `order_service.py` — `process_batch()` |
| **Line** | `order_batch.remove(order)` inside for-loop |
| **Problem** | Modifying a list while iterating over it causes elements to be skipped silently (Python does not raise an error like Java's `ConcurrentModificationException`, making this harder to catch) |
| **Impact** | Batch processing silently skips orders or produces incomplete results |
| **Fix Options** | (a) Build a new list of successful orders · (b) Iterate over a copy: `for order in order_batch[:]` · (c) Collect indices to remove after the loop · (d) Use list comprehension |

### Bug 5 — KeyError on dict access *(Easy)*
| | |
|---|---|
| **File** | `inventory_manager.py` — `get_stock()` |
| **Line** | `return self._stock[isbn]` |
| **Problem** | `dict[key]` raises `KeyError` for unknown keys instead of returning 0 |
| **Impact** | Any stock lookup for a book not in inventory crashes |
| **Fix** | `return self._stock.get(isbn, 0)` |

### Bug 6 — Race condition in stock reservation *(Hard)*
| | |
|---|---|
| **File** | `inventory_manager.py` — `reserve_stock()` |
| **Lines** | `available = self._stock.get(…); if available >= quantity: self._stock[isbn] = …` |
| **Problem** | Check-then-act is not atomic — multiple threads can read the same `available` value before any thread writes, causing overselling |
| **Impact** | Under concurrent orders, more stock is reserved than exists |
| **Fix Options** | (a) Use `threading.Lock` around the method · (b) Use a per-ISBN lock for finer granularity |

---

## Evaluation Rubric

### 1. Debugging Approach (25%)
- Starts by **running the app / tests** to reproduce (not just reading code)
- Reads error messages and tracebacks carefully
- Uses breakpoints, `print()`, or debugger systematically
- Works iteratively — fixes one bug, re-runs, moves to next

### 2. Use of AI Tools (25%)
- **Good**: Asks Copilot Chat to explain `is` vs `==` in Python, or why list mutation during iteration is silent
- **Good**: Uses inline Copilot to auto-complete fixes after identifying the problem
- **Good**: Asks AI to generate test scaffolding or suggest threading patterns
- **Red flag**: Blindly accepts AI suggestions without reading or testing them
- **Red flag**: Doesn't use AI at all, or uses it only for trivial things

### 3. Technical Depth (25%)
- Can explain **why** `is` fails for dynamically-built strings (CPython string interning)
- Understands Python's silent list-mutation-during-iteration behavior (vs. Java's fail-fast)
- Knows what "check-then-act" means and why it's unsafe without a lock
- Can articulate `dict[key]` vs `dict.get(key, default)`
- Considers edge cases beyond the immediate fix

### 4. Fix Quality & Communication (25%)
- Fixes are **minimal and targeted** (no unnecessary refactoring)
- Resulting code is correct and idiomatic Python
- All 8 tests pass after fixes
- Clear, concise explanation during walkthrough

---

## Bonus Feature — Order Receipt

If the candidate finishes bugs early, direct them to the bonus task: implement `generate_receipt()` on `OrderService`.

### What to look for

| Signal | Good | Great |
|--------|------|-------|
| **Approach** | Asks Copilot to scaffold the method, then edits | Describes the design first, uses Copilot to fill in, reviews critically |
| **Implementation** | Returns a formatted string with line items and total | Handles edge cases (no discount, bulk + coupon stacking, None code) |
| **Testing** | Adds one test that checks the total appears in the receipt | Adds tests for multiple scenarios: with/without coupon, bulk discount, verifies line-item details |
| **Iteration** | Writes code → runs test → done | Writes code → runs test → notices issue → fixes → re-runs (shows iterative cycle) |

### Sample implementation (for reference only)

```python
def generate_receipt(self, items: list[OrderItem],
                     discount_code: str | None) -> str:
    lines = ["-------- ORDER RECEIPT --------"]
    subtotal = 0.0

    for item in items:
        book = self._inventory.find_book(item.isbn)
        line_price = book.price * item.quantity

        bulk_pct = self._discount_service.get_bulk_discount_percent(item.quantity)
        line_price *= (1 - bulk_pct / 100.0)

        lines.append(f"{book.title:<25s} x{item.quantity:<3d} "
                     f"${book.price:<8.2f} ${line_price:.2f}")
        subtotal += line_price

    lines.append("---------------------------------")
    lines.append(f"{'Subtotal:':<37s}${subtotal:.2f}")

    coupon_pct = self._discount_service.get_discount_percent(discount_code)
    final_total = subtotal
    if coupon_pct > 0:
        discount_amt = subtotal * coupon_pct / 100.0
        final_total = subtotal - discount_amt
        lines.append(f"Coupon ({discount_code} — {coupon_pct}% off):"
                     f"{'':>13s}-${discount_amt:.2f}")
        lines.append("---------------------------------")

    lines.append(f"{'TOTAL:':<37s}${round(final_total, 2):.2f}")
    lines.append("---------------------------------")
    return "\n".join(lines)
```

### Sample test

```python
def test_receipt_contains_line_items_and_total(self, services):
    _, _, order_service = services
    items = [
        OrderItem("ISBN-001", 2),
        OrderItem("ISBN-002", 1),
    ]
    receipt = order_service.generate_receipt(items, "SAVE10")
    assert "Test Book A" in receipt
    assert "Test Book B" in receipt
    assert "SAVE10" in receipt
    assert "58.50" in receipt  # (2×25 + 1×15) × 0.9 = 58.50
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
- Uses AI to accelerate understanding (e.g., asks about `is` vs `==`, list mutation)
- Shows tests pass after each fix (incremental verification)
- Completes within time

## What "Great" Looks Like
- All 6 bugs found and fixed, including **thread-safe `reserve_stock`**
- Uses AI strategically — generates concurrent test ideas, explains GIL nuances
- Suggests improvements beyond bugs (e.g., replace manual loop in `get_discount_percent` with `dict.get()`)
- Completes bonus feature with working receipt + at least one test
- Clear, concise, confident communication throughout

## What "Exceptional" Looks Like
- Everything in "Great" plus:
- Receipt handles edge cases (no discount, bulk + coupon stacking)
- Multiple receipt tests covering different scenarios
- Demonstrates a tight code-test-fix loop with AI throughout the bonus feature
- Proactively discusses design choices (e.g., returning `str` vs. a `Receipt` dataclass, f-string formatting)

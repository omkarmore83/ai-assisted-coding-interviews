# Bookstore Order Processing — Debugging Exercise (Python)

## Environment Setup
The environment setup is expected to be completed before hand. Instructions are in the Candidate_Setup.md file.

- You are encouraged to use **any AI coding tools** available to you (GitHub Copilot, Copilot Chat, Claude Code, etc.).

## Project Setup

### Open the Project

1. In VS Code: **File → Open Folder** → select this `Python/` directory.
2. VS Code will detect Python files and may prompt to select an interpreter — choose your Python 3.10+ installation.
3. Install dependencies:
   ```bash
   pip install -r requirements.txt
   ```

## Project Structure

```
Python/
├── app.py                                  ← entry point with 5 test scenarios
├── pyproject.toml                          ← project config
├── requirements.txt                        ← pytest dependency
├── bookstore/
│   ├── model/
│   │   ├── book.py                         ← book data model
│   │   └── order_item.py                   ← line-item model
│   └── service/
│       ├── discount_service.py             ← coupon & bulk discount logic
│       ├── inventory_manager.py            ← catalog & stock management
│       └── order_service.py                ← order processing orchestration
└── tests/
    └── test_bookstore.py                   ← pytest tests (some will fail)
```

### Run the application

```bash
python app.py
```

### Run the tests

```bash
pytest -v
```

You can also use the VSCode IDE and extensions to do this.

---

## Interview Scenario

You've joined a team maintaining a Python-based bookstore order processing system.
QA has filed the following bugs after the latest release:

| # | Issue | Severity |
|---|-------|----------|
| 1 | Order totals are wrong — single and multi-item totals don't match expected values | **Critical** |
| 2 | Coupon codes ("SAVE10", "HALFOFF", etc.) have no effect | High |
| 3 | Bulk discount (5% off for 10+ items) doesn't apply when ordering exactly 10 | Medium |
| 4 | Batch order processing silently skips orders or produces wrong results | High |
| 5 | Looking up stock for a book not in the catalog throws `KeyError` | Medium |
| 6 | QA suspects inventory can be oversold under concurrent requests | High |

## Your Task (60 minutes)

1. **Run the application** and observe the incorrect output vs. expected values.
2. **Run the tests** (`pytest -v`) and observe the failures.
3. **Find and fix each bug** — make all tests pass and the application output match expected values.
4. **Briefly document** what each bug was and how you fixed it (inline comments are fine).
5. **Bonus Feature (if time permits):** Implement an **order receipt** capability:
   - The receipt should include:
     - Each line item: book title, quantity, unit price, and line subtotal
     - Any discounts applied (coupon and/or bulk), with the discount amount shown
     - The final order total
   - Example output:
     ```
     -------- ORDER RECEIPT --------
     Refactoring              x2   $44.99   $89.98
     Head First Design Patt.  x1   $39.99   $39.99
     ---------------------------------
     Subtotal:                          $129.97
     Coupon (SAVE10 — 10% off):        -$13.00
     ---------------------------------
     TOTAL:                             $116.97
     ---------------------------------
     ```

- Focus on understanding **why** each bug occurs, not just making the tests pass.
- The interviewer will ask you to explain your debugging approach and how AI tools assisted you.

## Expected Output (after all fixes)

```
Scenario 1: $144.97
Scenario 2: $107.97
Scenario 3: $379.91
Scenario 4: Batch results with 2 successful orders (no exception)
Scenario 5: Stock: 0 (no exception)
```

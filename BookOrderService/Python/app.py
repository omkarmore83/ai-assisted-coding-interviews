"""
Bookstore Order Processing System — main entry point.
Demonstrates 5 scenarios that expose the bugs.
"""

from bookstore.model.book import Book
from bookstore.model.order_item import OrderItem
from bookstore.service.discount_service import DiscountService
from bookstore.service.inventory_manager import InventoryManager
from bookstore.service.order_service import OrderService


def main() -> None:
    print("========================================")
    print("  Bookstore Order Processing System")
    print("========================================\n")

    # ── Setup services ─────────────────────────────────────
    inventory = InventoryManager()
    discount_service = DiscountService()
    order_service = OrderService(inventory, discount_service)

    # ── Populate catalog ────────────────────────────────────
    inventory.add_book(
        Book("978-0-13-468599-1", "The Pragmatic Programmer",
             "Hunt & Thomas", 49.99), 25)
    inventory.add_book(
        Book("978-0-20-161622-4", "Refactoring",
             "Martin Fowler", 44.99), 15)
    inventory.add_book(
        Book("978-0-59-651798-7", "Head First Design Patterns",
             "Freeman & Robson", 39.99), 30)

    # ─────────────────────────────────────────────────────────
    # Scenario 1: Simple order, no discount
    # ─────────────────────────────────────────────────────────
    print("--- Scenario 1: Simple order, no discount ---")
    print("    2x Pragmatic Programmer ($49.99) + 1x Refactoring ($44.99)")

    order1 = [
        OrderItem("978-0-13-468599-1", 2),
        OrderItem("978-0-20-161622-4", 1),
    ]
    total1 = order_service.process_order(order1, None)
    print(f"    Result:   ${total1:.2f}")
    print(f"    Expected: $144.97\n")

    # ─────────────────────────────────────────────────────────
    # Scenario 2: Order with coupon code SAVE10
    # ─────────────────────────────────────────────────────────
    print("--- Scenario 2: Order with SAVE10 coupon ---")
    print("    3x Head First Design Patterns ($39.99) with 10% off")

    order2 = [OrderItem("978-0-59-651798-7", 3)]
    # Simulating code entered by user at runtime (non-interned string)
    code = "".join(["S", "A", "V", "E", "1", "0"])
    total2 = order_service.process_order(order2, code)
    print(f"    Result:   ${total2:.2f}")
    print(f"    Expected: $107.97\n")

    # ─────────────────────────────────────────────────────────
    # Scenario 3: Bulk order (exactly 10 items — should get 5% bulk discount)
    # ─────────────────────────────────────────────────────────
    print("--- Scenario 3: Bulk order, 10 items (5% bulk discount expected) ---")
    print("    10x Head First Design Patterns ($39.99)")

    order3 = [OrderItem("978-0-59-651798-7", 10)]
    total3 = order_service.process_order(order3, None)
    print(f"    Result:   ${total3:.2f}")
    print(f"    Expected: $379.91\n")

    # ─────────────────────────────────────────────────────────
    # Scenario 4: Batch processing (one order will fail — insufficient stock)
    # ─────────────────────────────────────────────────────────
    print("--- Scenario 4: Batch processing ---")

    batch: list[list[OrderItem]] = [
        [OrderItem("978-0-13-468599-1", 1)],     # should succeed
        [OrderItem("978-0-13-468599-1", 999)],    # will fail
        [OrderItem("978-0-20-161622-4", 1)],      # should succeed
    ]

    try:
        batch_results = order_service.process_batch(batch, None)
        print(f"    Batch results: {batch_results}")
    except RuntimeError as e:
        print(f"    ERROR: {type(e).__name__} during batch processing!")
    print()

    # ─────────────────────────────────────────────────────────
    # Scenario 5: Stock check for unknown ISBN
    # ─────────────────────────────────────────────────────────
    print("--- Scenario 5: Stock check for unknown ISBN ---")
    try:
        unknown_stock = inventory.get_stock("000-0-00-000000-0")
        print(f"    Stock: {unknown_stock}")
    except KeyError:
        print("    ERROR: KeyError when checking stock for unknown ISBN!")

    print("\n========================================")
    print("  Processing Complete")
    print("========================================")


if __name__ == "__main__":
    main()

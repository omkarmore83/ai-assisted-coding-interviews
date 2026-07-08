"""
Processes customer orders against inventory with discount support.
"""

from bookstore.model.order_item import OrderItem
from bookstore.service.discount_service import DiscountService
from bookstore.service.inventory_manager import InventoryManager


class OrderService:

    def __init__(self, inventory: InventoryManager,
                 discount_service: DiscountService) -> None:
        self._inventory = inventory
        self._discount_service = discount_service

    def process_order(self, items: list[OrderItem],
                      discount_code: str | None) -> float:
        """Process a single order: validate stock, calculate total with discounts,
        then reserve inventory.

        Returns the order total, or -1 if the order cannot be fulfilled.
        """

        # Phase 1: Validate all items exist and are in stock
        for item in items:
            book = self._inventory.find_book(item.isbn)
            if book is None:
                print(f"ERROR: Book not found: {item.isbn}")
                return -1
            available = self._inventory.get_stock(item.isbn)
            if available < item.quantity:
                print(f"ERROR: Insufficient stock for '{book.title}' "
                      f"(requested: {item.quantity}, available: {available})")
                return -1

        # Phase 2: Calculate order total with discounts
        total = 0.0
        for item in items:
            book = self._inventory.find_book(item.isbn)

            # BUG: missing multiplication by item.quantity — treats every line as qty 1
            line_total = book.price

            # Apply bulk discount if applicable
            bulk_discount = self._discount_service.get_bulk_discount_percent(
                item.quantity
            )
            line_total = line_total * (1 - bulk_discount / 100.0)

            total += line_total

        # Apply coupon discount to order total
        coupon_percent = self._discount_service.get_discount_percent(discount_code)
        total = total * (1 - coupon_percent / 100.0)

        # Phase 3: Reserve inventory
        for item in items:
            self._inventory.reserve_stock(item.isbn, item.quantity)

        return round(total, 2)

    def process_batch(self, order_batch: list[list[OrderItem]],
                      discount_code: str | None) -> dict[int, float]:
        """Process a batch of orders. Failed orders are removed from the batch.

        Returns a dict of (1-based) order number → total for each successful order.
        """
        results: dict[int, float] = {}
        order_num = 1

        # BUG: modifying a list while iterating over it — raises RuntimeError
        # or silently skips elements
        for order in order_batch:
            result = self.process_order(order, discount_code)
            if result < 0:
                order_batch.remove(order)  # remove failed order from the batch
            else:
                results[order_num] = result
            order_num += 1

        return results

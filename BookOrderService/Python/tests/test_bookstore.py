import threading
from concurrent.futures import ThreadPoolExecutor, as_completed

import pytest

from bookstore.model.book import Book
from bookstore.model.order_item import OrderItem
from bookstore.service.discount_service import DiscountService
from bookstore.service.inventory_manager import InventoryManager
from bookstore.service.order_service import OrderService


@pytest.fixture
def services():
    """Set up inventory, discount service, and order service for each test."""
    inventory = InventoryManager()
    discount_service = DiscountService()
    order_service = OrderService(inventory, discount_service)

    inventory.add_book(Book("ISBN-001", "Test Book A", "Author A", 25.00), 50)
    inventory.add_book(Book("ISBN-002", "Test Book B", "Author B", 15.00), 20)
    inventory.add_book(Book("ISBN-003", "Test Book C", "Author C", 10.00), 100)

    return inventory, discount_service, order_service


# ==================== Order Total Tests ====================


class TestOrderTotals:

    def test_single_item_order_total_reflects_quantity(self, services):
        """3 copies of Book A at $25.00 → expected $75.00"""
        _, _, order_service = services
        order = [OrderItem("ISBN-001", 3)]
        total = order_service.process_order(order, None)
        assert total == pytest.approx(75.00, abs=0.01), \
            "3 × $25.00 should be $75.00"

    def test_multi_item_order_total_sums_correctly(self, services):
        """2x Book A ($25) + 4x Book B ($15) → $50 + $60 = $110.00"""
        _, _, order_service = services
        order = [
            OrderItem("ISBN-001", 2),
            OrderItem("ISBN-002", 4),
        ]
        total = order_service.process_order(order, None)
        assert total == pytest.approx(110.00, abs=0.01), \
            "2×$25 + 4×$15 should be $110.00"


# ==================== Discount Tests ====================


class TestDiscounts:

    def test_save10_coupon_applies_10_percent_discount(self, services):
        """$25.00 with 10% off → $22.50"""
        _, _, order_service = services
        order = [OrderItem("ISBN-001", 1)]
        # Non-interned string — simulates runtime input
        user_code = "".join(["S", "A", "V", "E", "1", "0"])
        total = order_service.process_order(order, user_code)
        assert total == pytest.approx(22.50, abs=0.01), \
            "$25.00 with 10% off should be $22.50"

    def test_halfoff_coupon_applies_50_percent_discount(self, services):
        """2 × $15 = $30 with 50% off → $15.00"""
        _, _, order_service = services
        order = [OrderItem("ISBN-002", 2)]
        user_code = "".join(["H", "A", "L", "F", "O", "F", "F"])
        total = order_service.process_order(order, user_code)
        assert total == pytest.approx(15.00, abs=0.01), \
            "$30.00 with 50% off should be $15.00"

    def test_bulk_discount_applies_for_exactly_10_items(self, services):
        """10 × $10.00 = $100.00 with 5% bulk → $95.00"""
        _, _, order_service = services
        order = [OrderItem("ISBN-003", 10)]
        total = order_service.process_order(order, None)
        assert total == pytest.approx(95.00, abs=0.01), \
            "10 × $10.00 with 5% bulk discount should be $95.00"


# ==================== Batch Processing Tests ====================


class TestBatchProcessing:

    def test_batch_processing_handles_failed_orders_without_error(self, services):
        _, _, order_service = services
        batch = [
            [OrderItem("ISBN-001", 1)],       # succeeds
            [OrderItem("ISBN-001", 9999)],     # fails — insufficient stock
            [OrderItem("ISBN-002", 1)],        # succeeds
        ]
        # Should not raise any exception
        results = order_service.process_batch(batch, None)
        assert len(results) == 2, "Two orders should succeed"


# ==================== Inventory Tests ====================


class TestInventory:

    def test_stock_check_unknown_isbn_returns_zero(self, services):
        inventory, _, _ = services
        stock = inventory.get_stock("UNKNOWN-ISBN")
        assert stock == 0, "Checking stock for unknown ISBN should return 0"

    def test_reserve_stock_decrements_correctly(self, services):
        inventory, _, _ = services
        assert inventory.reserve_stock("ISBN-002", 5) is True
        assert inventory.get_stock("ISBN-002") == 15


# ==================== Concurrency Tests ====================


class TestConcurrency:

    def test_concurrent_reservations_should_not_oversell(self, services):
        """Only 1 copy in stock — exactly 1 of 50 threads should succeed."""
        inventory, _, _ = services
        inventory.add_book(Book("ISBN-RACE", "Race Condition Book", "Author", 10.00), 1)

        thread_count = 50
        barrier = threading.Barrier(thread_count)
        success_count = 0
        lock = threading.Lock()

        def try_reserve():
            nonlocal success_count
            barrier.wait()  # all threads start simultaneously
            if inventory.reserve_stock("ISBN-RACE", 1):
                with lock:
                    success_count += 1

        with ThreadPoolExecutor(max_workers=thread_count) as executor:
            futures = [executor.submit(try_reserve) for _ in range(thread_count)]
            for f in as_completed(futures):
                f.result()  # propagate exceptions

        assert success_count == 1, (
            f"Only 1 reservation should succeed when stock is 1, "
            f"but {success_count} succeeded (race condition!)"
        )

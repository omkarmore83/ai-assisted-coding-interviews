"""
Manages the book catalog and stock levels.
Supports concurrent access for stock reservation.
"""

from bookstore.model.book import Book


class InventoryManager:

    def __init__(self) -> None:
        self._catalog: dict[str, Book] = {}
        self._stock: dict[str, int] = {}

    def add_book(self, book: Book, quantity: int) -> None:
        self._catalog[book.isbn] = book
        self._stock[book.isbn] = quantity

    def find_book(self, isbn: str) -> Book | None:
        return self._catalog.get(isbn)

    def get_stock(self, isbn: str) -> int:
        """Return the current stock level for a given ISBN."""
        # BUG: dict[key] raises KeyError for unknown keys instead of returning 0
        return self._stock[isbn]

    def reserve_stock(self, isbn: str, quantity: int) -> bool:
        """Attempt to reserve the requested quantity.
        Returns True if the reservation was successful, False if insufficient stock."""
        # BUG: check-then-act is not atomic — race condition under threading
        available = self._stock.get(isbn, 0)
        if available >= quantity:
            self._stock[isbn] = available - quantity
            return True
        return False

    def get_all_books(self) -> list[Book]:
        return list(self._catalog.values())

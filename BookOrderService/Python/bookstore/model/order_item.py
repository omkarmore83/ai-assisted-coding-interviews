from dataclasses import dataclass


@dataclass(frozen=True)
class OrderItem:
    isbn: str
    quantity: int

    def __str__(self) -> str:
        return f"OrderItem(isbn='{self.isbn}', qty={self.quantity})"

from dataclasses import dataclass


@dataclass(frozen=True)
class Book:
    isbn: str
    title: str
    author: str
    price: float

    def __str__(self) -> str:
        return f"'{self.title}' by {self.author} (${self.price:.2f})"

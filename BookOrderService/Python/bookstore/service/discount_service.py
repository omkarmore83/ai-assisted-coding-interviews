"""
Manages discount codes and bulk pricing rules.

Rules:
  - Coupon codes: SAVE10 (10% off), SAVE20 (20% off), HALFOFF (50% off)
  - Bulk discount: 5% off when ordering 10 or more of a single item
  - Coupon and bulk discounts stack (both can apply)
"""


class DiscountService:

    def __init__(self) -> None:
        self._discount_codes: dict[str, int] = {
            "SAVE10": 10,
            "SAVE20": 20,
            "HALFOFF": 50,
        }

    def get_discount_percent(self, code: str | None) -> int:
        """Return the discount percentage for a given coupon code.
        Returns 0 if the code is None or not recognized."""
        if code is None:
            return 0
        # BUG: uses `is` (identity check) instead of `==` (equality check).
        # For dynamically-constructed strings this will fail.
        for key, value in self._discount_codes.items():
            if key is code:
                return value
        return 0

    def get_bulk_discount_percent(self, quantity: int) -> float:
        """Return the bulk discount percentage based on quantity.
        5% discount for orders of 10 or more of the same item."""
        # BUG: off-by-one — docstring says "10 or more" but code requires > 10
        if quantity > 10:
            return 5.0
        return 0.0

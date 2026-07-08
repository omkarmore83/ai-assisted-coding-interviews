namespace BookstoreOrders.Service;

/// <summary>
/// Manages discount codes and bulk pricing rules.
///
/// Rules:
///   - Coupon codes: SAVE10 (10% off), SAVE20 (20% off), HALFOFF (50% off)
///   - Bulk discount: 5% off when ordering 10 or more of a single item
///   - Coupon and bulk discounts stack (both can apply)
/// </summary>
public class DiscountService
{
    private readonly Dictionary<string, int> _discountCodes = new()
    {
        ["SAVE10"] = 10,
        ["SAVE20"] = 20,
        ["HALFOFF"] = 50
    };

    /// <summary>
    /// Returns the discount percentage for a given coupon code.
    /// Returns 0 if the code is null or not recognized.
    /// </summary>
    public int GetDiscountPercent(string? code)
    {
        if (code is null) return 0;

        // BUG: uses ReferenceEquals (identity check) instead of == or .Equals()
        // For dynamically-constructed strings this will fail.
        foreach (var entry in _discountCodes)
        {
            if (ReferenceEquals(entry.Key, code))
            {
                return entry.Value;
            }
        }
        return 0;
    }

    /// <summary>
    /// Returns the bulk discount percentage based on quantity.
    /// 5% discount for orders of 10 or more of the same item.
    /// </summary>
    public double GetBulkDiscountPercent(int quantity)
    {
        // BUG: off-by-one — doc says "10 or more" but code requires > 10
        if (quantity > 10)
        {
            return 5.0;
        }
        return 0.0;
    }
}

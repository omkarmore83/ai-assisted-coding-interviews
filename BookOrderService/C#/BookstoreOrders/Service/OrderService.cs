using BookstoreOrders.Model;

namespace BookstoreOrders.Service;

/// <summary>
/// Processes customer orders against inventory with discount support.
/// </summary>
public class OrderService
{
    private readonly InventoryManager _inventory;
    private readonly DiscountService _discountService;

    public OrderService(InventoryManager inventory, DiscountService discountService)
    {
        _inventory = inventory;
        _discountService = discountService;
    }

    /// <summary>
    /// Process a single order: validate stock, calculate total with discounts,
    /// then reserve inventory.
    /// </summary>
    /// <returns>The order total, or -1 if the order cannot be fulfilled.</returns>
    public decimal ProcessOrder(List<OrderItem> items, string? discountCode)
    {
        // Phase 1: Validate all items exist and are in stock
        foreach (var item in items)
        {
            var book = _inventory.FindBook(item.Isbn);
            if (book is null)
            {
                Console.WriteLine($"ERROR: Book not found: {item.Isbn}");
                return -1;
            }
            int available = _inventory.GetStock(item.Isbn);
            if (available < item.Quantity)
            {
                Console.WriteLine($"ERROR: Insufficient stock for '{book.Title}' " +
                                  $"(requested: {item.Quantity}, available: {available})");
                return -1;
            }
        }

        // Phase 2: Calculate order total with discounts
        decimal total = 0;
        foreach (var item in items)
        {
            var book = _inventory.FindBook(item.Isbn)!;

            // BUG: missing multiplication by item.Quantity — treats every line as qty 1
            decimal lineTotal = book.Price;

            // Apply bulk discount if applicable
            double bulkDiscount = _discountService.GetBulkDiscountPercent(item.Quantity);
            lineTotal = lineTotal * (1 - (decimal)bulkDiscount / 100m);

            total += lineTotal;
        }

        // Apply coupon discount to order total
        int couponPercent = _discountService.GetDiscountPercent(discountCode);
        total = total * (1 - (decimal)couponPercent / 100m);

        // Phase 3: Reserve inventory
        foreach (var item in items)
        {
            _inventory.ReserveStock(item.Isbn, item.Quantity);
        }

        return Math.Round(total, 2);
    }

    /// <summary>
    /// Process a batch of orders. Failed orders are removed from the batch.
    /// </summary>
    /// <returns>A dictionary of (1-based) order number → total for each successful order.</returns>
    public Dictionary<int, decimal> ProcessBatch(List<List<OrderItem>> orderBatch,
                                                  string? discountCode)
    {
        var results = new Dictionary<int, decimal>();
        int orderNum = 1;

        // BUG: modifying a list while iterating over it with foreach
        // throws InvalidOperationException in C#
        foreach (var order in orderBatch)
        {
            decimal result = ProcessOrder(order, discountCode);
            if (result < 0)
            {
                orderBatch.Remove(order); // remove failed order from the batch
            }
            else
            {
                results[orderNum] = result;
            }
            orderNum++;
        }

        return results;
    }
}

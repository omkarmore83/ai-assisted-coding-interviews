using BookstoreOrders.Model;
using BookstoreOrders.Service;

Console.WriteLine("========================================");
Console.WriteLine("  Bookstore Order Processing System");
Console.WriteLine("========================================\n");

// ── Setup services ─────────────────────────────────────
var inventory = new InventoryManager();
var discountService = new DiscountService();
var orderService = new OrderService(inventory, discountService);

// ── Populate catalog ────────────────────────────────────
inventory.AddBook(new Book("978-0-13-468599-1",
    "The Pragmatic Programmer", "Hunt & Thomas", 49.99m), 25);
inventory.AddBook(new Book("978-0-20-161622-4",
    "Refactoring", "Martin Fowler", 44.99m), 15);
inventory.AddBook(new Book("978-0-59-651798-7",
    "Head First Design Patterns", "Freeman & Robson", 39.99m), 30);

// ─────────────────────────────────────────────────────────
// Scenario 1: Simple order, no discount
// ─────────────────────────────────────────────────────────
Console.WriteLine("--- Scenario 1: Simple order, no discount ---");
Console.WriteLine("    2x Pragmatic Programmer ($49.99) + 1x Refactoring ($44.99)");

var order1 = new List<OrderItem>
{
    new("978-0-13-468599-1", 2),
    new("978-0-20-161622-4", 1)
};
var total1 = orderService.ProcessOrder(order1, null);
Console.WriteLine($"    Result:   ${total1:F2}");
Console.WriteLine($"    Expected: $144.97\n");

// ─────────────────────────────────────────────────────────
// Scenario 2: Order with coupon code SAVE10
// ─────────────────────────────────────────────────────────
Console.WriteLine("--- Scenario 2: Order with SAVE10 coupon ---");
Console.WriteLine("    3x Head First Design Patterns ($39.99) with 10% off");

var order2 = new List<OrderItem>
{
    new("978-0-59-651798-7", 3)
};
// Simulating code entered by user at runtime (non-interned string)
string code = string.Concat("SAVE", "10");
var total2 = orderService.ProcessOrder(order2, code);
Console.WriteLine($"    Result:   ${total2:F2}");
Console.WriteLine($"    Expected: $107.97\n");

// ─────────────────────────────────────────────────────────
// Scenario 3: Bulk order (exactly 10 items — should get 5% bulk discount)
// ─────────────────────────────────────────────────────────
Console.WriteLine("--- Scenario 3: Bulk order, 10 items (5% bulk discount expected) ---");
Console.WriteLine("    10x Head First Design Patterns ($39.99)");

var order3 = new List<OrderItem>
{
    new("978-0-59-651798-7", 10)
};
var total3 = orderService.ProcessOrder(order3, null);
Console.WriteLine($"    Result:   ${total3:F2}");
Console.WriteLine($"    Expected: $379.91\n");

// ─────────────────────────────────────────────────────────
// Scenario 4: Batch processing (one order will fail — insufficient stock)
// ─────────────────────────────────────────────────────────
Console.WriteLine("--- Scenario 4: Batch processing ---");

var batch = new List<List<OrderItem>>
{
    new() { new OrderItem("978-0-13-468599-1", 1) },     // should succeed
    new() { new OrderItem("978-0-13-468599-1", 999) },    // will fail
    new() { new OrderItem("978-0-20-161622-4", 1) }       // should succeed
};

try
{
    var batchResults = orderService.ProcessBatch(batch, null);
    Console.WriteLine($"    Batch results: {string.Join(", ", batchResults.Select(kv => $"{kv.Key}=${kv.Value:F2}"))}");
}
catch (InvalidOperationException e)
{
    Console.WriteLine($"    ERROR: {e.GetType().Name} during batch processing!");
}
Console.WriteLine();

// ─────────────────────────────────────────────────────────
// Scenario 5: Stock check for unknown ISBN
// ─────────────────────────────────────────────────────────
Console.WriteLine("--- Scenario 5: Stock check for unknown ISBN ---");
try
{
    int unknownStock = inventory.GetStock("000-0-00-000000-0");
    Console.WriteLine($"    Stock: {unknownStock}");
}
catch (KeyNotFoundException)
{
    Console.WriteLine("    ERROR: KeyNotFoundException when checking stock for unknown ISBN!");
}

Console.WriteLine("\n========================================");
Console.WriteLine("  Processing Complete");
Console.WriteLine("========================================");

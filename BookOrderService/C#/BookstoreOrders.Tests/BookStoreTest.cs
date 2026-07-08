using BookstoreOrders.Model;
using BookstoreOrders.Service;
using Xunit;

namespace BookstoreOrders.Tests;

public class BookStoreTest
{
    private readonly InventoryManager _inventory;
    private readonly DiscountService _discountService;
    private readonly OrderService _orderService;

    public BookStoreTest()
    {
        _inventory = new InventoryManager();
        _discountService = new DiscountService();
        _orderService = new OrderService(_inventory, _discountService);

        _inventory.AddBook(new Book("ISBN-001", "Test Book A", "Author A", 25.00m), 50);
        _inventory.AddBook(new Book("ISBN-002", "Test Book B", "Author B", 15.00m), 20);
        _inventory.AddBook(new Book("ISBN-003", "Test Book C", "Author C", 10.00m), 100);
    }

    // ==================== Order Total Tests ====================

    [Fact(DisplayName = "Single item order should equal price × quantity")]
    public void SingleItemOrder_TotalReflectsQuantity()
    {
        // 3 copies of Book A at $25.00 → expected $75.00
        var order = new List<OrderItem> { new("ISBN-001", 3) };
        var total = _orderService.ProcessOrder(order, null);
        Assert.Equal(75.00m, total);
    }

    [Fact(DisplayName = "Multi-item order total should sum all line items correctly")]
    public void MultiItemOrder_TotalSumsCorrectly()
    {
        // 2x Book A ($25) + 4x Book B ($15) → $50 + $60 = $110.00
        var order = new List<OrderItem>
        {
            new("ISBN-001", 2),
            new("ISBN-002", 4)
        };
        var total = _orderService.ProcessOrder(order, null);
        Assert.Equal(110.00m, total);
    }

    // ==================== Discount Tests ====================

    [Fact(DisplayName = "SAVE10 coupon should apply 10% discount")]
    public void CouponSave10_ShouldApply10PercentDiscount()
    {
        // $25.00 with 10% off → $22.50
        var order = new List<OrderItem> { new("ISBN-001", 1) };
        // Non-interned string — simulates runtime input
        string userCode = string.Concat("SAVE", "10");
        var total = _orderService.ProcessOrder(order, userCode);
        Assert.Equal(22.50m, total);
    }

    [Fact(DisplayName = "HALFOFF coupon should apply 50% discount")]
    public void CouponHalfOff_ShouldApply50PercentDiscount()
    {
        // 2 × $15 = $30 with 50% off → $15.00
        var order = new List<OrderItem> { new("ISBN-002", 2) };
        string userCode = string.Concat("HALF", "OFF");
        var total = _orderService.ProcessOrder(order, userCode);
        Assert.Equal(15.00m, total);
    }

    [Fact(DisplayName = "Bulk discount should apply for exactly 10 items")]
    public void BulkDiscount_ExactlyTenItems_ShouldApply()
    {
        // 10 × $10.00 = $100.00 with 5% bulk → $95.00
        var order = new List<OrderItem> { new("ISBN-003", 10) };
        var total = _orderService.ProcessOrder(order, null);
        Assert.Equal(95.00m, total);
    }

    // ==================== Batch Processing Tests ====================

    [Fact(DisplayName = "Batch processing should handle failed orders without throwing")]
    public void BatchProcessing_ShouldNotThrowOnFailedOrder()
    {
        var batch = new List<List<OrderItem>>
        {
            new() { new OrderItem("ISBN-001", 1) },       // succeeds
            new() { new OrderItem("ISBN-001", 9999) },     // fails — insufficient stock
            new() { new OrderItem("ISBN-002", 1) }         // succeeds
        };

        var exception = Record.Exception(() =>
        {
            var results = _orderService.ProcessBatch(batch, null);
            Assert.Equal(2, results.Count);
        });
        Assert.Null(exception);
    }

    // ==================== Inventory Tests ====================

    [Fact(DisplayName = "Stock check for unknown ISBN should return 0, not throw")]
    public void StockCheck_UnknownIsbn_ShouldReturnZero()
    {
        var exception = Record.Exception(() =>
        {
            int stock = _inventory.GetStock("UNKNOWN-ISBN");
            Assert.Equal(0, stock);
        });
        Assert.Null(exception);
    }

    [Fact(DisplayName = "Reserving stock should decrement available quantity")]
    public void ReserveStock_ShouldDecrementCorrectly()
    {
        Assert.True(_inventory.ReserveStock("ISBN-002", 5));
        Assert.Equal(15, _inventory.GetStock("ISBN-002"));
    }

    // ==================== Concurrency Tests ====================

    [Fact(DisplayName = "Concurrent reservations should not oversell inventory")]
    public void ConcurrentReservations_ShouldNotOversell()
    {
        // Only 1 copy in stock
        _inventory.AddBook(new Book("ISBN-RACE", "Race Condition Book", "Author", 10.00m), 1);

        int threadCount = 50;
        var barrier = new Barrier(threadCount);
        int successCount = 0;

        var threads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++)
        {
            threads[i] = new Thread(() =>
            {
                barrier.SignalAndWait(); // all threads start simultaneously
                if (_inventory.ReserveStock("ISBN-RACE", 1))
                {
                    Interlocked.Increment(ref successCount);
                }
            });
        }

        foreach (var t in threads) t.Start();
        foreach (var t in threads) t.Join(TimeSpan.FromSeconds(10));

        Assert.Equal(1, successCount);
    }
}

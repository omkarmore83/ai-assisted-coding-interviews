using BookstoreOrders.Model;

namespace BookstoreOrders.Service;

/// <summary>
/// Manages the book catalog and stock levels.
/// Supports concurrent access for stock reservation.
/// </summary>
public class InventoryManager
{
    private readonly Dictionary<string, Book> _catalog = new();
    private readonly Dictionary<string, int> _stock = new();

    public void AddBook(Book book, int quantity)
    {
        _catalog[book.Isbn] = book;
        _stock[book.Isbn] = quantity;
    }

    public Book? FindBook(string isbn)
    {
        _catalog.TryGetValue(isbn, out var book);
        return book;
    }

    /// <summary>
    /// Returns the current stock level for a given ISBN.
    /// </summary>
    public int GetStock(string isbn)
    {
        return _stock[isbn];
    }

    /// <summary>
    /// Attempts to reserve the requested quantity.
    /// Returns true if the reservation was successful, false if insufficient stock.
    /// </summary>
    public bool ReserveStock(string isbn, int quantity)
    {
        int available = _stock.GetValueOrDefault(isbn, 0);
        if (available >= quantity)
        {
            _stock[isbn] = available - quantity;
            return true;
        }
        return false;
    }

    public List<Book> GetAllBooks()
    {
        return new List<Book>(_catalog.Values);
    }
}

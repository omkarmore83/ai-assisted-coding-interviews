namespace BookstoreOrders.Model;

public class OrderItem
{
    public string Isbn { get; }
    public int Quantity { get; }

    public OrderItem(string isbn, int quantity)
    {
        Isbn = isbn;
        Quantity = quantity;
    }

    public override string ToString()
        => $"OrderItem{{isbn='{Isbn}', qty={Quantity}}}";
}

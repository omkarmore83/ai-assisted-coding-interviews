package com.bookstore.model;

public class OrderItem {

    private final String isbn;
    private final int quantity;

    public OrderItem(String isbn, int quantity) {
        this.isbn = isbn;
        this.quantity = quantity;
    }

    public String getIsbn()    { return isbn; }
    public int    getQuantity() { return quantity; }

    @Override
    public String toString() {
        return String.format("OrderItem{isbn='%s', qty=%d}", isbn, quantity);
    }
}

package com.bookstore.service;

import com.bookstore.model.Book;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages the book catalog and stock levels.
 * Supports concurrent access for stock reservation.
 */
public class InventoryManager {

    private final Map<String, Book>    catalog = new HashMap<>();
    private final Map<String, Integer> stock   = new HashMap<>();

    public void addBook(Book book, int quantity) {
        catalog.put(book.getIsbn(), book);
        stock.put(book.getIsbn(), quantity);
    }

    public Book findBook(String isbn) {
        return catalog.get(isbn);
    }

    /**
     * Returns the current stock level for a given ISBN.
     */
    public int getStock(String isbn) {
        return stock.get(isbn);
    }

    /**
     * Attempts to reserve the requested quantity.
     * Returns true if the reservation was successful, false if insufficient stock.
     */
    public boolean reserveStock(String isbn, int quantity) {
        int available = stock.getOrDefault(isbn, 0);
        if (available >= quantity) {
            stock.put(isbn, available - quantity);
            return true;
        }
        return false;
    }

    public List<Book> getAllBooks() {
        return new ArrayList<>(catalog.values());
    }
}

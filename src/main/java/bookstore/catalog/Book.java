package bookstore.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;

@Entity
public class Book extends Product {

    private String author;
    private String description;

    @Enumerated(EnumType.STRING)
    private BookCategory category;

    @SuppressWarnings("unused")
    private Book() {}

    public Book(String name, Money price, String author, String description, BookCategory category) {
        super(name, price);
        this.author = author;
        this.description = description;
        this.category = category;
    }

    public String getAuthor() {
        return author;
    }

    public String getDescription() {
        return description;
    }

    public BookCategory getCategory() {
        return category;
    }
}
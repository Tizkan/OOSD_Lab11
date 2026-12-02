package bookstore.catalog;

import org.salespointframework.catalog.Catalog;

public interface BookCatalog extends Catalog<Book> {
    Iterable<Book> findByCategory(BookCategory category);
}
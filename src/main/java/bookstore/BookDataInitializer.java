package bookstore;

import bookstore.catalog.Book;
import bookstore.catalog.BookCatalog;
import bookstore.catalog.BookCategory;
import java.util.List;
import org.javamoney.moneta.Money;
import org.salespointframework.core.DataInitializer;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.stereotype.Component;

@Component
public class BookDataInitializer implements DataInitializer {

    private final BookCatalog bookCatalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final UserAccountManagement userAccountManagement;

    public BookDataInitializer(BookCatalog bookCatalog,
                               UniqueInventory<UniqueInventoryItem> inventory,
                               UserAccountManagement userAccountManagement) {
        this.bookCatalog = bookCatalog;
        this.inventory = inventory;
        this.userAccountManagement = userAccountManagement;
    }

    @Override
    public void initialize() {
        if (userAccountManagement.findByUsername("boss").isEmpty()) {
            userAccountManagement.create("boss", UnencryptedPassword.of("123"), Role.of("BOSS"));
        }
        if (userAccountManagement.findByUsername("customer").isEmpty()) {
            userAccountManagement.create("customer", UnencryptedPassword.of("123"), Role.of("CUSTOMER"));
        }

        if (bookCatalog.findAll().iterator().hasNext()) {
            return;
        }

        var books = List.of(
            new Book("Clean Code", Money.of(32.00, "EUR"), "Robert C. Martin",
                "Cẩm nang viết mã nguồn sạch và tái cấu trúc phần mềm.", BookCategory.TECH),
            new Book("Spring Boot in Action", Money.of(38.00, "EUR"), "Craig Walls",
                "Phát triển ứng dụng Java Web thực chiến với Spring Boot.", BookCategory.TECH),
            new Book("Nhà Giả Kim", Money.of(12.50, "EUR"), "Paulo Coelho",
                "Hành trình theo đuổi vận mệnh và khám phá bản thân.", BookCategory.FICTION),
            new Book("Từ Tốt Đến Vĩ Đại", Money.of(18.00, "EUR"), "Jim Collins",
                "Nghiên cứu quản trị giúp doanh nghiệp bứt phá bền vững.", BookCategory.BUSINESS),
            new Book("Lược Sử Thời Gian", Money.of(15.00, "EUR"), "Stephen Hawking",
                "Khám phá vũ trụ, hố đen và bản chất không - thời gian.", BookCategory.SCIENCE)
        );

        books.forEach(book -> {
            var saved = bookCatalog.save(book);
            inventory.save(new UniqueInventoryItem(saved, Quantity.of(20)));
        });
    }
}
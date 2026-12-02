package bookstore.catalog;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CatalogController {

    private final BookCatalog catalog;

    public CatalogController(BookCatalog catalog) {
        this.catalog = catalog;
    }

    @GetMapping({"/", "/catalog"})
    public String catalog(@RequestParam(required = false) BookCategory category, Model model) {
        Iterable<Book> books = (category == null) ? catalog.findAll() : catalog.findByCategory(category);

        model.addAttribute("catalog", books);
        model.addAttribute("categories", BookCategory.values());
        model.addAttribute("selectedCategory", category);
        return "catalog";
    }
}
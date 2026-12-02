package bookstore.order;

import bookstore.catalog.Book;
import java.util.Optional;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@SessionAttributes("cart")
public class OrderController {

    private final OrderManagement<Order> orderManagement;

    public OrderController(OrderManagement<Order> orderManagement) {
        this.orderManagement = orderManagement;
    }

    @ModelAttribute("cart")
    public Cart initializeCart() {
        return new Cart();
    }

    @PostMapping("/cart")
    public String addBook(@RequestParam("pid") Book book,
                          @RequestParam("number") int number,
                          @ModelAttribute Cart cart,
                          RedirectAttributes redirectAttributes) {

        int validAmount = Math.max(1, Math.min(number, 5));
        cart.addOrUpdateItem(book, Quantity.of(validAmount));
        redirectAttributes.addFlashAttribute("message", "Đã thêm \"" + book.getName() + "\" vào giỏ.");
        return "redirect:/catalog";
    }

    @GetMapping("/cart")
    public String basket() {
        return "cart";
    }

    @PostMapping("/cart/remove")
    public String removeItem(@RequestParam("itemId") String itemId, @ModelAttribute Cart cart) {
        cart.removeItem(itemId);
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    public String buy(@ModelAttribute Cart cart,
                      @LoggedIn Optional<UserAccount> userAccount,
                      RedirectAttributes redirectAttributes) {

        if (userAccount.isEmpty()) {
            return "redirect:/login";
        }
        if (cart.isEmpty()) {
            return "redirect:/cart";
        }

        var order = cart.createOrderFor(userAccount.get().getId());
        order.setPaymentMethod(Cash.CASH);

        orderManagement.payOrder(order);
        orderManagement.completeOrder(order);
        cart.clear();

        redirectAttributes.addFlashAttribute("message", "Thanh toán thành công! Tồn kho đã được cập nhật.");
        return "redirect:/catalog";
    }

    @GetMapping("/orders")
    @PreAuthorize("hasRole('BOSS')")
    public String orders(Model model) {
        model.addAttribute("ordersCompleted", orderManagement.findBy(OrderStatus.COMPLETED));
        return "orders";
    }
}
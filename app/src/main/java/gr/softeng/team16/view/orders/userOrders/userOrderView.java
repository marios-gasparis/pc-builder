package gr.softeng.team16.view.orders.userOrders;

import java.util.List;
import gr.softeng.team16.domain.Order;

public interface userOrderView {
    void showOrders(List<Order> orders);
    void showNoOrders();
    void navigateBack();
    void showSuccess(String message);
    void showError(String message);
}

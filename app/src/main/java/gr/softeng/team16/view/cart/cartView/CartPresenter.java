package gr.softeng.team16.view.cart.cartView;

import gr.softeng.team16.domain.Cart;
import gr.softeng.team16.domain.Component;
import gr.softeng.team16.domain.OrderLine;
import gr.softeng.team16.domain.Product;

public class CartPresenter {

    private static CartPresenter instance;
    private final Cart cart;

    CartPresenter() {
        this.cart = Cart.getInstance();
    }

    public static CartPresenter getInstance() {
        if (instance == null) {
            instance = new CartPresenter();
        }
        return instance;
    }

    /**
     * Adds an individual component to the singleton cart.
     * @param orderLine The component to add.
     * @return true if added successfully.
     */
    public boolean addToCart(OrderLine orderLine) {
        if (orderLine == null) return false;
        cart.addToCart(orderLine);
        return true;
    }

    public void clearCart() {
        cart.clearCart();
    }


}

package gr.softeng.team16.view.cart.cartView;

import gr.softeng.team16.domain.Cart;
import gr.softeng.team16.domain.OrderLine;
import gr.softeng.team16.domain.Product;

public class CartPresenter {
    static CartPresenter instance;

    Cart cart = new Cart();

    CartActivity view;

    private CartPresenter() {}

    public static CartPresenter getInstance() {
        if (instance == null) {
            instance = new CartPresenter();
        }
        return instance;
    }

    public void setView(CartActivity view) {
        this.view = view;
    }

    public boolean addToCart(OrderLine product) {


        return true;
    }

}

package gr.softeng.team16.view.cart.cartView;

public interface CartView {

    /**
     * Updates the total price of the cart.
     */
    void updateTotalPrice();

    /**
     * Shows the current products of the cart.
     */
    void showCart();


    void showSuccess(String s);
}

package gr.softeng.team16.view.cart.cartView;

import gr.softeng.team16.view.cart.payByCard.paymentByCardPresenter;

public class CartViewModel {
    private CartPresenter presenter;

    /**
     * Provides the current instance of the CartPresenter.
     *  If the presenter does not exist, it initializes a new one.
     * @return The active paymentByCardPresenter instance.
     */
    public CartPresenter getPresenter(){
        if(presenter == null){
            presenter = new CartPresenter(); //Initialize a new presenter if it doesn't exist.
        }
        return presenter; // Return the existing presenter to maintain the state of the view.
    }
}

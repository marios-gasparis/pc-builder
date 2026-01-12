package gr.softeng.team16.view.cart.payByCard;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import gr.softeng.team16.domain.Cart;
import gr.softeng.team16.domain.Order;
import gr.softeng.team16.domain.PaymentService;
import gr.softeng.team16.view.build.BuildPresenter;
import gr.softeng.team16.view.cart.cartView.CartPresenter;

public class paymentByCardPresenter {

    private paymentByCardView view;
    private DatabaseReference database;
    private FirebaseAuth auth;

    public paymentByCardPresenter() {
    }

    public void initFirebase(DatabaseReference db, FirebaseAuth auth) {
        this.database = db;
        this.auth = auth;
    }

    public void setView(paymentByCardView view) {
        this.view = view;
    }

    public void checkCardNumber(String cardNum) {
        if (cardNum == null) {
            view.setCardNumberValidity(false);
            return;
        }
        boolean isValid = cardNum.matches("^\\d{16}$");
        view.setCardNumberValidity(isValid);
    }

    public void checkCardHolder(String name) {
        if (name == null) {
            view.setCardHolderValidity(false);
            return;
        }
        boolean isValid = name.matches("^[a-zA-Z\\s]+$");
        view.setCardHolderValidity(isValid);
    }

    public void checkExpDate(String date) {
        if (date == null) {
            view.setExpDateValidity(false);
            return;
        }
        boolean isExpired = PaymentService.isCardExpired(date);
        view.setExpDateValidity(!isExpired);
    }

    public void checkCVC(String cvc) {
        if (cvc == null) {
            view.setCVCValidity(false);
            return;
        }
        boolean isValid = cvc.matches("^\\d{3}$");
        view.setCVCValidity(isValid);
    }

    public void onConfirmPayClick(String cardNumber, String cardHolder, String expDate, String cvc) {
        // Use the instance-level auth if available, otherwise get global
        String uid = (auth != null) ? auth.getUid() : FirebaseAuth.getInstance().getUid();
        
        if (uid == null) {
            // If user is not logged in via Firebase Auth, we cannot save to a user node.
            return;
        }

        Cart cart = CartPresenter.getInstance().getCart();
        if (cart.getProductList().isEmpty()) {
            return;
        }

        Order order = new Order(cart.getNumOfProducts(), cart.getTotalPrice());
        order.setStatus("PENDING ORDER");

        // SAVING PATH: users/<uid>/orders
        DatabaseReference ordersRef = FirebaseDatabase.getInstance().getReference("users")
                .child(uid)
                .child("orders");
        
        ordersRef.push().setValue(order).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                CartPresenter.getInstance().clearCart();
                view.showPaymentSuccess("Order placed successfully!");
                view.returnToHomeScreen();
            }
        });
    }

    public void onCancelClick() {
        view.navigateToPreviousPage();
    }
}

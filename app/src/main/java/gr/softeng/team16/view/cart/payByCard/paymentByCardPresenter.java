package gr.softeng.team16.view.cart.payByCard;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;

import gr.softeng.team16.domain.PaymentService;

/**
 * Presenter class for the paymentByCard screen.
 * Checks card number, card holder, card expiration date and CVC availability.
 */
public class paymentByCardPresenter {

    private paymentByCardView view;
    private DatabaseReference database;
    private FirebaseAuth auth;

    public paymentByCardPresenter() {
    }

    /**
     * Initializes Firebase dependencies.
     * @param db Points to where the data is stored.
     * @param auth Instance of FirebaseAuth service.
     */
    public void initFirebase(DatabaseReference db, FirebaseAuth auth) {
        this.database = db;
        this.auth = auth;
    }

    public void setView(paymentByCardView view) {
        this.view = view;
    }

    /**
     * Checks if the card number is exactly 16 digits.
     * @param cardNum The card number string to check.
     */
    public void checkCardNumber(String cardNum) {
        if (cardNum == null) {
            view.setCardNumberValidity(false);
            return;
        }
        // Matches exactly 16 digits
        boolean isValid = cardNum.matches("^\\d{16}$");
        view.setCardNumberValidity(isValid);
    }

    public void checkCardHolder(String name) {
        if (name == null) {
            view.setCardHolderValidity(false);
            return;
        }
        // Check: letters and spaces only
        boolean isValid = name.matches("^[a-zA-Z\\s]+$");
        view.setCardHolderValidity(isValid);
    }

    /**
     * Checks if the expiration date is valid and hasn't passed.
     * @param date The date string in MM/YY format.
     */
    public void checkExpDate(String date) {
        if (date == null) {
            view.setExpDateValidity(false);
            return;
        }
        
        // isCardExpired returns true if format is wrong OR date is in past.
        boolean isExpired = PaymentService.isCardExpired(date);
        
        // It is valid ONLY if it is NOT expired (and has correct format).
        view.setExpDateValidity(!isExpired);
    }

    /**
     * Checks if the CVC is exactly 3 digits.
     * @param cvc The CVC string to check.
     */
    public void checkCVC(String cvc) {
        if (cvc == null) {
            view.setCVCValidity(false);
            return;
        }
        // Matches exactly 3 digits
        boolean isValid = cvc.matches("^\\d{3}$");
        view.setCVCValidity(isValid);
    }

    public void onConfirmPayClick(String cardNumber, String cardHolder, String expDate, String cvc) {
        //we have made sure that all details have been correctly filled by the user back in the confirmPay method in paymentByCardActivity class
        view.showPaymentSuccess("Order placed!");
        view.returnToHomeScreen();
    }

    public void onCancelClick() {
        view.navigateToPreviousPage();
    }
}

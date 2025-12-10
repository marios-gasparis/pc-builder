package gr.softeng.team16.domain;

import java.time.LocalDate;

public class PaymentService {

    private Order order;
    private double amount;
    private Card card;
    public PaymentService(Order order){
        this.order = order;
        this.amount = order.getTotalPrice();
        this.card = null;
    }
    public boolean processPayment(Card card){
        this.card = card;
        boolean payed = false;
        if (card == null) {
            payed=false;
        }
        else { //card not null
            String expiryDate = card.getDate(); // we get the expire date of the card
            String[] parts = expiryDate.split("/");

            int expMonth = Integer.parseInt(parts[0]);
            int expYear = Integer.parseInt(parts[1]);
            expYear += 2000;

            LocalDate now = LocalDate.now(); //We get the current date
            int currentMonth = now.getMonthValue();
            int currentYear = now.getYear();

            if (expYear < currentYear || (expYear == currentYear && expMonth < currentMonth)) {
                payed = false;
            }
            else { //card exists and is valid
                boolean fails = Math.random() < 0.05; //5% chance the payment fails
                if (fails) {
                    payed = false;
                } else {
                    payed = true;
                }
            }
        }
        return payed;
    }
    public Card getCard() {
        return card;
    }
    public void setCard(Card card) {
        this.card = card;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public Order getOrder() {
        return order;
    }
    public void setOrder(Order order) {
        this.order = order;
    }
}

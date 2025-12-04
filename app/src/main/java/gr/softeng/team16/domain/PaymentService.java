package gr.softeng.team16.domain;

public class PaymentService {

    private Order order;
    private double amount;
    private Card card;

    public PaymentService(Order order){
        this.order = order;
        this.amount = order.getTotalPrice();

        this.card = null;
    }

    public PaymentService(Order order, Card card) {
        this.order = order;
        this.amount = order.getTotalPrice();
        this.card = card;
    }

    /**
     * Simulates payment processing.
     * @return true if payment is successful, false otherwise.
     */
    public boolean processPayment() {
        return card != null;
    }

    /**
     * Simulates payment processing.
     * @param card The card to be charged.
     * @return true if payment is successful, false otherwise.
     */
    public boolean processPayment(Card card) {
        this.card = card;
        return card != null;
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
